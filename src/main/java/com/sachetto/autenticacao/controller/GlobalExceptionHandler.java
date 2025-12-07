package com.sachetto.autenticacao.controller;

import com.sachetto.autenticacao.dto.auth.ErrorResponseDto;
import com.sachetto.autenticacao.exception.auth.AuthenticationFailedException;
import com.sachetto.autenticacao.exception.auth.LogoutFailedException;
import com.sachetto.autenticacao.exception.auth.PasswordRecoveryRequiredException;
import com.sachetto.autenticacao.exception.auth.PasswordResetTokenInvalidException;
import com.sachetto.autenticacao.exception.auth.RegistrationAcessoAlreadyExistsException;
import com.sachetto.autenticacao.exception.auth.RegistrationTokenInvalidException;
import com.sachetto.autenticacao.exception.auth.UserBlockedException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {
  private final MessageSource messageSource;

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponseDto> handleValidation(MethodArgumentNotValidException ex) {
    Map<String, String> fieldErrors = new LinkedHashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(fe -> fieldErrors.put(fe.getField(), fe.getDefaultMessage()));

    String message = ex.getBindingResult()
        .getGlobalErrors()
        .stream()
        .map(DefaultMessageSourceResolvable::getDefaultMessage)
        .findFirst()
        .orElse("Validation failed");

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponseDto.builder().message(message).fieldErrors(fieldErrors).build());
  }

  @ExceptionHandler({AuthenticationFailedException.class, UserBlockedException.class, PasswordRecoveryRequiredException.class})
  public ResponseEntity<ErrorResponseDto> handleAuth(RuntimeException ex) {
    String message = messageSource.getMessage(ex.getMessage(), null, "Unauthorized", Locale.getDefault());
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(ErrorResponseDto.builder().message(message).build());
  }

  @ExceptionHandler(LogoutFailedException.class)
  public ResponseEntity<ErrorResponseDto> handleLogoutFailed(LogoutFailedException ex) {
    String message = messageSource.getMessage(ex.getMessage(), null, "Bad Request", Locale.getDefault());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponseDto.builder().message(message).build());
  }

  @ExceptionHandler(RegistrationTokenInvalidException.class)
  public ResponseEntity<ErrorResponseDto> handleRegistrationInvalid(RegistrationTokenInvalidException ex) {
    String message = messageSource.getMessage(ex.getMessage(), null, "Bad Request", Locale.getDefault());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponseDto.builder().message(message).build());
  }

  @ExceptionHandler(RegistrationAcessoAlreadyExistsException.class)
  public ResponseEntity<ErrorResponseDto> handleRegistrationAcessoExists(RegistrationAcessoAlreadyExistsException ex) {
    String message = messageSource.getMessage(ex.getMessage(), null, "Bad Request", Locale.getDefault());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponseDto.builder().message(message).build());
  }

  @ExceptionHandler(PasswordResetTokenInvalidException.class)
  public ResponseEntity<ErrorResponseDto> handlePasswordResetInvalid(PasswordResetTokenInvalidException ex) {
    String message = messageSource.getMessage(ex.getMessage(), null, "Bad Request", Locale.getDefault());
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponseDto.builder().message(message).build());
  }
}
