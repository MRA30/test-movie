package com.mra.exercise.testmovie.movie;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mra.exercise.testmovie.model.dto.response.BaseResponse;
import com.mra.exercise.testmovie.model.dto.request.MovieRequest;
import com.mra.exercise.testmovie.model.dto.response.MovieResponse;
import com.mra.exercise.testmovie.model.dto.response.MovieResponse.GenreResponse;
import com.mra.exercise.testmovie.repository.GenreRepository;
import com.mra.exercise.testmovie.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MovieControllerIntegrationTests {

  @LocalServerPort
  private int port;

  private final ObjectMapper objectMapper = new ObjectMapper();

  @Autowired
  private MovieRepository movieRepository;

  @Autowired
  private GenreRepository genreRepository;

  private final RestTemplate restTemplate = new RestTemplate();

  @BeforeEach
  void cleanDatabase() {
    movieRepository.deleteAll();
    genreRepository.saveAll(genreRepository.findAll().stream()
        .peek(genre -> genre.setActive(true))
        .toList());
  }

  @Test
  void listEndpointsAcceptTrailingSlash() throws Exception {
    ResponseEntity<String> moviesResponse = restTemplate.getForEntity(url("/api/movies/"), String.class);
    assertThat(moviesResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

    BaseResponse<List<MovieResponse>> moviesEnvelope = readResponse(moviesResponse.getBody(), new TypeReference<>() {});
    assertThat(moviesEnvelope.isSuccess()).isTrue();

    ResponseEntity<String> genresResponse = restTemplate.getForEntity(url("/api/genres/"), String.class);
    assertThat(genresResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

    BaseResponse<List<GenreResponse>> genresEnvelope = readResponse(genresResponse.getBody(), new TypeReference<>() {});
    assertThat(genresEnvelope.isSuccess()).isTrue();
  }

  @Test
  void createSearchUpdateAndDeleteMovie() throws Exception {
    List<GenreResponse> genres = loadGenres();
    Long actionId = genreId(genres, "ACTION");
    Long sciFiId = genreId(genres, "SCI_FI");

    MovieRequest createRequest = new MovieRequest(
        "Power Ranger",
        "Dean Israelite",
        "Teen heroes unite to save the world.",
        Set.of(actionId, sciFiId));

    ResponseEntity<String> createResponse = restTemplate.exchange(
        url("/api/movies"),
        HttpMethod.POST,
        jsonEntity(createRequest),
        String.class);

    assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

    BaseResponse<MovieResponse> createdEnvelope = readResponse(createResponse.getBody(), new TypeReference<>() {});
    assertThat(createdEnvelope.isSuccess()).isTrue();
    MovieResponse createdMovie = createdEnvelope.getData();
    assertThat(createdMovie.getId()).isNotNull();

    ResponseEntity<String> searchResponse = restTemplate.getForEntity(url("/api/movies?title=power"), String.class);
    assertThat(searchResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

    BaseResponse<List<MovieResponse>> searchEnvelope = readResponse(searchResponse.getBody(), new TypeReference<>() {});
    assertThat(searchEnvelope.isSuccess()).isTrue();
    List<MovieResponse> searchResults = searchEnvelope.getData();
    assertThat(searchResults).hasSize(1);
    assertThat(searchResults.getFirst().getId()).isEqualTo(createdMovie.getId());

    MovieRequest updateRequest = new MovieRequest(
        "Power Rangers",
        "Dean Israelite",
        "Updated summary",
        Set.of(actionId));

    ResponseEntity<String> updateResponse = restTemplate.exchange(
        url("/api/movies/" + createdMovie.getId()),
        HttpMethod.PUT,
        jsonEntity(updateRequest),
        String.class);

    assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    BaseResponse<MovieResponse> updatedEnvelope = readResponse(updateResponse.getBody(), new TypeReference<>() {});
    assertThat(updatedEnvelope.isSuccess()).isTrue();
    MovieResponse updatedMovie = updatedEnvelope.getData();
    assertThat(updatedMovie.getTitle()).isEqualTo("Power Rangers");
    assertThat(updatedMovie.getGenres()).extracting(GenreResponse::getCode).containsExactly("ACTION");

    ResponseEntity<Void> deleteResponse = restTemplate.exchange(
        url("/api/movies/" + createdMovie.getId()),
        HttpMethod.DELETE,
        HttpEntity.EMPTY,
        Void.class);

    assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(movieRepository.count()).isZero();

    try {
      restTemplate.getForEntity(url("/api/movies/" + createdMovie.getId()), String.class);
    } catch (HttpClientErrorException.NotFound exception) {
      BaseResponse<Void> notFoundEnvelope = readResponse(exception.getResponseBodyAsString(), new TypeReference<>() {});
      assertThat(notFoundEnvelope.isSuccess()).isFalse();
      assertThat(notFoundEnvelope.getMessage()).contains("not found");
      return;
    }

    throw new AssertionError("Expected 404 after deleting the movie");
  }

  @Test
  void toggleGenreStatusAndRejectInactiveGenresInMovies() throws Exception {
    List<GenreResponse> genres = loadGenres();
    Long actionId = genreId(genres, "ACTION");
    try {
      ResponseEntity<String> deactivateResponse = restTemplate.exchange(
          url("/api/genres/" + actionId + "/toggle"),
          HttpMethod.POST,
          HttpEntity.EMPTY,
          String.class);

      assertThat(deactivateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

      BaseResponse<GenreResponse> deactivateEnvelope = readResponse(deactivateResponse.getBody(), new TypeReference<>() {});
      assertThat(deactivateEnvelope.isSuccess()).isTrue();
      assertThat(deactivateEnvelope.getData().isActive()).isFalse();

      List<GenreResponse> activeGenres = loadGenres();
      assertThat(activeGenres).extracting(GenreResponse::getCode).doesNotContain("ACTION");

      MovieRequest invalidRequest = new MovieRequest(
          "Action Test",
          "Director",
          "Summary",
          Set.of(actionId));

      try {
        restTemplate.exchange(url("/api/movies"), HttpMethod.POST, jsonEntity(invalidRequest), String.class);
      } catch (HttpClientErrorException.BadRequest exception) {
        BaseResponse<Void> errorEnvelope = readResponse(exception.getResponseBodyAsString(), new TypeReference<>() {});
        assertThat(errorEnvelope.isSuccess()).isFalse();
        assertThat(errorEnvelope.getMessage()).contains("inactive genre ids");
        return;
      }

      throw new AssertionError("Expected 400 when using an inactive genre");
    } finally {
      List<GenreResponse> refreshedGenres = loadGenres();
      if (refreshedGenres.stream().noneMatch(genre -> "ACTION".equals(genre.getCode()))) {
        restTemplate.exchange(
            url("/api/genres/" + actionId + "/toggle"),
            HttpMethod.POST,
            HttpEntity.EMPTY,
            String.class);
      }
    }
  }

  @Test
  void rejectsSummaryLongerThan100Characters() throws Exception {
    Long animationId = genreId(loadGenres(), "ANIMATION");
    String longSummary = "x".repeat(101);
    MovieRequest invalidRequest = new MovieRequest(
        "Frozen",
        "Chris Buck",
        longSummary,
        Set.of(animationId));

    try {
      restTemplate.exchange(url("/api/movies"), HttpMethod.POST, jsonEntity(invalidRequest), String.class);
    } catch (HttpClientErrorException.BadRequest exception) {
      BaseResponse<Void> errorEnvelope = readResponse(exception.getResponseBodyAsString(), new TypeReference<>() {});
      assertThat(errorEnvelope.isSuccess()).isFalse();
      assertThat(errorEnvelope.getMessage()).contains("Summary must be at most 100 characters");
      assertThat(errorEnvelope.getErrors()).containsKey("summary");
      return;
    }

    throw new AssertionError("Expected 400 for an oversized summary");
  }

  private String url(String path) {
    return "http://localhost:" + port + path;
  }

  private HttpEntity<String> jsonEntity(Object payload) throws Exception {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    return new HttpEntity<>(objectMapper.writeValueAsString(payload), headers);
  }

  private List<GenreResponse> loadGenres() throws Exception {
    ResponseEntity<String> response = restTemplate.getForEntity(url("/api/genres"), String.class);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    BaseResponse<List<GenreResponse>> envelope = readResponse(response.getBody(), new TypeReference<>() {});
    assertThat(envelope.isSuccess()).isTrue();
    assertThat(envelope.getData()).allMatch(GenreResponse::isActive);
    return envelope.getData();
  }

  private Long genreId(List<GenreResponse> genres, String code) {
    return genres.stream()
        .filter(genre -> code.equals(genre.getCode()))
        .findFirst()
        .orElseThrow(() -> new AssertionError("Missing genre: " + code))
        .getId();
  }

  private <T> T readResponse(String body, TypeReference<T> typeReference) throws Exception {
    return objectMapper.readValue(body, typeReference);
  }
}




