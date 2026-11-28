/**
 * MovieService.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.hsaalen.movieapp.dto.PersonDTO;
import de.hsaalen.movieapp.dto.ReviewRequestDTO;
import de.hsaalen.movieapp.dto.ReviewResponseDTO;
import de.hsaalen.movieapp.dto.TmdbReviewPageDTO;
import de.hsaalen.movieapp.model.Genre;
import de.hsaalen.movieapp.model.Movie;
import de.hsaalen.movieapp.model.MovieReview;
import de.hsaalen.movieapp.model.Users;
import de.hsaalen.movieapp.repository.MovieRepository;
import de.hsaalen.movieapp.repository.MovieReviewRepository;
import de.hsaalen.movieapp.repository.UserRepository;
import jakarta.validation.constraints.NotNull;
import reactor.core.publisher.Mono;

import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service responsible for managing movies and reviews.
 * Integrates with TMDB API for movie data and manages local reviews storage.
 */
@Service
@Validated
public class MovieService {

    private final ObjectMapper objectMapper;
    private final MovieRepository movieRepository;
    private final WebClient webClient;
    private final MovieReviewRepository movieReviewRepository;
    private final UserRepository userRepository;
    private final String tmdbUrlPrefix = "http://tmdb-integration-service:8001/api/";

    /**
     * Instantiates a new Movie service.
     *
     * @param objectMapper          the object mapper
     * @param movieRepository       the movie repository
     * @param webclient             the web client
     * @param movieReviewRepository the movie review repository
     * @param userRepository        the user repository
     */
    public MovieService(ObjectMapper objectMapper, MovieRepository movieRepository, WebClient webclient,
            MovieReviewRepository movieReviewRepository, UserRepository userRepository) {
        this.objectMapper = objectMapper;
        this.movieRepository = movieRepository;
        this.webClient = webclient;
        this.movieReviewRepository = movieReviewRepository;
        this.userRepository = userRepository;
    }

    /**
     * Helper method that encapsulates WebClient calls with proper error handling
     * 
     * @param url The URL to fetch data from
     * @return Mono<String> with the response body as string
     */
    private String useWebClient(String url) {
        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .switchIfEmpty(Mono.error(
                        new RuntimeException("Empty response from " + url)))
                .doOnError(error -> System.err.println("WebClient error for URL " + url + ": " + error.getMessage()))
                .onErrorMap(ex -> {
                    if (ex instanceof WebClientResponseException webEx) {
                        return new RuntimeException(
                                "Failed to fetch from " + url
                                        + " (HTTP " + webEx.getStatusCode().value() + "): "
                                        + webEx.getMessage(),
                                ex);
                    }

                    return new RuntimeException(
                            "Failed to fetch from " + url + ": " + ex.getMessage(), ex);
                })
                .block();
    }

    /**
     * Retrieves popular movies from TMDB API, saves/updates them in the local DB,
     * and merges with local reviews.
     *
     * @return List of movies with their reviews
     */
    @Transactional
    public List<Movie> getPopularMovies() {
        try {
            String url = tmdbUrlPrefix + "tmdb/movie/popular";
            String popularMoviesJson = useWebClient(url);
            JsonNode rootNode = objectMapper.readTree(popularMoviesJson);
            JsonNode resultsNode = rootNode.path("results");
            List<Movie> moviesFromTmdb = new ArrayList<>();
            if (resultsNode.isArray()) {
                for (JsonNode movieNode : resultsNode) {
                    Long tmdbId = movieNode.path("id").asLong();

                    // Try to get existing movie from database with reviews
                    Optional<Movie> existingMovie = movieRepository.findFirstByTmdbId(tmdbId);
                    if (existingMovie.isPresent()) {
                        // Update existing movie with fresh TMDB data but keep reviews
                        Movie movie = existingMovie.get();
                        movie.setPopularity(movieNode.path("popularity").asDouble());
                        movie.setVoteAverage(movieNode.path("vote_average").asDouble());
                        movie.setVoteCount(movieNode.path("vote_count").asInt());
                        // Update genres if needed
                        JsonNode genreIdsArray = movieNode.path("genre_ids");
                        if (genreIdsArray.isArray() && genreIdsArray.size() > 0) {
                            List<Genre> genres = new ArrayList<>();
                            for (JsonNode genreIdNode : genreIdsArray) {
                                long genreId = genreIdNode.asLong();
                                String genreName = getGenreNameById(genreId);
                                genres.add(new Genre(genreId, genreName));
                            }
                            movie.setGenres(genres);
                        }
                        moviesFromTmdb.add(movie);
                    } else {
                        // Create new movie for movies not in database
                        Movie movie = mapJsonNodeToMovie(movieNode);
                        moviesFromTmdb.add(movie);
                    }
                }
            }
            return moviesFromTmdb;
        } catch (IOException e) {
            System.err.println("Error parsing popular movies JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private Movie mapJsonNodeToMovie(JsonNode movieNode) {
        JsonNode genresArray = movieNode.path("genres");
        JsonNode genreIdsArray = movieNode.path("genre_ids");
        List<Genre> genres = new ArrayList<>();

        if (genresArray.isArray() && genresArray.size() > 0) {
            for (JsonNode genreNode : genresArray) {
                long genreId = genreNode.path("id").asLong();
                String genreName = genreNode.path("name").asText();
                genres.add(new Genre(genreId, genreName));
            }
        } else if (genreIdsArray.isArray() && genreIdsArray.size() > 0) {
            for (JsonNode genreIdNode : genreIdsArray) {
                long genreId = genreIdNode.asLong();
                String genreName = getGenreNameById(genreId);
                genres.add(new Genre(genreId, genreName));
            }
        }

        return new Movie(
                movieNode.path("id").asLong(),
                movieNode.path("title").asText(),
                movieNode.path("overview").asText(),
                movieNode.path("popularity").asDouble(),
                genres,
                movieNode.path("poster_path").asText(),
                movieNode.path("release_date").asText(),
                movieNode.path("vote_average").asDouble(),
                movieNode.path("vote_count").asInt(),
                LocalDateTime.now());
    }

    /**
     * Maps genre ID to genre name for common genres.
     * This is a fallback when only genre IDs are available.
     */
    private String getGenreNameById(long genreId) {
        return switch ((int) genreId) {
            case 28 -> "Action";
            case 12 -> "Adventure";
            case 16 -> "Animation";
            case 35 -> "Comedy";
            case 80 -> "Crime";
            case 99 -> "Documentary";
            case 18 -> "Drama";
            case 10751 -> "Family";
            case 14 -> "Fantasy";
            case 36 -> "History";
            case 27 -> "Horror";
            case 10402 -> "Music";
            case 9648 -> "Mystery";
            case 10749 -> "Romance";
            case 878 -> "Science Fiction";
            case 10770 -> "TV Movie";
            case 53 -> "Thriller";
            case 10752 -> "War";
            case 37 -> "Western";
            default -> "Unknown";
        };
    }

    /**
     * Retrieves a specific movie by its TMDB ID.
     * Fetches from local DB first, then from TMDB API if not found, saving it
     * locally.
     *
     * @param tmdbMovieId The TMDB ID of the movie to retrieve
     * @return Optional containing the movie if found, or empty if not found
     */
    @Transactional
    public Optional<Movie> getMovieByTmdbId(Long tmdbMovieId) {
        Optional<Movie> movieOptional = movieRepository.findFirstByTmdbId(tmdbMovieId);
        if (movieOptional.isPresent()) {
            Movie movie = movieOptional.get();
            try {
                // Try to access genres to check if they're loaded and not empty
                if (movie.getGenres() != null && !movie.getGenres().isEmpty()) {
                    return movieOptional;
                }
            } catch (Exception e) {
                // If we get a lazy initialization exception, continue to fetch fresh data
                System.out.println("Lazy initialization error for movie " + tmdbMovieId + ", fetching fresh data");
            }
        }

        try {
            String url = tmdbUrlPrefix + "tmdb/movie/" + tmdbMovieId;
            String movieDetailsJson = useWebClient(url);

            if (movieDetailsJson == null || movieDetailsJson.isEmpty()) {
                System.err.println("TMDB API returned empty response for movie ID: " + tmdbMovieId);
                return Optional.empty();
            }

            JsonNode movieNode = objectMapper.readTree(movieDetailsJson);
            Movie movieFromTmdb = mapJsonNodeToMovie(movieNode);

            // If we have an existing movie in the DB but without genres, update it
            if (movieOptional.isPresent()) {
                Movie existingMovie = movieOptional.get();
                existingMovie.setGenres(movieFromTmdb.getGenres());
                existingMovie.setPopularity(movieFromTmdb.getPopularity());
                // Update other fields that might have changed
                existingMovie.setOverview(movieFromTmdb.getOverview());
                existingMovie.setVoteAverage(movieFromTmdb.getVoteAverage());
                existingMovie.setVoteCount(movieFromTmdb.getVoteCount());
                movieRepository.save(existingMovie);
                return Optional.of(existingMovie);
            } else {
                // Save new movie to database for future use
                movieRepository.save(movieFromTmdb);
                return Optional.of(movieFromTmdb);
            }
        } catch (NumberFormatException e) {
            System.err.println(
                    "Invalid movie ID format provided (should be Long): " + tmdbMovieId + ". Error: " + e.getMessage());
            return Optional.empty();
        } catch (IOException e) {
            System.err.println("Error parsing movie details JSON for TMDB ID " + tmdbMovieId + ": " + e.getMessage());
            return Optional.empty();
        } catch (Exception e) {
            System.err.println(
                    "Error calling TMDB API or processing details for TMDB ID " + tmdbMovieId + ": " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    /**
     * Gets movie credits by id.
     *
     * @param movieId the movie id
     * @return the movie credits by id
     */
    public List<PersonDTO> getMovieCreditsById(String movieId) {
        try {
            String url = tmdbUrlPrefix + "tmdb/movie/" + movieId + "/credits";
            String movieJson = useWebClient(url);

            if (movieJson == null || movieJson.isEmpty()) {
                System.err.println("TMDB API returned empty response for movie ID: " + movieId);
                return new ArrayList<>();
            }

            JsonNode creditsNode = objectMapper.readTree(movieJson);
            JsonNode resultsNode = creditsNode.path("cast");

            List<PersonDTO> creditsFromTmdb = new ArrayList<>();
            if (resultsNode.isArray()) {
                for (JsonNode personNode : resultsNode) {
                    PersonDTO person = new PersonDTO(
                            personNode.path("id").asLong(),
                            personNode.path("name").asText(),
                            personNode.path("adult").asBoolean(),
                            personNode.path("profile_path").asText(),
                            personNode.path("popularity").asDouble(),
                            personNode.path("known_for_department").asText());
                    creditsFromTmdb.add(person);
                }
            }
            return creditsFromTmdb;
        } catch (Exception e) {
            System.err.println("Error: " + e);
            return new ArrayList<>();
        }
    }

    /**
     * Search movies list.
     *
     * @param query        the query
     * @param page         the page
     * @param includeAdult the include adult
     * @param language     the language
     * @param region       the region
     * @param year         the year
     * @return the list
     */
    @Transactional
    public List<Movie> searchMovies(String query, Integer page, Boolean includeAdult, String language, String region,
            Integer year) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(tmdbUrlPrefix + "tmdb/movie/search")
                    .queryParam("query", query)
                    .queryParamIfPresent("page", Optional.ofNullable(page))
                    .queryParamIfPresent("include_adult", Optional.ofNullable(includeAdult))
                    .queryParamIfPresent("language", Optional.ofNullable(language))
                    .queryParamIfPresent("region", Optional.ofNullable(region))
                    .queryParamIfPresent("year", Optional.ofNullable(year))
                    .build()
                    .toUriString();

            String movieJson = useWebClient(url);

            JsonNode rootNode = objectMapper.readTree(movieJson);
            JsonNode resultsNode = rootNode.path("results");

            return convertNodeToList(resultsNode);
        } catch (IOException e) {
            System.err.println("Error parsing popular movies JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Fetch tmdb reviews tmdb review page dto.
     *
     * @param movieId the movie id
     * @param page    the page
     * @return the tmdb review page dto
     */
    @Transactional
    public TmdbReviewPageDTO fetchTmdbReviews(String movieId, int page) {
        try {
            // Build URL with query parameter
            String url = UriComponentsBuilder.fromUriString(tmdbUrlPrefix + "tmdb/movie/" + movieId + "/review")
                    .queryParam("page", page)
                    .toUriString();
            String tmdbReviewPage = useWebClient(url);

            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(tmdbReviewPage, TmdbReviewPageDTO.class);
        } catch (Exception e) {
            return new TmdbReviewPageDTO();
        }
    }

    /**
     * Gets movie recommendations.
     *
     * @param movieId the movie id
     * @return the movie recommendations
     */
    @Transactional
    public List<Movie> getMovieRecommendations(String movieId) {
        String url = tmdbUrlPrefix + "tmdb/movie/" + movieId + "/recommendation";
        String movieJson = useWebClient(url);
        try {
            JsonNode rootNode = objectMapper.readTree(movieJson);
            JsonNode resultsNode = rootNode.path("results");
            return convertNodeToList(resultsNode);
        } catch (IOException e) {
            System.err.println("Error parsing movie recommendations JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Discover movie by genre id list.
     *
     * @param genreId the genre id
     * @return the list
     */
    @Transactional
    public List<Movie> discoverMovieByGenreId(String genreId) {
        String url = tmdbUrlPrefix + "tmdb/movie/genre/" + genreId;
        String movieJson = useWebClient(url);
        try {
            JsonNode rootNode = objectMapper.readTree(movieJson);
            JsonNode resultsNode = rootNode.path("results");
            return convertNodeToList(resultsNode);
        } catch (IOException e) {
            System.err.println("Error parsing movies by genre JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Add review review response dto.
     *
     * @param movieTmdbId   the movie tmdb id
     * @param reviewRequest the review request
     * @return the review response dto
     */
    @Transactional
    public ReviewResponseDTO addReview(Long movieTmdbId, ReviewRequestDTO reviewRequest) {
        System.out.println("Review Request: " + reviewRequest.getUsername() + " " + reviewRequest.getComment() + " "
                + reviewRequest.getRating());
        Optional<Movie> movie = movieRepository.findFirstByTmdbId(movieTmdbId);
        if (movie.isEmpty()) {
            Optional<Movie> fetchedMovie = getMovieByTmdbId(movieTmdbId);
            if (fetchedMovie.isPresent()) {
                movie = fetchedMovie;
                movieRepository.save(fetchedMovie.get());
            } else {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Movie not found with TMDB ID: " + movieTmdbId);
            }
        }

        Users user = userRepository.findByUsername(reviewRequest.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User not found: " + reviewRequest.getUsername()));

        MovieReview newMovieReview = new MovieReview();
        newMovieReview.setComment(reviewRequest.getComment());
        newMovieReview.setRating(reviewRequest.getRating());
        newMovieReview.setUser(user);
        newMovieReview.setMovie(movie.get());

        MovieReview savedReview = movieReviewRepository.save(newMovieReview);
        return ReviewResponseDTO.fromEntity(savedReview);
    }

    /**
     * Delete review boolean.
     *
     * @param reviewId              the review id
     * @param authenticatedUsername the authenticated username
     * @return the boolean
     */
    @Transactional
    public boolean deleteReview(Long reviewId, String authenticatedUsername) {
        Optional<MovieReview> reviewOpt = movieReviewRepository.findById(reviewId);

        if (reviewOpt.isEmpty()) {
            return false;
        }

        MovieReview review = reviewOpt.get();

        // Check if the authenticated user is the owner of the review
        if (!review.getUser().getUsername().equals(authenticatedUsername)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own reviews");
        }

        movieReviewRepository.deleteById(reviewId);
        return true;
    }

    /**
     * Updates an existing review
     *
     * @param reviewId              the review id
     * @param reviewRequest         the review request
     * @param authenticatedUsername the authenticated username
     * @return the review response dto
     */
    @Transactional
    public ReviewResponseDTO updateReview(Long reviewId, ReviewRequestDTO reviewRequest, String authenticatedUsername) {
        Optional<MovieReview> reviewOpt = movieReviewRepository.findById(reviewId);

        if (reviewOpt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found");
        }

        MovieReview existingReview = reviewOpt.get();

        // Check if the authenticated user is the owner of the review
        if (!existingReview.getUser().getUsername().equals(authenticatedUsername)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only edit your own reviews");
        }

        // Update the review fields
        existingReview.setComment(reviewRequest.getComment());
        existingReview.setRating(reviewRequest.getRating());
        existingReview.setUpdatedAt(LocalDateTime.now());

        MovieReview updatedReview = movieReviewRepository.save(existingReview);
        return ReviewResponseDTO.fromEntity(updatedReview);
    }

    /**
     * Get all reviews by a specific username
     *
     * @param username the username
     * @return the reviews by username
     */
    public List<MovieReview> getReviewsByUsername(String username) {
        return movieReviewRepository.findByUserUsername(username);
    }

    /**
     * Save.
     *
     * @param movie the movie
     * @return the movie
     */
    public Movie save(Movie movie) {
        return movieRepository.save(movie);
    }

    /**
     * Clean up duplicate movies with same TMDB ID, keeping only the latest one
     */
    @Transactional
    public void cleanupDuplicateMovies() {
        List<Movie> allMovies = movieRepository.findAllWithGenres();
        Map<Long, List<Movie>> moviesByTmdbId = allMovies.stream()
                .collect(Collectors.groupingBy((@NonNull Movie movie) -> movie.getTmdbId()));

        moviesByTmdbId.forEach((tmdbId, movies) -> {
            if (movies.size() > 1) {
                // Sort by ID and keep the first one (oldest), delete the rest
                movies.sort(Comparator.comparing((@NonNull Movie movie) -> movie.getId()));
                List<Movie> duplicates = movies.subList(1, movies.size());
                movieRepository.deleteAll(duplicates);
                System.out.println("Cleaned up " + duplicates.size() + " duplicate movies for TMDB ID: " + tmdbId);
            }
        });
    }

    /**
     * Gets top rated movies.
     *
     * @param page the page
     * @return the top rated movies
     */
    public List<Movie> getTopRatedMovies(Integer page) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(tmdbUrlPrefix + "tmdb/movie/top-rated")
                    .queryParamIfPresent("page", Optional.ofNullable(page))
                    .build()
                    .toUriString();
            return fetchAndConvertMovieList(url);
        } catch (IOException e) {
            System.err.println("Error parsing top rated movies JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Gets now playing movies.
     *
     * @param page the page
     * @return the now playing movies
     */
    public List<Movie> getNowPlayingMovies(Integer page) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(tmdbUrlPrefix + "tmdb/movie/now-playing")
                    .queryParamIfPresent("page", Optional.ofNullable(page))
                    .build()
                    .toUriString();
            return fetchAndConvertMovieList(url);
        } catch (IOException e) {
            System.err.println("Error parsing now playing movies JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Gets upcoming movies.
     *
     * @param page the page
     * @return the upcoming movies
     */
    public List<Movie> getUpcomingMovies(Integer page) {
        try {
            String url = UriComponentsBuilder
                    .fromUriString(tmdbUrlPrefix + "tmdb/movie/upcoming")
                    .queryParamIfPresent("page", Optional.ofNullable(page))
                    .build()
                    .toUriString();
            return fetchAndConvertMovieList(url);
        } catch (IOException e) {
            System.err.println("Error parsing upcoming movies JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @NotNull
    private List<Movie> fetchAndConvertMovieList(String url) throws JsonProcessingException {
        String movieDetailsJson = useWebClient(url);
        JsonNode rootNode = objectMapper.readTree(movieDetailsJson);
        JsonNode resultsNode = rootNode.path("results");
        return convertNodeToList(resultsNode);
    }

    @NotNull
    private List<Movie> convertNodeToList(JsonNode resultsNode) {
        List<Movie> moviesFromTmdb = new ArrayList<>();
        if (resultsNode.isArray()) {
            for (JsonNode movieNode : resultsNode) {
                JsonNode genresArray = movieNode.path("genres");
                JsonNode genreIdsArray = movieNode.path("genre_ids");
                List<Genre> genres = new ArrayList<>();

                if (genresArray.isArray() && genresArray.size() > 0) {
                    for (JsonNode genreNode : genresArray) {
                        long genreId = genreNode.path("id").asLong();
                        String genreName = genreNode.path("name").asText();
                        genres.add(new Genre(genreId, genreName));
                    }
                } else if (genreIdsArray.isArray() && genreIdsArray.size() > 0) {
                    for (JsonNode genreIdNode : genreIdsArray) {
                        long genreId = genreIdNode.asLong();
                        String genreName = getGenreNameById(genreId);
                        genres.add(new Genre(genreId, genreName));
                    }
                }

                Movie movie = new Movie(
                        movieNode.path("id").asLong(),
                        movieNode.path("title").asText(),
                        movieNode.path("overview").asText(),
                        movieNode.path("popularity").asDouble(),
                        genres,
                        movieNode.path("poster_path").asText(),
                        movieNode.path("release_date").asText(),
                        movieNode.path("vote_average").asDouble(),
                        movieNode.path("vote_count").asInt(),
                        LocalDateTime.now());
                moviesFromTmdb.add(movie);
            }
        }
        return moviesFromTmdb;
    }

    /**
     * Gets person movie credits.
     *
     * @param personId the person id
     * @return the person movie credits
     */
    public List<Movie> getPersonMovieCredits(Long personId) {
        try {
            String url = tmdbUrlPrefix + "tmdb/person/" + personId + "/movie-credits";
            String popularMoviesJson = useWebClient(url);
            JsonNode rootNode = objectMapper.readTree(popularMoviesJson);
            JsonNode resultsNode = rootNode.path("cast");
            List<Movie> moviesFromTmdb = new ArrayList<>();
            if (resultsNode.isArray()) {
                for (JsonNode movieNode : resultsNode) {
                    Long tmdbId = movieNode.path("id").asLong();

                    // Try to get existing movie from database with reviews
                    Optional<Movie> existingMovie = movieRepository.findFirstByTmdbId(tmdbId);
                    if (existingMovie.isPresent()) {
                        // Update existing movie with fresh TMDB data but keep reviews
                        Movie movie = existingMovie.get();
                        movie.setPopularity(movieNode.path("popularity").asDouble());
                        movie.setVoteAverage(movieNode.path("vote_average").asDouble());
                        movie.setVoteCount(movieNode.path("vote_count").asInt());
                        // Update genres if needed
                        JsonNode genreIdsArray = movieNode.path("genre_ids");
                        if (genreIdsArray.isArray() && genreIdsArray.size() > 0) {
                            List<Genre> genres = new ArrayList<>();
                            for (JsonNode genreIdNode : genreIdsArray) {
                                long genreId = genreIdNode.asLong();
                                String genreName = getGenreNameById(genreId);
                                genres.add(new Genre(genreId, genreName));
                            }
                            movie.setGenres(genres);
                        }
                        moviesFromTmdb.add(movie);
                    } else {
                        // Create new movie for movies not in database
                        Movie movie = mapJsonNodeToMovie(movieNode);
                        moviesFromTmdb.add(movie);
                    }
                }
            }
            return moviesFromTmdb;
        } catch (IOException e) {
            System.err.println("Error parsing person movie credits JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}