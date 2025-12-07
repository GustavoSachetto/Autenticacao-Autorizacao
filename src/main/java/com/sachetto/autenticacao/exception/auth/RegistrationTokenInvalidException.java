package com.sachetto.autenticacao.exception.auth;

@SuppressWarnings("serial")
public class RegistrationTokenInvalidException extends RuntimeException {
  public RegistrationTokenInvalidException() {
    super("registration.token.invalid");
  }
}
