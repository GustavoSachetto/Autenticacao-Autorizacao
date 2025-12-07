package com.sachetto.autenticacao.exception.auth;

@SuppressWarnings("serial")
public class RegistrationAcessoAlreadyExistsException extends RuntimeException {
  public RegistrationAcessoAlreadyExistsException() {
    super("registration.acesso.already_exists");
  }
}

