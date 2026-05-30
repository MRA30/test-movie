package com.mra.exercise.testmovie.utils;

import org.springframework.stereotype.Component;

@Component
public class StringUtils {

  public static String normalizeText(String value) {
    return value == null ? null : value.trim();
  }

}
