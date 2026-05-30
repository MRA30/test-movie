package com.mra.exercise.testmovie.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Set;

@Data
@NoArgsConstructor
@ToString
public class MovieRequest {

  @NotBlank(message = "Title is required")
  private String title;

  @NotBlank(message = "Director is required")
  private String director;

  @Size(max = 100, message = "Summary must be at most 100 characters")
  private String summary;

  @NotEmpty(message = "Choose at least one genre")
  private Set<Long> genreIds;

  public MovieRequest(String title, String director, String summary, Set<Long> genreIds) {
    this.title = title;
    this.director = director;
    this.summary = summary;
    this.genreIds = genreIds;
  }
}


