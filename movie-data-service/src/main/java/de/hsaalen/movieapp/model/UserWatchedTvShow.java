/**
 * UserWatchedTvShow.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Join entity to track when a user marked a TV show as watched.
 * This allows us to store the exact timestamp of the watch action.
 */
@Entity
@Table(name = "user_watched_tvshows")
public class UserWatchedTvShow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tvshow_id", nullable = false)
    private TvShow tvShow;

    @Column(name = "watched_at", nullable = true)
    private LocalDateTime watchedAt;

    /**
     * Instantiates a new User watched tv show.
     */
    // Constructors
    public UserWatchedTvShow() {
    }

    /**
     * Instantiates a new User watched tv show.
     *
     * @param user      the user
     * @param tvShow    the tv show
     * @param watchedAt the watched at
     */
    public UserWatchedTvShow(Users user, TvShow tvShow, LocalDateTime watchedAt) {
        this.user = user;
        this.tvShow = tvShow;
        this.watchedAt = watchedAt;
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    // Getters and Setters
    public Long getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets user.
     *
     * @return the user
     */
    public Users getUser() {
        return user;
    }

    /**
     * Sets user.
     *
     * @param user the user
     */
    public void setUser(Users user) {
        this.user = user;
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
