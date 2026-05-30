package com.github.msfatura.repository;

import com.github.msfatura.model.Fatura;
import com.github.msfatura.model.StatusFatura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FaturaRepository extends JpaRepository<Fatura, Long> {
    List<Fatura> findByCustomerIdAndStatusOrderByCreatedAtAsc(Long customerId, StatusFatura status);
    List<Fatura> findAllByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
