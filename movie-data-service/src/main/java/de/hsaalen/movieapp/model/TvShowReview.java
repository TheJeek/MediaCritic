/**
 * TvShowReview.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Represents a user review for a movie.
 * Contains rating, comment, and user information for a specific movie.
 */
@Entity
public class TvShowReview extends BaseReview {

    /**
     * The movie that this review is associated with.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tv_show_id")
    @JsonBackReference
    private TvShow tvShow;

    /**
     * Default constructor.
     */
    public TvShowReview() {
        super();
    }

    /**
     * Constructs a new Review with the specified details.
     *
     * @param comment The review content
     * @param rating  The rating score
     * @param user    The user who made the review
     * @param tvShow  The associated movie
     */
    public TvShowReview(String comment, Integer rating, Users user, TvShow tvShow) {
        super(comment, rating, user);
        this.tvShow = tvShow;
    }

    /**
     * Gets tv show.
     *
     * @return The movie associated with the review
     */
    public TvShow getTvShow() {
        return tvShow;
    }

    /**
     * Sets tv show.
     *
     * @param tvShow The movie to associate with the review
     */
    public void setTvShow(TvShow tvShow) {
        this.tvShow = tvShow;
    }
}