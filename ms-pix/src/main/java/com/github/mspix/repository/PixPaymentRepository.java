package com.github.mspix.repository;

import com.github.mspix.model.PixPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PixPaymentRepository extends JpaRepository<PixPayment, Long> {
}
