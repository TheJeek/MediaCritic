/**
 * UserProfileDTO.java
 *
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The type User profile dto.
 */
public class UserProfileDTO {
    private Long id;
    private String username;
    private LocalDateTime joinDate;

    // Statistics
    private int totalMovieReviews;
    private int totalTvShowReviews;
    private int totalFavoriteMovies;
    private int totalFavoriteTvShows;
    private int totalWatchedMovies;
    private int totalWatchedTvShows;
    private Double averageMovieRating;
    private Double averageTvShowRating;

    // Lists (simplified for profile view)
    private List<FavoriteMovieDTO> favoriteMovies;
    private List<FavoriteTvShowDTO> favoriteTvShows;
    private List<WatchedMovieDTO> watchedMovies;
    private List<WatchedTvShowDTO> watchedTvShows;
    private List<ReviewSummaryDTO> recentReviews;

    /**
     * Instantiates a new User profile dto.
     */
    // Constructors
    public UserProfileDTO() {
    }

    /**
     * Instantiates a new User profile dto.
     *
     * @param id       the id
     * @param username the username
     * @param joinDate the join date
     */
    public UserProfileDTO(Long id, String username, LocalDateTime joinDate) {
        this.id = id;
        this.username = username;
        this.joinDate = joinDate;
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
     * Gets username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets username.
     *
     * @param username the username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets join date.
     *
     * @return the join date
     */
    public LocalDateTime getJoinDate() {
        return joinDate;
    }

    /**
     * Sets join date.
     *
     * @param joinDate the join date
     */
    public void setJoinDate(LocalDateTime joinDate) {
        this.joinDate = joinDate;
    }

    /**
     * Gets total movie reviews.
     *
     * @return the total movie reviews
     */
    public int getTotalMovieReviews() {
        return totalMovieReviews;
    }

    /**
     * Sets total movie reviews.
     *
     * @param totalMovieReviews the total movie reviews
     */
    public void setTotalMovieReviews(int totalMovieReviews) {
        this.totalMovieReviews = totalMovieReviews;
    }

    /**
     * Gets total tv show reviews.
     *
     * @return the total tv show reviews
     */
    public int getTotalTvShowReviews() {
        return totalTvShowReviews;
    }

    /**
     * Sets total tv show reviews.
     *
     * @param totalTvShowReviews the total tv show reviews
     */
    public void setTotalTvShowReviews(int totalTvShowReviews) {
        this.totalTvShowReviews = totalTvShowReviews;
    }

    /**
     * Gets total favorite movies.
     *
     * @return the total favorite movies
     */
    public int getTotalFavoriteMovies() {
        return totalFavoriteMovies;
    }

    /**
     * Sets total favorite movies.
     *
     * @param totalFavoriteMovies the total favorite movies
     */
    public void setTotalFavoriteMovies(int totalFavoriteMovies) {
        this.totalFavoriteMovies = totalFavoriteMovies;
    }

    /**
     * Gets total favorite tv shows.
     *
     * @return the total favorite tv shows
     */
    public int getTotalFavoriteTvShows() {
        return totalFavoriteTvShows;
    }

    /**
     * Sets total favorite tv shows.
     *
     * @param totalFavoriteTvShows the total favorite tv shows
     */
    public void setTotalFavoriteTvShows(int totalFavoriteTvShows) {
        this.totalFavoriteTvShows = totalFavoriteTvShows;
    }

    /**
     * Gets total watched movies.
     *
     * @return the total watched movies
     */
    public int getTotalWatchedMovies() {
        return totalWatchedMovies;
    }

    /**
     * Sets total watched movies.
     *
     * @param totalWatchedMovies the total watched movies
     */
    public void setTotalWatchedMovies(int totalWatchedMovies) {
        this.totalWatchedMovies = totalWatchedMovies;
    }

    /**
     * Gets total watched tv shows.
     *
     * @return the total watched tv shows
     */
    public int getTotalWatchedTvShows() {
        return totalWatchedTvShows;
    }

    /**
     * Sets total watched tv shows.
     *
     * @param totalWatchedTvShows the total watched tv shows
     */
    public void setTotalWatchedTvShows(int totalWatchedTvShows) {
        this.totalWatchedTvShows = totalWatchedTvShows;
    }

    /**
     * Gets average movie rating.
     *
     * @return the average movie rating
     */
    public Double getAverageMovieRating() {
        return averageMovieRating;
    }

    /**
     * Sets average movie rating.
     *
     * @param averageMovieRating the average movie rating
     */
    public void setAverageMovieRating(Double averageMovieRating) {
        this.averageMovieRating = averageMovieRating;
    }

    /**
     * Gets average tv show rating.
     *
     * @return the average tv show rating
     */
    public Double getAverageTvShowRating() {
        return averageTvShowRating;
    }

    /**
     * Sets average tv show rating.
     *
     * @param averageTvShowRating the average tv show rating
     */
    public void setAverageTvShowRating(Double averageTvShowRating) {
        this.averageTvShowRating = averageTvShowRating;
    }

    /**
     * Gets favorite movies.
     *
     * @return the favorite movies
     */
    public List<FavoriteMovieDTO> getFavoriteMovies() {
        return favoriteMovies;
    }

    /**
     * Sets favorite movies.
     *
     * @param favoriteMovies the favorite movies
     */
    public void setFavoriteMovies(List<FavoriteMovieDTO> favoriteMovies) {
        this.favoriteMovies = favoriteMovies;
    }

    /**
     * Gets favorite tv shows.
     *
     * @return the favorite tv shows
     */
    public List<FavoriteTvShowDTO> getFavoriteTvShows() {
        return favoriteTvShows;
    }

    /**
     * Sets favorite tv shows.
     *
     * @param favoriteTvShows the favorite tv shows
     */
    public void setFavoriteTvShows(List<FavoriteTvShowDTO> favoriteTvShows) {
        this.favoriteTvShows = favoriteTvShows;
    }

    /**
     * Gets watched movies.
     *
     * @return the watched movies
     */
    public List<WatchedMovieDTO> getWatchedMovies() {
        return watchedMovies;
    }

    /**
     * Sets watched movies.
     *
     * @param watchedMovies the watched movies
     */
    public void setWatchedMovies(List<WatchedMovieDTO> watchedMovies) {
        this.watchedMovies = watchedMovies;
    }

    /**
     * Gets watched tv shows.
     *
     * @return the watched tv shows
     */
    public List<WatchedTvShowDTO> getWatchedTvShows() {
        return watchedTvShows;
    }

    /**
     * Sets watched tv shows.
     *
     * @param watchedTvShows the watched tv shows
     */
    public void setWatchedTvShows(List<WatchedTvShowDTO> watchedTvShows) {
        this.watchedTvShows = watchedTvShows;
    }

    /**
     * Gets recent reviews.
     *
     * @return the recent reviews
     */
    public List<ReviewSummaryDTO> getRecentReviews() {
        return recentReviews;
    }

    /**
     * Sets recent reviews.
     *
     * @param recentReviews the recent reviews
     */
    public void setRecentReviews(List<ReviewSummaryDTO> recentReviews) {
        this.recentReviews = recentReviews;
    }
}