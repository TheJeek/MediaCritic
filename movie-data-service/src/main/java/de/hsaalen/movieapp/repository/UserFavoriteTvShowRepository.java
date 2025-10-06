/**
 * UserFavoriteTvShowRepository.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.TvShow;
import de.hsaalen.movieapp.model.UserFavoriteTvShow;
import de.hsaalen.movieapp.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * The interface User favorite tv show repository.
 */
@Repository
public interface UserFavoriteTvShowRepository extends JpaRepository<UserFavoriteTvShow, Long> {

    /**
     * Find if a user has favorited a specific TV show.
     *
     * @param user   the user
     * @param tvShow the tv show
     * @return the optional
     */
    Optional<UserFavoriteTvShow> findByUserAndTvShow(Users user, TvShow tvShow);

    /**
     * Find all favorite TV shows for a user, ordered by favorited date (most recent first).
     *
     * @param user the user
     * @return the list
     */
    List<UserFavoriteTvShow> findByUserOrderByFavoritedAtDesc(Users user);

    /**
     * Find favorite TV shows for a user by TMDB ID.
     *
     * @param user   the user
     * @param tmdbId the tmdb id
     * @return the optional
     */
    @Query("SELECT uft FROM UserFavoriteTvShow uft WHERE uft.user = :user AND uft.tvShow.tmdbId = :tmdbId")
    Optional<UserFavoriteTvShow> findByUserAndTvShowTmdbId(@Param("user") Users user, @Param("tmdbId") Long tmdbId);

    /**
     * Check if user has favorited a TV show by TMDB ID.
     *
     * @param user   the user
     * @param tmdbId the tmdb id
     * @return the boolean
     */
    @Query("SELECT COUNT(uft) > 0 FROM UserFavoriteTvShow uft WHERE uft.user = :user AND uft.tvShow.tmdbId = :tmdbId")
    boolean existsByUserAndTvShowTmdbId(@Param("user") Users user, @Param("tmdbId") Long tmdbId);
}
