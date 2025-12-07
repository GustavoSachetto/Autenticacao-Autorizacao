package com.sachetto.autenticacao.converter;

import com.sachetto.autenticacao.dto.auth.SelfRegisterRequestDto;
import com.sachetto.autenticacao.entity.Usuario;
import com.sachetto.autenticacao.entity.auth.Perfil;

import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class UsuarioConverter {

  public Usuario toEntityForSelfRegister(SelfRegisterRequestDto request, Perfil perfil) {
    return Usuario.builder()
        .nome(request.getNome())
        .perfis(Set.of(perfil))
        .build();
  }
}

