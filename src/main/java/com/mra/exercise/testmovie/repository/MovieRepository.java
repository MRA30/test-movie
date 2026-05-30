package com.mra.exercise.testmovie.repository;

import com.mra.exercise.testmovie.model.entity.Movie;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

  List<Movie> findByTitleContainingIgnoreCaseOrderByTitleAsc(String title);

  List<Movie> findAllByOrderByTitleAsc();
}


