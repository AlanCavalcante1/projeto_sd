package com.github.mscliente.dto;

import lombok.Data;

@Data
public class CreateCustomerRequest {
    private String name;
    private String email;
    private String cpf;
    private String phone;
}
