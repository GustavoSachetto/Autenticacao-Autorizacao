package com.sachetto.autenticacao.repository;

import java.util.Optional;
import com.sachetto.autenticacao.entity.ChallengeToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChallengeTokenRepository extends JpaRepository<ChallengeToken, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<ChallengeToken> findByToken(String token);
}
