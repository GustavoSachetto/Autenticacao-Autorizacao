package com.sachetto.autenticacao.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompletePasswordResetRequestDto {
  @NotBlank(message = "{validation.reset.token.required}")
  private String token;

  @NotBlank(message = "{validation.password.required}")
  private String senha;
}

