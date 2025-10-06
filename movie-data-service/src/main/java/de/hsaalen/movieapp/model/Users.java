/**
 * Users.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user in the application.
 * Contains login credentials and collections of media preferences.
 */
@Entity
public class Users {

    /**
     * Unique identifier for the user.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The user's chosen username.
     */
    @Column(nullable = false, unique = true)
    private String username;

    /**
     * The user's encrypted password.
     */
    @Column(nullable = false)
    private String password;

    /**
     * The list of movies marked as favorites by the user.
     */
    @ManyToMany
    @JoinTable(
            name = "user_favorite_movies",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "movie_id")
    )
    private List<Movie> favoriteMovies = new ArrayList<>();

    /**
     * The list of TV shows marked as favorites by the user.
     */
    @ManyToMany
    @JoinTable(
            name = "user_favorite_tvshows",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "tvshow_id")
    )
    private List<TvShow> favoriteTvShows = new ArrayList<>();

    /**
     * The list of movies the user has watched.
     */
    @ManyToMany
    @JoinTable(
            name = "user_watched_movies",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "movie_id")
    )
    private List<Movie> watchedMovies = new ArrayList<>();

    /**
     * The list of TV shows the user has watched.
     */
    @ManyToMany
    @JoinTable(
            name = "user_watched_tvshows",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "tvshow_id")
    )
    private List<TvShow> watchedTvShows = new ArrayList<>();

    /**
     * Default constructor.
     */
    public Users() {
    }

    /**
     * Constructs a user with a username and password.
     *
     * @param username The user's username
     * @param password The user's password
     */
    public Users(String username, String password) {
        this.username = username;
        this.password = password;
    }

    /**
     * Gets id.
     *
     * @return The user's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Gets username.
     *
     * @return The user's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets username.
     *
     * @param username The username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets password.
     *
     * @return The user's password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets password.
     *
     * @param password The password to set (should be encrypted before storing)
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Gets favorite movies.
     *
     * @return List of the user's favorite movies
     */
    public List<Movie> getFavoriteMovies() {
        return favoriteMovies;
    }

    /**
     * Sets favorite movies.
     *
     * @param favoriteMovies The list of favorite movies to set
     */
    public void setFavoriteMovies(List<Movie> favoriteMovies) {
        this.favoriteMovies = favoriteMovies;
    }

    /**
     * Gets favorite tv shows.
     *
     * @return List of the user's favorite TV shows
     */
    public List<TvShow> getFavoriteTvShows() {
        return favoriteTvShows;
    }

    /**
     * Sets favorite tv shows.
     *
     * @param favoriteTvShows The list of favorite TV shows to set
     */
    public void setFavoriteTvShows(List<TvShow> favoriteTvShows) {
        this.favoriteTvShows = favoriteTvShows;
    }

    /**
     * Gets watched movies.
     *
     * @return List of movies the user has watched
     */
    public List<Movie> getWatchedMovies() {
        return watchedMovies;
    }

    /**
     * Sets watched movies.
     *
     * @param watchedMovies The list of watched movies to set
     */
    public void setWatchedMovies(List<Movie> watchedMovies) {
        this.watchedMovies = watchedMovies;
    }

    /**
     * Gets watched tv shows.
     *
     * @return List of TV shows the user has watched
     */
    public List<TvShow> getWatchedTvShows() {
        return watchedTvShows;
    }

    /**
     * Sets watched tv shows.
     *
     * @param watchedTvShows The list of watched TV shows to set
     */
    public void setWatchedTvShows(List<TvShow> watchedTvShows) {
        this.watchedTvShows = watchedTvShows;
    }
}
