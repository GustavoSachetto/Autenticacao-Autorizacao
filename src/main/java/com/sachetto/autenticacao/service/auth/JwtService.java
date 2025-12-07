package com.sachetto.autenticacao.service.auth;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.Duration;
import java.util.Date;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sachetto.autenticacao.entity.auth.UsuarioLogin;

@Service
public class JwtService {

  private final String secret;
  private final long accessExpiresMinutes;
  private final SecureRandom secureRandom = new SecureRandom();

  public JwtService(
      @Value("${security.jwt.secret}") String secret,
      @Value("${auth.access.expires-minutes}") long accessExpiresMinutes) {
    this.secret = secret;
    this.accessExpiresMinutes = accessExpiresMinutes;
  }

  public String generateAccessToken(UsuarioLogin usuario) {
    Instant now = Instant.now();
    Instant exp = now.plus(Duration.ofMinutes(accessExpiresMinutes));
    Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    String jti = generateRandomId();

    return Jwts.builder()
        .setSubject(usuario.getAcesso())
        .setId(jti)
        .claim("acesso", usuario.getAcesso())
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(exp))
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }

  private String generateRandomId() {
    byte[] bytes = new byte[16];
    secureRandom.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  public boolean isTokenExpired(String jwt) {
    try {
      Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
      var claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
      Date exp = claims.getExpiration();
      return exp != null && exp.before(new Date());
    } catch (Exception e) {
      return true;
    }
  }

  public Claims parseClaims(String jwt) {
    Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
  }

  public Claims parseClaimsAllowExpired(String jwt) {
    Key key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    try {
      return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(jwt).getBody();
    } catch (ExpiredJwtException ex) {
      return ex.getClaims();
    }
  }
}
