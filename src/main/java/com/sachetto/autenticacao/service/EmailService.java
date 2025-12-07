package com.sachetto.autenticacao.service;

import com.sachetto.autenticacao.dto.AuthorizationCodeEmailDto;
import com.sachetto.autenticacao.dto.RegistrationTokenEmailDto;
import com.sachetto.autenticacao.dto.PasswordResetEmailDto;

public interface EmailService {
  void sendAuthorizationCode(String email, AuthorizationCodeEmailDto dto);
  void sendRegistrationToken(String email, RegistrationTokenEmailDto dto);
  void sendPasswordResetToken(String email, PasswordResetEmailDto dto);
}
