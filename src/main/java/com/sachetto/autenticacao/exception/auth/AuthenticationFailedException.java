package com.sachetto.autenticacao.exception.auth;

@SuppressWarnings("serial")
public class AuthenticationFailedException extends RuntimeException {
  public AuthenticationFailedException() {
    super("auth.failed");
  }
}

