package com.mra.exercise.testmovie.model.mapper;

import com.mra.exercise.testmovie.model.dto.request.MovieRequest;
import com.mra.exercise.testmovie.model.dto.response.MovieResponse;
import com.mra.exercise.testmovie.model.entity.Genre;
import com.mra.exercise.testmovie.model.entity.Movie;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class MovieMapper {

  private final GenreMapper genreMapper;

  public MovieResponse toMovieResponse(Movie movie) {
    return MovieResponse.builder()
        .id(movie.getId())
        .title(movie.getTitle())
        .director(movie.getDirector())
        .summary(movie.getSummary())
        .genres(movie.getGenres().stream().map(genreMapper::toGenreResponse)
            .collect(Collectors.toSet()))
        .build();
  }

  public Movie toMovie(Movie movie, MovieRequest movieRequest, Set<Genre> genres) {
    if (movie == null) {
      movie = new Movie();
    }
    movie.setTitle(movieRequest.getTitle());
    movie.setDirector(movieRequest.getDirector());
    movie.setSummary(movieRequest.getSummary());
    movie.setGenres(genres);
    return movie;
  }

}
