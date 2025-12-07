package com.sachetto.autenticacao.converter.auth;

import org.springframework.stereotype.Component;

import com.sachetto.autenticacao.dto.auth.TokenPairDto;

@Component
public class TokenPairConverter {

  public TokenPairDto toDto(String accessToken, String refreshToken) {
    return TokenPairDto.builder()
        .accessToken(accessToken)
        .refreshToken(refreshToken)
        .build();
  }
}

