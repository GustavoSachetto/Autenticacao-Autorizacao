package com.sachetto.autenticacao.validation;

import com.sachetto.autenticacao.repository.UsuarioLoginRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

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

