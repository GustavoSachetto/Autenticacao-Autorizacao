package com.sachetto.autenticacao.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SelfRegisterResponseDto {
  private Long usuarioId;
  private String message;
}

