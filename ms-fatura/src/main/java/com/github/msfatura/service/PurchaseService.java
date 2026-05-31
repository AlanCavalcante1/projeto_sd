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
    public Object payInvoice(PaymentRequest request) {
        List<Fatura> invoicesToPay = getInvoicesToPay(request.getCustomerId());
        BigDecimal totalDue = calculateTotalValue(invoicesToPay);
        BigDecimal amountToPay = determineAmountToPay(request, totalDue);

        processPaymentByMethod(request, amountToPay);
        applyPaymentToIndividualInvoices(invoicesToPay, amountToPay);

        return cartaoClient.getCartaoDetails(request.getCustomerId());
    }

    private List<Fatura> getInvoicesToPay(Long customerId) {
        List<Fatura> invoices = repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(customerId, StatusFatura.ABERTA);
        invoices.addAll(repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(customerId, StatusFatura.VENCIDA));
        
        if (invoices.isEmpty()) {
            throw new ResourceNotFoundException("Nenhuma fatura em aberto ou fechada encontrada para este cliente");
        }
        
        invoices.sort(Comparator.comparing(Fatura::getCreatedAt));
        return invoices;
    }

    private BigDecimal calculateTotalValue(List<Fatura> invoices) {
        return invoices.stream()
                .map(Fatura::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal determineAmountToPay(PaymentRequest request, BigDecimal totalDue) {
        if (CARD_DEPOSIT.equals(request.getMethod())) {
            return totalDue;
        }
        if (request.getAmount() == null || request.getAmount().compareTo(totalDue) >= 0) {
            return totalDue;
        }
        return request.getAmount();
    }

    private void processPaymentByMethod(PaymentRequest request, BigDecimal amount) {
        if (BANK_BALANCE.equals(request.getMethod())) {
            executeBankPayment(request.getCustomerId(), amount);
        } else {
            executeCardDepositPayment(request.getCustomerId(), amount);
        }
    }

    private void executeBankPayment(Long customerId, BigDecimal amount) {
        try {
            clienteClient.updateBalance(customerId, amount.negate());
        } catch (FeignException.BadRequest e) {
            throw new IllegalArgumentException("Saldo bancário insuficiente para pagar a fatura");
        }
        cartaoClient.payInvoiceInternal(customerId, amount, false);
    }

    private void executeCardDepositPayment(Long customerId, BigDecimal amount) {
        try {
            cartaoClient.payInvoiceInternal(customerId, amount, true);
        } catch (FeignException.BadRequest e) {
            throw new IllegalArgumentException("Saldo depositado no cartão insuficiente para pagar a fatura");
        }
    }

    private void applyPaymentToIndividualInvoices(List<Fatura> invoices, BigDecimal amount) {
        BigDecimal remaining = amount;
        for (Fatura f : invoices) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;

            if (remaining.compareTo(f.getValor()) >= 0) {
                remaining = remaining.subtract(f.getValor());
                f.setStatus(StatusFatura.PAGA);
            } else {
                f.setValor(f.getValor().subtract(remaining));
                remaining = BigDecimal.ZERO;
            }
            repository.save(f);
        }
    }

    @Transactional
    public List<Fatura> closeInvoice(Long customerId) {
        List<Fatura> openInvoices = repository.findByCustomerIdAndStatusOrderByCreatedAtAsc(customerId, StatusFatura.ABERTA);
        if (openInvoices.isEmpty()) {
            throw new ResourceNotFoundException("Não há compras em aberto para fechar a fatura");
        }

        for (Fatura f : openInvoices) {
            f.setStatus(StatusFatura.VENCIDA);
            repository.save(f);
        }

        cartaoClient.closeInvoiceInternal(customerId);
        return openInvoices;
    }

    public List<Fatura> getFaturasByCustomerId(Long customerId) {
        return repository.findAllByCustomerIdOrderByCreatedAtDesc(customerId);
    }
}
