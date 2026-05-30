package com.github.mscliente.controller;

import com.github.mscliente.api.CustomerApi;
import com.github.mscliente.dto.CreateCustomerRequest;
import com.github.mscliente.dto.CustomerResponse;
import com.github.mscliente.dto.UpdatePixKeyRequest;
import com.github.mscliente.dto.DepositRequest;
import com.github.mscliente.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
@RestController
public class ClienteController implements CustomerApi {

    private final ClienteService clienteService;

    @Override
    public ResponseEntity<CustomerResponse> createCustomer(CreateCustomerRequest createCustomerRequest) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.createCustomer(createCustomerRequest));
    }

    @Override
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(clienteService.findAll());
    }

    @Override
    public ResponseEntity<CustomerResponse> updatePixKey(Long id, UpdatePixKeyRequest updatePixKeyRequest) {
        return ResponseEntity.ok(clienteService.updatePixKey(id, updatePixKeyRequest.getPixKey()));
    }

    @Override
    public ResponseEntity<Void> deletePixKey(Long id) {
        clienteService.deletePixKey(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<CustomerResponse> depositBalance(Long id, DepositRequest depositRequest) {
        BigDecimal amount = BigDecimal.valueOf(depositRequest.getAmount());
        return ResponseEntity.ok(clienteService.depositBalance(id, amount));
    }

    @Override
    public ResponseEntity<CustomerResponse> getCustomerById(Long id) {
        return ResponseEntity.ok(clienteService.findById(id));
    }

    @Override
    public ResponseEntity<CustomerResponse> getCustomerByPixKey(String pixKey) {
        return ResponseEntity.ok(clienteService.findByPixKey(pixKey));
    }

    @Override
    public ResponseEntity<Void> updateBalance(Long id, Double amount) {
        clienteService.updateBalance(id, BigDecimal.valueOf(amount));
        return ResponseEntity.ok().build();
    }
}