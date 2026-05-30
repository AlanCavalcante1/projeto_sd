package com.github.mscartao.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cartao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    private String nome;

    private String numeroCartao;
    private String cvv;

    @Enumerated(EnumType.STRING)
    private CardStatus status;

    @Builder.Default
    private BigDecimal valorDepositado = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal valorFatura = BigDecimal.ZERO;
}
