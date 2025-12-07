package com.sachetto.autenticacao.converter.auth;

import com.sachetto.autenticacao.dto.auth.AuthorizationCodeEmailDto;
import com.sachetto.autenticacao.entity.auth.AuthorizationCode;
import com.sachetto.autenticacao.entity.auth.UsuarioLogin;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class AuthorizationCodeConverter {

  public AuthorizationCode toEntity(String code, Instant expiresAt, UsuarioLogin usuario) {
    return AuthorizationCode.builder()
        .code(code)
        .expiresAt(expiresAt)
        .consumed(false)
        .usuario(usuario)
        .build();
  }

  public AuthorizationCodeEmailDto toDto(AuthorizationCode authorizationCode) {
    return AuthorizationCodeEmailDto.builder()
        .authorizationCode(authorizationCode.getCode())
        .build();
  }
}
