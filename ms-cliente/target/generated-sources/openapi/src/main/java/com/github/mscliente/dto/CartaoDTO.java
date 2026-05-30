package com.github.mscliente.dto;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * CartaoDTO
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-05-29T00:02:06.653084-03:00[America/Sao_Paulo]", comments = "Generator version: 7.4.0")
public class CartaoDTO {

  private Long id;

  private String numeroCartao;

  private String nome;

  private String bandeira;

  private String cvv;

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate dataExpiracao;

  private String status;

  private Double saldo;

  public CartaoDTO id(Long id) {
    this.id = id;
    return this;
  }

  /**
   * Get id
   * @return id
  */
  
  @Schema(name = "id", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("id")
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public CartaoDTO numeroCartao(String numeroCartao) {
    this.numeroCartao = numeroCartao;
    return this;
  }

  /**
   * Get numeroCartao
   * @return numeroCartao
  */
  
  @Schema(name = "numeroCartao", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("numeroCartao")
  public String getNumeroCartao() {
    return numeroCartao;
  }

  public void setNumeroCartao(String numeroCartao) {
    this.numeroCartao = numeroCartao;
  }

  public CartaoDTO nome(String nome) {
    this.nome = nome;
    return this;
  }

  /**
   * Get nome
   * @return nome
  */
  
  @Schema(name = "nome", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("nome")
  public String getNome() {
    return nome;
  }

  public void setNome(String nome) {
    this.nome = nome;
  }

  public CartaoDTO bandeira(String bandeira) {
    this.bandeira = bandeira;
    return this;
  }

  /**
   * Get bandeira
   * @return bandeira
  */
  
  @Schema(name = "bandeira", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("bandeira")
  public String getBandeira() {
    return bandeira;
  }

  public void setBandeira(String bandeira) {
    this.bandeira = bandeira;
  }

  public CartaoDTO cvv(String cvv) {
    this.cvv = cvv;
    return this;
  }

  /**
   * Get cvv
   * @return cvv
  */
  
  @Schema(name = "cvv", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("cvv")
  public String getCvv() {
    return cvv;
  }

  public void setCvv(String cvv) {
    this.cvv = cvv;
  }

  public CartaoDTO dataExpiracao(LocalDate dataExpiracao) {
    this.dataExpiracao = dataExpiracao;
    return this;
  }

  /**
   * Get dataExpiracao
   * @return dataExpiracao
  */
  @Valid 
  @Schema(name = "dataExpiracao", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("dataExpiracao")
  public LocalDate getDataExpiracao() {
    return dataExpiracao;
  }

  public void setDataExpiracao(LocalDate dataExpiracao) {
    this.dataExpiracao = dataExpiracao;
  }

  public CartaoDTO status(String status) {
    this.status = status;
    return this;
  }

  /**
   * Get status
   * @return status
  */
  
  @Schema(name = "status", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("status")
  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public CartaoDTO saldo(Double saldo) {
    this.saldo = saldo;
    return this;
  }

  /**
   * Get saldo
   * @return saldo
  */
  
  @Schema(name = "saldo", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
  @JsonProperty("saldo")
  public Double getSaldo() {
    return saldo;
  }

  public void setSaldo(Double saldo) {
    this.saldo = saldo;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    CartaoDTO cartaoDTO = (CartaoDTO) o;
    return Objects.equals(this.id, cartaoDTO.id) &&
        Objects.equals(this.numeroCartao, cartaoDTO.numeroCartao) &&
        Objects.equals(this.nome, cartaoDTO.nome) &&
        Objects.equals(this.bandeira, cartaoDTO.bandeira) &&
        Objects.equals(this.cvv, cartaoDTO.cvv) &&
        Objects.equals(this.dataExpiracao, cartaoDTO.dataExpiracao) &&
        Objects.equals(this.status, cartaoDTO.status) &&
        Objects.equals(this.saldo, cartaoDTO.saldo);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, numeroCartao, nome, bandeira, cvv, dataExpiracao, status, saldo);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class CartaoDTO {\n");
    sb.append("    id: ").append(toIndentedString(id)).append("\n");
    sb.append("    numeroCartao: ").append(toIndentedString(numeroCartao)).append("\n");
    sb.append("    nome: ").append(toIndentedString(nome)).append("\n");
    sb.append("    bandeira: ").append(toIndentedString(bandeira)).append("\n");
    sb.append("    cvv: ").append(toIndentedString(cvv)).append("\n");
    sb.append("    dataExpiracao: ").append(toIndentedString(dataExpiracao)).append("\n");
    sb.append("    status: ").append(toIndentedString(status)).append("\n");
    sb.append("    saldo: ").append(toIndentedString(saldo)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }
}

