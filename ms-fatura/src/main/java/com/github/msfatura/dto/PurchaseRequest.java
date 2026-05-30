package com.github.msfatura.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PurchaseRequest {
    private Long customerId;
    private BigDecimal amount;
    private String description;
}
