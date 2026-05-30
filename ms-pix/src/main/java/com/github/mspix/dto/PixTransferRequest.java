package com.github.mspix.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PixTransferRequest {
    private Long originCustomerId;
    private String destinationPixKey;
    private BigDecimal amount;
}
