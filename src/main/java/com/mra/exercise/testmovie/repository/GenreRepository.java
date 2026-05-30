package com.mra.exercise.testmovie.repository;

import com.mra.exercise.testmovie.model.entity.Genre;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {

  List<Genre> findAllByActiveTrueOrderByLabelAsc();

  Optional<Genre> findByCode(String code);

  List<Genre> findAllByIdInAndActiveTrue(Collection<Long> ids);
}


