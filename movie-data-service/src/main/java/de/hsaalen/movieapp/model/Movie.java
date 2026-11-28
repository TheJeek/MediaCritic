/**
 * Movie.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a movie entity in the application.
 * Contains movie details retrieved from external APIs and user reviews.
 */
@Entity
public class Movie {

    /**
     * The database-generated unique identifier for this movie.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The unique identifier from the TMDB (The Movie Database) API.
     */
    private Long tmdbId;

    /**
     * The title of the movie.
     */
    private String title;

    /**
     * A synopsis or description of the movie.
     */
    @Column(length = 2048)
    private String overview;

    private Double popularity;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "movie_genres", joinColumns = @JoinColumn(name = "movie_id"))
    private List<Genre> genres = new ArrayList<>();

    /**
     * URL path to the movie poster image.
     */
    private String posterPath;

    /**
     * The release date of the movie.
     */
    private String releaseDate;

    /**
     * The average vote rating of the movie (from TMDB).
     */
    private Double voteAverage;

    /**
     * The number of votes the movie received (from TMDB).
     */
    private Integer voteCount;

    /**
     * Timestamp of when this movie record was created.
     */
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * List of all user reviews associated with this movie.
     */
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<MovieReview> reviews = new ArrayList<>();

    /**
     * Constructs a new Movie with the specified details.
     *
     * @param tmdbId      the tmdb id
     * @param title       The title of the movie
     * @param overview    A synopsis or description of the movie
     * @param popularity  the popularity
     * @param genres      the genres
     * @param posterPath  URL path to the movie poster image
     * @param releaseDate The date when the movie was released
     * @param voteAverage the vote average
     * @param voteCount   the vote count
     * @param createdAt   the created at
     */
    public Movie(Long tmdbId, String title, String overview, Double popularity, List<Genre> genres, String posterPath,
            String releaseDate, Double voteAverage, Integer voteCount, LocalDateTime createdAt) {
        this.tmdbId = tmdbId;
        this.title = title;
        this.overview = overview;
        this.popularity = popularity;
        this.genres = genres;
        this.posterPath = posterPath;
        this.releaseDate = releaseDate;
        this.voteAverage = voteAverage;
        this.voteCount = voteCount;
        this.createdAt = createdAt;
        this.reviews = new ArrayList<>();
    }

    /**
     * Default constructor for the Movie class.
     * Initializes the reviews list.
     */
    public Movie() {
        this.reviews = new ArrayList<>();
    }

    /**
     * Adds a new review to this movie and recalculates the average rating.
     *
     * @param review The review to add
     */
    public void addReview(MovieReview review) {
        this.reviews.add(review);
    }

    /**
     * Gets id.
     *
     * @return The unique identifier of the movie
     */
    public Long getId() {
        return id;
    }

    /**
     * Gets title.
     *
     * @return The title of the movie
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets title.
     *
     * @param title The movie title to set
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets overview.
     *
     * @return The synopsis or description of the movie
     */
    public String getOverview() {
        return overview;
    }

    /**
     * Sets overview.
     *
     * @param overview The movie overview to set
     */
    public void setOverview(String overview) {
        this.overview = overview;
    }

    /**
     * Gets poster path.
     *
     * @return The URL path to the movie poster image
     */
    public String getPosterPath() {
        return posterPath;
    }

    /**
     * Sets poster path.
     *
     * @param posterPath The path to the poster image
     */
    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    /**
     * Gets release date.
     *
     * @return The release date of the movie
     */
    public String getReleaseDate() {
        return releaseDate;
    }

    /**
     * Sets release date.
     *
     * @param releaseDate The release date to set
     */
    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    /**
     * Gets vote average.
     *
     * @return The average user rating for this movie
     */
    public double getVoteAverage() {
        return voteAverage;
    }

    /**
     * Sets vote average.
     *
     * @param voteAverage The average rating to set
     */
    public void setVoteAverage(double voteAverage) {
        this.voteAverage = voteAverage;
    }

    /**
     * Gets reviews.
     *
     * @return List of all user reviews for this movie
     */
    public List<MovieReview> getReviews() {
        return reviews;
    }

    /**
     * Sets the list of reviews.
     * If null is provided, initializes an empty list.
     *
     * @param reviews The list of reviews to set
     */
    public void setReviews(List<MovieReview> reviews) {
        this.reviews = reviews != null ? reviews : new ArrayList<>();
    }

    /**
     * Gets tmdb id.
     *
     * @return the tmdb id
     */
    public Long getTmdbId() {
        return tmdbId;
    }

    /**
     * Sets tmdb id.
     *
     * @param tmdbId the tmdb id
     */
    public void setTmdbId(Long tmdbId) {
        this.tmdbId = tmdbId;
    }

    /**
     * Gets vote count.
     *
     * @return the vote count
     */
    public Integer getVoteCount() {
        return voteCount;
    }

    /**
     * Sets vote count.
     *
     * @param voteCount the vote count
     */
    public void setVoteCount(Integer voteCount) {
        this.voteCount = voteCount;
    }

    /**
     * Gets created at.
     *
     * @return the created at
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Gets popularity.
     *
     * @return the popularity
     */
    public Double getPopularity() {
        return popularity;
    }

    /**
     * Sets popularity.
     *
     * @param popularity the popularity
     */
    public void setPopularity(Double popularity) {
        this.popularity = popularity;
    }

    /**
     * Gets genres.
     *
     * @return the genres
     */
    public List<Genre> getGenres() {
        return genres;
    }

    /**
     * Sets genres.
     *
     * @param genres the genres
     */
    public void setGenres(List<Genre> genres) {
        this.genres = genres;
    }
}