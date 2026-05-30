package com.github.mscartao.repository;

import com.github.mscartao.model.Cartao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartaoRepository extends JpaRepository<Cartao, Long> {
    Optional<Cartao> findByCustomerId(Long customerId);
}
