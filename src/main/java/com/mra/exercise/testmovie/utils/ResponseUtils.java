package com.mra.exercise.testmovie.utils;

import com.mra.exercise.testmovie.model.dto.response.BaseResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public final class ResponseUtils {

  public static <T> ResponseEntity<BaseResponse<T>> ok(String message, T data) {
    return ResponseEntity.ok(new BaseResponse<>(true, message, data, null));
  }

  public static <T> ResponseEntity<BaseResponse<T>> created(String message, T data) {
    return ResponseEntity.status(HttpStatus.CREATED).body(new BaseResponse<>(true, message, data, null));
  }

  public static <T> ResponseEntity<BaseResponse<T>> error(HttpStatus status, String message, Map<String, String> errors) {
    return ResponseEntity.status(status).body(new BaseResponse<>(false, message, null, errors == null ? Map.of() : Map.copyOf(errors)));
  }
}


