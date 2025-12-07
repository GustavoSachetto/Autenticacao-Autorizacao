package com.sachetto.autenticacao.repository.auth;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import com.sachetto.autenticacao.entity.auth.RegistrationToken;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationTokenRepository extends JpaRepository<RegistrationToken, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<RegistrationToken> findByToken(String token);
}

