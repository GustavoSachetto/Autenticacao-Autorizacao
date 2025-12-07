package com.sachetto.autenticacao.util;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CodeGenerator {
  private final SecureRandom secureRandom = new SecureRandom();

  public String generateSixDigitCode() {
    int code = 100000 + secureRandom.nextInt(900000);
    return Integer.toString(code);
  }

  public String generateTokenString(int bytesLength) {
    byte[] bytes = new byte[bytesLength];
    secureRandom.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  public String generateJti() {
    return generateTokenString(16);
  }
}
