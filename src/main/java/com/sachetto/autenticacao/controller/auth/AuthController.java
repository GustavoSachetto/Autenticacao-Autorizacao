package com.sachetto.autenticacao.controller.auth;

import com.sachetto.autenticacao.dto.auth.AccessTokenResponseDto;
import com.sachetto.autenticacao.dto.auth.ClientContextDto;
import com.sachetto.autenticacao.dto.auth.CompletePasswordResetRequestDto;
import com.sachetto.autenticacao.dto.auth.CompleteRegistrationRequestDto;
import com.sachetto.autenticacao.dto.auth.ErrorResponseDto;
import com.sachetto.autenticacao.dto.auth.LoginChallengeRequestDto;
import com.sachetto.autenticacao.dto.auth.LoginRequestDto;
import com.sachetto.autenticacao.dto.auth.LoginResponseDto;
import com.sachetto.autenticacao.dto.auth.PasswordResetRequestDto;
import com.sachetto.autenticacao.dto.auth.RefreshResultDto;
import com.sachetto.autenticacao.dto.auth.SelfRegisterRequestDto;
import com.sachetto.autenticacao.dto.auth.SelfRegisterResponseDto;
import com.sachetto.autenticacao.dto.auth.TokenPairDto;
import com.sachetto.autenticacao.service.auth.AuthService;
import com.sachetto.autenticacao.service.auth.ClientInfoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.CookieValue;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Autenticação", description = "Endpoints de autenticação, desafio, refresh e logout")
public class AuthController {
  private final AuthService authService;
  private final ClientInfoService clientInfoService;

  @Value("${auth.refresh.expires-days}")
  private long refreshExpiresDays;

  @PostMapping("/login")
  @Operation(summary = "Inicia login", description = "Envia acesso e senha para iniciar o fluxo com código de autorização e challenge token")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Challenge emitido", content = @Content(schema = @Schema(implementation = LoginResponseDto.class))),
      @ApiResponse(responseCode = "401", description = "Falha de autenticação", content = @Content(schema = @Schema(implementation = com.sachetto.autenticacao.dto.auth.ErrorResponseDto.class)))
  })
  public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
    LoginResponseDto response = authService.login(request);
    return ResponseEntity.ok(response);
  }

  @PostMapping("/register")
  @Operation(summary = "Autocadastro", description = "Cadastra um usuário com perfil AUTOCADASTRO sem permissões")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Usuario criado", content = @Content(schema = @Schema(implementation = SelfRegisterResponseDto.class))),
      @ApiResponse(responseCode = "400", description = "Cadastro inválido", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  public ResponseEntity<SelfRegisterResponseDto> selfRegister(@Valid @RequestBody SelfRegisterRequestDto request) {
    var response = authService.selfRegister(request);
    return ResponseEntity.status(201).body(response);
  }

  @PostMapping("/password/reset")
  @Operation(summary = "Solicitar reset de senha", description = "Envia email com token para reset de senha")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Email enviado"),
      @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  public ResponseEntity<Void> requestPasswordReset(@Valid @RequestBody PasswordResetRequestDto request) {
    authService.requestPasswordReset(request);
    return ResponseEntity.status(201).build();
  }

  @PostMapping("/password/reset/complete")
  @Operation(summary = "Completar reset de senha", description = "Redefine a senha usando token enviado por email")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Senha redefinida"),
      @ApiResponse(responseCode = "400", description = "Token inválido", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  public ResponseEntity<Void> completePasswordReset(@Valid @RequestBody CompletePasswordResetRequestDto request) {
    authService.completePasswordReset(request);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/register/complete")
  @Operation(summary = "Completar cadastro", description = "Cria UsuarioLogin e senha usando token enviado por email")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Login criado"),
      @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = ErrorResponseDto.class)))
  })
  public ResponseEntity<Void> completeRegister(@Valid @RequestBody CompleteRegistrationRequestDto request) {
    authService.completeSelfRegister(request);
    return ResponseEntity.status(201).build();
  }

  @PostMapping("/login/complete")
  @Operation(summary = "Completa login", description = "Valida authorization code e challenge token, emite access e refresh tokens")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Tokens emitidos", content = @Content(schema = @Schema(implementation = AccessTokenResponseDto.class))),
      @ApiResponse(responseCode = "401", description = "Falha de autenticação", content = @Content(schema = @Schema(implementation = com.sachetto.autenticacao.dto.auth.ErrorResponseDto.class)))
  })
  public ResponseEntity<AccessTokenResponseDto> completeLogin(HttpServletRequest httpRequest, @Valid @RequestBody LoginChallengeRequestDto request) {
    ClientContextDto ctxDto = clientInfoService.extract(httpRequest);
    TokenPairDto tokens = authService.completeLogin(request, ctxDto);

    ResponseCookie cookie = ResponseCookie.from("refreshToken", tokens.getRefreshToken())
        .httpOnly(true)
        .secure(true)
        .path("/")
        .maxAge(Duration.ofDays(refreshExpiresDays))
        .sameSite("Strict")
        .build();

    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.toString())
        .body(AccessTokenResponseDto.builder().accessToken(tokens.getAccessToken()).build());
  }

  @PostMapping("/login/refresh")
  @Operation(summary = "Renova tokens", description = "Gera novo access e refresh token usando refresh token válido")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Tokens renovados", content = @Content(schema = @Schema(implementation = AccessTokenResponseDto.class))),
      @ApiResponse(responseCode = "401", description = "Falha de autenticação", content = @Content(schema = @Schema(implementation = com.sachetto.autenticacao.dto.auth.ErrorResponseDto.class)))
  })
  public ResponseEntity<AccessTokenResponseDto> refresh(
      @Parameter(name = "Authorization", description = "Bearer <jwt>", in = ParameterIn.HEADER) @RequestHeader(value = "Authorization", required = false) String authorization,
      @Parameter(name = "refreshToken", description = "Refresh token", in = ParameterIn.COOKIE) @CookieValue(value = "refreshToken", required = false) String refreshToken,
      HttpServletRequest httpRequest) {

    var ctx = clientInfoService.extract(httpRequest);
    RefreshResultDto result = authService.refresh(authorization, refreshToken, ctx);

    ResponseCookie cookie = ResponseCookie.from("refreshToken", result.getRefreshToken())
        .httpOnly(true)
        .secure(true)
        .path("/")
        .maxAge(result.getRefreshTtlSeconds())
        .sameSite("Strict")
        .build();

    return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, cookie.toString())
        .body(AccessTokenResponseDto.builder().accessToken(result.getAccessToken()).build());
  }

  @PostMapping("/logout")
  @Operation(summary = "Logout", description = "Revoga o access token atual e o refresh token do cookie, encerrando a sessão")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Sessão encerrada"),
      @ApiResponse(responseCode = "400", description = "Erro no logout", content = @Content(schema = @Schema(implementation = com.sachetto.autenticacao.dto.auth.ErrorResponseDto.class)))
  })
  public ResponseEntity<Void> logout(
      @Parameter(name = "Authorization", description = "Bearer <jwt>", in = ParameterIn.HEADER) @RequestHeader(value = "Authorization", required = false) String authorization,
      @Parameter(name = "refreshToken", description = "Refresh token", in = ParameterIn.COOKIE) @CookieValue(value = "refreshToken", required = false) String refreshToken) {

    authService.logout(authorization, refreshToken);

    ResponseCookie delete = ResponseCookie.from("refreshToken", "")
        .httpOnly(true)
        .secure(true)
        .path("/")
        .maxAge(0)
        .sameSite("Strict")
        .build();

    return ResponseEntity.noContent()
        .header(HttpHeaders.SET_COOKIE, delete.toString())
        .build();
  }
}
