/**
 * ReviewResponseDTO.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import java.time.LocalDateTime;

/**
 * The type Review response dto.
 */
public class ReviewResponseDTO {
    private Long id;
    private String comment;
    private Integer rating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String username; // Denormalized for frontend convenience
    private Long movieId; // Internal DB ID of the movie
    private Long movieTmdbId; // TMDB ID of the movie

    // Constructor, Getters, and Setters

    /**
     * Instantiates a new Review response dto.
     */
    public ReviewResponseDTO() {
    }

    /**
     * Instantiates a new Review response dto.
     *
     * @param id          the id
     * @param comment     the comment
     * @param rating      the rating
     * @param createdAt   the created at
     * @param updatedAt   the updated at
     * @param username    the username
     * @param movieId     the movie id
     * @param movieTmdbId the movie tmdb id
     */
    public ReviewResponseDTO(Long id, String comment, Integer rating,
                             LocalDateTime createdAt, LocalDateTime updatedAt,
                             String username, Long movieId, Long movieTmdbId) {
        this.id = id;
        this.comment = comment;
        this.rating = rating;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.username = username;
        this.movieId = movieId;
        this.movieTmdbId = movieTmdbId;
    }

    /**
     * From entity review response dto.
     *
     * @param review the review
     * @return the review response dto
     */
// Static factory method from MovieReview entity (recommended)
    public static ReviewResponseDTO fromEntity(de.hsaalen.movieapp.model.MovieReview review) {
        return new ReviewResponseDTO(
                review.getId(),
                review.getComment(),
                review.getRating(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                review.getUser() != null ? review.getUser().getUsername() : null, // Handle null user defensively
                review.getMovie() != null ? review.getMovie().getId() : null, // Handle null movie defensively
                review.getMovie() != null ? review.getMovie().getTmdbId() : null // Handle null movie defensively
        );
    }

    /**
     * From entity review response dto.
     *
     * @param review the review
     * @return the review response dto
     */
// Static factory method from MovieReview entity (recommended)
    public static ReviewResponseDTO fromEntity(de.hsaalen.movieapp.model.TvShowReview review) {
        return new ReviewResponseDTO(
                review.getId(),
                review.getComment(),
                review.getRating(),
                review.getCreatedAt(),
                review.getUpdatedAt(),
                review.getUser() != null ? review.getUser().getUsername() : null, // Handle null user defensively
                review.getTvShow() != null ? review.getTvShow().getId() : null, // Handle null movie defensively
                review.getTvShow() != null ? review.getTvShow().getTmdbId() : null // Handle null movie defensively
        );
    }

    /**
     * Gets id.
     *
     * @return the id
     */
// Getters and Setters
    public Long getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets comment.
     *
     * @return the comment
     */
    public String getComment() {
        return comment;
    }

    /**
     * Sets comment.
     *
     * @param comment the comment
     */
    public void setComment(String comment) {
        this.comment = comment;
    }

    /**
     * Gets rating.
     *
     * @return the rating
     */
    public Integer getRating() {
        return rating;
    }

    /**
     * Sets rating.
     *
     * @param rating the rating
     */
    public void setRating(Integer rating) {
        this.rating = rating;
    }

    /**
     * Gets created at.
     *
     * @return the created at
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets created at.
     *
     * @param createdAt the created at
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets updated at.
     *
     * @return the updated at
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets updated at.
     *
     * @param updatedAt the updated at
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Gets username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets username.
     *
     * @param username the username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets movie id.
     *
     * @return the movie id
     */
    public Long getMovieId() {
        return movieId;
    }

    /**
     * Sets movie id.
     *
     * @param movieId the movie id
     */
    public void setMovieId(Long movieId) {
        this.movieId = movieId;
    }

    /**
     * Gets movie tmdb id.
     *
     * @return the movie tmdb id
     */
    public Long getMovieTmdbId() {
        return movieTmdbId;
    }

    /**
     * Sets movie tmdb id.
     *
     * @param movieTmdbId the movie tmdb id
     */
    public void setMovieTmdbId(Long movieTmdbId) {
        this.movieTmdbId = movieTmdbId;
    }
} 