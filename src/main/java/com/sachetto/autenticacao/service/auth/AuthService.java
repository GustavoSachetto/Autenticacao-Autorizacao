package com.sachetto.autenticacao.service.auth;

import com.sachetto.autenticacao.entity.Usuario;
import com.sachetto.autenticacao.entity.auth.AuthorizationCode;
import com.sachetto.autenticacao.entity.auth.ChallengeToken;
import com.sachetto.autenticacao.entity.auth.PasswordResetToken;
import com.sachetto.autenticacao.entity.auth.Perfil;
import com.sachetto.autenticacao.entity.auth.RefreshToken;
import com.sachetto.autenticacao.entity.auth.RegistrationToken;
import com.sachetto.autenticacao.entity.auth.RevokedAccessToken;
import com.sachetto.autenticacao.entity.auth.UsuarioLogin;
import com.sachetto.autenticacao.exception.UserBlockedException;
import com.sachetto.autenticacao.exception.auth.AuthenticationFailedException;
import com.sachetto.autenticacao.exception.auth.LogoutFailedException;
import com.sachetto.autenticacao.exception.auth.PasswordRecoveryRequiredException;
import com.sachetto.autenticacao.exception.auth.PasswordResetTokenInvalidException;
import com.sachetto.autenticacao.exception.auth.RegistrationAcessoAlreadyExistsException;
import com.sachetto.autenticacao.exception.auth.RegistrationTokenInvalidException;
import com.sachetto.autenticacao.repository.UsuarioRepository;
import com.sachetto.autenticacao.repository.auth.AuthorizationCodeRepository;
import com.sachetto.autenticacao.repository.auth.ChallengeTokenRepository;
import com.sachetto.autenticacao.repository.auth.PasswordResetTokenRepository;
import com.sachetto.autenticacao.repository.auth.PerfilRepository;
import com.sachetto.autenticacao.repository.auth.RefreshTokenRepository;
import com.sachetto.autenticacao.repository.auth.RegistrationTokenRepository;
import com.sachetto.autenticacao.repository.auth.RevokedAccessTokenRepository;
import com.sachetto.autenticacao.repository.auth.UsuarioLoginRepository;
import com.sachetto.autenticacao.service.EmailService;
import com.sachetto.autenticacao.converter.UsuarioConverter;
import com.sachetto.autenticacao.converter.auth.AuthorizationCodeConverter;
import com.sachetto.autenticacao.converter.auth.ChallengeTokenConverter;
import com.sachetto.autenticacao.converter.auth.PasswordResetTokenConverter;
import com.sachetto.autenticacao.converter.auth.RefreshTokenConverter;
import com.sachetto.autenticacao.converter.auth.RegistrationTokenConverter;
import com.sachetto.autenticacao.converter.auth.RevokedAccessTokenConverter;
import com.sachetto.autenticacao.converter.auth.TokenPairConverter;
import com.sachetto.autenticacao.converter.auth.UsuarioLoginConverter;
import com.sachetto.autenticacao.dto.auth.ClientContextDto;
import com.sachetto.autenticacao.dto.auth.CompletePasswordResetRequestDto;
import com.sachetto.autenticacao.dto.auth.CompleteRegistrationRequestDto;
import com.sachetto.autenticacao.dto.auth.LoginChallengeRequestDto;
import com.sachetto.autenticacao.dto.auth.LoginRequestDto;
import com.sachetto.autenticacao.dto.auth.LoginResponseDto;
import com.sachetto.autenticacao.dto.auth.PasswordResetRequestDto;
import com.sachetto.autenticacao.dto.auth.RefreshResultDto;
import com.sachetto.autenticacao.dto.auth.SelfRegisterRequestDto;
import com.sachetto.autenticacao.dto.auth.SelfRegisterResponseDto;
import com.sachetto.autenticacao.dto.auth.TokenPairDto;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import com.sachetto.autenticacao.util.CodeGenerator;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import io.jsonwebtoken.Claims;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

  private final UsuarioLoginRepository usuarioLoginRepository;
  private final AuthorizationCodeRepository authorizationCodeRepository;
  private final ChallengeTokenRepository challengeTokenRepository;
  private final RefreshTokenRepository refreshTokenRepository;
  private final EmailService emailService;
  private final AuthorizationCodeConverter authorizationCodeConverter;
  private final ChallengeTokenConverter challengeTokenConverter;
  private final RefreshTokenConverter refreshTokenConverter;
  private final TokenPairConverter tokenPairConverter;
  private final RevokedAccessTokenConverter revokedAccessTokenConverter;
  private final CodeGenerator codeGenerator;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final RevokedAccessTokenRepository revokedAccessTokenRepository;
  private final UsuarioRepository usuarioRepository;
  private final PerfilRepository perfilRepository;
  private final UsuarioConverter usuarioConverter;
  private final UsuarioLoginConverter usuarioLoginConverter;
  private final RegistrationTokenConverter registrationTokenConverter;
  private final RegistrationTokenRepository registrationTokenRepository;
  private final PasswordResetTokenConverter passwordResetTokenConverter;
  private final PasswordResetTokenRepository passwordResetTokenRepository;

  private String dummyPasswordHash;

  @PostConstruct
  void initDummyHash() {
    this.dummyPasswordHash = passwordEncoder.encode("dummy");
  }

  @Value("${auth.devices.max-active}")
  private int maxActiveDevices;

  @Value("${auth.challenge.expires-minutes}")
  private long challengeExpiresMinutes;

  @Value("${auth.access.expires-minutes}")
  private long accessExpiresMinutes;

  @Value("${auth.refresh.expires-days}")
  private long refreshExpiresDays;

  @Value("${auth.register.expires-minutes}")
  private long registerExpiresMinutes;

  @Value("${auth.password_reset.expires-minutes}")
  private long passwordResetExpiresMinutes;

  @Transactional(noRollbackFor = { AuthenticationFailedException.class, PasswordRecoveryRequiredException.class, UserBlockedException.class })
  public LoginResponseDto login(LoginRequestDto request) {
    UsuarioLogin usuario = usuarioLoginRepository
            .findByAcesso(request.getAcesso())
            .orElse(null);

    if (usuario == null) {
      log.info("Tentativa de login para acesso={} não encontrado", request.getAcesso());
    } else {
      log.info("Tentativa de login para userId={} acesso={}", usuario.getId(), request.getAcesso());
    }

    String storedHash = usuario != null ? usuario.getSenha() : dummyPasswordHash;
    boolean passwordOk = passwordEncoder.matches(request.getSenha(), storedHash);

    if (usuario == null || !passwordOk) {
      if (usuario != null) {
        int attempts = usuario.getFailedLoginAttempts() + 1;
        usuario.setFailedLoginAttempts(attempts);
        log.warn("Senha inválida para userId={}, tentativas={}", usuario.getId(), attempts);
        if (attempts >= 3) {
          usuario.setBloqueado(true);
          usuarioLoginRepository.save(usuario);
          log.warn("Usuário bloqueado por tentativas falhas userId={}", usuario.getId());
          throw new PasswordRecoveryRequiredException();
        }
        usuarioLoginRepository.save(usuario);
      }
      log.warn("Falha de autenticação para acesso={}", request.getAcesso());
      throw new AuthenticationFailedException();
    }

    if (usuario.isBloqueado()) throw new UserBlockedException();

    if (usuario.getFailedLoginAttempts() != 0) {
      usuario.setFailedLoginAttempts(0);
      usuarioLoginRepository.save(usuario);
      log.info("Zeradas tentativas de falha para userId={}", usuario.getId());
    }

    String authorizationCode = codeGenerator.generateSixDigitCode();
    String challengeTokenStr = codeGenerator.generateTokenString(32);
    Instant expiresAt = Instant.now().plus(Duration.ofMinutes(challengeExpiresMinutes));

    AuthorizationCode authorizationCodeEntity = authorizationCodeConverter.toEntity(authorizationCode, expiresAt, usuario);
    ChallengeToken challengeTokenEntity = challengeTokenConverter.toEntity(challengeTokenStr, expiresAt, usuario);

    emailService.sendAuthorizationCode(usuario.getAcesso(), authorizationCodeConverter.toDto(authorizationCodeEntity));

    authorizationCodeRepository.save(authorizationCodeEntity);
    challengeTokenRepository.save(challengeTokenEntity);

    log.info("Challenge emitido para userId={}, expira em={}", usuario.getId(), expiresAt);
    return challengeTokenConverter.toDto(challengeTokenEntity);
  }

  @Transactional
  public SelfRegisterResponseDto selfRegister(SelfRegisterRequestDto request) {
    Perfil perfil = perfilRepository.findByNome("AUTOCADASTRO")
        .orElseGet(() -> perfilRepository.save(Perfil.builder().nome("AUTOCADASTRO").permissoes(Collections.emptySet()).build()));

    Usuario usuario = usuarioConverter.toEntityForSelfRegister(request, perfil);
    usuario = usuarioRepository.save(usuario);

    String tokenStr = codeGenerator.generateTokenString(32);
    Instant expiresAt = Instant.now().plus(Duration.ofMinutes(registerExpiresMinutes));
    RegistrationToken reg = registrationTokenConverter.toEntity(tokenStr, expiresAt, usuario, request.getAcesso());
    registrationTokenRepository.save(reg);
    emailService.sendRegistrationToken(request.getAcesso(), registrationTokenConverter.toDto(reg));

    log.info("Autocadastro iniciado userId={} acesso={}", usuario.getId(), request.getAcesso());
    return SelfRegisterResponseDto.builder()
        .message("Autocadastro iniciado. Verifique seu email para concluir.")
        .build();
  }

  @Transactional
  public void completeSelfRegister(CompleteRegistrationRequestDto request) {
    Instant now = Instant.now();
    RegistrationToken reg = registrationTokenRepository.findByToken(request.getToken()).orElse(null);
    if (reg == null) {
      log.warn("Token de cadastro invalido");
      throw new RegistrationTokenInvalidException();
    }
    if (reg.isConsumed()) {
      log.warn("Token de cadastro ja consumido userId={} acesso={}", reg.getUsuario().getId(), reg.getAcesso());
      throw new RegistrationTokenInvalidException();
    }
    if (now.isAfter(reg.getExpiresAt())) {
      log.warn("Token de cadastro expirado userId={} acesso={}", reg.getUsuario().getId(), reg.getAcesso());
      throw new RegistrationTokenInvalidException();
    }
    if (usuarioLoginRepository.existsByAcesso(reg.getAcesso())) {
      reg.setConsumed(true);
      registrationTokenRepository.save(reg);
      log.warn("Acesso ja cadastrado acesso={}", reg.getAcesso());
      throw new RegistrationAcessoAlreadyExistsException();
    }

    String hash = passwordEncoder.encode(request.getSenha());
    UsuarioLogin login = usuarioLoginConverter.toEntityFromRegistration(reg, hash);
    usuarioLoginRepository.save(login);
    reg.setConsumed(true);
    registrationTokenRepository.save(reg);
    log.info("Autocadastro concluido userId={} acesso={}", reg.getUsuario().getId(), login.getAcesso());
  }

  @Transactional
  public void requestPasswordReset(PasswordResetRequestDto request) {
    UsuarioLogin usuario = usuarioLoginRepository.findByAcesso(request.getAcesso()).orElse(null);
    if (usuario == null) {
      log.info("Solicitacao de reset para acesso={} nao encontrado", request.getAcesso());
      return;
    }
    String tokenStr = codeGenerator.generateTokenString(32);
    Instant expiresAt = Instant.now().plus(Duration.ofMinutes(passwordResetExpiresMinutes));
    PasswordResetToken prt = passwordResetTokenConverter.toEntity(tokenStr, expiresAt, usuario);
    passwordResetTokenRepository.save(prt);
    emailService.sendPasswordResetToken(request.getAcesso(), passwordResetTokenConverter.toDto(prt));
    log.info("Email de reset enviado userId={} acesso={}", usuario.getId(), usuario.getAcesso());
  }

  @Transactional
  public void completePasswordReset(CompletePasswordResetRequestDto request) {
    Instant now = Instant.now();
    PasswordResetToken prt = passwordResetTokenRepository.findByToken(request.getToken()).orElse(null);
    if (prt == null || prt.isConsumed() || now.isAfter(prt.getExpiresAt())) {
      log.warn("Reset token invalido/expirado");
      throw new PasswordResetTokenInvalidException();
    }
    String hash = passwordEncoder.encode(request.getSenha());
    prt.getUsuario().setSenha(hash);
    prt.getUsuario().setFailedLoginAttempts(0);
    prt.getUsuario().setBloqueado(false);
    usuarioLoginRepository.save(prt.getUsuario());
    revokeAllRefreshTokens(prt.getUsuario());
    prt.setConsumed(true);
    passwordResetTokenRepository.save(prt);
    log.info("Senha redefinida userId={} acesso={}", prt.getUsuario().getId(), prt.getUsuario().getAcesso());
  }

  @Transactional(noRollbackFor = { AuthenticationFailedException.class })
  public TokenPairDto completeLogin(LoginChallengeRequestDto request, ClientContextDto clientContextDto) {
    Instant now = Instant.now();

    ChallengeToken challengeToken = challengeTokenRepository.findByToken(request.getChallengeToken()).orElse(null);
    AuthorizationCode authorizationCode = authorizationCodeRepository.findByCode(request.getAuthorizationCode()).orElse(null);

    if (challengeToken == null || authorizationCode == null) {
      burnTokens(challengeToken, authorizationCode);
      throw new AuthenticationFailedException();
    }

    boolean sameUser = challengeToken.getUsuario().getId().equals(authorizationCode.getUsuario().getId());
    boolean valid = !challengeToken.isConsumed()
        && !authorizationCode.isConsumed()
        && now.isBefore(challengeToken.getExpiresAt())
        && now.isBefore(authorizationCode.getExpiresAt())
        && sameUser;

    burnTokens(challengeToken, authorizationCode);

    if (!valid) throw new AuthenticationFailedException();

    if (refreshTokenRepository.countByUsuarioIdAndRevokedFalseAndExpiresAtAfter(challengeToken.getUsuario().getId(), now) >= maxActiveDevices) {
      var oldest = refreshTokenRepository.findTopByUsuarioIdAndRevokedFalseAndExpiresAtAfterOrderByCreatedAtAsc(challengeToken.getUsuario().getId(), now);
      if (oldest != null) {
        oldest.setRevoked(true);
        refreshTokenRepository.save(oldest);
        log.warn("Limite de dispositivos: sessão mais antiga revogada userId={}", challengeToken.getUsuario().getId());
      }
    }

    String accessToken = jwtService.generateAccessToken(challengeToken.getUsuario());
    String refreshTokenStr = codeGenerator.generateTokenString(32);
    Instant refreshExpiresAt = now.plus(Duration.ofDays(refreshExpiresDays));

    RefreshToken refreshToken = refreshTokenConverter.toEntity(refreshTokenStr, refreshExpiresAt, challengeToken.getUsuario(), clientContextDto);
    refreshTokenRepository.save(refreshToken);

    log.info("Login concluído para userId={}, refresh expira em={}", challengeToken.getUsuario().getId(), refreshExpiresAt);
    return tokenPairConverter.toDto(accessToken, refreshTokenStr);
  }

  @Transactional
  public RefreshResultDto refresh(String bearerAccessToken, String refreshToken, ClientContextDto clientContextDto) {
    String jwt = parseBearerToken(bearerAccessToken);

    if (jwt == null) throw new AuthenticationFailedException();
    Claims claims = jwtService.parseClaimsAllowExpired(jwt);
    String jti = claims.getId();
    
    if (jti != null) {
      var revoked = revokedAccessTokenRepository.findByJti(jti);
      if (revoked.isPresent()) {
        log.warn("Refresh tentado com access token já revogado userId={}", revoked.get().getUsuario().getId());
        throw new AuthenticationFailedException();
      } else {
        try {
          String acesso = claims.get("acesso", String.class);
          UsuarioLogin usuario = usuarioLoginRepository.findByAcesso(acesso).orElseThrow(AuthenticationFailedException::new);

          if (!jwtService.isTokenExpired(jwt)) {
            RevokedAccessToken entity = revokedAccessTokenConverter.toEntity(jti, claims.getExpiration().toInstant(), usuario);
            revokedAccessTokenRepository.save(entity);
            log.info("Access token revogado durante refresh userId={} jti={}", usuario.getId(), jti);
          }
        } catch (RuntimeException ex) {
          log.error("Falha ao revogar access token durante refresh", ex);
          throw new AuthenticationFailedException();
        }
      }
    }

    RefreshToken current = refreshTokenRepository.findByToken(refreshToken)
        .orElseThrow(AuthenticationFailedException::new);

    Instant now = Instant.now();
    if (current.isRevoked() || now.isAfter(current.getExpiresAt())) {
      revokeAllRefreshTokens(current.getUsuario());
      log.warn("Refresh tentado com token revogado/expirado userId={}", current.getUsuario().getId());
      throw new AuthenticationFailedException();
    }
    if (current.getUsuario().isBloqueado()) throw new UserBlockedException();
    if (!isContextConsistent(current, clientContextDto)) {
      revokeAllRefreshTokens(current.getUsuario());
      log.warn("Contexto do cliente divergente no refresh userId={}", current.getUsuario().getId());
      throw new AuthenticationFailedException();
    }
    
    String newAccessToken = jwtService.generateAccessToken(current.getUsuario());
    String newRefreshTokenStr = codeGenerator.generateTokenString(32);

    RefreshToken newRefresh = refreshTokenConverter.toEntity(newRefreshTokenStr, current.getExpiresAt(), current.getUsuario(), clientContextDto);
    current.setRevoked(true);
    refreshTokenRepository.save(current);
    refreshTokenRepository.save(newRefresh);

    long ttlSeconds = Math.max(0, Duration.between(now, current.getExpiresAt()).getSeconds());

    log.info("Refresh bem-sucedido para userId={}, ttlSegundos={}", current.getUsuario().getId(), ttlSeconds);
    return RefreshResultDto.builder()
        .accessToken(newAccessToken)
        .refreshToken(newRefreshTokenStr)
        .refreshTtlSeconds(ttlSeconds)
        .build();
  }

  @Transactional
  public void logout(String bearerAccessToken, String refreshTokenCookie) {
    String jwt = parseBearerToken(bearerAccessToken);

    try {
      if (jwt != null) {
        Claims claims = jwtService.parseClaimsAllowExpired(jwt);
        String jti = claims.getId();
        String acesso = claims.get("acesso", String.class);
        UsuarioLogin usuario = usuarioLoginRepository.findByAcesso(acesso).orElseThrow(AuthenticationFailedException::new);

        RevokedAccessToken entity = revokedAccessTokenConverter.toEntity(jti, claims.getExpiration().toInstant(), usuario);
        revokedAccessTokenRepository.save(entity);
        log.info("Access token revogado userId={} jti={}", usuario.getId(), jti);
      }
    } catch (RuntimeException ex) {
      log.error("Falha ao processar access token no logout", ex);
    }

    try {
      if (refreshTokenCookie != null && !refreshTokenCookie.isBlank()) {
        refreshTokenRepository.findByToken(refreshTokenCookie).ifPresent(refreshToken -> {
          refreshToken.setRevoked(true);
          refreshTokenRepository.save(refreshToken);
          log.info("Refresh token revogado userId={}", refreshToken.getUsuario().getId());
        });
      }
    } catch (RuntimeException ex) {
      log.error("Falha ao revogar refresh token no logout", ex);
      throw new LogoutFailedException();
    }
  }

  private void burnTokens(ChallengeToken challengeToken, AuthorizationCode authorizationCode) {
    if (challengeToken != null && !challengeToken.isConsumed()) {
      challengeToken.setConsumed(true);
      challengeTokenRepository.save(challengeToken);
    }
    if (authorizationCode != null && !authorizationCode.isConsumed()) {
      authorizationCode.setConsumed(true);
      authorizationCodeRepository.save(authorizationCode);
    }
  }

  private boolean isContextConsistent(RefreshToken current, ClientContextDto ctx) {
    if (ctx == null) return false;
    return equalsStr(current.getOsName(), ctx.getOsName())
        && equalsStr(current.getDeviceType(), ctx.getDeviceType());
  }

  private boolean equalsStr(String a, String b) {
    if (a == null && b == null) return true;
    if (a == null || b == null) return false;
    return a.equalsIgnoreCase(b);
  }

  private String parseBearerToken(String bearerAccessToken) {
    return bearerAccessToken != null && bearerAccessToken.startsWith("Bearer ")
        ? bearerAccessToken.substring(7)
        : null;
  }

  private void revokeAllRefreshTokens(UsuarioLogin usuario) {
    int count = refreshTokenRepository.bulkRevokeActiveByUsuarioId(usuario.getId());
    log.warn("Revogados {} refresh tokens ativos userId={}", count, usuario.getId());
  }
}
