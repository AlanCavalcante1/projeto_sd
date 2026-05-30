package com.github.mscliente.dto;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import org.openapitools.jackson.nullable.JsonNullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * UpdatePixKeyRequest
 */

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", date = "2026-05-29T00:02:06.653084-03:00[America/Sao_Paulo]", comments = "Generator version: 7.4.0")
public class UpdatePixKeyRequest {

  private String pixKey;

  public UpdatePixKeyRequest() {
    super();
  }

  /**
   * Constructor with only required parameters
   */
  public UpdatePixKeyRequest(String pixKey) {
    this.pixKey = pixKey;
  }

  public UpdatePixKeyRequest pixKey(String pixKey) {
    this.pixKey = pixKey;
    return this;
  }

  /**
   * Get pixKey
   * @return pixKey
  */
  @NotNull 
  @Schema(name = "pixKey", requiredMode = Schema.RequiredMode.REQUIRED)
  @JsonProperty("pixKey")
  public String getPixKey() {
    return pixKey;
  }

  public void setPixKey(String pixKey) {
    this.pixKey = pixKey;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    UpdatePixKeyRequest updatePixKeyRequest = (UpdatePixKeyRequest) o;
    return Objects.equals(this.pixKey, updatePixKeyRequest.pixKey);
  }

  @Override
  public int hashCode() {
    return Objects.hash(pixKey);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class UpdatePixKeyRequest {\n");
    sb.append("    pixKey: ").append(toIndentedString(pixKey)).append("\n");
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

