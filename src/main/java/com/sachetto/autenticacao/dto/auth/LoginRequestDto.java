package com.sachetto.autenticacao.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.sachetto.autenticacao.validation.UserAcessoExists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDto {
  @Email(message = "{validation.email.invalid}")
  @NotBlank(message = "{validation.email.required}")
  @Size(max = 254, message = "{validation.email.size}")
  @UserAcessoExists
  private String acesso;

  @NotBlank(message = "{validation.password.required}")
  private String senha;
}
