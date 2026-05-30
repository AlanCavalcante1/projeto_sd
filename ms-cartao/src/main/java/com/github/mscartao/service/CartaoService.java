package com.github.mscartao.service;

import com.github.mscartao.clients.CustomerClient;
import com.github.mscartao.clients.FaturaClient;
import com.github.mscartao.dto.CartaoDetailsResponse;
import com.github.mscartao.dto.CustomerResponse;
import com.github.mscartao.exception.ResourceNotFoundException;
import com.github.mscartao.model.CardStatus;
import com.github.mscartao.model.Cartao;
import com.github.mscartao.repository.CartaoRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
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

    @Transactional
    public Cartao activateCard(Long customerId) {
        // 1. Check if customer exists in ms-cliente
        try {
            customerClient.findById(customerId);
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Cliente não encontrado");
        }

        // 2. Check if customer already has a card
        java.util.Optional<Cartao> existingCard = repository.findByCustomerId(customerId);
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
                .orElseThrow(() -> new ResourceNotFoundException("Card not found for this customer"));

        cartao.setStatus(CardStatus.INACTIVE);
        return repository.save(cartao);
    }

    @Transactional
    public Cartao loadCardBalance(Long customerId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found for this customer"));

        if (!CardStatus.ACTIVE.equals(cartao.getStatus())) {
            throw new IllegalArgumentException("Card is not active");
        }

        CustomerResponse customer = customerClient.findById(customerId);
        if (customer.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient bank balance");
        }

        // Deduct from bank account
        customerClient.updateBalance(customerId, amount.negate());

        // Add to card balance
        cartao.setValorDepositado(cartao.getValorDepositado().add(amount));
        
        return repository.save(cartao);
    }

    @Transactional
    public void updateBalances(Long customerId, BigDecimal purchaseAmount) {
        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found for this customer"));

        if (!CardStatus.ACTIVE.equals(cartao.getStatus())) {
            throw new IllegalArgumentException("Card is not active");
        }

        BigDecimal novoValorFatura = cartao.getValorFatura().add(purchaseAmount);

        if (novoValorFatura.compareTo(cartao.getValorDepositado()) > 0) {
            throw new IllegalArgumentException("Compra negada: valor excede o saldo depositado (limite)");
        }

        // Increase invoice value
        cartao.setValorFatura(novoValorFatura);
        
        repository.save(cartao);
    }

    public CartaoDetailsResponse getCartaoDetails(Long customerId) {
        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found for this customer"));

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
                .orElseThrow(() -> new ResourceNotFoundException("Card not found for this customer"));

        // Reduce the invoice total
        cartao.setValorFatura(cartao.getValorFatura().subtract(amount));
        
        // If it's zero or very close (due to rounding), set to exactly zero and unlock
        if (cartao.getValorFatura().compareTo(BigDecimal.valueOf(0.01)) < 0) {
            cartao.setValorFatura(BigDecimal.ZERO);
            if (CardStatus.BLOCKED.equals(cartao.getStatus())) {
                cartao.setStatus(CardStatus.ACTIVE);
            }
        }

        // If paying with deposited balance, also reduce the available limit
        if (useDeposit) {
            if (cartao.getValorDepositado().compareTo(amount) < 0) {
                throw new IllegalArgumentException("Insufficient deposited balance to pay invoice");
            }
            cartao.setValorDepositado(cartao.getValorDepositado().subtract(amount));
        }

        repository.save(cartao);
    }

    @Transactional
    public void closeCard(Long customerId) {
        Cartao cartao = repository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found for this customer"));
        
        if (cartao.getValorFatura().compareTo(BigDecimal.ZERO) > 0) {
            cartao.setStatus(CardStatus.BLOCKED);
            repository.save(cartao);
        }
    }

    public java.util.Optional<Cartao> findByCustomerId(Long customerId) {
        return repository.findByCustomerId(customerId);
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
