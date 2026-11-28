/**
 * MovieWithTmdbReviewsDTO.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.dto;

import java.util.List;

/**
 * The type Movie with tmdb reviews dto.
 */
public class MovieWithTmdbReviewsDTO {
    private final MovieResponseDTO movie;
    private final List<TmdbReviewDTO> tmdbReviews;
    private final int tmdbPage;
    private final int tmdbTotalPages;

    /**
     * Instantiates a new Movie with tmdb reviews dto.
     *
     * @param movie          the movie
     * @param tmdbReviews    the tmdb reviews
     * @param tmdbPage       the tmdb page
     * @param tmdbTotalPages the tmdb total pages
     */
    public MovieWithTmdbReviewsDTO(MovieResponseDTO movie, List<TmdbReviewDTO> tmdbReviews, int tmdbPage,
            int tmdbTotalPages) {
        this.movie = movie;
        this.tmdbReviews = tmdbReviews;
        this.tmdbPage = tmdbPage;
        this.tmdbTotalPages = tmdbTotalPages;
    }

    /**
     * Gets movie.
     *
     * @return the movie
     */
    public MovieResponseDTO getMovie() {
        return movie;
    }

    /**
     * Gets tmdb reviews.
     *
     * @return the tmdb reviews
     */
    public List<TmdbReviewDTO> getTmdbReviews() {
        return tmdbReviews;
    }

    /**
     * Gets tmdb page.
     *
     * @return the tmdb page
     */
    public int getTmdbPage() {
        return tmdbPage;
    }

    /**
     * Gets tmdb total pages.
     *
     * @return the tmdb total pages
     */
    public int getTmdbTotalPages() {
        return tmdbTotalPages;
    }
}
