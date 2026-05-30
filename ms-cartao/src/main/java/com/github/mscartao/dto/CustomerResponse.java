package com.github.mscartao.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CustomerResponse {
    private Long id;
    private String name;
    private BigDecimal balance;
}
