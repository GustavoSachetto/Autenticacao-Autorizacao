package com.sachetto.autenticacao.converter.auth;

import com.sachetto.autenticacao.dto.auth.ClientContextDto;
import com.sachetto.autenticacao.entity.auth.RefreshToken;
import com.sachetto.autenticacao.entity.auth.UsuarioLogin;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenConverter {

  public RefreshToken toEntity(String token, Instant expiresAt, UsuarioLogin usuario, ClientContextDto ctxDto) {
    return RefreshToken.builder()
        .token(token)
        .expiresAt(expiresAt)
        .revoked(false)
        .usuario(usuario)
        .clientIp(ctxDto != null ? ctxDto.getClientIp() : null)
        .userAgentRaw(ctxDto != null ? ctxDto.getUserAgentRaw() : null)
        .osName(ctxDto != null ? ctxDto.getOsName() : null)
        .browserName(ctxDto != null ? ctxDto.getBrowserName() : null)
        .deviceType(ctxDto != null ? ctxDto.getDeviceType() : null)
        .appVersion(ctxDto != null ? ctxDto.getAppVersion() : null)
        .build();
  }
}
