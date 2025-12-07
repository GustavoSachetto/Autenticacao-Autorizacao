package com.sachetto.autenticacao.repository.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sachetto.autenticacao.entity.auth.UsuarioLogin;

public interface UsuarioLoginRepository extends JpaRepository<UsuarioLogin, Long> {
  Optional<UsuarioLogin> findByAcesso(String acesso);
  boolean existsByAcesso(String acesso);
}
