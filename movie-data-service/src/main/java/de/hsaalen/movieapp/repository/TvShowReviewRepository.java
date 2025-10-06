/**
 * TvShowReviewRepository.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.TvShowReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * The interface Tv show review repository.
 */
@Repository
public interface TvShowReviewRepository extends JpaRepository<TvShowReview, Long> {
    /**
     * Find by tv show id list.
     *
     * @param tvShowId the tv show id
     * @return the list
     */
    List<TvShowReview> findByTvShowId(Long tvShowId);

    /**
     * Find by tv show tmdb id list.
     *
     * @param tmdbId the tmdb id
     * @return the list
     */
    List<TvShowReview> findByTvShowTmdbId(Long tmdbId);

    /**
     * Find by user username list.
     *
     * @param username the username
     * @return the list
     */
    List<TvShowReview> findByUserUsername(String username);
}
