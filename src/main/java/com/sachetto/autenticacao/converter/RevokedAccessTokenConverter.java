package com.sachetto.autenticacao.converter;

import com.sachetto.autenticacao.entity.RevokedAccessToken;
import com.sachetto.autenticacao.entity.UsuarioLogin;
import java.time.Instant;
import org.springframework.stereotype.Component;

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
