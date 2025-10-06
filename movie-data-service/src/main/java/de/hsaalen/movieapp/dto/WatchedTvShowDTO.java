/**
 * WatchedTvShowDTO.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import de.hsaalen.movieapp.model.TvShow;

import java.time.LocalDateTime;

/**
 * DTO for a TV show with the timestamp when it was marked as watched.
 */
public class WatchedTvShowDTO {
    private TvShow tvShow;
    private LocalDateTime watchedAt;

    /**
     * Instantiates a new Watched tv show dto.
     */
    public WatchedTvShowDTO() {
    }

    /**
     * Instantiates a new Watched tv show dto.
     *
     * @param tvShow    the tv show
     * @param watchedAt the watched at
     */
    public WatchedTvShowDTO(TvShow tvShow, LocalDateTime watchedAt) {
        this.tvShow = tvShow;
        this.watchedAt = watchedAt;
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
     * Gets watched at.
     *
     * @return the watched at
     */
    public LocalDateTime getWatchedAt() {
        return watchedAt;
    }

    /**
     * Sets watched at.
     *
     * @param watchedAt the watched at
     */
    public void setWatchedAt(LocalDateTime watchedAt) {
        this.watchedAt = watchedAt;
    }
}
