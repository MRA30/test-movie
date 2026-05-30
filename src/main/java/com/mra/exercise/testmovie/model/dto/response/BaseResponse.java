package com.mra.exercise.testmovie.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseResponse<T> {

  private boolean success;
  private String message;
  private T data;
  private Map<String, String> errors;
}


