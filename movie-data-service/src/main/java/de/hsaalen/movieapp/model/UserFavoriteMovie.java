/**
 * UserFavoriteMovie.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Join entity to track when a user marked a movie as favorite.
 * This allows us to store the exact timestamp of the favorite action.
 */
@Entity
@Table(name = "user_favorite_movies")
public class UserFavoriteMovie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @Column(name = "favorited_at", nullable = true)
    private LocalDateTime favoritedAt;

    /**
     * Instantiates a new User favorite movie.
     */
    // Constructors
    public UserFavoriteMovie() {
    }

    /**
     * Instantiates a new User favorite movie.
     *
     * @param user        the user
     * @param movie       the movie
     * @param favoritedAt the favorited at
     */
    public UserFavoriteMovie(Users user, Movie movie, LocalDateTime favoritedAt) {
        this.user = user;
        this.movie = movie;
        this.favoritedAt = favoritedAt;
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
