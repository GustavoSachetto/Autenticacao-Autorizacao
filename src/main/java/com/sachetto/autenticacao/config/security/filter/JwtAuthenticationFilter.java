package com.sachetto.autenticacao.config.security.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sachetto.autenticacao.dto.auth.ErrorResponseDto;
import com.sachetto.autenticacao.entity.auth.UsuarioLogin;
import com.sachetto.autenticacao.repository.auth.RevokedAccessTokenRepository;
import com.sachetto.autenticacao.repository.auth.UsuarioLoginRepository;
import com.sachetto.autenticacao.service.auth.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtService jwtService;
  private final RevokedAccessTokenRepository revokedAccessTokenRepository;
  private final UsuarioLoginRepository usuarioLoginRepository;
  private final MessageSource messageSource;
  private final ObjectMapper objectMapper;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String authorization = request.getHeader("Authorization");
    if (authorization == null || !authorization.startsWith("Bearer ")) {
      log.debug("Sem Authorization Bearer, path={} method={}", request.getRequestURI(), request.getMethod());
      filterChain.doFilter(request, response);
      return;
    }

    String jwt = authorization.substring(7);
    try {
      Claims claims = jwtService.parseClaims(jwt);
      log.debug("JWT parseado com sucesso, path={} method={}", request.getRequestURI(), request.getMethod());
      String jti = claims.getId();
      if (jti != null && revokedAccessTokenRepository.existsByJti(jti)) {
        log.warn("Access token revogado detectado jti={} path={}", jti, request.getRequestURI());
        writeUnauthorized(response, messageSource.getMessage("auth.failed", null, "Unauthorized", Locale.getDefault()));
        return;
      }

      String acesso = claims.get("acesso", String.class);
      if (acesso == null) {
        log.warn("JWT sem claim acesso, jti={} path={}", jti, request.getRequestURI());
        writeUnauthorized(response, messageSource.getMessage("auth.failed", null, "Unauthorized", Locale.getDefault()));
        return;
      }

      UsuarioLogin usuario = usuarioLoginRepository.findByAcesso(acesso).orElse(null);
      if (usuario == null) {
        log.warn("Usuario não encontrado para acesso={} path={}", acesso, request.getRequestURI());
        writeUnauthorized(response, messageSource.getMessage("auth.failed", null, "Unauthorized", Locale.getDefault()));
        return;
      }
      if (usuario.isBloqueado()) {
        log.warn("Usuario bloqueado userId={} acesso={} path={}", usuario.getId(), usuario.getAcesso(), request.getRequestURI());
        writeUnauthorized(response, messageSource.getMessage("auth.blocked", null, "Unauthorized", Locale.getDefault()));
        return;
      }

      UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
          usuario.getAcesso(), null, null);
      authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
      SecurityContextHolder.getContext().setAuthentication(authentication);
      log.debug("Autenticação aplicada userId={} acesso={} path={} method={}", usuario.getId(), usuario.getAcesso(), request.getRequestURI(), request.getMethod());
      filterChain.doFilter(request, response);
    } catch (JwtException ex) {
      log.warn("Falha ao validar JWT, path={} method={} erro={}", request.getRequestURI(), request.getMethod(), ex.getMessage());
      writeUnauthorized(response, messageSource.getMessage("auth.failed", null, "Unauthorized", Locale.getDefault()));
    }
  }

  private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    byte[] body = objectMapper.writeValueAsString(ErrorResponseDto.builder().message(message).build())
        .getBytes(StandardCharsets.UTF_8);
    response.getOutputStream().write(body);
  }
}
