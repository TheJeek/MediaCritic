/**
 * TvShowWithTmdbReviewsDTO.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.dto;

import java.util.List;

/**
 * The type Tv show with tmdb reviews dto.
 */
public class TvShowWithTmdbReviewsDTO {
    private final TvShowResponseDTO tvShow;
    private final List<TmdbReviewDTO> tmdbReviews;
    private final int tmdbPage;
    private final int tmdbTotalPages;

    /**
     * Instantiates a new Tv show with tmdb reviews dto.
     *
     * @param tvShow         the tv show
     * @param tmdbReviews    the tmdb reviews
     * @param tmdbPage       the tmdb page
     * @param tmdbTotalPages the tmdb total pages
     */
    public TvShowWithTmdbReviewsDTO(TvShowResponseDTO tvShow, List<TmdbReviewDTO> tmdbReviews, int tmdbPage,
            int tmdbTotalPages) {
        this.tvShow = tvShow;
        this.tmdbReviews = tmdbReviews;
        this.tmdbPage = tmdbPage;
        this.tmdbTotalPages = tmdbTotalPages;
    }

    /**
     * Gets tv show.
     *
     * @return the tv show
     */
    public TvShowResponseDTO getTvShow() {
        return tvShow;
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
