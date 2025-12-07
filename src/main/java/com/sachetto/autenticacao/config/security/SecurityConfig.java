package com.sachetto.autenticacao.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
  @Value("${security.cors.allowed-origins}")
  private List<String> allowedOrigins;

  @Value("${security.cors.allowed-methods}")
  private List<String> allowedMethods;

  @Value("${security.cors.allowed-headers}")
  private List<String> allowedHeaders;

  @Value("${security.cors.exposed-headers}")
  private List<String> exposedHeaders;

  @Value("${security.cors.allow-credentials}")
  private boolean allowCredentials;

  @Value("${security.cors.max-age}")
  private long maxAge;

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public ObjectMapper objectMapper() {
    return new ObjectMapper();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(allowedOrigins);
    config.setAllowedMethods(allowedMethods);
    config.setAllowedHeaders(allowedHeaders);
    config.setExposedHeaders(exposedHeaders);
    config.setAllowCredentials(allowCredentials);
    config.setMaxAge(maxAge);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }
}
