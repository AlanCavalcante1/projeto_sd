package com.github.mscartao.service;

import com.github.mscartao.clients.CustomerClient;
import com.github.mscartao.clients.FaturaClient;
import com.github.mscartao.config.RabbitMQConfig;
import com.github.mscartao.dto.CartaoDetailsResponse;
import com.github.mscartao.dto.CustomerResponse;
import com.github.mscartao.event.CargaCartaoEvent;
import com.github.mscartao.exception.ResourceNotFoundException;
import com.github.mscartao.model.CardStatus;
import com.github.mscartao.model.Cartao;
import com.github.mscartao.repository.CartaoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class CartaoService {

    private final CartaoRepository repository;
    private final CustomerClient customerClient;
    private final FaturaClient faturaClient;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public Cartao activateCard(Long customerId) {
        try {
            customerClient.findById(customerId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Cliente não encontrado");
        }

        var existingCard = repository.findByCustomerId(customerId);
        if (existingCard.isPresent()) {
            Cartao cartao = existingCard.get();
            cartao.setStatus(CardStatus.ACTIVE);
            return repository.save(cartao);
        }

        Random random = new Random();
        Cartao cartao = Cartao.builder()
                .customerId(customerId)
                .nome("Cartão de Crédito")
                .numeroCartao(generateRandomCardNumber())
                .cvv(String.format("%03d", random.nextInt(1000)))
                .status(CardStatus.ACTIVE)
                .valorFatura(BigDecimal.ZERO)
                .valorDepositado(BigDecimal.ZERO)
                .build();

        return repository.save(cartao);
    }

    @Transactional
    public Cartao deactivateCard(Long customerId) {
        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cartão não encontrado para este cliente"));

        // Verificar se há faturas abertas ou vencidas antes de desativar
        try {
            List<CartaoDetailsResponse.FaturaDTO> faturas = faturaClient.getFaturasByCustomerId(customerId);
            boolean hasPending = faturas.stream()
                    .anyMatch(f -> "ABERTA".equals(f.getStatus()) || "VENCIDA".equals(f.getStatus()));
            
            if (hasPending) {
                throw new IllegalArgumentException("Não é possível desativar o cartão com faturas abertas ou fechadas pendentes de pagamento.");
            }
        } catch (Exception e) {
            if (!(e instanceof IllegalArgumentException)) {
                // Se for erro de comunicação, podemos decidir se permitimos ou não. 
                // Por segurança, vamos apenas logar e seguir se for ResourceNotFound, mas aqui vamos barrar se for o nosso erro.
                if (e.getMessage().contains("faturas abertas")) throw (RuntimeException) e;
            }
        }

        cartao.setStatus(CardStatus.INACTIVE);
        return repository.save(cartao);
    }

    @Transactional
    public Cartao loadCardBalance(Long customerId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor deve ser positivo");
        }

        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Cartão não encontrado para este cliente"));

        if (!CardStatus.ACTIVE.equals(cartao.getStatus())) {
            throw new IllegalArgumentException("O cartão não está ativo");
        }

        // Validação síncrona de saldo no ms-cliente
        CustomerResponse customer = customerClient.findById(customerId);
        if (customer.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Saldo bancário insuficiente");
        }

        // DISPARAR MENSAGEM ASSÍNCRONA PARA DÉBITO NO BANCO
        rabbitTemplate.convertAndSend(RabbitMQConfig.CARGA_CARTAO_FILA, new CargaCartaoEvent(customerId, amount));

        // Adicionar ao saldo do cartão imediatamente (Eventual consistency no banco)
        cartao.setValorDepositado(cartao.getValorDepositado().add(amount));

        return repository.save(cartao);
    }

    @Transactional
    public void updateBalances(Long customerId, BigDecimal purchaseAmount) {
        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cartão não encontrado para este cliente"));

        if (!CardStatus.ACTIVE.equals(cartao.getStatus())) {
            throw new IllegalArgumentException("O cartão não está ativo");
        }

        BigDecimal novoValorFatura = cartao.getValorFatura().add(purchaseAmount);

        if (novoValorFatura.compareTo(cartao.getValorDepositado()) > 0) {
            throw new IllegalArgumentException("Compra negada: valor excede o saldo depositado (limite)");
        }

        cartao.setValorFatura(novoValorFatura);
        repository.save(cartao);
    }

    public CartaoDetailsResponse getCartaoDetails(Long customerId) {
        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cartão não encontrado para este cliente"));

        List<CartaoDetailsResponse.FaturaDTO> compras;
        try {
            compras = faturaClient.getFaturasByCustomerId(customerId);
        } catch (Exception e) {
            compras = Collections.emptyList();
        }

        return new CartaoDetailsResponse(cartao, compras);
    }

    @Transactional
    public void payInvoiceInternal(Long customerId, BigDecimal amount, boolean useDeposit) {
        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cartão não encontrado para este cliente"));

        cartao.setValorFatura(cartao.getValorFatura().subtract(amount));

        if (cartao.getValorFatura().compareTo(BigDecimal.ZERO) <= 0) {
            cartao.setValorFatura(BigDecimal.ZERO);
        }

        // Se o cartão estava bloqueado por fatura fechada, ao pagar as faturas vencidas
        // ele deve voltar a ser ativo, mesmo que ainda existam compras "Abertas" (fatura futura).
        if (CardStatus.BLOCKED.equals(cartao.getStatus())) {
            cartao.setStatus(CardStatus.ACTIVE);
        }

        if (useDeposit) {
            if (cartao.getValorDepositado().compareTo(amount) < 0) {
                throw new IllegalArgumentException("Saldo depositado insuficiente para pagar a fatura");
            }
            cartao.setValorDepositado(cartao.getValorDepositado().subtract(amount));
        }

        repository.save(cartao);
    }

    @Transactional
    public void closeCard(Long customerId) {
        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cartão não encontrado para este cliente"));

        if (cartao.getValorFatura().compareTo(BigDecimal.ZERO) > 0) {
            cartao.setStatus(CardStatus.BLOCKED);
            repository.save(cartao);
        }
    }

    private String generateRandomCardNumber() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            sb.append(String.format("%04d", random.nextInt(10000)));
            if (i < 3) sb.append(" ");
        }
        return sb.toString();
    }
}
