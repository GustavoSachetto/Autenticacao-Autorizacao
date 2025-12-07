package com.sachetto.autenticacao.repository;

import com.sachetto.autenticacao.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {}

