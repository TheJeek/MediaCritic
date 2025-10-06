/**
 * TmdbController.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.controller;

import de.hsaalen.movieapp.service.TmdbApiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for handling TMDB API related endpoints.
 * Provides access to movie data from The Movie Database (TMDB) API.
 */
@RestController
@RequestMapping("/api/tmdb")
public class TmdbController {

    private final TmdbApiService tmdbApiService;

    /**
     * Constructs a TmdbController with the required TMDB API service.
     *
     * @param tmdbApiService The service for interacting with TMDB API
     */
    public TmdbController(TmdbApiService tmdbApiService) {
        this.tmdbApiService = tmdbApiService;
    }

    /**
     * Retrieves detailed information about a specific movie.
     *
     * @param id The TMDB ID of the movie to retrieve
     * @return JSON string containing movie details
     */
    @GetMapping("/movie/{id}")
    public String getMovie(@PathVariable Long id) {
        return tmdbApiService.getMovieById(id);
    }

    /**
     * Gets tv show.
     *
     * @param id the id
     * @return the tv show
     */
    @GetMapping("/tv/{id}")
    public String getTvShow(@PathVariable Long id) {
        return tmdbApiService.getTvShowById(id);
    }

    /**
     * Retrieves a list of currently popular movies.
     *
     * @return JSON string containing popular movies
     */
    @GetMapping("/movie/popular")
    public String getPopularMovies() {
        return tmdbApiService.getPopularMovies();
    }

    /**
     * Gets popular tv shows.
     *
     * @return the popular tv shows
     */
    @GetMapping("/tv/popular")
    public String getPopularTvShows() {
        return tmdbApiService.getPopularTvShows();
    }

    /**
     * Gets movie recommendations.
     *
     * @param movieId the movie id
     * @return the movie recommendations
     */
    @GetMapping("/movie/{movieId}/recommendation")
    public String getMovieRecommendations(@PathVariable String movieId) {
        return tmdbApiService.getMovieRecommendations(movieId);
    }

    /**
     * Gets tv show recommendations.
     *
     * @param tvId the tv id
     * @return the tv show recommendations
     */
    @GetMapping("/tv/{tvId}/recommendation")
    public String getTvShowRecommendations(@PathVariable String tvId) {
        return tmdbApiService.getTvShowRecommendations(tvId);
    }

    /**
     * Retrieves a list of movies fitting the query param
     *
     * @param query        the query
     * @param page         the page
     * @param includeAdult the include adult
     * @param language     the language
     * @param region       the region
     * @param year         the year
     * @return ResponseEntity containing a JSON string containing matching movies from the TMDB API
     */
    @GetMapping("/movie/search")
    public ResponseEntity<String> searchMovie(
            @RequestParam String query,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Boolean includeAdult,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) Integer year) {
        return ResponseEntity.ok(tmdbApiService.searchMovie(query, page, includeAdult, language, region, year));
    }

    /**
     * Search tv shows response entity.
     *
     * @param query            the query
     * @param page             the page
     * @param language         the language
     * @param firstAirDateYear the first air date year
     * @return the response entity
     */
    @GetMapping("/tv/search")
    public ResponseEntity<String> searchTvShows(
            @RequestParam String query,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String firstAirDateYear
    ) {
        String result = tmdbApiService.searchTvShows(query, page, language, firstAirDateYear);
        return ResponseEntity.ok(result);
    }

    /**
     * Search person response entity.
     *
     * @param query the query
     * @param page  the page
     * @return the response entity
     */
    @GetMapping("/person/search")
    public ResponseEntity<String> searchPerson(
            @RequestParam String query,
            @RequestParam(required = false) Integer page
    ) {
        String result = tmdbApiService.searchPerson(query, page);
        return ResponseEntity.ok(result);
    }

    /**
     * Gets person.
     *
     * @param personId the person id
     * @return the person
     */
    @GetMapping("/person/{personId}")
    public ResponseEntity<String> getPerson(@PathVariable Long personId) {
        String result = tmdbApiService.getPerson(personId);
        return ResponseEntity.ok(result);
    }

    /**
     * Gets person movie credits by id.
     *
     * @param personId the person id
     * @return the person movie credits by id
     */
    @GetMapping("/person/{personId}/movie-credits")
    public ResponseEntity<String> getPersonMovieCreditsById(@PathVariable Long personId) {
        String result = tmdbApiService.getPersonMovieCredits(personId);
        return ResponseEntity.ok(result);
    }

    /**
     * Gets person tv credits by id.
     *
     * @param personId the person id
     * @return the person tv credits by id
     */
    @GetMapping("/person/{personId}/tv-credits")
    public ResponseEntity<String> getPersonTvCreditsById(@PathVariable Long personId) {
        String result = tmdbApiService.getPersonTvCredits(personId);
        return ResponseEntity.ok(result);
    }

    /**
     * Search multi response entity.
     *
     * @param query the query
     * @param page  the page
     * @return the response entity
     */
    @GetMapping("/multi/search")
    public ResponseEntity<String> searchMulti(
            @RequestParam String query,
            @RequestParam(required = false) Integer page
    ) {
        String result = tmdbApiService.searchMulti(query, page);
        return ResponseEntity.ok(result);
    }

    /**
     * Retrieves reviews for a specific movie.
     *
     * @param movieId The TMDB ID of the movie to get reviews for
     * @param page    The TMDB review page number
     * @return JSON string containing movie reviews
     */
    @GetMapping("/movie/{movieId}/review")
    public ResponseEntity<String> getMovieReviewsById(
            @PathVariable String movieId,
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getMovieReviewsById(movieId, page));
    }

    /**
     * Gets tv show reviews by id.
     *
     * @param tvShowId the tv show id
     * @param page     the page
     * @return the tv show reviews by id
     */
    @GetMapping("/tv/{tvShowId}/review")
    public ResponseEntity<String> getTvShowReviewsById(
            @PathVariable String tvShowId,
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getTvShowReviewsById(tvShowId, page));
    }

    /**
     * Gets movie credits by id.
     *
     * @param movieId the movie id
     * @param page    the page
     * @return the movie credits by id
     */
    @GetMapping("/movie/{movieId}/credits")
    public ResponseEntity<String> getMovieCreditsById(
            @PathVariable String movieId,
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getMovieCreditsById(movieId, page));
    }

    /**
     * Gets tv show credits by id.
     *
     * @param tvShowId the tv show id
     * @param page     the page
     * @return the tv show credits by id
     */
    @GetMapping("/tv/{tvShowId}/credits")
    public ResponseEntity<String> getTvShowCreditsById(
            @PathVariable String tvShowId,
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getTvShowCreditsById(tvShowId, page));
    }

    /**
     * Discover tv show by genre id response entity.
     *
     * @param genreId the genre id
     * @param page    the page
     * @return the response entity
     */
    @GetMapping("/tv/genre/{genreId}")
    public ResponseEntity<String> discoverTvShowByGenreId(
            @PathVariable String genreId,
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.discoverTvShowByGenreId(genreId, page));
    }

    /**
     * Discover movie by genre id response entity.
     *
     * @param genreId the genre id
     * @param page    the page
     * @return the response entity
     */
    @GetMapping("/movie/genre/{genreId}")
    public ResponseEntity<String> discoverMovieByGenreId(
            @PathVariable String genreId,
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.discoverMovieByGenreId(genreId, page));
    }

    /**
     * Gets top rated movies.
     *
     * @param page the page
     * @return the top rated movies
     */
    @GetMapping("/movie/top-rated")
    public ResponseEntity<String> getTopRatedMovies(
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getTopRatedMovies(page));
    }

    /**
     * Gets top rated tv shows.
     *
     * @param page the page
     * @return the top rated tv shows
     */
    @GetMapping("/tv/top-rated")
    public ResponseEntity<String> getTopRatedTvShows(
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getTopRatedTvShows(page));
    }

    /**
     * Gets now playing movies.
     *
     * @param page the page
     * @return the now playing movies
     */
    @GetMapping("/movie/now-playing")
    public ResponseEntity<String> getNowPlayingMovies(
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getNowPlayingMovies(page));
    }

    /**
     * Gets now playing tv shows.
     *
     * @param page the page
     * @return the now playing tv shows
     */
    @GetMapping("/tv/now-playing")
    public ResponseEntity<String> getNowPlayingTvShows(
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getNowPlayingTvShows(page));
    }

    /**
     * Gets upcoming movies.
     *
     * @param page the page
     * @return the upcoming movies
     */
    @GetMapping("/movie/upcoming")
    public ResponseEntity<String> getUpcomingMovies(
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getUpcomingMovies(page));
    }

    /**
     * Gets upcoming tv shows.
     *
     * @param page the page
     * @return the upcoming tv shows
     */
    @GetMapping("/tv/upcoming")
    public ResponseEntity<String> getUpcomingTvShows(
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbApiService.getUpcomingTvShows(page));
    }


}
