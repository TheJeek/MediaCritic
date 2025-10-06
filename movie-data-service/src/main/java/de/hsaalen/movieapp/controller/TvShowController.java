/**
 * TvShowController.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.controller;

import de.hsaalen.movieapp.dto.*;
import de.hsaalen.movieapp.model.TvShow;
import de.hsaalen.movieapp.service.TvShowService;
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
 * REST controller for handling TvShow-related endpoints.
 * Provides endpoints for retrieving TvShow information and managing reviews.
 */
@RestController
@RequestMapping("/api/tv")
public class TvShowController {

    private static final Logger logger = LoggerFactory.getLogger(TvShowController.class);
    private final TvShowService tvShowService;

    /**
     * Constructs a TvShowController with the required TvShowService.
     *
     * @param tvShowService The service to handle TvShow business logic
     */
    @Autowired
    public TvShowController(TvShowService tvShowService) {
        this.tvShowService = tvShowService;
    }

    /**
     * Gets popular tv shows.
     *
     * @return the popular tv shows
     */
    @GetMapping("/popular")
    public ResponseEntity<List<TvShowResponseDTO>> getPopularTvShows() {
        try {
            List<TvShow> popularTvShows = tvShowService.getPopularTvShows();
            List<TvShowResponseDTO> tvShowDTOs = popularTvShows.stream()
                    .map(tvShow -> TvShowResponseDTO.fromEntity(tvShow))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tvShowDTOs);
        } catch (Exception e) {
            logger.error("Error retrieving popular tv shows", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets tv show by id with reviews.
     *
     * @param tvShowId the tv show id
     * @param page     the page
     * @return the tv show by id with reviews
     */
    @GetMapping("/{tvShowId}/review")
    public ResponseEntity<TvShowWithTmdbReviewsDTO> getTvShowByIdWithReviews(
            @PathVariable String tvShowId,
            @RequestParam(defaultValue = "1") int page) {
        try {
            Long tmdbId = parseTvShowId(tvShowId);
            Optional<TvShow> tvShowOptional = tvShowService.getTvShowByTmdbId(tmdbId);

            if (tvShowOptional.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            TvShowResponseDTO tvShowDto = TvShowResponseDTO.fromEntity(tvShowOptional.get());
            TmdbReviewPageDTO reviewPage = tvShowService.fetchTmdbReviews(tvShowId, page);

            if (reviewPage.getResults().isEmpty() && page > reviewPage.getTotalPages()) {
                logger.warn("Page number {} exceeds TMDB total pages {} for TvShow {}", page, reviewPage.getTotalPages(), tvShowId);
            }

            TvShowWithTmdbReviewsDTO response = new TvShowWithTmdbReviewsDTO(
                    tvShowDto,
                    reviewPage.getResults(),
                    reviewPage.getPage(),
                    reviewPage.getTotalPages()
            );
            return ResponseEntity.ok(response);
        } catch (NumberFormatException e) {
            logger.warn("Invalid TvShow ID format: {}", tvShowId);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            logger.error("Error retrieving TvShow with reviews for ID: {}", tvShowId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets tv show recommendations.
     *
     * @param tvShowId the tv show id
     * @return the tv show recommendations
     */
    @GetMapping("/{tvShowId}/recommendation")
    public ResponseEntity<List<TvShowResponseDTO>> getTvShowRecommendations(@PathVariable String tvShowId) {
        try {
            List<TvShow> recommendedTvShows = tvShowService.getTvRecommendations(tvShowId);
            List<TvShowResponseDTO> tvShowDTOs = recommendedTvShows.stream()
                    .map(TvShowResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tvShowDTOs);
        } catch (Exception e) {
            logger.error("Error retrieving tv show recommendations", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Discover tv show by genre id response entity.
     *
     * @param genreId the genre id
     * @return the response entity
     */
    @GetMapping("/genre/{genreId}")
    public ResponseEntity<List<TvShowResponseDTO>> discoverTvShowByGenreId(@PathVariable String genreId) {
        try {
            List<TvShow> discoveredTvShows = tvShowService.discoverTvShowsByGenreId(genreId);
            List<TvShowResponseDTO> tvShowDTOs = discoveredTvShows.stream()
                    .map(TvShowResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tvShowDTOs);
        } catch (Exception e) {
            logger.error("Error discovering tv shows for genreId: {}", genreId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Search tv shows response entity.
     *
     * @param query            the query
     * @param page             the page
     * @param language         the language
     * @param firstAirDateYear the first air date year
     * @return the response entity
     */
    @GetMapping("/search")
    public ResponseEntity<List<TvShowResponseDTO>> searchTvShows(
            @RequestParam String query,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String firstAirDateYear) {
        try {
            if (query == null || query.trim().isEmpty()) {
                logger.warn("Empty search query provided");
                return ResponseEntity.badRequest().build();
            }

            List<TvShow> searchResults = tvShowService.searchTvShows(query.trim(), page, language, firstAirDateYear);
            List<TvShowResponseDTO> tvShowDTOs = searchResults.stream()
                    .map(TvShowResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tvShowDTOs);
        } catch (Exception e) {
            logger.error("Error searching TvShows with query: {}", query, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets top rated tv shows.
     *
     * @param page the page
     * @return the top rated tv shows
     */
    @GetMapping("/top-rated")
    public ResponseEntity<List<TvShowResponseDTO>> getTopRatedTvShows(
            @RequestParam(required = false) Integer page
    ) {
        try {
            List<TvShow> searchResults = tvShowService.getTopRatedTvShows(page);
            List<TvShowResponseDTO> tvShowDTOs = searchResults.stream()
                    .map(TvShowResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tvShowDTOs);
        } catch (Exception e) {
            logger.error("Error fetching top rated tv shows", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets now playing tv shows.
     *
     * @param page the page
     * @return the now playing tv shows
     */
    @GetMapping("/now-playing")
    public ResponseEntity<List<TvShowResponseDTO>> getNowPlayingTvShows(
            @RequestParam(required = false) Integer page
    ) {
        try {
            List<TvShow> searchResults = tvShowService.getNowPlayingTvShows(page);
            List<TvShowResponseDTO> tvShowDTOs = searchResults.stream()
                    .map(TvShowResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tvShowDTOs);
        } catch (Exception e) {
            logger.error("Error fetching now playing tv shows", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets upcoming tv shows.
     *
     * @param page the page
     * @return the upcoming tv shows
     */
    @GetMapping("/upcoming")
    public ResponseEntity<List<TvShowResponseDTO>> getUpcomingTvShows(
            @RequestParam(required = false) Integer page
    ) {
        try {
            List<TvShow> searchResults = tvShowService.getUpcomingTvShows(page);
            List<TvShowResponseDTO> tvShowDTOs = searchResults.stream()
                    .map(TvShowResponseDTO::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tvShowDTOs);
        } catch (Exception e) {
            logger.error("Error fetching upcoming tv shows", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Adds a review to a specific TvShow.
     * Uses JWT authentication to get the username.
     *
     * @param tvShowId      The ID of the TvShow to review
     * @param reviewRequest The review data
     * @return ResponseEntity containing the created review
     */
    @PostMapping("/{tvShowId}/review")
    public ResponseEntity<ReviewResponseDTO> addReview(
            @PathVariable String tvShowId,
            @RequestBody ReviewRequestDTO reviewRequest) {
        try {
            Long tvShowTmdbId = parseTvShowId(tvShowId);
            String authenticatedUsername = getAuthenticatedUsername();

            // Override username from JWT token for security
            reviewRequest.setUsername(authenticatedUsername);

            ReviewResponseDTO newReviewDto = tvShowService.addReview(tvShowTmdbId, reviewRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(newReviewDto);
        } catch (NumberFormatException e) {
            logger.warn("Invalid TvShow ID format for adding review: {}", tvShowId);
            return ResponseEntity.badRequest().build();
        } catch (ResponseStatusException e) {
            logger.warn("Service error adding review for TvShow {}: {}", tvShowId, e.getReason());
            return ResponseEntity.status(e.getStatusCode()).build();
        } catch (Exception e) {
            logger.error("Unexpected error adding review for TvShow: {}", tvShowId, e);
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

            boolean deleted = tvShowService.deleteReview(revId, authenticatedUsername);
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

            ReviewResponseDTO updatedReview = tvShowService.updateReview(revId, reviewRequest, authenticatedUsername);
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
     * Parses TvShow ID string to Long with proper error handling.
     *
     * @param tvShowId The TvShow ID string
     * @return Parsed Long value
     * @throws NumberFormatException if the string cannot be parsed
     */
    private Long parseTvShowId(String tvShowId) throws NumberFormatException {
        return Long.parseLong(tvShowId);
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
