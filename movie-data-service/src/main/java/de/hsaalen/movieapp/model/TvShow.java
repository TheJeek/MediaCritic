/**
 * TvShow.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a TV show entity in the application.
 * Contains TV show details retrieved from external APIs and user interactions.
 */
@Entity
public class TvShow {

    /**
     * Unique identifier for the TV show (internal DB ID).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * External ID, such as from TMDB.
     */
    private Long tmdbId;

    private String name;

    private String firstAirDate;

    private Double popularity;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tv_show_genres", joinColumns = @JoinColumn(name = "tv_show_id"))
    private List<Genre> genres;

    /**
     * Description or overview of the show.
     */
    @Column(length = 1000)
    private String overview;

    /**
     * URL path to the poster image.
     */
    private String posterPath;

    /**
     * Average rating (e.g., from external API or user reviews).
     */
    private Double voteAverage;

    /**
     * Total number of votes.
     */
    private Integer voteCount;

    @OneToMany(mappedBy = "tvShow", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<TvShowReview> reviews = new ArrayList<>();

    /**
     * Instantiates a new Tv show.
     *
     * @param tmdbId       the tmdb id
     * @param name         the name
     * @param genres       the genres
     * @param overview     the overview
     * @param popularity   the popularity
     * @param posterPath   the poster path
     * @param firstAirDate the first air date
     * @param voteAverage  the vote average
     * @param voteCount    the vote count
     */
    public TvShow(Long tmdbId, String name, List<Genre> genres, String overview, Double popularity, String posterPath,
            String firstAirDate, Double voteAverage, Integer voteCount) {
        this.tmdbId = tmdbId;
        this.name = name;
        this.genres = genres;
        this.overview = overview;
        this.posterPath = posterPath;
        this.firstAirDate = firstAirDate;
        this.voteAverage = voteAverage;
        this.voteCount = voteCount;
        this.popularity = popularity;
        this.reviews = new ArrayList<>();
    }

    /**
     * Instantiates a new Tv show.
     */
    public TvShow() {
        this.reviews = new ArrayList<>();
    }

    // Getters and setters

    /**
     * Adds a new review to this Tv Show and recalculates the average rating.
     *
     * @param review The review to add
     */
    public void addReview(TvShowReview review) {
        this.reviews.add(review);
    }

    /**
     * Gets reviews.
     *
     * @return List of all user reviews for this Tv Show
     */
    public List<TvShowReview> getReviews() {
        return reviews;
    }

    /**
     * Sets the list of reviews.
     * If null is provided, initializes an empty list.
     *
     * @param reviews The list of reviews to set
     */
    public void setReviews(List<TvShowReview> reviews) {
        this.reviews = reviews != null ? reviews : new ArrayList<>();
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    public Long getId() {
        return id;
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
     * @param tmdbId External TMDB ID to set
     */
    public void setTmdbId(Long tmdbId) {
        this.tmdbId = tmdbId;
    }

    /**
     * Gets overview.
     *
     * @return the overview
     */
    public String getOverview() {
        return overview;
    }

    /**
     * Sets overview.
     *
     * @param overview A short description of the show
     */
    public void setOverview(String overview) {
        this.overview = overview;
    }

    /**
     * Gets poster path.
     *
     * @return the poster path
     */
    public String getPosterPath() {
        return posterPath;
    }

    /**
     * Sets poster path.
     *
     * @param posterPath The poster image path to set
     */
    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    /**
     * Gets vote average.
     *
     * @return the vote average
     */
    public Double getVoteAverage() {
        return voteAverage;
    }

    /**
     * Sets vote average.
     *
     * @param voteAverage The average rating value to set
     */
    public void setVoteAverage(Double voteAverage) {
        this.voteAverage = voteAverage;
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
     * @param voteCount Total vote count to set
     */
    public void setVoteCount(Integer voteCount) {
        this.voteCount = voteCount;
    }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets first air date.
     *
     * @return the first air date
     */
    public String getFirstAirDate() {
        return firstAirDate;
    }

    /**
     * Sets first air date.
     *
     * @param firstAirDate the first air date
     */
    public void setFirstAirDate(String firstAirDate) {
        this.firstAirDate = firstAirDate;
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
