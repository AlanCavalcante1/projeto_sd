package com.github.mspix.service;

import com.github.mspix.clients.CustomerClient;
import com.github.mspix.dto.CustomerResponse;
import com.github.mspix.dto.PixTransferRequest;
import com.github.mspix.exception.ResourceNotFoundException;
import com.github.mspix.model.PixPayment;
import com.github.mspix.repository.PixPaymentRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PixService {

    private final PixPaymentRepository repository;
    private final CustomerClient customerClient;

    @Transactional
    public PixPayment transfer(PixTransferRequest request) {
        CustomerResponse origin;
        try {
            origin = customerClient.findById(request.getOriginCustomerId());
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Cliente de origem não encontrado");
        }

        if (origin.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Saldo insuficiente");
        }

        CustomerResponse destination;
        try {
            destination = customerClient.findByPixKey(request.getDestinationPixKey());
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Chave Pix não encontrada");
        }

        if (origin.getId().equals(destination.getId())) {
            throw new RuntimeException("Não é possível transferir para si mesmo");
        }

        customerClient.updateBalance(origin.getId(), request.getAmount().negate());

        customerClient.updateBalance(destination.getId(), request.getAmount());

        PixPayment payment = PixPayment.builder()
                .originCustomerId(origin.getId())
                .destinationCustomerId(destination.getId())
                .pixKey(request.getDestinationPixKey())
                .amount(request.getAmount())
                .build();

        return repository.save(payment);
    }
}
