package com.sachetto.autenticacao.repository;

import com.sachetto.autenticacao.entity.Perfil;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerfilRepository extends JpaRepository<Perfil, Long> {
  Optional<Perfil> findByNome(String nome);
}
