package com.github.msfatura.clients;

import com.github.msfatura.dto.CartaoDetailsResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "ms-cartao")
public interface CartaoClient {

    @PostMapping("/api/cartoes/interno/update-balances/{customerId}")
    void updateBalances(@PathVariable("customerId") Long customerId, @RequestParam("amount") BigDecimal amount);

    @PostMapping("/api/cartoes/interno/pay-invoice/{customerId}")
    void payInvoiceInternal(@PathVariable("customerId") Long customerId, @RequestParam("amount") BigDecimal amount, @RequestParam("useDeposit") boolean useDeposit);

    @PostMapping("/api/cartoes/interno/close-invoice/{customerId}")
    void closeInvoiceInternal(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/cartoes/customer/{customerId}")
    CartaoDetailsResponse getCartaoDetails(@PathVariable("customerId") Long customerId);
}
