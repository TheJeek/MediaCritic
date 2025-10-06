/**
 * ReviewSummaryDTO.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import java.time.LocalDateTime;

/**
 * The type Review summary dto.
 */
public class ReviewSummaryDTO {
    private Long reviewId;
    private String contentType; // "movie" or "tv"
    private Long contentId;
    private String contentTitle;
    private String contentPosterPath;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Instantiates a new Review summary dto.
     */
// Constructors
    public ReviewSummaryDTO() {
    }

    /**
     * Instantiates a new Review summary dto.
     *
     * @param reviewId          the review id
     * @param contentType       the content type
     * @param contentId         the content id
     * @param contentTitle      the content title
     * @param contentPosterPath the content poster path
     * @param rating            the rating
     * @param comment           the comment
     * @param createdAt         the created at
     * @param updatedAt         the updated at
     */
    public ReviewSummaryDTO(Long reviewId, String contentType, Long contentId,
                            String contentTitle, String contentPosterPath,
                            int rating, String comment, LocalDateTime createdAt,
                            LocalDateTime updatedAt) {
        this.reviewId = reviewId;
        this.contentType = contentType;
        this.contentId = contentId;
        this.contentTitle = contentTitle;
        this.contentPosterPath = contentPosterPath;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Gets review id.
     *
     * @return the review id
     */
// Getters and Setters
    public Long getReviewId() {
        return reviewId;
    }

    /**
     * Sets review id.
     *
     * @param reviewId the review id
     */
    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    /**
     * Gets content type.
     *
     * @return the content type
     */
    public String getContentType() {
        return contentType;
    }

    /**
     * Sets content type.
     *
     * @param contentType the content type
     */
    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    /**
     * Gets content id.
     *
     * @return the content id
     */
    public Long getContentId() {
        return contentId;
    }

    /**
     * Sets content id.
     *
     * @param contentId the content id
     */
    public void setContentId(Long contentId) {
        this.contentId = contentId;
    }

    /**
     * Gets content title.
     *
     * @return the content title
     */
    public String getContentTitle() {
        return contentTitle;
    }

    /**
     * Sets content title.
     *
     * @param contentTitle the content title
     */
    public void setContentTitle(String contentTitle) {
        this.contentTitle = contentTitle;
    }

    /**
     * Gets content poster path.
     *
     * @return the content poster path
     */
    public String getContentPosterPath() {
        return contentPosterPath;
    }

    /**
     * Sets content poster path.
     *
     * @param contentPosterPath the content poster path
     */
    public void setContentPosterPath(String contentPosterPath) {
        this.contentPosterPath = contentPosterPath;
    }

    /**
     * Gets rating.
     *
     * @return the rating
     */
    public int getRating() {
        return rating;
    }

    /**
     * Sets rating.
     *
     * @param rating the rating
     */
    public void setRating(int rating) {
        this.rating = rating;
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
}