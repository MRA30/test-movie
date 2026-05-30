package com.mra.exercise.testmovie.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "genres")
@Getter
@Setter
@NoArgsConstructor
public class Genre extends BaseEntity {

  @Column(nullable = false, unique = true, length = 40)
  private String code;

  @Column(nullable = false, length = 80)
  private String label;

  @Column(nullable = false)
  private boolean active = true;

  public Genre(String code, String label) {
    this.code = code;
    this.label = label;
    this.active = true;
  }

  public Genre(String code, String label, boolean active) {
    this.code = code;
    this.label = label;
    this.active = active;
  }
}

