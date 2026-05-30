package com.github.mspix.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CustomerResponse {
    private Long id;
    private String name;
    private String pixKey;
    private BigDecimal balance;
}
