package com.github.msfatura.controller;

import com.github.msfatura.dto.PaymentRequest;
import com.github.msfatura.dto.PaymentResponse;
import com.github.msfatura.dto.PurchaseRequest;
import com.github.msfatura.model.Fatura;
import com.github.msfatura.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faturas")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService service;

    @PostMapping("/purchase")
    public ResponseEntity<Fatura> processPurchase(@RequestBody PurchaseRequest request) {
        return ResponseEntity.ok(service.processPurchase(request));
    }

    @PostMapping("/pay-invoice")
    public ResponseEntity<PaymentResponse> payInvoice(@RequestBody PaymentRequest request) {
        return ResponseEntity.ok(service.payInvoice(request));
    }

    @PostMapping("/close-invoice/{customerId}")
    public ResponseEntity<List<Fatura>> closeInvoice(@PathVariable Long customerId) {
        return ResponseEntity.ok(service.closeInvoice(customerId));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Fatura>> getFaturasByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(service.getFaturasByCustomerId(customerId));
    }
}
