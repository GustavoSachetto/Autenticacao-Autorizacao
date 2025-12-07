package com.sachetto.autenticacao.converter.auth;

import com.sachetto.autenticacao.dto.auth.SelfRegisterRequestDto;
import com.sachetto.autenticacao.entity.Usuario;
import com.sachetto.autenticacao.entity.auth.RegistrationToken;
import com.sachetto.autenticacao.entity.auth.UsuarioLogin;

import org.springframework.stereotype.Component;

@Component
public class UsuarioLoginConverter {

  public UsuarioLogin toEntityForSelfRegister(SelfRegisterRequestDto request, Usuario usuario, String passwordHash) {
    return UsuarioLogin.builder()
        .acesso(request.getAcesso())
        .usuario(usuario)
        .senha(passwordHash)
        .bloqueado(false)
        .failedLoginAttempts(0)
        .build();
  }

  public UsuarioLogin toEntityFromRegistration(RegistrationToken registrationToken, String passwordHash) {
    return UsuarioLogin.builder()
        .acesso(registrationToken.getAcesso())
        .usuario(registrationToken.getUsuario())
        .senha(passwordHash)
        .bloqueado(false)
        .failedLoginAttempts(0)
        .build();
  }
}
