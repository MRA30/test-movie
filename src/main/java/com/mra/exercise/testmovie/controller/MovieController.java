package com.mra.exercise.testmovie.controller;

import com.mra.exercise.testmovie.model.dto.request.MovieRequest;
import com.mra.exercise.testmovie.model.dto.response.BaseResponse;
import com.mra.exercise.testmovie.model.dto.response.MovieResponse;
import com.mra.exercise.testmovie.service.MovieService;
import com.mra.exercise.testmovie.utils.ResponseUtils;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "Movie CRUD endpoints")
public class MovieController {

  private final MovieService movieService;


  @GetMapping({"", "/"})
  @Operation(summary = "List movies", description = "Search movies by title or return the full collection.")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Movies retrieved")
  })
  public ResponseEntity<BaseResponse<List<MovieResponse>>> listMovies(
      @RequestParam(required = false) String title) {
    return ResponseUtils.ok("Movies retrieved", movieService.listMovies(title));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get movie by id")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Movie retrieved"),
      @ApiResponse(responseCode = "404", description = "Movie not found")
  })
  public ResponseEntity<BaseResponse<MovieResponse>> getMovie(
      @Parameter(description = "Movie id") @PathVariable Long id) {
    return ResponseUtils.ok("Movie retrieved", movieService.getMovie(id));
  }

  @PostMapping
  @Operation(summary = "Create movie")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Movie created"),
      @ApiResponse(responseCode = "400", description = "Validation failed")
  })
  public ResponseEntity<BaseResponse<MovieResponse>> createMovie(
      @Valid @RequestBody MovieRequest request) {
    return ResponseUtils.created("Movie created", movieService.createMovie(request));
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update movie")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Movie updated"),
      @ApiResponse(responseCode = "400", description = "Validation failed"),
      @ApiResponse(responseCode = "404", description = "Movie not found")
  })
  public ResponseEntity<BaseResponse<MovieResponse>> updateMovie(
      @Parameter(description = "Movie id") @PathVariable Long id,
      @Valid @RequestBody MovieRequest request) {
    return ResponseUtils.ok("Movie updated", movieService.updateMovie(id, request));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete movie")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Movie deleted"),
      @ApiResponse(responseCode = "404", description = "Movie not found")
  })
  public ResponseEntity<BaseResponse<Void>> deleteMovie(
      @Parameter(description = "Movie id") @PathVariable Long id) {
    movieService.deleteMovie(id);
    return ResponseUtils.ok("Movie deleted", null);
  }

}


