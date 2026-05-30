package com.mra.exercise.testmovie.service;

import com.mra.exercise.testmovie.model.dto.request.MovieRequest;
import com.mra.exercise.testmovie.model.dto.response.MovieResponse;

import java.util.List;

public interface MovieService {

  MovieResponse createMovie(MovieRequest request);

  List<MovieResponse> listMovies(String title);

  MovieResponse getMovie(Long id);

  MovieResponse updateMovie(Long id, MovieRequest request);

  void deleteMovie(Long id);



}


