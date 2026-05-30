package com.github.mscliente.repository;

import com.github.mscliente.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByPixKey(String pixKey);
    boolean existsByCpf(String cpf);
    boolean existsByEmail(String email);
}