package com.sachetto.autenticacao.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientContextDto {
  private String clientIp;
  private String userAgentRaw;
  private String osName;
  private String browserName;
  private String deviceType;
  private String appVersion;
}

