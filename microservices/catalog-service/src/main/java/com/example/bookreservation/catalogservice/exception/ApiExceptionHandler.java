package com.example.bookreservation.catalogservice.exception;

import com.example.bookreservation.catalogservice.dto.ErrorResponse;
import jakarta.validation.ConstraintViolationException;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;

@RestControllerAdvice
public class ApiExceptionHandler {

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<ErrorResponse> handleNotFound(
      NotFoundException ex, ServerWebExchange exchange) {
    return build(HttpStatus.NOT_FOUND, ex.getMessage(), exchange);
  }

  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<ErrorResponse> handleConflict(
      ConflictException ex, ServerWebExchange exchange) {
    return build(HttpStatus.CONFLICT, ex.getMessage(), exchange);
  }

  @ExceptionHandler({IllegalArgumentException.class, ConstraintViolationException.class})
  public ResponseEntity<ErrorResponse> handleValidation(
      RuntimeException ex, ServerWebExchange exchange) {
    return build(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleMethodArgument(
      MethodArgumentNotValidException ex, ServerWebExchange exchange) {
    String message =
        ex.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .orElse("Validation failed");
    return build(HttpStatus.BAD_REQUEST, message, exchange);
  }

  @ExceptionHandler(WebExchangeBindException.class)
  public ResponseEntity<ErrorResponse> handleWebExchangeBind(
      WebExchangeBindException ex, ServerWebExchange exchange) {
    String message =
        ex.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(error -> error.getField() + ": " + error.getDefaultMessage())
            .orElse("Validation failed");
    return build(HttpStatus.BAD_REQUEST, message, exchange);
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<ErrorResponse> handleResponseStatus(
      ResponseStatusException ex, ServerWebExchange exchange) {
    HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
    if (status == null) {
      status = HttpStatus.INTERNAL_SERVER_ERROR;
    }
    String message = ex.getReason() != null ? ex.getReason() : ex.getMessage();
    return build(status, message, exchange);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleOther(Exception ex, ServerWebExchange exchange) {
    return build(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), exchange);
  }

  private ResponseEntity<ErrorResponse> build(
      HttpStatus status, String message, ServerWebExchange exchange) {
    ErrorResponse payload =
        new ErrorResponse(
            OffsetDateTime.now(),
            status.value(),
            status.getReasonPhrase(),
            message,
            exchange.getRequest().getPath().value());
    return ResponseEntity.status(status).body(payload);
  }
}

