/**
 * UserFavoriteTvShow.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Join entity to track when a user marked a TV show as favorite.
 * This allows us to store the exact timestamp of the favorite action.
 */
@Entity
@Table(name = "user_favorite_tvshows")
public class UserFavoriteTvShow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private Users user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tvshow_id", nullable = false)
    private TvShow tvShow;

    @Column(name = "favorited_at", nullable = true)
    private LocalDateTime favoritedAt;

    /**
     * Instantiates a new User favorite tv show.
     */
    // Constructors
    public UserFavoriteTvShow() {
    }

    /**
     * Instantiates a new User favorite tv show.
     *
     * @param user        the user
     * @param tvShow      the tv show
     * @param favoritedAt the favorited at
     */
    public UserFavoriteTvShow(Users user, TvShow tvShow, LocalDateTime favoritedAt) {
        this.user = user;
        this.tvShow = tvShow;
        this.favoritedAt = favoritedAt;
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
