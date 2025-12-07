package com.sachetto.autenticacao.exception.auth;

@SuppressWarnings("serial")
public class PasswordRecoveryRequiredException extends RuntimeException {
  public PasswordRecoveryRequiredException() {
    super("auth.recover_required");
  }
}

