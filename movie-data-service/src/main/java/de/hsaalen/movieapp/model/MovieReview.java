/**
 * MovieReview.java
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
public class MovieReview extends BaseReview {

    /**
     * The movie that this review is associated with.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id")
    @JsonBackReference
    private Movie movie;

    /**
     * Default constructor.
     * Initializes timestamps.
     */
    public MovieReview() {
        super();
    }

    /**
     * Constructs a new Review with the specified details.
     *
     * @param comment The review content
     * @param rating  The rating score
     * @param user    The user who made the review
     * @param movie   The associated movie
     */
    public MovieReview(String comment, Integer rating, Users user, Movie movie) {
        super(comment, rating, user);
        this.movie = movie;
    }

    /**
     * Gets movie.
     *
     * @return The movie associated with the review
     */
    public Movie getMovie() {
        return movie;
    }

    /**
     * Sets movie.
     *
     * @param movie The movie to associate with the review
     */
    public void setMovie(Movie movie) {
        this.movie = movie;
    }
}