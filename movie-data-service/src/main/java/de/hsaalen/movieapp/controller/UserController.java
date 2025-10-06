/**
 * UserController.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.controller;

import de.hsaalen.movieapp.dto.UserProfileDTO;
import de.hsaalen.movieapp.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * REST controller for handling user-related endpoints.
 * Currently provides functionality for user authentication.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    /**
     * Constructs a UserController with the required MovieService.
     *
     * @param userService The service to handle user authentication
     */
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    private String getAuthenticatedUsername() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if (username == null || username.equals("anonymousUser")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        return username;
    }

    /**
     * Handles user login requests.
     *
     * @param loginRequest The login credentials
     * @return ResponseEntity with username if login successful, or error status
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        boolean loginSuccess = userService.checkLogin(loginRequest.getUsername(), loginRequest.getPassword());

        if (loginSuccess) {
            return ResponseEntity.ok(Map.of("username", loginRequest.getUsername()));
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid username or password"));
        }
    }

    /**
     * Get user profile with statistics
     *
     * @param username the username
     * @return the user profile
     */
    @GetMapping("/profile/{username}")
    public ResponseEntity<UserProfileDTO> getUserProfile(@PathVariable String username) {
        try {
            UserProfileDTO profile = userService.getUserProfile(username);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Check if movie is in watched list response entity.
     *
     * @param movieId  the movie id
     * @param userName the user name
     * @return the response entity
     */
    @GetMapping("/watched/{userName}/movie/{movieId}")
    public ResponseEntity<Boolean> checkIfMovieIsInWatchedList(
            @PathVariable Long movieId,
            @PathVariable String userName) {
        //Once a Movie Detail page is loaded you need to know if the movie is on the users watchlist
        return ResponseEntity.ok(this.userService.checkIfMovieIsInWatchedList(userName, movieId));
    }

    /**
     * Check if movie is in favorite list response entity.
     *
     * @param movieId  the movie id
     * @param userName the user name
     * @return the response entity
     */
    @GetMapping("/favorite/{userName}/movie/{movieId}")
    public ResponseEntity<Boolean> checkIfMovieIsInFavoriteList(
            @PathVariable Long movieId,
            @PathVariable String userName) {
        //Once a Movie Detail page is loaded you need to know if the movie is on the users favorite list
        return ResponseEntity.ok(this.userService.checkIfMovieIsInFavoriteList(userName, movieId));
    }

    /**
     * Check if tv show is in watched list response entity.
     *
     * @param tvShowId the tv show id
     * @param userName the user name
     * @return the response entity
     */
    @GetMapping("/watched/{userName}/tv/{tvShowId}")
    public ResponseEntity<Boolean> checkIfTvShowIsInWatchedList(
            @PathVariable Long tvShowId,
            @PathVariable String userName) {
        //Once a Tv Show Detail page is loaded you need to know if the Tv Show is on the users watchlist
        return ResponseEntity.ok(this.userService.checkIfTvShowIsInWatchedList(userName, tvShowId));
    }

    /**
     * Check if tv show is in favorite list response entity.
     *
     * @param tvShowId the tv show id
     * @param userName the user name
     * @return the response entity
     */
    @GetMapping("/favorite/{userName}/tv/{tvShowId}")
    public ResponseEntity<Boolean> checkIfTvShowIsInFavoriteList(
            @PathVariable Long tvShowId,
            @PathVariable String userName) {
        //Once a Tv Show Detail page is loaded you need to know if the Tv Show is on the users favorite list
        return ResponseEntity.ok(this.userService.checkIfTvShowIsInFavoriteList(userName, tvShowId));
    }

    /**
     * Add movie to watched list response entity.
     *
     * @param movieId  the movie id
     * @param userName the user name
     * @return the response entity
     */
    @PostMapping("/watched/{userName}/movie/{movieId}")
    public ResponseEntity<Boolean> addMovieToWatchedList(
            @PathVariable Long movieId,
            @PathVariable String userName
    ) {
        return ResponseEntity.ok(userService.addMovieToWatchedList(userName, movieId));
    }

    /**
     * Add movie to favorite list response entity.
     *
     * @param movieId  the movie id
     * @param userName the user name
     * @return the response entity
     */
    @PostMapping("/favorite/{userName}/movie/{movieId}")
    public ResponseEntity<Boolean> addMovieToFavoriteList(
            @PathVariable Long movieId,
            @PathVariable String userName
    ) {
        return ResponseEntity.ok(userService.addMovieToFavoriteList(userName, movieId));
    }

    /**
     * Remove movie from user favorite list response entity.
     *
     * @param movieId  the movie id
     * @param userName the user name
     * @return the response entity
     */
    @DeleteMapping("/favorite/{userName}/movie/{movieId}")
    public ResponseEntity<Boolean> removeMovieFromUserFavoriteList(
            @PathVariable Long movieId,
            @PathVariable String userName
    ) {
        return ResponseEntity.ok(userService.removeMovieFromFavoriteList(userName, movieId));
    }

    /**
     * Remove movie from user watched list response entity.
     *
     * @param movieId  the movie id
     * @param userName the user name
     * @return the response entity
     */
    @DeleteMapping("/watched/{userName}/movie/{movieId}")
    public ResponseEntity<Boolean> removeMovieFromUserWatchedList(
            @PathVariable Long movieId,
            @PathVariable String userName
    ) {
        return ResponseEntity.ok(userService.removeMovieFromWatchedList(userName, movieId));
    }

    /**
     * Add tv show to user watched list response entity.
     *
     * @param tvShowId the tv show id
     * @param userName the user name
     * @return the response entity
     */
    @PostMapping("/watched/{userName}/tv/{tvShowId}")
    public ResponseEntity<Boolean> addTvShowToUserWatchedList(
            @PathVariable Long tvShowId,
            @PathVariable String userName
    ) {
        return ResponseEntity.ok(userService.addTvShowToWatchedList(userName, tvShowId));
    }

    /**
     * Add tv show to user favorite list response entity.
     *
     * @param tvShowId the tv show id
     * @param userName the user name
     * @return the response entity
     */
    @PostMapping("/favorite/{userName}/tv/{tvShowId}")
    public ResponseEntity<Boolean> addTvShowToUserFavoriteList(
            @PathVariable Long tvShowId,
            @PathVariable String userName
    ) {
        return ResponseEntity.ok(userService.addTvShowToFavoriteList(userName, tvShowId));
    }

    /**
     * Remove tv show from user favorite list response entity.
     *
     * @param tvShowId the tv show id
     * @param userName the user name
     * @return the response entity
     */
    @DeleteMapping("/favorite/{userName}/tv/{tvShowId}")
    public ResponseEntity<Boolean> removeTvShowFromUserFavoriteList(
            @PathVariable Long tvShowId,
            @PathVariable String userName
    ) {
        return ResponseEntity.ok(userService.removeTvShowFromFavoriteList(userName, tvShowId));
    }

    /**
     * Remove tv show from user watched list response entity.
     *
     * @param tvShowId the tv show id
     * @param userName the user name
     * @return the response entity
     */
    @DeleteMapping("/watched/{userName}/tv/{tvShowId}")
    public ResponseEntity<Boolean> removeTvShowFromUserWatchedList(
            @PathVariable Long tvShowId,
            @PathVariable String userName
    ) {
        return ResponseEntity.ok(userService.removeTvShowFromWatchedList(userName, tvShowId));
    }

    /**
     * Inner class representing a login request payload.
     */
    public static class LoginRequest {
        private String username;
        private String password;

        /**
         * Gets username.
         *
         * @return The username from the login request
         */
        public String getUsername() {
            return username;
        }

        /**
         * Sets username.
         *
         * @param username The username to set
         */
        public void setUsername(String username) {
            this.username = username;
        }

        /**
         * Gets password.
         *
         * @return The password from the login request
         */
        public String getPassword() {
            return password;
        }

        /**
         * Sets password.
         *
         * @param password The password to set
         */
        public void setPassword(String password) {
            this.password = password;
        }
    }
}