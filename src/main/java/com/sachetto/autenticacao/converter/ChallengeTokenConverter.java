package com.sachetto.autenticacao.converter;

import com.sachetto.autenticacao.entity.ChallengeToken;
import com.sachetto.autenticacao.entity.UsuarioLogin;
import com.sachetto.autenticacao.dto.LoginResponseDto;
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
