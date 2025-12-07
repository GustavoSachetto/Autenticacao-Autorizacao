package com.sachetto.autenticacao.exception.auth;

@SuppressWarnings("serial")
public class PasswordResetTokenInvalidException extends RuntimeException {
  public PasswordResetTokenInvalidException() {
    super("password.reset.token.invalid");
  }
}

