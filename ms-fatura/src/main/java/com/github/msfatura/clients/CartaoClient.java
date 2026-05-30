package com.github.msfatura.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "ms-cartao")
public interface CartaoClient {

    @PostMapping("/api/cartoes/internal/update-balances/{customerId}")
    void updateBalances(@PathVariable("customerId") Long customerId, @RequestParam("amount") BigDecimal amount);

    @PostMapping("/api/cartoes/internal/pay-invoice/{customerId}")
    void payInvoiceInternal(@PathVariable("customerId") Long customerId, @RequestParam("amount") BigDecimal amount, @RequestParam("useDeposit") boolean useDeposit);

    @PostMapping("/api/cartoes/internal/close-invoice/{customerId}")
    void closeInvoiceInternal(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/cartoes/customer/{customerId}")
    Object getCartaoDetails(@PathVariable("customerId") Long customerId);
}
