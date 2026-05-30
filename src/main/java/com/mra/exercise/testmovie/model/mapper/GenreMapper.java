package com.mra.exercise.testmovie.model.mapper;

import com.mra.exercise.testmovie.model.dto.response.MovieResponse.GenreResponse;
import com.mra.exercise.testmovie.model.entity.Genre;

import org.springframework.stereotype.Component;

@Component
public class GenreMapper {

  public GenreResponse toGenreResponse(Genre genre) {
    return GenreResponse.builder()
        .id(genre.getId())
        .code(genre.getCode())
        .label(genre.getLabel())
        .active(genre.isActive())
        .build();
  }

}
