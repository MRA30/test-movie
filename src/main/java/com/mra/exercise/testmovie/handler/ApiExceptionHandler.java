package com.mra.exercise.testmovie.handler;

import com.mra.exercise.testmovie.exception.NotFoundException;
import com.mra.exercise.testmovie.model.dto.response.BaseResponse;
import com.mra.exercise.testmovie.utils.ResponseUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Hidden;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@RequiredArgsConstructor
@Hidden
public class ApiExceptionHandler {

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<BaseResponse<Void>> handleMovieNotFound(NotFoundException exception) {
    return ResponseUtils.error(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<BaseResponse<Void>> handleValidation(MethodArgumentNotValidException exception) {
    Map<String, String> errors = new LinkedHashMap<>();
    exception.getBindingResult().getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
    String message = errors.values().stream().findFirst().orElse("Validation failed");
    return ResponseUtils.error(HttpStatus.BAD_REQUEST, message, errors);
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<BaseResponse<Void>> handleStatus(ResponseStatusException exception) {
    HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
    return ResponseUtils.error(status, exception.getReason() == null ? status.getReasonPhrase() : exception.getReason(), Map.of());
  }
}


