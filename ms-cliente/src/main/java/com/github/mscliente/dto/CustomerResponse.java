package com.github.mscliente.dto;

import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class CustomerResponse {
    private Long id;
    private String name;
    private String email;
    private String cpf;
    private String pixKey;
    private String phone;
    private Double balance;
    private OffsetDateTime createdAt;
    private CartaoDTO cartao;
}
