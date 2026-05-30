package com.github.mscartao.dto;

import com.github.mscartao.model.Cartao;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartaoDetailsResponse {
    private Cartao cartao;
    private List<FaturaDTO> compras;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FaturaDTO {
        private Long id;
        private BigDecimal valor;
        private String descricao;
        private String status;
    }
}
