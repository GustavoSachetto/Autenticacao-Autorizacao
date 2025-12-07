package com.sachetto.autenticacao.converter.auth;

import com.sachetto.autenticacao.dto.auth.RegistrationTokenEmailDto;
import com.sachetto.autenticacao.entity.Usuario;
import com.sachetto.autenticacao.entity.auth.RegistrationToken;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class RegistrationTokenConverter {

  public RegistrationToken toEntity(String token, Instant expiresAt, Usuario usuario, String acesso) {
    return RegistrationToken.builder()
        .token(token)
        .expiresAt(expiresAt)
        .consumed(false)
        .usuario(usuario)
        .acesso(acesso)
        .build();
  }

  public RegistrationTokenEmailDto toDto(RegistrationToken registrationToken) {
    return RegistrationTokenEmailDto.builder()
        .token(registrationToken.getToken())
        .build();
  }
}

