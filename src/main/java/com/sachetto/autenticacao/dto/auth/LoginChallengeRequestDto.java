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
public class LoginChallengeRequestDto {
  @NotBlank(message = "{validation.challenge.required}")
  private String challengeToken;

  @NotBlank(message = "{validation.authorization_code.required}")
  private String authorizationCode;
}
