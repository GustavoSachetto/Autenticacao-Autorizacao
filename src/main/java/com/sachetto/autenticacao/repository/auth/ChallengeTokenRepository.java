package com.sachetto.autenticacao.repository.auth;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import com.sachetto.autenticacao.entity.auth.ChallengeToken;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ChallengeTokenRepository extends JpaRepository<ChallengeToken, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<ChallengeToken> findByToken(String token);
}
