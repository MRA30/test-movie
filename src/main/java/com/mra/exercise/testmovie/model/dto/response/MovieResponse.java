package com.mra.exercise.testmovie.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Set;

@Data
@NoArgsConstructor
@ToString
@AllArgsConstructor
@SuperBuilder
public class MovieResponse {

  private Long id;
  private String title;
  private String director;
  private String summary;
  private Set<GenreResponse> genres;


  @Data
  @NoArgsConstructor
  @ToString
  @AllArgsConstructor
  @Builder
  public static class GenreResponse {

    private Long id;
    private String code;
    private String label;
    private boolean active;
  }
}


