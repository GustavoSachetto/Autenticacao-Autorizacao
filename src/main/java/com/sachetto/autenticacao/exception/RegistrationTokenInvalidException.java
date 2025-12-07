package com.sachetto.autenticacao.exception;

@SuppressWarnings("serial")
public class RegistrationTokenInvalidException extends RuntimeException {
  public RegistrationTokenInvalidException() {
    super("registration.token.invalid");
  }
}
