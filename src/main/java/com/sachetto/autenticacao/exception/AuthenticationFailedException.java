package com.sachetto.autenticacao.exception;

@SuppressWarnings("serial")
public class AuthenticationFailedException extends RuntimeException {
  public AuthenticationFailedException() {
    super("auth.failed");
  }
}

