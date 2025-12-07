package com.sachetto.autenticacao.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import com.sachetto.autenticacao.repository.auth.UsuarioLoginRepository;

@Component
@RequiredArgsConstructor
public class UserAcessoNotExistsValidator implements ConstraintValidator<UserAcessoNotExists, String> {

  private final UsuarioLoginRepository usuarioLoginRepository;

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null || value.isBlank()) return true;
    return !usuarioLoginRepository.existsByAcesso(value);
  }
}

