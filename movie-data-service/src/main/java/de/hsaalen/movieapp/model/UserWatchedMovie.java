/**
 * UserWatchedMovie.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Join entity to track when a user marked a movie as watched.
 * This allows us to store the exact timestamp of the watch action.
 */
@Entity
@Table(name = "user_watched_movies")
public class UserWatchedMovie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @Column(name = "watched_at", nullable = true)
    private LocalDateTime watchedAt;

    /**
     * Instantiates a new User watched movie.
     */
    // Constructors
    public UserWatchedMovie() {
    }

    /**
     * Instantiates a new User watched movie.
     *
     * @param user      the user
     * @param movie     the movie
     * @param watchedAt the watched at
     */
    public UserWatchedMovie(Users user, Movie movie, LocalDateTime watchedAt) {
        this.user = user;
        this.movie = movie;
        this.watchedAt = watchedAt;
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
     * Gets user.
     *
     * @return the user
     */
    public Users getUser() {
        return user;
    }

    /**
     * Sets user.
     *
     * @param user the user
     */
    public void setUser(Users user) {
        this.user = user;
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
