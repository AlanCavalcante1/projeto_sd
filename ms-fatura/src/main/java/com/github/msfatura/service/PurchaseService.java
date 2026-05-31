package com.github.msfatura.service;

import com.github.msfatura.dto.CustomerResponse;
import com.github.msfatura.dto.CartaoDetailsResponse;
import com.github.msfatura.clients.CartaoClient;
import com.github.msfatura.clients.ClienteClient;
import com.github.msfatura.config.RabbitMQConfig;
import com.github.msfatura.dto.PaymentRequest;
import com.github.msfatura.dto.PaymentResponse;
import com.github.msfatura.dto.PurchaseRequest;
import com.github.msfatura.event.FaturaFechadaEvent;
import com.github.msfatura.event.PagamentoFaturaEvent;
import com.github.msfatura.exception.ResourceNotFoundException;
import com.github.msfatura.model.Fatura;
import com.github.msfatura.model.StatusFatura;
import com.github.msfatura.repository.FaturaRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Comparator;

import static com.github.msfatura.dto.PaymentRequest.PaymentMethod.BANK_BALANCE;
import static com.github.msfatura.dto.PaymentRequest.PaymentMethod.CARD_DEPOSIT;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final FaturaRepository repository;
    private final CartaoClient cartaoClient;
    private final ClienteClient clienteClient;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public Fatura processPurchase(PurchaseRequest request) {
        try {
            cartaoClient.updateBalances(request.getCustomerId(), request.getAmount());
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Cartão não encontrado para este cliente");
        } catch (FeignException.BadRequest e) {
            String message = e.contentUTF8();
            if (message.contains("Compra negada")) {
                throw new IllegalArgumentException("Compra negada: valor excede o saldo depositado (limite)");
            }
            if (message.contains("O cartão não está ativo")) {
                throw new IllegalArgumentException("Compra negada: Cartão bloqueado ou fatura fechada");
            }
            throw new IllegalArgumentException("Requisição inválida ao processar compra: " + message);
        } catch (FeignException e) {
            throw new RuntimeException("Erro ao comunicar com serviço de cartões: " + e.getMessage());
        }

        Fatura fatura = Fatura.builder()
                .customerId(request.getCustomerId())
                .valor(request.getAmount())
                .descricao(request.getDescription())
                .status(StatusFatura.ABERTA)
                .build();

        return repository.save(fatura);
    }

    @Transactional
    public PaymentResponse payInvoice(PaymentRequest request) {
        List<Fatura> invoicesToPay = getInvoicesToPay(request.getCustomerId());
        BigDecimal totalDue = calculateTotalValue(invoicesToPay);

        // VALIDAÇÃO SÍNCRONA DE SALDO
        if (BANK_BALANCE.equals(request.getMethod())) {
            CustomerResponse customer = clienteClient.getCustomerById(request.getCustomerId());
            BigDecimal balance = customer.getBalance() != null ? customer.getBalance() : BigDecimal.ZERO;
            if (balance.compareTo(totalDue) < 0) {
                throw new IllegalArgumentException("Saldo bancário insuficiente para pagar a fatura. Saldo: " + balance + ", Fatura: " + totalDue);
            }
        } else if (CARD_DEPOSIT.equals(request.getMethod())) {
            CartaoDetailsResponse card = cartaoClient.getCartaoDetails(request.getCustomerId());
            BigDecimal deposit = card.getCartao().getValorDepositado() != null ? card.getCartao().getValorDepositado() : BigDecimal.ZERO;
            if (deposit.compareTo(totalDue) < 0) {
                throw new IllegalArgumentException("Saldo depositado no cartão insuficiente para pagar a fatura. Disponível: " + deposit);
            }
        }

        // DISPARAR MENSAGEM VIA EXCHANGE (PUB/SUB)
        PagamentoFaturaEvent event = new PagamentoFaturaEvent(
                request.getCustomerId(),
                totalDue,
                request.getMethod().name()
        );
        rabbitTemplate.convertAndSend(RabbitMQConfig.PAGAMENTO_FATURA_EXCHANGE, "", event);

        // Atualizar status local imediatamente para o usuário
        for (Fatura f : invoicesToPay) {
            f.setStatus(StatusFatura.PAGA);
            repository.save(f);
        }

        return new PaymentResponse("Pagamento recebido e em processamento.", "PROCESSANDO");
    }

    private List<Fatura> getInvoicesToPay(Long customerId) {
        List<Fatura> invoices = repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(customerId, StatusFatura.VENCIDA);
        if (invoices.isEmpty()) {
            throw new IllegalArgumentException("Nenhuma fatura fechada encontrada para este cliente. Feche a fatura antes de pagar.");
        }
        return invoices;
    }

    private BigDecimal calculateTotalValue(List<Fatura> invoices) {
        return invoices.stream()
                .map(Fatura::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public List<Fatura> closeInvoice(Long customerId) {
        List<Fatura> openInvoices = repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(customerId, StatusFatura.ABERTA);
        
        if (openInvoices.isEmpty()) {
            // Se não há compras abertas, verificamos se já existem faturas fechadas (VENCIDA) para retornar
            List<Fatura> closedInvoices = repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(customerId, StatusFatura.VENCIDA);
            if (closedInvoices.isEmpty()) {
                throw new ResourceNotFoundException("Não há compras em aberto ou faturas fechadas para este cliente");
            }
            return closedInvoices;
        }

        for (Fatura f : openInvoices) {
            f.setStatus(StatusFatura.VENCIDA);
            repository.save(f);
        }

        rabbitTemplate.convertAndSend(RabbitMQConfig.FATURA_FECHADA_FILA, new FaturaFechadaEvent(customerId));
        return openInvoices;
    }

    public List<Fatura> getFaturasByCustomerId(Long customerId) {
        return repository.findAllByCustomerIdOrderByCreatedAtDesc(customerId);
    }
}
