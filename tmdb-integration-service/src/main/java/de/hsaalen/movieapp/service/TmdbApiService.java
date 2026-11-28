/**
 * TmdbApiService.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import reactor.core.publisher.Mono;

import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Implementation of the TmdbApiService interface.
 * Provides methods to fetch data from The Movie Database (TMDB) API.
 */
@Service
public class TmdbApiService {

    @Value("${tmdb.api.key}")
    private String apiKey;

    private final String baseUrl = "https://api.themoviedb.org/3";
    
    
    private final WebClient webClient;

    /**
     * Instantiates a new TmdbApi service.
     *
     * @param webclient              the web client
     */
    public TmdbApiService(WebClient webclient) {
        this.webClient = webclient;
    }

    /**
     * Helper method that encapsulates WebClient calls with proper error handling
     * @param url The URL to fetch data from
     * @return Mono<String> with the response body as string
     */
    private String useWebClient(String url) {
    return webClient.get()
            .uri(url)
            .retrieve()
            .bodyToMono(String.class)
            .switchIfEmpty(Mono.error(
                    new RuntimeException("Empty response from " + url)))
            .doOnError(error ->
                    System.err.println("WebClient error for URL " + url + ": " + error.getMessage()))
            .onErrorMap(ex -> {
                if (ex instanceof WebClientResponseException webEx) {
                    return new RuntimeException(
                            "Failed to fetch from " + url
                                    + " (HTTP " + webEx.getStatusCode().value() + "): "
                                    + webEx.getMessage(), ex);
                }

                return new RuntimeException(
                        "Failed to fetch from " + url + ": " + ex.getMessage(), ex);
            })
            .block();
    }


    /**
     * Retrieves detailed information about a specific movie from TMDB API.
     *
     * @param movieId The TMDB ID of the movie to retrieve
     * @return JSON string containing movie details from TMDB API
     */
    public String getMovieById(Long movieId) {
        String url = String.format("%s/movie/%d?api_key=%s", baseUrl, movieId, apiKey);
        return useWebClient(url);
    }


    /**
     * Gets tv show by id.
     *
     * @param tvShowId the tv show id
     * @return the tv show by id
     */
    public String getTvShowById(Long tvShowId) {
        String url = String.format("%s/tv/%d?api_key=%s", baseUrl, tvShowId, apiKey);
        return useWebClient(url);
    }

    /**
     * Retrieves reviews for a specific movie.
     *
     * @param movieId The TMDB ID of the movie to get reviews for
     * @param page    The TMDB review page number
     * @return JSON string containing movie reviews
     */
    public String getMovieReviewsById(String movieId, int page) {
        String url = String.format("%s/movie/%s/reviews?api_key=%s&page=%d", baseUrl, movieId, apiKey, page);
        return useWebClient(url);
    }


    /**
     * Gets tv show reviews by id.
     *
     * @param tvShowId the tv show id
     * @param page     the page
     * @return the tv show reviews by id
     */
    public String getTvShowReviewsById(String tvShowId, int page) {
        String url = String.format("%s/tv/%s/reviews?api_key=%s&page=%d", baseUrl, tvShowId, apiKey, page);
        return useWebClient(url);
    }

    /**
     * Retrieves a list of currently popular movies from TMDB API.
     *
     * @return JSON string containing popular movies from TMDB API
     */
    public String getPopularMovies() {
        String url = String.format("%s/movie/popular?api_key=%s", baseUrl, apiKey);
        return useWebClient(url);
    }

    /**
     * Gets popular tv shows.
     *
     * @return the popular tv shows
     */
    public String getPopularTvShows() {
        String url = String.format("%s/tv/popular?api_key=%s", baseUrl, apiKey);
        return useWebClient(url);
    }

    /**
     * Gets movie recommendations.
     *
     * @param movieId the movie id
     * @return the movie recommendations
     */
    public String getMovieRecommendations(String movieId) {
        String url = String.format("%s/movie/%s/recommendations?api_key=%s", baseUrl, movieId, apiKey);
        return useWebClient(url);
    }

    /**
     * Gets tv show recommendations.
     *
     * @param tvShowId the tv show id
     * @return the tv show recommendations
     */
    public String getTvShowRecommendations(String tvShowId) {
        String url = String.format("%s/tv/%s/recommendations?api_key=%s", baseUrl, tvShowId, apiKey);
        return useWebClient(url);
    }

    /**
     * Retrieves a list of movies that fit the search query
     *
     * @param query        the query
     * @param page         the page
     * @param includeAdult the include adult
     * @param language     the language
     * @param region       the region
     * @param year         the year
     * @return ResponseEntity containing a JSON string containing matching movies from the TMDB API
     */
    public String searchMovie(String query, Integer page, Boolean includeAdult, String language, String region, Integer year) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + "/search/movie")
                .queryParam("api_key", apiKey)
                .queryParam("query", query);

        if (page != null) builder.queryParam("page", page);
        if (includeAdult != null) builder.queryParam("include_adult", includeAdult);
        if (language != null && !language.isBlank()) builder.queryParam("language", language);
        if (region != null && !region.isBlank()) builder.queryParam("region", region);
        if (year != null) builder.queryParam("year", year);
        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Search tv shows string.
     *
     * @param query            the query
     * @param page             the page
     * @param language         the language
     * @param firstAirDateYear the first air date year
     * @return the string
     */
    public String searchTvShows(String query, Integer page, String language, String firstAirDateYear) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + "/search/tv")
                .queryParam("api_key", apiKey)
                .queryParam("query", query);

        if (page != null) builder.queryParam("page", page);
        if (language != null && !language.isBlank()) builder.queryParam("language", language);
        if (firstAirDateYear != null && !firstAirDateYear.isBlank()) {
            builder.queryParam("first_air_date_year", firstAirDateYear);
        }
        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Search person string.
     *
     * @param query the query
     * @param page  the page
     * @return the string
     */
    public String searchPerson(String query, Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + "/search/person")
                .queryParam("api_key", apiKey)
                .queryParam("query", query);

        if (page != null) builder.queryParam("page", page);
        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets person.
     *
     * @param personId the person id
     * @return the person
     */
    public String getPerson(Long personId) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/person/" + personId)
                .queryParam("api_key", apiKey);

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets person movie credits.
     *
     * @param personId the person id
     * @return the person movie credits
     */
    public String getPersonMovieCredits(Long personId) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/person/" + personId + "/movie_credits")
                .queryParam("api_key", apiKey);

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets person tv credits.
     *
     * @param personId the person id
     * @return the person tv credits
     */
    public String getPersonTvCredits(Long personId) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/person/" + personId + "/tv_credits")
                .queryParam("api_key", apiKey);

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Search multi string.
     *
     * @param query the query
     * @param page  the page
     * @return the string
     */
    public String searchMulti(String query, Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + "/search/multi")
                .queryParam("api_key", apiKey)
                .queryParam("query", query);

        if (page != null) builder.queryParam("page", page);
        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets movie credits by id.
     *
     * @param movieId the movie id
     * @param page    the page
     * @return the movie credits by id
     */
    public String getMovieCreditsById(String movieId, Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/movie/" + movieId + "/credits")
                .queryParam("api_key", apiKey);
        if (page != null) builder.queryParam("page", page);
        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets tv show credits by id.
     *
     * @param tvShowId the tv show id
     * @param page     the page
     * @return the tv show credits by id
     */
    public String getTvShowCreditsById(String tvShowId, Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/tv/" + tvShowId + "/credits")
                .queryParam("api_key", apiKey);
        if (page != null) builder.queryParam("page", page);
        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Discover tv show by genre id string.
     *
     * @param genreId the genre id
     * @param page    the page
     * @return the string
     */
    public String discoverTvShowByGenreId(String genreId, Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/discover/tv")
                .queryParam("api_key", apiKey)
                .queryParam("with_genres", genreId);

        if (page != null) {
            builder.queryParam("page", page);
        }

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Discover movie by genre id string.
     *
     * @param genreId the genre id
     * @param page    the page
     * @return the string
     */
    public String discoverMovieByGenreId(String genreId, Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/discover/movie")
                .queryParam("api_key", apiKey)
                .queryParam("with_genres", genreId);

        if (page != null) {
            builder.queryParam("page", page);
        }

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets top rated movies.
     *
     * @param page the page
     * @return the top rated movies
     */
    public String getTopRatedMovies(Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/movie/top_rated")
                .queryParam("api_key", apiKey);

        if (page != null) {
            builder.queryParam("page", page);
        }

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets now playing movies.
     *
     * @param page the page
     * @return the now playing movies
     */
    public String getNowPlayingMovies(Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/movie/now_playing")
                .queryParam("api_key", apiKey);

        if (page != null) {
            builder.queryParam("page", page);
        }

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets upcoming movies.
     *
     * @param page the page
     * @return the upcoming movies
     */
    public String getUpcomingMovies(Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/movie/upcoming")
                .queryParam("api_key", apiKey);

        if (page != null) {
            builder.queryParam("page", page);
        }

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets top rated tv shows.
     *
     * @param page the page
     * @return the top rated tv shows
     */
    public String getTopRatedTvShows(Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/tv/top_rated")
                .queryParam("api_key", apiKey);

        if (page != null) {
            builder.queryParam("page", page);
        }

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets now playing tv shows.
     *
     * @param page the page
     * @return the now playing tv shows
     */
    public String getNowPlayingTvShows(Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/tv/on_the_air")
                .queryParam("api_key", apiKey);

        if (page != null) {
            builder.queryParam("page", page);
        }

        String url = builder.toUriString();
        return useWebClient(url);
    }

    /**
     * Gets upcoming tv shows.
     *
     * @param page the page
     * @return the upcoming tv shows
     */
    public String getUpcomingTvShows(Integer page) {
        UriComponentsBuilder builder = UriComponentsBuilder
                .fromUriString(baseUrl + "/tv/airing_today")
                .queryParam("api_key", apiKey);

        if (page != null) {
            builder.queryParam("page", page);
        }

        String url = builder.toUriString();
        return useWebClient(url);
    }
}
