package com.sachetto.autenticacao.service.auth;

import jakarta.servlet.http.HttpServletRequest;
import nl.basjes.parse.useragent.UserAgent;
import nl.basjes.parse.useragent.UserAgentAnalyzer;
import org.springframework.stereotype.Service;

import com.sachetto.autenticacao.dto.auth.ClientContextDto;

@Service
public class ClientInfoService {
  private final UserAgentAnalyzer uaa = UserAgentAnalyzer.newBuilder().hideMatcherLoadStats().build();

  public ClientContextDto extract(HttpServletRequest request) {
    String forwardedFor = header(request, "X-Forwarded-For");
    String realIp = forwardedFor != null ? forwardedFor.split(",")[0].trim() : request.getRemoteAddr();
    String userAgent = header(request, "User-Agent");
    String appVersion = header(request, "X-App-Version");

    String osName = null;
    String browserName = null;
    String deviceType = null;

    if (userAgent != null && !userAgent.isBlank()) {
      UserAgent ua = uaa.parse(userAgent);
      osName = ua.getValue("OperatingSystemNameVersion");
      browserName = ua.getValue("AgentName");
      deviceType = ua.getValue("DeviceClass");
    }

    return ClientContextDto.builder()
        .clientIp(realIp)
        .userAgentRaw(userAgent)
        .osName(osName)
        .browserName(browserName)
        .deviceType(deviceType)
        .appVersion(appVersion)
        .build();
  }

  private String header(HttpServletRequest req, String name) {
    String v = req.getHeader(name);
    return v != null && !v.isBlank() ? v : null;
  }
}

