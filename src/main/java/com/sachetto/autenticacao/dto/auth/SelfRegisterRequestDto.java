package com.sachetto.autenticacao.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.sachetto.autenticacao.validation.UserAcessoNotExists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SelfRegisterRequestDto {
  @NotBlank(message = "{validation.acesso.required}")
  @Email(message = "{validation.acesso.invalid}")
  @Size(max = 254, message = "{validation.acesso.size}")
  @UserAcessoNotExists
  private String acesso;

  @NotBlank(message = "{validation.nome.required}")
  @Size(max = 254, message = "{validation.nome.size}")
  private String nome;
}
