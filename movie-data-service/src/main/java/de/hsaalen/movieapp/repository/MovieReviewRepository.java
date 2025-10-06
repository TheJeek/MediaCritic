/**
 * MovieReviewRepository.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.MovieReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * The interface Movie review repository.
 */
@Repository
public interface MovieReviewRepository extends JpaRepository<MovieReview, Long> {
    /**
     * Find by movie id list.
     *
     * @param movieId the movie id
     * @return the list
     */
    List<MovieReview> findByMovieId(Long movieId);

    /**
     * Find by movie tmdb id list.
     *
     * @param tmdbId the tmdb id
     * @return the list
     */
    List<MovieReview> findByMovieTmdbId(Long tmdbId);

    /**
     * Find by user username list.
     *
     * @param username the username
     * @return the list
     */
    List<MovieReview> findByUserUsername(String username);
}