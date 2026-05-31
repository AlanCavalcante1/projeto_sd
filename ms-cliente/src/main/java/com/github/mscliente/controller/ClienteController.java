package com.github.mscliente.controller;

import com.github.mscliente.dto.*;
import com.github.mscliente.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CreateCustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.createCustomer(request));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(clienteService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.findById(id));
    }

    @GetMapping("/pix/{pixKey}")
    public ResponseEntity<CustomerResponse> getCustomerByPixKey(@PathVariable String pixKey) {
        return ResponseEntity.ok(clienteService.findByPixKey(pixKey));
    }

    @PatchMapping("/{id}/pix-key")
    public ResponseEntity<CustomerResponse> updatePixKey(@PathVariable Long id, @RequestBody UpdatePixKeyRequest request) {
        return ResponseEntity.ok(clienteService.updatePixKey(id, request.getPixKey()));
    }

    @DeleteMapping("/{id}/pix-key")
    public ResponseEntity<Void> deletePixKey(@PathVariable Long id) {
        clienteService.deletePixKey(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<CustomerResponse> depositBalance(@PathVariable Long id, @RequestBody DepositRequest request) {
        return ResponseEntity.ok(clienteService.depositBalance(id, BigDecimal.valueOf(request.getAmount())));
    }

    @PostMapping("/{id}/interno/update-balance")
    public ResponseEntity<Void> updateBalance(@PathVariable Long id, @RequestParam Double amount) {
        clienteService.updateBalance(id, BigDecimal.valueOf(amount));
        return ResponseEntity.ok().build();
    }
}
