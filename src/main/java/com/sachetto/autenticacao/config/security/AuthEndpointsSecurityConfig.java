package com.sachetto.autenticacao.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@Order(1)
public class AuthEndpointsSecurityConfig {

  @Bean
  public SecurityFilterChain authEndpoints(HttpSecurity http, CorsConfigurationSource corsConfigurationSource) throws Exception {
    http.securityMatcher("/api/auth/**")
        .csrf(csrf -> csrf.disable())
        .cors(cors -> cors.configurationSource(corsConfigurationSource))
        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
    return http.build();
  }
}
