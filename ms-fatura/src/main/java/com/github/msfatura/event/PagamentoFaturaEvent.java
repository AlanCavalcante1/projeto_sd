package com.github.msfatura.event;

import com.github.msfatura.dto.PaymentRequest;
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
    private PaymentRequest.PaymentMethod method;
}
