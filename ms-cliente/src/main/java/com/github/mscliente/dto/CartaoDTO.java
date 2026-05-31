package com.github.mscliente.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class CartaoDTO {
    private Long id;
    private String numeroCartao;
    private String nome;
    private String cvv;
    private String status;
    private Double valorDepositado;
    private Double valorFatura;
}
