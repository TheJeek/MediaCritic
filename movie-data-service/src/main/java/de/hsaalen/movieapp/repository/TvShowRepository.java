/**
 * TvShowRepository.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.TvShow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * The interface Tv show repository.
 */
public interface TvShowRepository extends JpaRepository<TvShow, Long> {
    /**
     * Find by tmdb id optional.
     *
     * @param movieTmdbId the movie tmdb id
     * @return the optional
     */
    Optional<TvShow> findByTmdbId(Long movieTmdbId);
}

