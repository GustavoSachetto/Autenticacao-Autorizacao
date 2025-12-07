package com.sachetto.autenticacao.converter;

import com.sachetto.autenticacao.dto.TokenPairDto;
import org.springframework.stereotype.Component;

@Component
public class TokenPairConverter {

  public TokenPairDto toDto(String accessToken, String refreshToken) {
    return TokenPairDto.builder()
        .accessToken(accessToken)
        .refreshToken(refreshToken)
        .build();
  }
}

