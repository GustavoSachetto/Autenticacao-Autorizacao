package com.sachetto.autenticacao.repository.auth;

import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import com.sachetto.autenticacao.entity.auth.AuthorizationCode;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorizationCodeRepository extends JpaRepository<AuthorizationCode, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<AuthorizationCode> findByCode(String code);
}
