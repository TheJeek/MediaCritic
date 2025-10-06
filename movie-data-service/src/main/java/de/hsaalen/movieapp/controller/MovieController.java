/**
 * MovieController.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.controller;

import de.hsaalen.movieapp.dto.*;
import de.hsaalen.movieapp.model.Movie;
import de.hsaalen.movieapp.service.MovieService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * REST controller for handling movie-related endpoints.
 * Provides endpoints for retrieving movie information and managing reviews.
 */
@RestController
@RequestMapping("/api/movie")
public class MovieController {

    private static final Logger logger = LoggerFactory.getLogger(MovieController.class);
    private final MovieService movieService;

    /**
     * Constructs a MovieController with the required MovieService.
     *
     * @param movieService The service to handle movie business logic
     */
    @Autowired
    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    /**
     * Retrieves a list of all movies.
     *
     * @return ResponseEntity containing a list of all movies
     */
    @GetMapping("/popular")
    public ResponseEntity<List<MovieResponseDTO>> getPopularMovies() {
        try {
            //Fetching popular movies with TMDB reviews for better rating calculation
            List<Movie> movies = movieService.getPopularMovies();
            List<MovieResponseDTO> movieDTOs = movies.stream()
                    .map(movie -> MovieResponseDTO.fromEntity(movie))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(movieDTOs);
        } catch (Exception e) {
            logger.error("Error retrieving all movies", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets movie recommendations.
     *
     * @param movieId the movie id
     * @return the movie recommendations
     */
    @GetMapping("/{movieId}/recommendation")
    public ResponseEntity<List<MovieResponseDTO>> getMovieRecommendations(@PathVariable String movieId) {
        try {
            List<Movie> movies = movieService.getMovieRecommendations(movieId);
            List<MovieResponseDTO> movieDTOs = movies.stream()
                    .map(MovieResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(movieDTOs);
        } catch (Exception e) {
            logger.error("Error retrieving movie recommendations", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves a specific movie by its ID in the local database, does not contain tmdb reviews.
     *
     * @param movieId The ID of the movie to retrieve
     * @return ResponseEntity containing the movie if found, or not found status
     */
    @GetMapping("/{movieId}")
    public ResponseEntity<MovieResponseDTO> getMovieById(@PathVariable String movieId) {
        try {
            Long tmdbId = parseMovieId(movieId);
            Optional<Movie> movieOptional = movieService.getMovieByTmdbId(tmdbId);

            return movieOptional
                    .map(MovieResponseDTO::fromEntity)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (NumberFormatException e) {
            logger.warn("Invalid movie ID format: {}", movieId);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving movie with ID: {}", movieId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves a specific movie by its ID, contains both custom and tmdb reviews.
     *
     * @param movieId The ID of the movie to retrieve
     * @param page    The page number for TMDB reviews
     * @return ResponseEntity containing the movie if found, or not found status
     */
    @GetMapping("/{movieId}/review")
    public ResponseEntity<MovieWithTmdbReviewsDTO> getMovieByIdWithReviews(
            @PathVariable String movieId,
            @RequestParam(defaultValue = "1") int page) {
        try {
            Long tmdbId = parseMovieId(movieId);
            Optional<Movie> movieOptional = movieService.getMovieByTmdbId(tmdbId);

            if (movieOptional.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            MovieResponseDTO movieDto = MovieResponseDTO.fromEntity(movieOptional.get());
            TmdbReviewPageDTO reviewPage = movieService.fetchTmdbReviews(movieId, page);

            if (reviewPage.getResults().isEmpty() && page > reviewPage.getTotalPages()) {
                logger.warn("Page number {} exceeds TMDB total pages {} for movie {}", page, reviewPage.getTotalPages(), movieId);
            }

            MovieWithTmdbReviewsDTO response = new MovieWithTmdbReviewsDTO(
                    movieDto,
                    reviewPage.getResults(),
                    reviewPage.getPage(),
                    reviewPage.getTotalPages()
            );
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            logger.warn("Invalid movie ID format: {}", movieId);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving movie with reviews for ID: {}", movieId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves movies fitting the search query.
     *
     * @param query        The search query string
     * @param page         the page
     * @param includeAdult the include adult
     * @param language     the language
     * @param region       the region
     * @param year         the year
     * @return ResponseEntity containing a list movies matching the query string from the TMDB API
     */
    @GetMapping("/search")
    public ResponseEntity<List<MovieResponseDTO>> searchMovies(
            @RequestParam String query,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Boolean includeAdult,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) Integer year) {
        try {
            if (query == null || query.trim().isEmpty()) {
                logger.warn("Empty search query provided");
                return ResponseEntity.badRequest().build();
            }

            List<MovieResponseDTO> searchResults = movieService.searchMovies(query.trim(), page, includeAdult, language, region, year)
                    .stream()
                    .map(MovieResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(searchResults);
        } catch (Exception e) {
            logger.error("Error searching movies with query: {}", query, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets top rated movies.
     *
     * @param page the page
     * @return the top rated movies
     */
    @GetMapping("/top-rated")
    public ResponseEntity<List<MovieResponseDTO>> getTopRatedMovies(
            @RequestParam(required = false) Integer page
    ) {
        try {
            List<MovieResponseDTO> searchResults = movieService.getTopRatedMovies(page)
                    .stream()
                    .map(MovieResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(searchResults);
        } catch (Exception e) {
            logger.error("Error fetching top rated movies", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets now playing movies.
     *
     * @param page the page
     * @return the now playing movies
     */
    @GetMapping("/now-playing")
    public ResponseEntity<List<MovieResponseDTO>> getNowPlayingMovies(
            @RequestParam(required = false) Integer page
    ) {
        try {
            List<MovieResponseDTO> searchResults = movieService.getNowPlayingMovies(page)
                    .stream()
                    .map(MovieResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(searchResults);
        } catch (Exception e) {
            logger.error("Error fetching now playing movies", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets upcoming movies.
     *
     * @param page the page
     * @return the upcoming movies
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<MovieResponseDTO>> getUpcomingMovies(
            @RequestParam(required = false) Integer page
    ) {
        try {
            List<MovieResponseDTO> searchResults = movieService.getUpcomingMovies(page)
                    .stream()
                    .map(MovieResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(searchResults);
        } catch (Exception e) {
            logger.error("Error fetching upcoming movies", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Discover movie by genre id response entity.
     *
     * @param genreId the genre id
     * @return the response entity
     */
    @GetMapping("/genre/{genreId}")
    public ResponseEntity<List<MovieResponseDTO>> discoverMovieByGenreId(@PathVariable String genreId) {
        try {
            List<MovieResponseDTO> discoveredMovies = movieService.discoverMovieByGenreId(genreId)
                    .stream()
                    .map(MovieResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(discoveredMovies);
        } catch (Exception e) {
            logger.error("Error discovering movies for genreId: {}", genreId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Cleanup duplicate movies response entity.
     *
     * @return the response entity
     */
    @PostMapping("/cleanup-duplicates")
    public ResponseEntity<String> cleanupDuplicateMovies() {
        try {
            movieService.cleanupDuplicateMovies();
            return ResponseEntity.ok("Duplicate movies cleaned up successfully");
        } catch (Exception e) {
            logger.error("Error cleaning up duplicate movies", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error cleaning up duplicates");
        }
    }

    /**
     * Adds a review to a specific movie.
     * Uses JWT authentication to get the username.
     *
     * @param movieId       The ID of the movie to review
     * @param reviewRequest The review data
     * @return ResponseEntity containing the created review
     */
    @PostMapping("/{movieId}/review")
    public ResponseEntity<ReviewResponseDTO> addReview(
            @PathVariable String movieId,
            @RequestBody ReviewRequestDTO reviewRequest) {
        try {
            Long movieTmdbId = parseMovieId(movieId);
            String authenticatedUsername = getAuthenticatedUsername();

            // Override username from JWT token for security
            reviewRequest.setUsername(authenticatedUsername);

            ReviewResponseDTO newReviewDto = movieService.addReview(movieTmdbId, reviewRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(newReviewDto);
        } catch (NumberFormatException e) {
            logger.warn("Invalid movie ID format for adding review: {}", movieId);
            return ResponseEntity.badRequest().build();
        } catch (ResponseStatusException e) {
            logger.warn("Service error adding review for movie {}: {}", movieId, e.getReason());
            return ResponseEntity.status(e.getStatusCode()).build();
        } catch (Exception e) {
            logger.error("Unexpected error adding review for movie: {}", movieId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Deletes a review by its ID.
     * Only the review author can delete their review.
     *
     * @param reviewId The ID of the review to delete
     * @return ResponseEntity with no content if successful, or not found status
     */
    @DeleteMapping("/review/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable String reviewId) {
        try {
            Long revId = parseReviewId(reviewId);
            String authenticatedUsername = getAuthenticatedUsername();

            boolean deleted = movieService.deleteReview(revId, authenticatedUsername);
            if (deleted) {
                return ResponseEntity.noContent().build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid review ID format for deletion: {}", reviewId);
            return ResponseEntity.badRequest().build();
        } catch (ResponseStatusException e) {
            logger.warn("Service error deleting review {}: {}", reviewId, e.getReason());
            return ResponseEntity.status(e.getStatusCode()).build();
        } catch (Exception e) {
            logger.error("Unexpected error deleting review: {}", reviewId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Updates an existing review.
     * Only the review author can update their review.
     *
     * @param reviewId      The ID of the review to update
     * @param reviewRequest The updated review data
     * @return ResponseEntity containing the updated review
     */
    @PutMapping("/review/{reviewId}")
    public ResponseEntity<ReviewResponseDTO> updateReview(
            @PathVariable String reviewId,
            @RequestBody ReviewRequestDTO reviewRequest) {
        try {
            Long revId = parseReviewId(reviewId);
            String authenticatedUsername = getAuthenticatedUsername();

            ReviewResponseDTO updatedReview = movieService.updateReview(revId, reviewRequest, authenticatedUsername);
            return ResponseEntity.ok(updatedReview);
        } catch (NumberFormatException e) {
            logger.warn("Invalid review ID format for update: {}", reviewId);
            return ResponseEntity.badRequest().build();
        } catch (ResponseStatusException e) {
            logger.warn("Service error updating review {}: {}", reviewId, e.getReason());
            return ResponseEntity.status(e.getStatusCode()).build();
        } catch (Exception e) {
            logger.error("Unexpected error updating review: {}", reviewId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Helper methods for better code reusability and readability

    /**
     * Parses movie ID string to Long with proper error handling.
     *
     * @param movieId The movie ID string
     * @return Parsed Long value
     * @throws NumberFormatException if the string cannot be parsed
     */
    private Long parseMovieId(String movieId) throws NumberFormatException {
        return Long.parseLong(movieId);
    }

    /**
     * Parses review ID string to Long with proper error handling.
     *
     * @param reviewId The review ID string
     * @return Parsed Long value
     * @throws NumberFormatException if the string cannot be parsed
     */
    private Long parseReviewId(String reviewId) throws NumberFormatException {
        return Long.parseLong(reviewId);
    }

    /**
     * Gets the authenticated username from the security context.
     *
     * @return The authenticated username
     * @throws IllegalStateException if no authentication is found
     */
    private String getAuthenticatedUsername() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if (username == null || username.equals("anonymousUser")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return username;
    }
}