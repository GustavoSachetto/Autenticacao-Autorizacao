package com.sachetto.autenticacao.converter.auth;

import java.time.Instant;
import org.springframework.stereotype.Component;

import com.sachetto.autenticacao.entity.auth.RevokedAccessToken;
import com.sachetto.autenticacao.entity.auth.UsuarioLogin;

@Component
public class RevokedAccessTokenConverter {

  public RevokedAccessToken toEntity(String jti, Instant expiresAt, UsuarioLogin usuario) {
    return RevokedAccessToken.builder()
        .jti(jti)
        .expiresAt(expiresAt)
        .usuario(usuario)
        .build();
  }
}
