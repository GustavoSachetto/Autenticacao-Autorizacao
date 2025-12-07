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
public class CompleteRegistrationRequestDto {
  @NotBlank(message = "{validation.registration.token.required}")
  private String token;

  @NotBlank(message = "{validation.password.required}")
  private String senha;
}

