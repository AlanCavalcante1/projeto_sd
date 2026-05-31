package com.github.mscliente.service;

import com.github.mscliente.clients.CartaoClient;
import com.github.mscliente.dto.CartaoDTO;
import com.github.mscliente.dto.CreateCustomerRequest;
import com.github.mscliente.dto.CustomerResponse;
import com.github.mscliente.exception.ResourceNotFoundException;
import com.github.mscliente.model.Customer;
import com.github.mscliente.model.CustomerStatus;
import com.github.mscliente.repository.ClienteRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repository;
    private final CartaoClient cartaoClient;

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest dto) {
        if (repository.existsByCpf(dto.getCpf())) {
            throw new RuntimeException("CPF já está em uso");
        }
        if (repository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email já está em uso");
        }

        Customer customer = Customer.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .cpf(dto.getCpf())
                .phone(dto.getPhone())
                .balance(BigDecimal.ZERO)
                .status(CustomerStatus.ACTIVE)
                .build();

        Customer saved = repository.save(customer);
        return toDTO(saved);
    }

    public List<CustomerResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public CustomerResponse findById(Long id) {
        return repository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));
    }

    @Transactional
    public CustomerResponse updatePixKey(Long id, String pixKey) {
        if (repository.findByPixKey(pixKey).isPresent()) {
            throw new RuntimeException("Chave PIX já está em uso");
        }
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));
        customer.setPixKey(pixKey);
        return toDTO(repository.save(customer));
    }

    @Transactional
    public void deletePixKey(Long id) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));
        customer.setPixKey(null);
        repository.save(customer);
    }

    @Transactional
    public CustomerResponse depositBalance(Long id, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do depósito deve ser positivo");
        }
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));

        BigDecimal currentBalance = customer.getBalance() != null ? customer.getBalance() : BigDecimal.ZERO;
        customer.setBalance(currentBalance.add(amount));

        return toDTO(repository.save(customer));
    }

    public CustomerResponse findByPixKey(String pixKey) {
        return repository.findByPixKey(pixKey)
                .map(this::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com a chave PIX: " + pixKey));
    }

    @Transactional
    public void updateBalance(Long id, BigDecimal amount) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado com o ID: " + id));

        BigDecimal currentBalance = customer.getBalance() != null ? customer.getBalance() : BigDecimal.ZERO;
        BigDecimal newBalance = currentBalance.add(amount);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para realizar a operação. Saldo atual: " + currentBalance);
        }

        customer.setBalance(newBalance);
        repository.save(customer);
    }

    @Transactional
    public void executePixTransfer(Long originId, Long destinationId, BigDecimal amount) {
        Customer origin = repository.findById(originId)
                .orElseThrow(() -> new ResourceNotFoundException("Origem não encontrada"));
        Customer destination = repository.findById(destinationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destino não encontrado"));

        if (origin.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente para transferência PIX. Saldo atual: " + origin.getBalance());
        }

        // Debit
        origin.setBalance(origin.getBalance().subtract(amount));
        // Credit
        destination.setBalance(destination.getBalance().add(amount));

        repository.save(origin);
        repository.save(destination);
    }

    private CustomerResponse toDTO(Customer customer) {
        CustomerResponse dto = new CustomerResponse();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setCpf(customer.getCpf());
        dto.setPixKey(customer.getPixKey());
        dto.setPhone(customer.getPhone());
        dto.setBalance(customer.getBalance() != null ? customer.getBalance().doubleValue() : (double) 0);
        if (customer.getCreatedAt() != null) {
            dto.setCreatedAt(customer.getCreatedAt().atOffset(ZoneOffset.UTC));
        }

        try {
            CartaoDTO cartao = cartaoClient.findByCustomerId(customer.getId());
            dto.setCartao(cartao);
        } catch (FeignException.NotFound e) {
            dto.setCartao(null);
        } catch (Exception e) {
            dto.setCartao(null);
        }

        return dto;
    }
}
