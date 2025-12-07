package com.sachetto.autenticacao.repository;

import java.util.Optional;
import com.sachetto.autenticacao.entity.AuthorizationCode;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorizationCodeRepository extends JpaRepository<AuthorizationCode, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<AuthorizationCode> findByCode(String code);
}
