package com.sachetto.autenticacao.repository;

import com.sachetto.autenticacao.entity.UsuarioLogin;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioLoginRepository extends JpaRepository<UsuarioLogin, Long> {
  Optional<UsuarioLogin> findByAcesso(String acesso);
  boolean existsByAcesso(String acesso);
}
