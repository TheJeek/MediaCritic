/**
 * UserFavoriteMovieRepository.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.Movie;
import de.hsaalen.movieapp.model.UserFavoriteMovie;
import de.hsaalen.movieapp.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * The interface User favorite movie repository.
 */
@Repository
public interface UserFavoriteMovieRepository extends JpaRepository<UserFavoriteMovie, Long> {

    /**
     * Find if a user has favorited a specific movie.
     *
     * @param user  the user
     * @param movie the movie
     * @return the optional
     */
    Optional<UserFavoriteMovie> findByUserAndMovie(Users user, Movie movie);

    /**
     * Find all favorite movies for a user, ordered by favorited date (most recent first).
     *
     * @param user the user
     * @return the list
     */
    List<UserFavoriteMovie> findByUserOrderByFavoritedAtDesc(Users user);

    /**
     * Find favorite movies for a user by movie TMDB ID.
     *
     * @param user   the user
     * @param tmdbId the tmdb id
     * @return the optional
     */
    @Query("SELECT ufm FROM UserFavoriteMovie ufm WHERE ufm.user = :user AND ufm.movie.tmdbId = :tmdbId")
    Optional<UserFavoriteMovie> findByUserAndMovieTmdbId(@Param("user") Users user, @Param("tmdbId") Long tmdbId);

    /**
     * Check if user has favorited a movie by TMDB ID.
     *
     * @param user   the user
     * @param tmdbId the tmdb id
     * @return the boolean
     */
    @Query("SELECT COUNT(ufm) > 0 FROM UserFavoriteMovie ufm WHERE ufm.user = :user AND ufm.movie.tmdbId = :tmdbId")
    boolean existsByUserAndMovieTmdbId(@Param("user") Users user, @Param("tmdbId") Long tmdbId);
}
