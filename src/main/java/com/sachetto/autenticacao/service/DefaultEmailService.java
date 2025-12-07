package com.sachetto.autenticacao.service;

import org.springframework.stereotype.Service;

import com.sachetto.autenticacao.dto.auth.AuthorizationCodeEmailDto;
import com.sachetto.autenticacao.dto.auth.PasswordResetEmailDto;
import com.sachetto.autenticacao.dto.auth.RegistrationTokenEmailDto;

@Service
public class DefaultEmailService implements EmailService {

  @Override
  public void sendAuthorizationCode(String email, AuthorizationCodeEmailDto dto) {}

  @Override
  public void sendRegistrationToken(String email, RegistrationTokenEmailDto dto) {}

  @Override
  public void sendPasswordResetToken(String email, PasswordResetEmailDto dto) {}
}
