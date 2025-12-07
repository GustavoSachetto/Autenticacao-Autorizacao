package com.sachetto.autenticacao.exception;

@SuppressWarnings("serial")
public class UserBlockedException extends RuntimeException {
  public UserBlockedException() {
    super("auth.blocked");
  }
}
