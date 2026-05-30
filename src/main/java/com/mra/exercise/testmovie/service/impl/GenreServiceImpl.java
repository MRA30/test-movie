package com.mra.exercise.testmovie.service.impl;

import com.mra.exercise.testmovie.exception.NotFoundException;
import com.mra.exercise.testmovie.model.dto.response.MovieResponse.GenreResponse;
import com.mra.exercise.testmovie.model.entity.Genre;
import com.mra.exercise.testmovie.model.mapper.GenreMapper;
import com.mra.exercise.testmovie.repository.GenreRepository;
import com.mra.exercise.testmovie.service.GenreService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GenreServiceImpl implements GenreService {

  private final GenreRepository genreRepository;

  private final GenreMapper genreMapper;

  @Override
  @Transactional(readOnly = true)
  public List<GenreResponse> getAvailableGenres() {
    List<Genre> genres = genreRepository.findAllByActiveTrueOrderByLabelAsc();
    return genres.stream().map(genreMapper::toGenreResponse).toList();
  }

  @Override
  @Transactional
  public GenreResponse toggleGenreStatus(Long id) {
    Genre genre = genreRepository.findById(id)
        .orElseThrow(() -> new NotFoundException("Genre " + id + " not found"));
    genre.setActive(!genre.isActive());
    return genreMapper.toGenreResponse(genreRepository.saveAndFlush(genre));
  }
}
