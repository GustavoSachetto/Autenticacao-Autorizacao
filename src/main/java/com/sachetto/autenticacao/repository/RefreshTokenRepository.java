package com.sachetto.autenticacao.repository;

import com.sachetto.autenticacao.entity.RefreshToken;
import java.util.Optional;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByToken(String token);
  List<RefreshToken> findAllByUsuarioIdAndRevokedFalse(Long usuarioId);
  
  @Modifying(clearAutomatically = true, flushAutomatically = true)
  @Query("update RefreshToken rt set rt.revoked = true where rt.usuario.id = :usuarioId and rt.revoked = false")
  
  int bulkRevokeActiveByUsuarioId(@Param("usuarioId") Long usuarioId);
  int countByUsuarioIdAndRevokedFalseAndExpiresAtAfter(Long usuarioId, Instant now);
  RefreshToken findTopByUsuarioIdAndRevokedFalseAndExpiresAtAfterOrderByCreatedAtAsc(Long usuarioId, Instant now);
}
