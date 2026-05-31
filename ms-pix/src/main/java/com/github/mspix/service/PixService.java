package com.github.mspix.service;

import com.github.mspix.clients.CustomerClient;
import com.github.mspix.config.RabbitMQConfig;
import com.github.mspix.dto.CustomerResponse;
import com.github.mspix.dto.PixTransferRequest;
import com.github.mspix.event.PixTransferEvent;
import com.github.mspix.exception.InsufficientBalanceException;
import com.github.mspix.exception.ResourceNotFoundException;
import com.github.mspix.model.PixPayment;
import com.github.mspix.repository.PixPaymentRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PixService {

    private final PixPaymentRepository repository;
    private final CustomerClient customerClient;
    private final RabbitTemplate rabbitTemplate;

    @Transactional
    public PixPayment transfer(PixTransferRequest request) {
        // 1. Validações síncronas (Feedback imediato)
        CustomerResponse origin;
        try {
            origin = customerClient.findById(request.getOriginCustomerId());
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Cliente de origem não encontrado");
        }

        if (origin.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Saldo insuficiente");
        }

        CustomerResponse destination;
        try {
            destination = customerClient.findByPixKey(request.getDestinationPixKey());
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException("Chave Pix não encontrada");
        }

        if (origin.getId().equals(destination.getId())) {
            throw new InsufficientBalanceException("Não é possível transferir para si mesmo");
        }

        // 2. Salva registro como PENDENTE
        PixPayment payment = PixPayment.builder()
                .originCustomerId(origin.getId())
                .destinationCustomerId(destination.getId())
                .pixKey(request.getDestinationPixKey())
                .amount(request.getAmount())
                .status(PixPayment.PixStatus.PENDENTE)
                .build();
        
        payment = repository.save(payment);

        // 3. Envia para processamento assíncrono
        PixTransferEvent event = new PixTransferEvent(
                origin.getId(),
                destination.getId(),
                request.getAmount(),
                request.getDestinationPixKey()
        );
        
        rabbitTemplate.convertAndSend(RabbitMQConfig.PIX_TRANSFERENCIA_FILA, event);

        return payment;
    }
}
