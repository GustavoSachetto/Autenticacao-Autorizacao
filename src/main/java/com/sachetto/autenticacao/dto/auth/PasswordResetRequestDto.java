package com.sachetto.autenticacao.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetRequestDto {
  @NotBlank(message = "{validation.acesso.required}")
  @Email(message = "{validation.acesso.invalid}")
  @Size(max = 254, message = "{validation.acesso.size}")
  private String acesso;
}

