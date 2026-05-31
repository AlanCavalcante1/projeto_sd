package com.github.mscliente.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PixTransferEvent {
    private Long originCustomerId;
    private Long destinationCustomerId;
    private BigDecimal amount;
    private String pixKey;
}
