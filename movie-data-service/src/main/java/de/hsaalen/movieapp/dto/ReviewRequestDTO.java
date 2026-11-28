/**
 * ReviewRequestDTO.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

// Add imports for validation if needed, e.g.:
// import jakarta.validation.constraints.NotBlank;
// import jakarta.validation.constraints.NotNull;
// import jakarta.validation.constraints.Min;
// import jakarta.validation.constraints.Max;

/**
 * The type Review request dto.
 */
public class ReviewRequestDTO {

    // @NotBlank // Example validation
    private String username; // Assuming frontend sends username

    // @NotNull // Example validation
    // @Min(1) // Example validation
    // @Max(5) // Example validation (or 10, depending on your scale)
    private Integer rating;

    // @NotBlank // Example validation
    private String comment;

    /**
     * Instantiates a new Review request dto.
     */
    // Default constructor (needed for JSON deserialization)
    public ReviewRequestDTO() {
    }

    /**
     * Instantiates a new Review request dto.
     *
     * @param username the username
     * @param rating   the rating
     * @param comment  the comment
     */
    // Constructor with all fields (optional, but can be useful)
    public ReviewRequestDTO(String username, Integer rating, String comment) {
        this.username = username;
        this.rating = rating;
        this.comment = comment;
    }

    /**
     * Gets username.
     *
     * @return the username
     */
    // Getters and Setters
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
}