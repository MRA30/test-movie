package com.mra.exercise.testmovie.service;

import com.mra.exercise.testmovie.model.dto.response.MovieResponse.GenreResponse;

import java.util.List;

public interface GenreService {

  List<GenreResponse> getAvailableGenres();

  GenreResponse toggleGenreStatus(Long id);

}
