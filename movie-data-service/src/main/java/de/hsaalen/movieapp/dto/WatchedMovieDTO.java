/**
 * WatchedMovieDTO.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import de.hsaalen.movieapp.model.Movie;

import java.time.LocalDateTime;

/**
 * DTO for a movie with the timestamp when it was marked as watched.
 */
public class WatchedMovieDTO {
    private Movie movie;
    private LocalDateTime watchedAt;

    /**
     * Instantiates a new Watched movie dto.
     */
    public WatchedMovieDTO() {
    }

    /**
     * Instantiates a new Watched movie dto.
     *
     * @param movie     the movie
     * @param watchedAt the watched at
     */
    public WatchedMovieDTO(Movie movie, LocalDateTime watchedAt) {
        this.movie = movie;
        this.watchedAt = watchedAt;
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
     * Gets watched at.
     *
     * @return the watched at
     */
    public LocalDateTime getWatchedAt() {
        return watchedAt;
    }

    /**
     * Sets watched at.
     *
     * @param watchedAt the watched at
     */
    public void setWatchedAt(LocalDateTime watchedAt) {
        this.watchedAt = watchedAt;
    }
}
