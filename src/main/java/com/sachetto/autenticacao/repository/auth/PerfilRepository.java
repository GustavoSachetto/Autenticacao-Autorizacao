package com.sachetto.autenticacao.repository.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.sachetto.autenticacao.entity.auth.Perfil;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
  Optional<Perfil> findByNome(String nome);
}
