package com.github.mscartao.controller;

import com.github.mscartao.dto.CartaoDetailsResponse;
import com.github.mscartao.model.Cartao;
import com.github.mscartao.service.CartaoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/cartoes")
@RequiredArgsConstructor
public class CartaoController {

    private final CartaoService service;

    @PostMapping("/activate/{customerId}")
    public ResponseEntity<Cartao> activateCard(@PathVariable Long customerId) {
        return ResponseEntity.ok(service.activateCard(customerId));
    }

    @PostMapping("/deactivate/{customerId}")
    public ResponseEntity<Cartao> deactivateCard(@PathVariable Long customerId) {
        return ResponseEntity.ok(service.deactivateCard(customerId));
    }

    @PostMapping("/load-balance/{customerId}")
    public ResponseEntity<Cartao> loadCardBalance(@PathVariable Long customerId, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(service.loadCardBalance(customerId, amount));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<CartaoDetailsResponse> getCartaoDetails(@PathVariable Long customerId) {
        return ResponseEntity.ok(service.getCartaoDetails(customerId));
    }

    @PostMapping("/internal/update-balances/{customerId}")
    public ResponseEntity<Void> updateBalances(@PathVariable Long customerId, @RequestParam BigDecimal amount) {
        service.updateBalances(customerId, amount);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/internal/pay-invoice/{customerId}")
    public ResponseEntity<Void> payInvoiceInternal(@PathVariable Long customerId, @RequestParam BigDecimal amount, @RequestParam boolean useDeposit) {
        service.payInvoiceInternal(customerId, amount, useDeposit);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/internal/close-invoice/{customerId}")
    public ResponseEntity<Void> closeInvoiceInternal(@PathVariable Long customerId) {
        service.closeCard(customerId);
        return ResponseEntity.ok().build();
    }
}
