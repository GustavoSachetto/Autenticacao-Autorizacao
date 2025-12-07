package com.sachetto.autenticacao.exception.auth;

@SuppressWarnings("serial")
public class UserBlockedException extends RuntimeException {
  public UserBlockedException() {
    super("auth.blocked");
  }
}
