package com.sachetto.autenticacao.repository.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sachetto.autenticacao.entity.auth.RevokedAccessToken;

public interface RevokedAccessTokenRepository extends JpaRepository<RevokedAccessToken, Long> {
  boolean existsByJti(String jti);
}

