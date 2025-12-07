package com.sachetto.autenticacao.converter;

import com.sachetto.autenticacao.entity.AuthorizationCode;
import com.sachetto.autenticacao.entity.UsuarioLogin;
import com.sachetto.autenticacao.dto.AuthorizationCodeEmailDto;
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
