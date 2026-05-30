package com.mra.exercise.testmovie.bootstrap;

import com.mra.exercise.testmovie.model.entity.Genre;
import com.mra.exercise.testmovie.model.entity.Movie;
import com.mra.exercise.testmovie.repository.GenreRepository;
import com.mra.exercise.testmovie.repository.MovieRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MovieDataInitializer {

  private final MovieRepository movieRepository;
  private final GenreRepository genreRepository;


  @EventListener(ApplicationReadyEvent.class)
  public void seedData() {
    seedGenres();

    if (movieRepository.count() > 0) {
      return;
    }

    movieRepository.save(new Movie(
        "Power Ranger",
        "Dean Israelite",
        "Teen heroes discover a powerful legacy and save the world.",
        new LinkedHashSet<>(List.of(requireGenre("ACTION"), requireGenre("SCI_FI")))));

    movieRepository.save(new Movie(
        "Frozen",
        "Chris Buck",
        "A princess learns to embrace her powers and save her kingdom.",
        new LinkedHashSet<>(List.of(requireGenre("ANIMATION")))));
  }

  private void seedGenres() {
    if (genreRepository.count() > 0) {
      return;
    }

    genreRepository.saveAll(List.of(
        new Genre("DRAMA", "Drama"),
        new Genre("ACTION", "Action"),
        new Genre("ANIMATION", "Animation"),
        new Genre("SCI_FI", "Sci-Fi"),
        new Genre("HORROR", "Horror")
    ));
  }

  private Genre requireGenre(String code) {
    return genreRepository.findByCode(code)
        .orElseThrow(() -> new IllegalStateException("Missing genre master: " + code));
  }
}







