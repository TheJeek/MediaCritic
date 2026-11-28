/**
 * TvShowResponseDTO.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import de.hsaalen.movieapp.model.Genre;

import java.util.List;
import java.util.stream.Collectors;

import org.jspecify.annotations.NonNull;

/**
 * The type Tv show response dto.
 */
public class TvShowResponseDTO {
    private final String name;
    private final String firstAirDate;
    private Long id; // Internal DB ID
    private Long tmdbId;
    private List<Genre> genres;
    private String overview;
    private String posterPath;
    private Double voteAverage;
    private Integer voteCount;
    private Double popularity;
    private List<CustomReviewDTO> reviews; // Using the simplified Review DTO
    private Double averageRating; // Site average rating
    private Double tmdbAverageRating; // TMDB average rating

    /**
     * Instantiates a new Tv show response dto.
     *
     * @param id           the id
     * @param tmdbId       the tmdb id
     * @param name         the name
     * @param overview     the overview
     * @param popularity   the popularity
     * @param genres       the genres
     * @param posterPath   the poster path
     * @param firstAirDate the first air date
     * @param voteAverage  the vote average
     * @param voteCount    the vote count
     * @param reviews      the reviews
     */
    public TvShowResponseDTO(Long id, Long tmdbId, String name, String overview, Double popularity, List<Genre> genres,
            String posterPath,
            String firstAirDate, Double voteAverage, Integer voteCount, List<CustomReviewDTO> reviews) {
        this.id = id;
        this.tmdbId = tmdbId;
        this.name = name;
        this.overview = overview;
        this.popularity = popularity;
        this.genres = genres;
        this.posterPath = posterPath;
        this.firstAirDate = firstAirDate;
        this.voteAverage = voteAverage;
        this.voteCount = voteCount;
        this.reviews = reviews;
        this.averageRating = reviews.stream()
                .mapToInt((@NonNull CustomReviewDTO review) -> review.getRating())
                .average()
                .orElse(0.0);
        this.tmdbAverageRating = 0.0; // No TMDB reviews in this constructor
    }

    /**
     * Instantiates a new Tv show response dto.
     *
     * @param id           the id
     * @param tmdbId       the tmdb id
     * @param name         the name
     * @param overview     the overview
     * @param popularity   the popularity
     * @param genres       the genres
     * @param posterPath   the poster path
     * @param firstAirDate the first air date
     * @param voteAverage  the vote average
     * @param voteCount    the vote count
     * @param reviews      the reviews
     * @param tmdbReviews  the tmdb reviews
     */
    public TvShowResponseDTO(Long id, Long tmdbId, String name, String overview, Double popularity, List<Genre> genres,
            String posterPath,
            String firstAirDate, Double voteAverage, Integer voteCount, List<CustomReviewDTO> reviews,
            List<TmdbReviewDTO> tmdbReviews) {
        this.id = id;
        this.tmdbId = tmdbId;
        this.name = name;
        this.overview = overview;
        this.popularity = popularity;
        this.genres = genres;
        this.posterPath = posterPath;
        this.firstAirDate = firstAirDate;
        this.voteAverage = voteAverage;
        this.voteCount = voteCount;
        this.reviews = reviews;

        // Calculate separate averages for site and TMDB reviews
        this.averageRating = reviews.stream()
                .mapToInt((@NonNull CustomReviewDTO review) -> review.getRating())
                .average()
                .orElse(0.0);

        this.tmdbAverageRating = tmdbReviews != null ? tmdbReviews.stream()
                .filter(review -> review.getAuthorDetails() != null && review.getAuthorDetails().getRating() != null)
                .mapToDouble(review -> review.getAuthorDetails().getRating())
                .average()
                .orElse(0.0) : 0.0;
    }

    /**
     * From entity tv show response dto.
     *
     * @param movie the movie
     * @return the tv show response dto
     */
    public static TvShowResponseDTO fromEntity(de.hsaalen.movieapp.model.TvShow movie) {
        if (movie == null)
            return null;
        List<CustomReviewDTO> reviewDTOs = movie.getReviews() // Accessing this will trigger lazy load if not already
                                                              // loaded
                .stream()
                .map(CustomReviewDTO::fromEntity)
                .collect(Collectors.toList());

        // Crucial: Ensure user proxies within reviews are handled if not using
        // Hibernate module
        // or if ReviewInTvShowDTO.fromEntity doesn't fully resolve them.
        // With Hibernate6Module and LAZY fetching, this should be okay.
        // The `review.getUser().getUsername()` in `ReviewInTvShowDTO` will initialize
        // the User proxy.

        TvShowResponseDTO dto = new TvShowResponseDTO(
                movie.getId(),
                movie.getTmdbId(),
                movie.getName(),
                movie.getOverview(),
                movie.getPopularity(),
                movie.getGenres(),
                movie.getPosterPath(),
                movie.getFirstAirDate(),
                movie.getVoteAverage(),
                movie.getVoteCount(),
                reviewDTOs);

        // Set TMDB rating from the TV show's voteAverage
        dto.setTmdbAverageRating(movie.getVoteAverage());

        return dto;
    }

    /**
     * From entity with tmdb reviews tv show response dto.
     *
     * @param tvShow      the tv show
     * @param tmdbReviews the tmdb reviews
     * @return the tv show response dto
     */
    public static TvShowResponseDTO fromEntityWithTmdbReviews(de.hsaalen.movieapp.model.TvShow tvShow,
            List<TmdbReviewDTO> tmdbReviews) {
        if (tvShow == null)
            return null;
        List<CustomReviewDTO> reviewDTOs = tvShow.getReviews() // Accessing this will trigger lazy load if not already
                                                               // loaded
                .stream()
                .map(CustomReviewDTO::fromEntity)
                .collect(Collectors.toList());

        return new TvShowResponseDTO(
                tvShow.getId(),
                tvShow.getTmdbId(),
                tvShow.getName(),
                tvShow.getOverview(),
                tvShow.getPopularity(),
                tvShow.getGenres(),
                tvShow.getPosterPath(),
                tvShow.getFirstAirDate(),
                tvShow.getVoteAverage(),
                tvShow.getVoteCount(),
                reviewDTOs,
                tmdbReviews);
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
     * @param overview the overview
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
     * @param posterPath the poster path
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
     * @param voteAverage the vote average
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
     * @param voteCount the vote count
     */
    public void setVoteCount(Integer voteCount) {
        this.voteCount = voteCount;
    }

    /**
     * Gets reviews.
     *
     * @return the reviews
     */
    public List<CustomReviewDTO> getReviews() {
        return reviews;
    }

    /**
     * Sets reviews.
     *
     * @param reviews the reviews
     */
    public void setReviews(List<CustomReviewDTO> reviews) {
        this.reviews = reviews;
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

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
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
     * Gets average rating.
     *
     * @return the average rating
     */
    public Double getAverageRating() {
        return averageRating;
    }

    /**
     * Sets average rating.
     *
     * @param averageRating the average rating
     */
    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    /**
     * Gets tmdb average rating.
     *
     * @return the tmdb average rating
     */
    public Double getTmdbAverageRating() {
        return tmdbAverageRating;
    }

    /**
     * Sets tmdb average rating.
     *
     * @param tmdbAverageRating the tmdb average rating
     */
    public void setTmdbAverageRating(Double tmdbAverageRating) {
        this.tmdbAverageRating = tmdbAverageRating;
    }
}
