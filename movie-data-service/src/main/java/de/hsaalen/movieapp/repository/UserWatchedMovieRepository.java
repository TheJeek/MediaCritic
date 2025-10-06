/**
 * UserWatchedMovieRepository.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.Movie;
import de.hsaalen.movieapp.model.UserWatchedMovie;
import de.hsaalen.movieapp.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * The interface User watched movie repository.
 */
@Repository
public interface UserWatchedMovieRepository extends JpaRepository<UserWatchedMovie, Long> {

    /**
     * Find if a user has watched a specific movie.
     *
     * @param user  the user
     * @param movie the movie
     * @return the optional
     */
    Optional<UserWatchedMovie> findByUserAndMovie(Users user, Movie movie);

    /**
     * Find all watched movies for a user, ordered by watched date (most recent first).
     *
     * @param user the user
     * @return the list
     */
    List<UserWatchedMovie> findByUserOrderByWatchedAtDesc(Users user);

    /**
     * Find watched movies for a user by movie TMDB ID.
     *
     * @param user   the user
     * @param tmdbId the tmdb id
     * @return the optional
     */
    @Query("SELECT uwm FROM UserWatchedMovie uwm WHERE uwm.user = :user AND uwm.movie.tmdbId = :tmdbId")
    Optional<UserWatchedMovie> findByUserAndMovieTmdbId(@Param("user") Users user, @Param("tmdbId") Long tmdbId);

    /**
     * Check if user has watched a movie by TMDB ID.
     *
     * @param user   the user
     * @param tmdbId the tmdb id
     * @return the boolean
     */
    @Query("SELECT COUNT(uwm) > 0 FROM UserWatchedMovie uwm WHERE uwm.user = :user AND uwm.movie.tmdbId = :tmdbId")
    boolean existsByUserAndMovieTmdbId(@Param("user") Users user, @Param("tmdbId") Long tmdbId);
}
