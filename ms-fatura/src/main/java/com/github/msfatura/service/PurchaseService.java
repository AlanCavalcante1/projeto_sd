package com.github.msfatura.service;

import com.github.msfatura.clients.CartaoClient;
import com.github.msfatura.clients.ClienteClient;
import com.github.msfatura.dto.PaymentRequest;
import com.github.msfatura.dto.PurchaseRequest;
import com.github.msfatura.exception.ResourceNotFoundException;
import com.github.msfatura.model.Fatura;
import com.github.msfatura.model.StatusFatura;
import com.github.msfatura.repository.FaturaRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final FaturaRepository repository;
    private final CartaoClient cartaoClient;
    private final ClienteClient clienteClient;

    @Transactional
    public Fatura processPurchase(PurchaseRequest request) {
        // 1. Update balances in ms-cartao
        try {
            cartaoClient.updateBalances(request.getCustomerId(), request.getAmount());
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Cartão não encontrado para este cliente");
        } catch (FeignException.BadRequest e) {
            String message = e.contentUTF8();
            if (message.contains("Compra negada")) {
                throw new IllegalArgumentException("Compra negada: valor excede o saldo depositado (limite)");
            }
            if (message.contains("Card is not active")) {
                throw new IllegalArgumentException("Compra negada: Cartão bloqueado ou fatura fechada");
            }
            throw new IllegalArgumentException("Requisição inválida ao processar compra: " + message);
        } catch (FeignException e) {
            throw new RuntimeException("Erro ao comunicar com serviço de cartões: " + e.getMessage());
        }

        // 2. Save each purchase as a separate record
        Fatura fatura = Fatura.builder()
                .customerId(request.getCustomerId())
                .valor(request.getAmount())
                .descricao(request.getDescription())
                .status(StatusFatura.ABERTA)
                .build();

        return repository.save(fatura);
    }

    @Transactional
    public Object payInvoice(PaymentRequest request) {
        // Search for both ABERTA and VENCIDA (closed) invoices
        List<Fatura> invoicesToPay = repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(request.getCustomerId(), StatusFatura.ABERTA);
        invoicesToPay.addAll(repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(request.getCustomerId(), StatusFatura.VENCIDA));
        
        if (invoicesToPay.isEmpty()) {
            throw new ResourceNotFoundException("Nenhuma fatura em aberto ou fechada encontrada para este cliente");
        }

        BigDecimal totalOpenValue = invoicesToPay.stream()
                .map(Fatura::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Sort by creation date to pay older ones first
        invoicesToPay.sort(Comparator.comparing(Fatura::getCreatedAt));

        // If paying with CARD_DEPOSIT, we always pay the FULL amount
        // If paying with BANK_BALANCE and amount is null or >= total, pay FULL amount
        BigDecimal amountToPay;
        if (PaymentRequest.PaymentMethod.CARD_DEPOSIT.equals(request.getMethod())) {
            amountToPay = totalOpenValue;
        } else {
            if (request.getAmount() == null || request.getAmount().compareTo(totalOpenValue) >= 0) {
                amountToPay = totalOpenValue;
            } else {
                amountToPay = request.getAmount();
            }
        }

        if (PaymentRequest.PaymentMethod.BANK_BALANCE.equals(request.getMethod())) {
            try {
                clienteClient.updateBalance(request.getCustomerId(), amountToPay.negate());
            } catch (FeignException.BadRequest e) {
                throw new IllegalArgumentException("Saldo bancário insuficiente para pagar a fatura");
            }
            cartaoClient.payInvoiceInternal(request.getCustomerId(), amountToPay, false);
        } else if (PaymentRequest.PaymentMethod.CARD_DEPOSIT.equals(request.getMethod())) {
            try {
                cartaoClient.payInvoiceInternal(request.getCustomerId(), amountToPay, true);
            } catch (FeignException.BadRequest e) {
                throw new IllegalArgumentException("Saldo depositado no cartão insuficiente para pagar a fatura");
            }
        }

        // Apply payment to individual invoices (FIFO)
        BigDecimal remainingPayment = amountToPay;
        for (Fatura f : invoicesToPay) {
            if (remainingPayment.compareTo(BigDecimal.ZERO) <= 0) break;

            if (remainingPayment.compareTo(f.getValor()) >= 0) {
                remainingPayment = remainingPayment.subtract(f.getValor());
                f.setStatus(StatusFatura.PAGA);
            } else {
                f.setValor(f.getValor().subtract(remainingPayment));
                remainingPayment = BigDecimal.ZERO;
            }
            repository.save(f);
        }

        // Return updated card details
        return cartaoClient.getCartaoDetails(request.getCustomerId());
    }

    @Transactional
    public List<Fatura> closeInvoice(Long customerId) {
        List<Fatura> openInvoices = repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(customerId, StatusFatura.ABERTA);
        if (openInvoices.isEmpty()) {
            throw new ResourceNotFoundException("Não há compras em aberto para fechar a fatura");
        }
        
        // Mark all open purchases as VENCIDA
        for (Fatura f : openInvoices) {
            f.setStatus(StatusFatura.VENCIDA);
            repository.save(f);
        }

        // Call ms-cartao to block the card
        cartaoClient.closeInvoiceInternal(customerId);

        return openInvoices;
    }

    public List<Fatura> getFaturasByCustomerId(Long customerId) {
        return repository.findAllByCustomerIdOrderByCreatedAtDesc(customerId);
    }
}
