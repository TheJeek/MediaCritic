/**
 * TmdbReviewDTO.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The type Tmdb review dto.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TmdbReviewDTO {
    private String id;
    private String author;
    private String content;
    @JsonProperty("created_at")
    private String createdAt;
    @JsonProperty("updated_at")
    private String updatedAt;
    private String url;
    @JsonProperty("author_details")
    private AuthorDetails authorDetails;

    /**
     * Instantiates a new Tmdb review dto.
     */
    public TmdbReviewDTO() {
    }

    /**
     * Instantiates a new Tmdb review dto.
     *
     * @param id            the id
     * @param author        the author
     * @param content       the content
     * @param createdAt     the created at
     * @param updatedAt     the updated at
     * @param url           the url
     * @param authorDetails the author details
     */
    public TmdbReviewDTO(String id, String author, String content, String createdAt, String updatedAt, String url,
            AuthorDetails authorDetails) {
        this.id = id;
        this.author = author;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.url = url;
        this.authorDetails = authorDetails;
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    public String getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Gets author.
     *
     * @return the author
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Sets author.
     *
     * @param author the author
     */
    public void setAuthor(String author) {
        this.author = author;
    }

    /**
     * Gets content.
     *
     * @return the content
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets content.
     *
     * @param content the content
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Gets created at.
     *
     * @return the created at
     */
    public String getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets created at.
     *
     * @param createdAt the created at
     */
    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets updated at.
     *
     * @return the updated at
     */
    public String getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets updated at.
     *
     * @param updatedAt the updated at
     */
    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Gets url.
     *
     * @return the url
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets url.
     *
     * @param url the url
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Gets author details.
     *
     * @return the author details
     */
    public AuthorDetails getAuthorDetails() {
        return authorDetails;
    }

    /**
     * Sets author details.
     *
     * @param authorDetails the author details
     */
    public void setAuthorDetails(AuthorDetails authorDetails) {
        this.authorDetails = authorDetails;
    }

    /**
     * The type Author details.
     */
    public static class AuthorDetails {
        private String name;
        private String username;
        @JsonProperty("avatar_path")
        private String avatarPath;
        private Double rating;

        /**
         * Instantiates a new Author details.
         */
        public AuthorDetails() {
        }

        /**
         * Instantiates a new Author details.
         *
         * @param name       the name
         * @param username   the username
         * @param avatarPath the avatar path
         * @param rating     the rating
         */
        public AuthorDetails(String name, String username, String avatarPath, Double rating) {
            this.name = name;
            this.username = username;
            this.avatarPath = avatarPath;
            this.rating = rating;
        }

        /**
         * Gets name.
         *
         * @return the name
         */
        public String getName() {
            return name;
        }

        /**
         * Sets name.
         *
         * @param name the name
         */
        public void setName(String name) {
            this.name = name;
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
         * Gets avatar path.
         *
         * @return the avatar path
         */
        public String getAvatarPath() {
            return avatarPath;
        }

        /**
         * Sets avatar path.
         *
         * @param avatarPath the avatar path
         */
        public void setAvatarPath(String avatarPath) {
            this.avatarPath = avatarPath;
        }

        /**
         * Gets rating.
         *
         * @return the rating
         */
        public Double getRating() {
            return rating;
        }

        /**
         * Sets rating.
         *
         * @param rating the rating
         */
        public void setRating(Double rating) {
            this.rating = rating;
        }
    }
}
