package com.sachetto.autenticacao.repository;

import java.util.Optional;
import com.sachetto.autenticacao.entity.RegistrationToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationTokenRepository extends JpaRepository<RegistrationToken, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<RegistrationToken> findByToken(String token);
}

