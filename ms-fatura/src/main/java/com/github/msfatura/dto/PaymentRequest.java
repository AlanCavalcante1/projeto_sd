package com.github.msfatura.dto;

import lombok.Data;

@Data
public class PaymentRequest {
    private Long customerId;
    private PaymentMethod method; // BANK_BALANCE or CARD_DEPOSIT

    public enum PaymentMethod {
        BANK_BALANCE, CARD_DEPOSIT
    }
}
