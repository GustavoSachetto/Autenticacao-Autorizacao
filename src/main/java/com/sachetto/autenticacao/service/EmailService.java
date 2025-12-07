package com.sachetto.autenticacao.service;

import com.sachetto.autenticacao.dto.auth.AuthorizationCodeEmailDto;
import com.sachetto.autenticacao.dto.auth.PasswordResetEmailDto;
import com.sachetto.autenticacao.dto.auth.RegistrationTokenEmailDto;

public interface EmailService {
  void sendAuthorizationCode(String email, AuthorizationCodeEmailDto dto);
  void sendRegistrationToken(String email, RegistrationTokenEmailDto dto);
  void sendPasswordResetToken(String email, PasswordResetEmailDto dto);
}
