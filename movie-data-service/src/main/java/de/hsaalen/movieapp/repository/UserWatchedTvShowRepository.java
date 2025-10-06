/**
 * UserWatchedTvShowRepository.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.TvShow;
import de.hsaalen.movieapp.model.UserWatchedTvShow;
import de.hsaalen.movieapp.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * The interface User watched tv show repository.
 */
@Repository
public interface UserWatchedTvShowRepository extends JpaRepository<UserWatchedTvShow, Long> {

    /**
     * Find if a user has watched a specific TV show.
     *
     * @param user   the user
     * @param tvShow the tv show
     * @return the optional
     */
    Optional<UserWatchedTvShow> findByUserAndTvShow(Users user, TvShow tvShow);

    /**
     * Find all watched TV shows for a user, ordered by watched date (most recent first).
     *
     * @param user the user
     * @return the list
     */
    List<UserWatchedTvShow> findByUserOrderByWatchedAtDesc(Users user);

    /**
     * Find watched TV shows for a user by TMDB ID.
     *
     * @param user   the user
     * @param tmdbId the tmdb id
     * @return the optional
     */
    @Query("SELECT uwt FROM UserWatchedTvShow uwt WHERE uwt.user = :user AND uwt.tvShow.tmdbId = :tmdbId")
    Optional<UserWatchedTvShow> findByUserAndTvShowTmdbId(@Param("user") Users user, @Param("tmdbId") Long tmdbId);

    /**
     * Check if user has watched a TV show by TMDB ID.
     *
     * @param user   the user
     * @param tmdbId the tmdb id
     * @return the boolean
     */
    @Query("SELECT COUNT(uwt) > 0 FROM UserWatchedTvShow uwt WHERE uwt.user = :user AND uwt.tvShow.tmdbId = :tmdbId")
    boolean existsByUserAndTvShowTmdbId(@Param("user") Users user, @Param("tmdbId") Long tmdbId);
}
