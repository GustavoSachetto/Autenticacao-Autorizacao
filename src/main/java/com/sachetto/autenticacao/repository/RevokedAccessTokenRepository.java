package com.sachetto.autenticacao.repository;

import com.sachetto.autenticacao.entity.RevokedAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedAccessTokenRepository extends JpaRepository<RevokedAccessToken, Long> {
  boolean existsByJti(String jti);
}

