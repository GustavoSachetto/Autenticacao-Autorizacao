package com.sachetto.autenticacao.service;

import com.sachetto.autenticacao.dto.AuthorizationCodeEmailDto;
import com.sachetto.autenticacao.dto.RegistrationTokenEmailDto;
import com.sachetto.autenticacao.dto.PasswordResetEmailDto;
import org.springframework.stereotype.Service;

@Service
public class DefaultEmailService implements EmailService {

  @Override
  public void sendAuthorizationCode(String email, AuthorizationCodeEmailDto dto) {}

  @Override
  public void sendRegistrationToken(String email, RegistrationTokenEmailDto dto) {}

  @Override
  public void sendPasswordResetToken(String email, PasswordResetEmailDto dto) {}
}
