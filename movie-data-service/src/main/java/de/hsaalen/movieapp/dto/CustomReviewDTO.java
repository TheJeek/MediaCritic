/**
 * CustomReviewDTO.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import java.time.LocalDateTime;

/**
 * The type Custom review dto.
 */
public class CustomReviewDTO {
    private Long id;
    private String comment;
    private Integer rating;
    private String username;
    private LocalDateTime createdAt;

    /**
     * Instantiates a new Custom review dto.
     *
     * @param id        the id
     * @param comment   the comment
     * @param rating    the rating
     * @param username  the username
     * @param createdAt the created at
     */
    public CustomReviewDTO(Long id, String comment, Integer rating, String username, LocalDateTime createdAt) {
        this.id = id;
        this.comment = comment;
        this.rating = rating;
        this.username = username;
        this.createdAt = createdAt;
    }

    /**
     * From entity custom review dto.
     *
     * @param review the review
     * @return the custom review dto
     */
    public static CustomReviewDTO fromEntity(de.hsaalen.movieapp.model.MovieReview review) {
        if (review == null)
            return null;
        return new CustomReviewDTO(
                review.getId(),
                review.getComment(),
                review.getRating(),
                review.getUser() != null ? review.getUser().getUsername() : "Unknown User", // Defensively handle null
                                                                                            // user
                review.getCreatedAt());
    }

    /**
     * From entity custom review dto.
     *
     * @param review the review
     * @return the custom review dto
     */
    public static CustomReviewDTO fromEntity(de.hsaalen.movieapp.model.TvShowReview review) {
        if (review == null)
            return null;
        return new CustomReviewDTO(
                review.getId(),
                review.getComment(),
                review.getRating(),
                review.getUser() != null ? review.getUser().getUsername() : "Unknown User", // Defensively handle null
                                                                                            // user
                review.getCreatedAt());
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
}