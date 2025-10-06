/**
 * FavoriteMovieDTO.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import de.hsaalen.movieapp.model.Movie;

import java.time.LocalDateTime;

/**
 * DTO for a movie with the timestamp when it was marked as favorite.
 */
public class FavoriteMovieDTO {
    private Movie movie;
    private LocalDateTime favoritedAt;

    /**
     * Instantiates a new Favorite movie dto.
     */
    public FavoriteMovieDTO() {
    }

    /**
     * Instantiates a new Favorite movie dto.
     *
     * @param movie       the movie
     * @param favoritedAt the favorited at
     */
    public FavoriteMovieDTO(Movie movie, LocalDateTime favoritedAt) {
        this.movie = movie;
        this.favoritedAt = favoritedAt;
    }

    /**
     * Gets movie.
     *
     * @return the movie
     */
    public Movie getMovie() {
        return movie;
    }

    /**
     * Sets movie.
     *
     * @param movie the movie
     */
    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    /**
     * Gets favorited at.
     *
     * @return the favorited at
     */
    public LocalDateTime getFavoritedAt() {
        return favoritedAt;
    }

    /**
     * Sets favorited at.
     *
     * @param favoritedAt the favorited at
     */
    public void setFavoritedAt(LocalDateTime favoritedAt) {
        this.favoritedAt = favoritedAt;
    }
}
