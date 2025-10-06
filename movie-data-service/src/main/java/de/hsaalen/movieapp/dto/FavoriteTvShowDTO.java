/**
 * FavoriteTvShowDTO.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import de.hsaalen.movieapp.model.TvShow;

import java.time.LocalDateTime;

/**
 * DTO for a TV show with the timestamp when it was marked as favorite.
 */
public class FavoriteTvShowDTO {
    private TvShow tvShow;
    private LocalDateTime favoritedAt;

    /**
     * Instantiates a new Favorite tv show dto.
     */
    public FavoriteTvShowDTO() {
    }

    /**
     * Instantiates a new Favorite tv show dto.
     *
     * @param tvShow      the tv show
     * @param favoritedAt the favorited at
     */
    public FavoriteTvShowDTO(TvShow tvShow, LocalDateTime favoritedAt) {
        this.tvShow = tvShow;
        this.favoritedAt = favoritedAt;
    }

    /**
     * Gets tv show.
     *
     * @return the tv show
     */
    public TvShow getTvShow() {
        return tvShow;
    }

    /**
     * Sets tv show.
     *
     * @param tvShow the tv show
     */
    public void setTvShow(TvShow tvShow) {
        this.tvShow = tvShow;
    }

    /**
     * Gets favorited at.
     *
     * @return the favorited at
     */
    public LocalDateTime getFavoritedAt() {
        return favoritedAt;
    }

    /**
     * Sets favorited at.
     *
     * @param favoritedAt the favorited at
     */
    public void setFavoritedAt(LocalDateTime favoritedAt) {
        this.favoritedAt = favoritedAt;
    }
}
