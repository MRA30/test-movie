package com.mra.exercise.testmovie.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinTable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "movies")
@SQLDelete(sql = "update movies set deleted = true, deleted_at = current_timestamp, updated_at = current_timestamp where id = ?")
@SQLRestriction("deleted = false")
@Getter
@Setter
@NoArgsConstructor
public class Movie extends BaseEntity {

  @Column(nullable = false)
  private String title;

  @Column(nullable = false)
  private String director;

  @Column(length = 100)
  private String summary;

  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(
      name = "movie_genres",
      joinColumns = @JoinColumn(name = "movie_id"),
      inverseJoinColumns = @JoinColumn(name = "genre_id")
  )
  private Set<Genre> genres = new LinkedHashSet<>();

  public Movie(String title, String director, String summary, Set<Genre> genres) {
    this.title = title;
    this.director = director;
    this.summary = summary;
    setGenres(genres);
  }


  public void setGenres(Set<Genre> genres) {
    this.genres = genres == null ? new LinkedHashSet<>() : new LinkedHashSet<>(genres);
  }
}


