package com.github.msfatura.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentRequest {
    private Long customerId;
    private PaymentMethod method; // BANK_BALANCE or CARD_DEPOSIT
    private BigDecimal amount;

    public enum PaymentMethod {
        BANK_BALANCE, CARD_DEPOSIT
    }
}
