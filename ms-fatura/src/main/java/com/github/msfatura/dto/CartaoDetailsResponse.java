package com.github.msfatura.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CartaoDetailsResponse {
    private CartaoDTO cartao;

    @Data
    public static class CartaoDTO {
        private BigDecimal valorDepositado;
    }
}
