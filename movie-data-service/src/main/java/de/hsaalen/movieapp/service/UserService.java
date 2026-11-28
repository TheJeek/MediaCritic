/**
 * UserService.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.service;

import de.hsaalen.movieapp.dto.*;
import de.hsaalen.movieapp.model.*;
import de.hsaalen.movieapp.repository.*;

import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The type User service.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final MovieService movieService;
    private final TvShowService tvShowService;
    private final PasswordEncoder passwordEncoder;
    private final UserWatchedMovieRepository userWatchedMovieRepository;
    private final UserWatchedTvShowRepository userWatchedTvShowRepository;
    private final UserFavoriteMovieRepository userFavoriteMovieRepository;
    private final UserFavoriteTvShowRepository userFavoriteTvShowRepository;

    /**
     * Instantiates a new User service.
     *
     * @param userRepository               the user repository
     * @param movieService                 the movie service
     * @param tvShowService                the tv show service
     * @param passwordEncoder              the password encoder
     * @param userWatchedMovieRepository   the user watched movie repository
     * @param userWatchedTvShowRepository  the user watched tv show repository
     * @param userFavoriteMovieRepository  the user favorite movie repository
     * @param userFavoriteTvShowRepository the user favorite tv show repository
     */
    public UserService(UserRepository userRepository, MovieService movieService, TvShowService tvShowService,
            PasswordEncoder passwordEncoder, UserWatchedMovieRepository userWatchedMovieRepository,
            UserWatchedTvShowRepository userWatchedTvShowRepository,
            UserFavoriteMovieRepository userFavoriteMovieRepository,
            UserFavoriteTvShowRepository userFavoriteTvShowRepository) {
        this.userRepository = userRepository;
        this.movieService = movieService;
        this.tvShowService = tvShowService;
        this.passwordEncoder = passwordEncoder;
        this.userWatchedMovieRepository = userWatchedMovieRepository;
        this.userWatchedTvShowRepository = userWatchedTvShowRepository;
        this.userFavoriteMovieRepository = userFavoriteMovieRepository;
        this.userFavoriteTvShowRepository = userFavoriteTvShowRepository;
    }

    /**
     * Creates a new user with hashed password
     *
     * @param user the user
     * @return the users
     */
    public Users createUser(Users user) {
        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);
        return userRepository.save(user);
    }

    /**
     * Gets userby id.
     *
     * @param id the id
     * @return the userby id
     */
    public Users getUserbyId(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    /**
     * Gets all users.
     *
     * @return the all users
     */
    public List<Users> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Checks login credentials using hashed password comparison
     *
     * @param username    the username
     * @param rawPassword the raw password
     * @return the boolean
     */
    public boolean checkLogin(String username, String rawPassword) {
        Optional<Users> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            Users user = userOpt.get();
            // Compare raw password with hashed password
            return passwordEncoder.matches(rawPassword, user.getPassword());
        }
        return false;
    }

    /**
     * Gets user by username
     *
     * @param username the username
     * @return the userby username
     */
    public Optional<Users> getUserbyUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * Updates user password (for future password change functionality)
     *
     * @param username    the username
     * @param newPassword the new password
     */
    public void updatePassword(String username, String newPassword) {
        Optional<Users> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent()) {
            Users user = userOpt.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        }
    }

    /**
     * Check if movie is in watched list boolean.
     *
     * @param userName the user name
     * @param movieId  the movie id
     * @return the boolean
     */
    public Boolean checkIfMovieIsInWatchedList(String userName, Long movieId) {
        try {
            Optional<Users> usersOptional = userRepository.findByUsername(userName);
            if (usersOptional.isPresent()) {
                Users user = usersOptional.get();
                Optional<Movie> movieOptional = movieService.getMovieByTmdbId(movieId);
                if (movieOptional.isPresent()) {
                    Movie movie = movieOptional.get();
                    return userWatchedMovieRepository.findByUserAndMovie(user, movie).isPresent();
                }
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error checking movie watched status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Check if movie is in favorite list boolean.
     *
     * @param userName the user name
     * @param movieId  the movie id
     * @return the boolean
     */
    public Boolean checkIfMovieIsInFavoriteList(String userName, Long movieId) {
        try {
            Optional<Users> usersOptional = userRepository.findByUsername(userName);
            if (usersOptional.isPresent()) {
                Users user = usersOptional.get();
                Optional<Movie> movieOptional = movieService.getMovieByTmdbId(movieId);
                if (movieOptional.isPresent()) {
                    Movie movie = movieOptional.get();
                    return userFavoriteMovieRepository.findByUserAndMovie(user, movie).isPresent();
                }
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error checking movie favorite status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Add movie to watched list boolean.
     *
     * @param userName the user name
     * @param movieId  the movie id
     * @return the boolean
     */
    public Boolean addMovieToWatchedList(String userName, Long movieId) {
        Users user = userRepository.findByUsername(userName).orElse(null);
        if (user != null) {
            // Check if already exists using the join entity repository
            Optional<Movie> movieOpt = movieService.getMovieByTmdbId(movieId);
            if (movieOpt.isPresent()) {
                Movie movie = movieOpt.get();

                // Check if already watched
                Optional<UserWatchedMovie> existingWatch = userWatchedMovieRepository.findByUserAndMovie(user, movie);
                if (existingWatch.isPresent()) {
                    return true; // Already watched
                }

                // Save movie if not already saved
                movieService.save(movie);

                // Create new watch entry with current timestamp
                UserWatchedMovie watchEntry = new UserWatchedMovie(user, movie, LocalDateTime.now());
                userWatchedMovieRepository.save(watchEntry);

                return true;
            }
        }
        return false;
    }

    /**
     * Add movie to favorite list boolean.
     *
     * @param userName the user name
     * @param movieId  the movie id
     * @return the boolean
     */
    public Boolean addMovieToFavoriteList(String userName, Long movieId) {
        Users user = userRepository.findByUsername(userName).orElse(null);
        if (user != null) {
            Optional<Movie> movieOpt = movieService.getMovieByTmdbId(movieId);
            if (movieOpt.isPresent()) {
                Movie movie = movieOpt.get();

                // Check if already favorited
                Optional<UserFavoriteMovie> existingFavorite = userFavoriteMovieRepository.findByUserAndMovie(user,
                        movie);
                if (existingFavorite.isPresent()) {
                    return true; // Already favorited
                }

                // Save movie if not already saved
                movieService.save(movie);

                // Create new favorite entry with current timestamp
                UserFavoriteMovie favoriteEntry = new UserFavoriteMovie(user, movie, LocalDateTime.now());
                userFavoriteMovieRepository.save(favoriteEntry);

                return true;
            }
        }
        return false;
    }

    /**
     * Remove movie from favorite list boolean.
     *
     * @param userName the user name
     * @param movieId  the movie id
     * @return the boolean
     */
    public Boolean removeMovieFromFavoriteList(String userName, Long movieId) {
        Users user = userRepository.findByUsername(userName).orElse(null);
        if (user != null) {
            Optional<Movie> movieOpt = movieService.getMovieByTmdbId(movieId);
            if (movieOpt.isPresent()) {
                Movie movie = movieOpt.get();
                Optional<UserFavoriteMovie> favoriteEntry = userFavoriteMovieRepository.findByUserAndMovie(user, movie);
                if (favoriteEntry.isPresent()) {
                    userFavoriteMovieRepository.delete(favoriteEntry.get());
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Remove movie from watched list boolean.
     *
     * @param userName the user name
     * @param movieId  the movie id
     * @return the boolean
     */
    public Boolean removeMovieFromWatchedList(String userName, Long movieId) {
        Users user = userRepository.findByUsername(userName).orElse(null);
        if (user != null) {
            Optional<Movie> movieOpt = movieService.getMovieByTmdbId(movieId);
            if (movieOpt.isPresent()) {
                Movie movie = movieOpt.get();
                Optional<UserWatchedMovie> watchEntry = userWatchedMovieRepository.findByUserAndMovie(user, movie);
                if (watchEntry.isPresent()) {
                    userWatchedMovieRepository.delete(watchEntry.get());
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check if tv show is in watched list boolean.
     *
     * @param userName the user name
     * @param tvShowId the tv show id
     * @return the boolean
     */
    public Boolean checkIfTvShowIsInWatchedList(String userName, Long tvShowId) {
        try {
            Optional<Users> usersOptional = userRepository.findByUsername(userName);
            if (usersOptional.isPresent()) {
                Users user = usersOptional.get();
                Optional<TvShow> tvShowOptional = tvShowService.getTvShowByTmdbId(tvShowId);
                if (tvShowOptional.isPresent()) {
                    TvShow tvShow = tvShowOptional.get();
                    return userWatchedTvShowRepository.findByUserAndTvShow(user, tvShow).isPresent();
                }
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error checking TV show watched status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Check if tv show is in favorite list boolean.
     *
     * @param userName the user name
     * @param tvShowId the tv show id
     * @return the boolean
     */
    public Boolean checkIfTvShowIsInFavoriteList(String userName, Long tvShowId) {
        try {
            Optional<Users> usersOptional = userRepository.findByUsername(userName);
            if (usersOptional.isPresent()) {
                Users user = usersOptional.get();
                Optional<TvShow> tvShowOptional = tvShowService.getTvShowByTmdbId(tvShowId);
                if (tvShowOptional.isPresent()) {
                    TvShow tvShow = tvShowOptional.get();
                    return userFavoriteTvShowRepository.findByUserAndTvShow(user, tvShow).isPresent();
                }
            }
            return false;
        } catch (Exception e) {
            System.err.println("Error checking TV show favorite status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Add tv show to watched list boolean.
     *
     * @param userName the user name
     * @param tvShowId the tv show id
     * @return the boolean
     */
    public Boolean addTvShowToWatchedList(String userName, Long tvShowId) {
        Users user = userRepository.findByUsername(userName).orElse(null);
        if (user != null) {
            // Check if already exists using the join entity repository
            Optional<TvShow> tvShowOpt = tvShowService.getTvShowByTmdbId(tvShowId);
            if (tvShowOpt.isPresent()) {
                TvShow tvShow = tvShowOpt.get();
                if (tvShow.getId() == null) {
                    tvShowService.save(tvShow);
                }
                // Check if already watched
                if (checkIfTvShowIsInWatchedList(userName, tvShowId)) {
                    return true; // Already watched
                }

                // Create new watch entry with current timestamp
                UserWatchedTvShow watchEntry = new UserWatchedTvShow(user, tvShow, LocalDateTime.now());
                userWatchedTvShowRepository.save(watchEntry);

                return true;
            }
        }
        return false;
    }

    /**
     * Add tv show to favorite list boolean.
     *
     * @param userName the user name
     * @param tvShowId the tv show id
     * @return the boolean
     */
    public Boolean addTvShowToFavoriteList(String userName, Long tvShowId) {
        System.out.println("We are in add favorite list");
        Users user = userRepository.findByUsername(userName).orElse(null);
        if (user != null) {
            System.out.println("User exists!");
            Optional<TvShow> tvShowOpt = tvShowService.getTvShowByTmdbId(tvShowId);
            if (tvShowOpt.isPresent()) {
                TvShow tvShow = tvShowOpt.get();

                // Check if already favorited
                if (checkIfTvShowIsInFavoriteList(userName, tvShowId)) {
                    return true;
                }
                TvShow saved = tvShowService.save(tvShow);

                // Create new favorite entry with current timestamp
                UserFavoriteTvShow favoriteEntry = new UserFavoriteTvShow(user, saved, LocalDateTime.now());
                userFavoriteTvShowRepository.save(favoriteEntry);

                return true;
            }
        }
        return false;
    }

    /**
     * Remove tv show from favorite list boolean.
     *
     * @param userName the user name
     * @param tvShowId the tv show id
     * @return the boolean
     */
    public Boolean removeTvShowFromFavoriteList(String userName, Long tvShowId) {
        Users user = userRepository.findByUsername(userName).orElse(null);
        if (user != null) {
            Optional<TvShow> tvShowOpt = tvShowService.getTvShowByTmdbId(tvShowId);
            if (tvShowOpt.isPresent()) {
                TvShow tvShow = tvShowOpt.get();
                Optional<UserFavoriteTvShow> favoriteEntry = userFavoriteTvShowRepository.findByUserAndTvShow(user,
                        tvShow);
                if (favoriteEntry.isPresent()) {
                    userFavoriteTvShowRepository.delete(favoriteEntry.get());
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Remove tv show from watched list boolean.
     *
     * @param userName the user name
     * @param tvShowId the tv show id
     * @return the boolean
     */
    public Boolean removeTvShowFromWatchedList(String userName, Long tvShowId) {
        Users user = userRepository.findByUsername(userName).orElse(null);
        if (user != null) {
            Optional<TvShow> tvShowOpt = tvShowService.getTvShowByTmdbId(tvShowId);
            if (tvShowOpt.isPresent()) {
                TvShow tvShow = tvShowOpt.get();
                Optional<UserWatchedTvShow> watchEntry = userWatchedTvShowRepository.findByUserAndTvShow(user, tvShow);
                if (watchEntry.isPresent()) {
                    userWatchedTvShowRepository.delete(watchEntry.get());
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Gets comprehensive user profile with statistics
     *
     * @param username the username
     * @return the user profile
     */
    public UserProfileDTO getUserProfile(String username) {
        Users user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        UserProfileDTO profile = new UserProfileDTO();
        profile.setId(user.getId());
        profile.setUsername(user.getUsername());

        // Set favorite lists with timestamps (with fallback)
        try {
            List<UserFavoriteMovie> favoriteMoviesWithTimestamps = userFavoriteMovieRepository
                    .findByUserOrderByFavoritedAtDesc(user);
            List<FavoriteMovieDTO> favoriteMovieDTOs = favoriteMoviesWithTimestamps.stream()
                    .map(ufm -> new FavoriteMovieDTO(ufm.getMovie(),
                            ufm.getFavoritedAt() != null ? ufm.getFavoritedAt() : LocalDateTime.now().minusDays(30)))
                    .collect(Collectors.toList());
            profile.setFavoriteMovies(favoriteMovieDTOs);
        } catch (Exception e) {
            System.err.println(
                    "Error fetching favorite movies with timestamps, falling back to basic list: " + e.getMessage());
            // Fallback to basic movie list without timestamps
            List<FavoriteMovieDTO> fallbackMovies = user.getFavoriteMovies().stream()
                    .map(movie -> new FavoriteMovieDTO(movie, LocalDateTime.now().minusDays(30)))
                    .collect(Collectors.toList());
            profile.setFavoriteMovies(fallbackMovies);
        }

        try {
            List<UserFavoriteTvShow> favoriteTvShowsWithTimestamps = userFavoriteTvShowRepository
                    .findByUserOrderByFavoritedAtDesc(user);
            List<FavoriteTvShowDTO> favoriteTvShowDTOs = favoriteTvShowsWithTimestamps.stream()
                    .map(uft -> new FavoriteTvShowDTO(uft.getTvShow(),
                            uft.getFavoritedAt() != null ? uft.getFavoritedAt() : LocalDateTime.now().minusDays(30)))
                    .collect(Collectors.toList());
            profile.setFavoriteTvShows(favoriteTvShowDTOs);
        } catch (Exception e) {
            System.err.println(
                    "Error fetching favorite TV shows with timestamps, falling back to basic list: " + e.getMessage());
            // Fallback to basic TV show list without timestamps
            List<FavoriteTvShowDTO> fallbackTvShows = user.getFavoriteTvShows().stream()
                    .map(tvShow -> new FavoriteTvShowDTO(tvShow, LocalDateTime.now().minusDays(30)))
                    .collect(Collectors.toList());
            profile.setFavoriteTvShows(fallbackTvShows);
        }

        // Set watched lists with timestamps (with fallback)
        try {
            List<UserWatchedMovie> watchedMoviesWithTimestamps = userWatchedMovieRepository
                    .findByUserOrderByWatchedAtDesc(user);
            List<WatchedMovieDTO> watchedMovieDTOs = watchedMoviesWithTimestamps.stream()
                    .map(uwm -> new WatchedMovieDTO(uwm.getMovie(),
                            uwm.getWatchedAt() != null ? uwm.getWatchedAt() : LocalDateTime.now().minusDays(30)))
                    .collect(Collectors.toList());
            profile.setWatchedMovies(watchedMovieDTOs);
        } catch (Exception e) {
            System.err.println(
                    "Error fetching watched movies with timestamps, falling back to basic list: " + e.getMessage());
            // Fallback to basic movie list without timestamps
            List<WatchedMovieDTO> fallbackMovies = user.getWatchedMovies().stream()
                    .map(movie -> new WatchedMovieDTO(movie, LocalDateTime.now().minusDays(30)))
                    .collect(Collectors.toList());
            profile.setWatchedMovies(fallbackMovies);
        }

        try {
            List<UserWatchedTvShow> watchedTvShowsWithTimestamps = userWatchedTvShowRepository
                    .findByUserOrderByWatchedAtDesc(user);
            List<WatchedTvShowDTO> watchedTvShowDTOs = watchedTvShowsWithTimestamps.stream()
                    .map(uwt -> new WatchedTvShowDTO(uwt.getTvShow(),
                            uwt.getWatchedAt() != null ? uwt.getWatchedAt() : LocalDateTime.now().minusDays(30)))
                    .collect(Collectors.toList());
            profile.setWatchedTvShows(watchedTvShowDTOs);
        } catch (Exception e) {
            System.err.println(
                    "Error fetching watched TV shows with timestamps, falling back to basic list: " + e.getMessage());
            // Fallback to basic TV show list without timestamps
            List<WatchedTvShowDTO> fallbackTvShows = user.getWatchedTvShows().stream()
                    .map(tvShow -> new WatchedTvShowDTO(tvShow, LocalDateTime.now().minusDays(30)))
                    .collect(Collectors.toList());
            profile.setWatchedTvShows(fallbackTvShows);
        }

        // Set totals
        profile.setTotalFavoriteMovies(user.getFavoriteMovies().size());
        profile.setTotalFavoriteTvShows(user.getFavoriteTvShows().size());
        profile.setTotalWatchedMovies(user.getWatchedMovies().size());
        profile.setTotalWatchedTvShows(user.getWatchedTvShows().size());

        // Calculate review statistics
        calculateReviewStatistics(profile, username);

        return profile;
    }

    private void calculateReviewStatistics(UserProfileDTO profile, String username) {
        // Get all movie reviews by user - we need to implement these methods
        List<MovieReview> movieReviews = getMovieReviewsByUsername(username);
        List<TvShowReview> tvShowReviews = getTvShowReviewsByUsername(username);

        profile.setTotalMovieReviews(movieReviews.size());
        profile.setTotalTvShowReviews(tvShowReviews.size());

        // Calculate average ratings
        if (!movieReviews.isEmpty()) {
            double avgMovieRating = movieReviews.stream()
                    .mapToInt(((@NonNull MovieReview movieReview) -> movieReview.getRating()))
                    .average()
                    .orElse(0.0);
            profile.setAverageMovieRating(avgMovieRating);
        }

        if (!tvShowReviews.isEmpty()) {
            double avgTvRating = tvShowReviews.stream()
                    .mapToInt(((@NonNull TvShowReview tvShowReview) -> tvShowReview.getRating()))
                    .average()
                    .orElse(0.0);
            profile.setAverageTvShowRating(avgTvRating);
        }

        // Get recent reviews (last 10) - Fixed the sorting and collection
        List<ReviewSummaryDTO> recentReviews = new ArrayList<>();

        // Add movie reviews
        movieReviews.stream()
                .filter(review -> review.getCreatedAt() != null) // Only reviews with creation date
                .sorted((r1, r2) -> r2.getCreatedAt().compareTo(r1.getCreatedAt()))
                .limit(5)
                .forEach(review -> {
                    try {
                        recentReviews.add(convertMovieReviewToSummary(review));
                    } catch (Exception e) {
                        System.err.println("Error converting movie review: " + e.getMessage());
                    }
                });

        // Add TV show reviews
        tvShowReviews.stream()
                .filter(review -> review.getCreatedAt() != null) // Only reviews with creation date
                .sorted((r1, r2) -> r2.getCreatedAt().compareTo(r1.getCreatedAt()))
                .limit(5)
                .forEach(review -> {
                    try {
                        recentReviews.add(convertTvReviewToSummary(review));
                    } catch (Exception e) {
                        System.err.println("Error converting TV show review: " + e.getMessage());
                    }
                });

        // Sort all reviews by date and limit to 10
        recentReviews.sort((r1, r2) -> r2.getCreatedAt().compareTo(r1.getCreatedAt()));
        List<ReviewSummaryDTO> finalRecentReviews = recentReviews.size() > 10
                ? new ArrayList<>(recentReviews.subList(0, 10))
                : recentReviews;

        System.out.println("Setting " + finalRecentReviews.size() + " recent reviews"); // Debug log
        profile.setRecentReviews(finalRecentReviews);
    }

    // Helper methods to get reviews by username - with better error handling
    private List<MovieReview> getMovieReviewsByUsername(String username) {
        try {
            List<MovieReview> reviews = movieService.getReviewsByUsername(username);
            System.out.println("MovieService returned " + reviews.size() + " reviews for " + username); // Debug
            return reviews;
        } catch (Exception e) {
            System.err.println("Error getting movie reviews for " + username + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<TvShowReview> getTvShowReviewsByUsername(String username) {
        try {
            List<TvShowReview> reviews = tvShowService.getReviewsByUsername(username);
            System.out.println("TvShowService returned " + reviews.size() + " reviews for " + username); // Debug
            return reviews;
        } catch (Exception e) {
            System.err.println("Error getting TV show reviews for " + username + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private ReviewSummaryDTO convertMovieReviewToSummary(MovieReview review) {
        return new ReviewSummaryDTO(
                review.getId(),
                "movie",
                review.getMovie().getTmdbId(),
                review.getMovie().getTitle(),
                review.getMovie().getPosterPath(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt());
    }

    private ReviewSummaryDTO convertTvReviewToSummary(TvShowReview review) {
        return new ReviewSummaryDTO(
                review.getId(),
                "tv",
                review.getTvShow().getTmdbId(),
                review.getTvShow().getName(),
                review.getTvShow().getPosterPath(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt());
    }
}
