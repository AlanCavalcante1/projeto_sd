package com.github.mscartao.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagamentoFaturaEvent {
    private Long customerId;
    private BigDecimal amount;
    private String method; // BANK_BALANCE or CARD_DEPOSIT
}
