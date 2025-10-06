/**
 * MovieRepository.java
 *
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.repository;

import de.hsaalen.movieapp.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * The interface Movie repository.
 */
public interface MovieRepository extends JpaRepository<Movie, Long> {
    /**
     * Find by tmdb id list.
     *
     * @param tmdbId the tmdb id
     * @return the list
     */
    List<Movie> findByTmdbId(Long tmdbId);

    /**
     * Find first by tmdb id optional.
     *
     * @param tmdbId the tmdb id
     * @return the optional
     */
    @Query("SELECT m FROM Movie m LEFT JOIN FETCH m.genres WHERE m.tmdbId = :tmdbId ORDER BY m.id ASC")
    Optional<Movie> findFirstByTmdbId(@Param("tmdbId") Long tmdbId);

    /**
     * Find all with genres list.
     *
     * @return the list
     */
    @Query("SELECT DISTINCT m FROM Movie m LEFT JOIN FETCH m.genres")
    List<Movie> findAllWithGenres();

    // You can define custom query methods here if needed
}

