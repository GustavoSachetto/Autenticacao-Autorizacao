package com.sachetto.autenticacao.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@Order(0)
public class DocsSecurityConfig {

  @Bean
  public SecurityFilterChain docsEndpoints(HttpSecurity http, CorsConfigurationSource corsConfigurationSource) throws Exception {
    http.securityMatcher("/api/v3/api-docs/**", "/api/swagger-ui/**", "/api/swagger-ui.html")
        .csrf(csrf -> csrf.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource))
        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
    return http.build();
  }
}
