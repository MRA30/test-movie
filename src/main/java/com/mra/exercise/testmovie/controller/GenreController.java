package com.mra.exercise.testmovie.controller;

import com.mra.exercise.testmovie.model.dto.response.BaseResponse;
import com.mra.exercise.testmovie.model.dto.response.MovieResponse.GenreResponse;
import com.mra.exercise.testmovie.service.GenreService;
import com.mra.exercise.testmovie.utils.ResponseUtils;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/genres")
@Tag(name = "Genres", description = "Genre master data management")
public class GenreController {

  private final GenreService genreService;

  @GetMapping({"", "/"})
  @Operation(summary = "List genre master data")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Genres retrieved")
  })
  public ResponseEntity<BaseResponse<List<GenreResponse>>> getGenres() {
    return ResponseUtils.ok("Genres retrieved", genreService.getAvailableGenres());
  }

  @PostMapping("/{id}/toggle")
  @Operation(summary = "Toggle genre status", description = "Switch a genre between active and inactive based on its current status.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Genre status toggled"),
      @ApiResponse(responseCode = "404", description = "Genre not found")
  })
  public ResponseEntity<BaseResponse<GenreResponse>> toggleGenreStatus(
      @Parameter(description = "Genre id") @PathVariable Long id) {
    GenreResponse response = genreService.toggleGenreStatus(id);
    return ResponseUtils.ok(response.isActive() ? "Genre activated" : "Genre deactivated", response);
  }
}
