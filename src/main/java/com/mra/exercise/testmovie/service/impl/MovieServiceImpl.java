package com.mra.exercise.testmovie.service.impl;

import com.mra.exercise.testmovie.exception.NotFoundException;
import com.mra.exercise.testmovie.model.dto.request.MovieRequest;
import com.mra.exercise.testmovie.model.dto.response.MovieResponse;
import com.mra.exercise.testmovie.model.entity.Genre;
import com.mra.exercise.testmovie.model.entity.Movie;
import com.mra.exercise.testmovie.model.mapper.MovieMapper;
import com.mra.exercise.testmovie.repository.GenreRepository;
import com.mra.exercise.testmovie.repository.MovieRepository;
import com.mra.exercise.testmovie.service.MovieService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

  private final MovieRepository movieRepository;
  private final GenreRepository genreRepository;
  private final MovieMapper movieMapper;


  @Transactional(readOnly = true)
  public List<MovieResponse> listMovies(String title) {
    var trimmedTitle = StringUtils.hasText(title) ? title.trim() : null;
    var movies = StringUtils.hasText(trimmedTitle)
        ? movieRepository.findByTitleContainingIgnoreCaseOrderByTitleAsc(trimmedTitle)
        : movieRepository.findAllByOrderByTitleAsc();
    return movies.stream().map(movieMapper::toMovieResponse).toList();
  }

  public MovieResponse getMovie(Long id) {
    return movieMapper.toMovieResponse(findMovie(id));
  }

  @Transactional
  public MovieResponse createMovie(MovieRequest request) {
    Movie movie = movieMapper.toMovie(null, request, resolveGenres(request.getGenreIds()));
    return movieMapper.toMovieResponse(movieRepository.saveAndFlush(movie));
  }

  @Transactional
  public MovieResponse updateMovie(Long id, MovieRequest request) {
    Movie movie = findMovie(id);
    movie = movieMapper.toMovie(movie, request, resolveGenres(request.getGenreIds()));
    return movieMapper.toMovieResponse(movieRepository.saveAndFlush(movie));
  }

  @Transactional
  public void deleteMovie(Long id) {
    if (!movieRepository.existsById(id)) {
      throw new NotFoundException("Movie " + id + " not found");
    }
    movieRepository.deleteById(id);
  }

  private Movie findMovie(Long id) {
    return movieRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Movie " + id + " not found"));
  }

  private Set<Genre> resolveGenres(Set<Long> genreIds) {
    if (genreIds == null || genreIds.isEmpty()) {
      return Set.of();
    }

    Set<Long> requestedIds = new LinkedHashSet<>(genreIds);
    Set<Genre> activeGenres = new LinkedHashSet<>(genreRepository.findAllByIdInAndActiveTrue(requestedIds));
    Set<Long> foundIds = activeGenres.stream()
        .map(Genre::getId)
        .collect(Collectors.toSet());

    if (foundIds.size() != requestedIds.size()) {
      requestedIds.removeAll(foundIds);
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "Unknown or inactive genre ids: " + requestedIds);
    }

    return activeGenres;
  }
}


