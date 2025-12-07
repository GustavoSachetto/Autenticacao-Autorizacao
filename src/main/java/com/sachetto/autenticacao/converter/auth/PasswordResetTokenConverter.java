package com.sachetto.autenticacao.converter.auth;

import com.sachetto.autenticacao.dto.auth.PasswordResetEmailDto;
import com.sachetto.autenticacao.entity.auth.PasswordResetToken;
import com.sachetto.autenticacao.entity.auth.UsuarioLogin;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class PasswordResetTokenConverter {

  public PasswordResetToken toEntity(String token, Instant expiresAt, UsuarioLogin usuario) {
    return PasswordResetToken.builder()
        .token(token)
        .expiresAt(expiresAt)
        .consumed(false)
        .usuario(usuario)
        .build();
  }

  public PasswordResetEmailDto toDto(PasswordResetToken token) {
    return PasswordResetEmailDto.builder().token(token.getToken()).build();
  }
}

