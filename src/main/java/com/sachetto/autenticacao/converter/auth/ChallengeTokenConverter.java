package com.sachetto.autenticacao.converter.auth;

import com.sachetto.autenticacao.dto.auth.LoginResponseDto;
import com.sachetto.autenticacao.entity.auth.ChallengeToken;
import com.sachetto.autenticacao.entity.auth.UsuarioLogin;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class ChallengeTokenConverter {

  public ChallengeToken toEntity(String token, Instant expiresAt, UsuarioLogin usuario) {
    return ChallengeToken.builder()
        .token(token)
        .expiresAt(expiresAt)
        .consumed(false)
        .usuario(usuario)
        .build();
  }

  public LoginResponseDto toDto(ChallengeToken challengeToken) {
    return LoginResponseDto.builder().challengeToken(challengeToken.getToken()).build();
  }
}
