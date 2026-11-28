/**
 * TvShowService.java
 *
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */

package de.hsaalen.movieapp.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.hsaalen.movieapp.dto.PersonDTO;
import de.hsaalen.movieapp.dto.ReviewRequestDTO;
import de.hsaalen.movieapp.dto.ReviewResponseDTO;
import de.hsaalen.movieapp.dto.TmdbReviewPageDTO;
import de.hsaalen.movieapp.model.Genre;
import de.hsaalen.movieapp.model.TvShow;
import de.hsaalen.movieapp.model.TvShowReview;
import de.hsaalen.movieapp.model.Users;
import de.hsaalen.movieapp.repository.TvShowRepository;
import de.hsaalen.movieapp.repository.TvShowReviewRepository;
import de.hsaalen.movieapp.repository.UserRepository;
import reactor.core.publisher.Mono;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service responsible for managing Tv Shows and reviews.
 * Integrates with TMDB API for tvShow data and manages local reviews storage.
 */
@Service
public class TvShowService {

    private final ObjectMapper objectMapper;
    private final TvShowRepository tvShowRepository;
    private final WebClient webClient;
    private final TvShowReviewRepository tvShowReviewRepository;
    private final UserRepository userRepository;
    private final String tmdbUrlPrefix = "http://tmdb-integration-service:8001/api/";

    /**
     * Instantiates a new Tv show service.
     *
     * @param objectMapper           the object mapper
     * @param tvShowRepository       the tv show repository
     * @param webclient              the web client
     * @param tvShowReviewRepository the tv show review repository
     * @param userRepository         the user repository
     */
    public TvShowService(ObjectMapper objectMapper, TvShowRepository tvShowRepository, WebClient webclient,
            TvShowReviewRepository tvShowReviewRepository, UserRepository userRepository) {
        this.objectMapper = objectMapper;
        this.tvShowRepository = tvShowRepository;
        this.webClient = webclient;
        this.tvShowReviewRepository = tvShowReviewRepository;
        this.userRepository = userRepository;
    }

    /**
     * Helper method that encapsulates WebClient calls with proper error handling
     * 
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
                .doOnError(error -> System.err.println("WebClient error for URL " + url + ": " + error.getMessage()))
                .onErrorMap(ex -> {
                    if (ex instanceof WebClientResponseException webEx) {
                        return new RuntimeException(
                                "Failed to fetch from " + url
                                        + " (HTTP " + webEx.getStatusCode().value() + "): "
                                        + webEx.getMessage(),
                                ex);
                    }

                    return new RuntimeException(
                            "Failed to fetch from " + url + ": " + ex.getMessage(), ex);
                })
                .block();
    }

    /**
     * Gets popular tv shows.
     *
     * @return the popular tv shows
     */
    @Transactional
    public List<TvShow> getPopularTvShows() {
        try {
            String url = tmdbUrlPrefix + "tmdb/tv/popular";
            String tvShowJson = useWebClient(url);
            JsonNode rootNode = objectMapper.readTree(tvShowJson);
            JsonNode resultsNode = rootNode.path("results");
            List<TvShow> tvShowsFromTmdb = new ArrayList<>();
            if (resultsNode.isArray()) {
                for (JsonNode tvShowNode : resultsNode) {
                    Long tmdbId = tvShowNode.path("id").asLong();

                    // Try to get existing TV show from database with reviews
                    Optional<TvShow> existingTvShow = tvShowRepository.findByTmdbId(tmdbId);
                    if (existingTvShow.isPresent()) {
                        // Update existing TV show with fresh TMDB data but keep reviews
                        TvShow tvShow = existingTvShow.get();
                        tvShow.setPopularity(tvShowNode.path("popularity").asDouble());
                        tvShow.setVoteAverage(tvShowNode.path("vote_average").asDouble());
                        tvShow.setVoteCount(tvShowNode.path("vote_count").asInt());
                        // Update genres if needed
                        JsonNode genreIdsArray = tvShowNode.path("genre_ids");
                        if (genreIdsArray.isArray() && genreIdsArray.size() > 0) {
                            List<Genre> genres = new ArrayList<>();
                            for (JsonNode genreIdNode : genreIdsArray) {
                                long genreId = genreIdNode.asLong();
                                String genreName = getGenreNameById(genreId);
                                genres.add(new Genre(genreId, genreName));
                            }
                            tvShow.setGenres(genres);
                        }
                        tvShowsFromTmdb.add(tvShow);
                    } else {
                        // Create new TV show for shows not in database
                        TvShow tvShow = mapJsonNodeToTvShow(tvShowNode);
                        tvShowsFromTmdb.add(tvShow);
                    }
                }
            }
            return tvShowsFromTmdb;
        } catch (IOException e) {
            System.err.println("Error parsing popular tv shows JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Maps genre ID to genre name for common genres.
     * This is a fallback when only genre IDs are available.
     */
    private String getGenreNameById(long genreId) {
        return switch ((int) genreId) {
            case 28 -> "Action";
            case 12 -> "Adventure";
            case 16 -> "Animation";
            case 35 -> "Comedy";
            case 80 -> "Crime";
            case 99 -> "Documentary";
            case 18 -> "Drama";
            case 10751 -> "Family";
            case 14 -> "Fantasy";
            case 36 -> "History";
            case 27 -> "Horror";
            case 10402 -> "Music";
            case 9648 -> "Mystery";
            case 10749 -> "Romance";
            case 878 -> "Science Fiction";
            case 10770 -> "TV Movie";
            case 53 -> "Thriller";
            case 10752 -> "War";
            case 37 -> "Western";
            // TV-specific genres
            case 10759 -> "Action & Adventure";
            case 10762 -> "Kids";
            case 10763 -> "News";
            case 10764 -> "Reality";
            case 10765 -> "Sci-Fi & Fantasy";
            case 10766 -> "Soap";
            case 10767 -> "Talk";
            case 10768 -> "War & Politics";
            default -> "Unknown";
        };
    }

    /**
     * Gets tv recommendations.
     *
     * @param tvShowId the tv show id
     * @return the tv recommendations
     */
    public List<TvShow> getTvRecommendations(String tvShowId) {
        String url = tmdbUrlPrefix + "tmdb/tv/" + tvShowId + "/recommendation";
        String tvRecommendationsJson = useWebClient(url);
        return parseTvShowList(tvRecommendationsJson);
    }

    /**
     * Discover tv shows by genre id list.
     *
     * @param genreId the genre id
     * @return the list
     */
    public List<TvShow> discoverTvShowsByGenreId(String genreId) {
        String url = tmdbUrlPrefix + "tmdb/tv/genre/" + genreId;
        String tvRecommendationsJson = useWebClient(url);
        return parseTvShowList(tvRecommendationsJson);
    }

    private List<TvShow> parseTvShowList(String json) {
        try {
            JsonNode rootNode = objectMapper.readTree(json);
            JsonNode resultsNode = rootNode.path("results");

            List<TvShow> tvShowsFromTmdb = new ArrayList<>();
            if (resultsNode.isArray()) {
                for (JsonNode tvNode : resultsNode) {
                    tvShowsFromTmdb.add(mapJsonNodeToTvShow(tvNode));
                }
            }
            return tvShowsFromTmdb;
        } catch (IOException e) {
            System.err.println("Error parsing tvShow recommendations JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Search tv shows list.
     *
     * @param query            the query
     * @param page             the page
     * @param language         the language
     * @param firstAirDateYear the first air date year
     * @return the list
     */
    public List<TvShow> searchTvShows(String query, Integer page, String language, String firstAirDateYear) {
        String url = UriComponentsBuilder
                .fromUriString(tmdbUrlPrefix + "tmdb/tv/search")
                .queryParam("query", query)
                .queryParamIfPresent("page", Optional.ofNullable(page))
                .queryParamIfPresent("language", Optional.ofNullable(language))
                .queryParamIfPresent("firstAirDateYear", Optional.ofNullable(firstAirDateYear))
                .build()
                .toUriString();

        String searchedTvShowDetailsJson = useWebClient(url);

        return parseTvShowList(searchedTvShowDetailsJson);
    }

    /**
     * Gets top rated tv shows.
     *
     * @param page the page
     * @return the top rated tv shows
     */
    public List<TvShow> getTopRatedTvShows(Integer page) {
        String url = UriComponentsBuilder
                .fromUriString(tmdbUrlPrefix + "tmdb/tv/top-rated")
                .queryParamIfPresent("page", Optional.ofNullable(page))
                .build()
                .toUriString();
        String searchedTvShowDetailsJson = useWebClient(url);
        return parseTvShowList(searchedTvShowDetailsJson);
    }

    /**
     * Gets now playing tv shows.
     *
     * @param page the page
     * @return the now playing tv shows
     */
    public List<TvShow> getNowPlayingTvShows(Integer page) {
        String url = UriComponentsBuilder
                .fromUriString(tmdbUrlPrefix + "tmdb/tv/now-playing")
                .queryParamIfPresent("page", Optional.ofNullable(page))
                .build()
                .toUriString();
        String searchedTvShowDetailsJson = useWebClient(url);
        return parseTvShowList(searchedTvShowDetailsJson);
    }

    /**
     * Gets upcoming tv shows.
     *
     * @param page the page
     * @return the upcoming tv shows
     */
    public List<TvShow> getUpcomingTvShows(Integer page) {
        String url = UriComponentsBuilder
                .fromUriString(tmdbUrlPrefix + "tmdb/tv/upcoming")
                .queryParamIfPresent("page", Optional.ofNullable(page))
                .build()
                .toUriString();
        String searchedTvShowDetailsJson = useWebClient(url);
        return parseTvShowList(searchedTvShowDetailsJson);
    }

    /**
     * Updates an existing review
     *
     * @param reviewId              the review id
     * @param reviewRequest         the review request
     * @param authenticatedUsername the authenticated username
     * @return the review response dto
     */
    @Transactional
    public ReviewResponseDTO updateReview(Long reviewId, ReviewRequestDTO reviewRequest, String authenticatedUsername) {
        Optional<TvShowReview> reviewOpt = tvShowReviewRepository.findById(reviewId);

        if (reviewOpt.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found");
        }

        TvShowReview existingReview = reviewOpt.get();

        // Check if the authenticated user is the owner of the review
        if (!existingReview.getUser().getUsername().equals(authenticatedUsername)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only edit your own reviews");
        }

        // Update the review fields
        existingReview.setComment(reviewRequest.getComment());
        existingReview.setRating(reviewRequest.getRating());
        existingReview.setUpdatedAt(LocalDateTime.now());

        TvShowReview updatedReview = tvShowReviewRepository.save(existingReview);
        return ReviewResponseDTO.fromEntity(updatedReview);
    }

    /**
     * Add review review response dto.
     *
     * @param tvShowTmdbId  the tv show tmdb id
     * @param reviewRequest the review request
     * @return the review response dto
     */
    @Transactional
    public ReviewResponseDTO addReview(Long tvShowTmdbId, ReviewRequestDTO reviewRequest) {
        System.out.println("Review Request: " + reviewRequest.getUsername() + " " + reviewRequest.getComment() + " "
                + reviewRequest.getRating());
        Optional<TvShow> tvShow = tvShowRepository.findByTmdbId(tvShowTmdbId);
        if (tvShow.isEmpty()) {
            Optional<TvShow> fetchedTvShow = getTvShowByTmdbId(tvShowTmdbId);
            if (fetchedTvShow.isPresent()) {
                tvShow = fetchedTvShow;
                tvShowRepository.save(fetchedTvShow.get());
            } else {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "TvShow not found with TMDB ID: " + tvShowTmdbId);
            }
        }

        Users user = userRepository.findByUsername(reviewRequest.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User not found: " + reviewRequest.getUsername()));

        TvShowReview newTvShowReview = new TvShowReview();
        newTvShowReview.setComment(reviewRequest.getComment());
        newTvShowReview.setRating(reviewRequest.getRating());
        newTvShowReview.setUser(user);
        newTvShowReview.setTvShow(tvShow.get());

        TvShowReview savedReview = tvShowReviewRepository.save(newTvShowReview);
        return ReviewResponseDTO.fromEntity(savedReview);
    }

    /**
     * Delete review boolean.
     *
     * @param reviewId              the review id
     * @param authenticatedUsername the authenticated username
     * @return the boolean
     */
    @Transactional
    public boolean deleteReview(Long reviewId, String authenticatedUsername) {
        Optional<TvShowReview> reviewOpt = tvShowReviewRepository.findById(reviewId);

        if (reviewOpt.isEmpty()) {
            return false;
        }

        TvShowReview review = reviewOpt.get();

        // Check if the authenticated user is the owner of the review
        if (!review.getUser().getUsername().equals(authenticatedUsername)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own reviews");
        }

        tvShowReviewRepository.deleteById(reviewId);
        return true;
    }

    /**
     * Gets tv show by tmdb id.
     *
     * @param tmdbTvShowId the tmdb tv show id
     * @return the tv show by tmdb id
     */
    @Transactional
    public Optional<TvShow> getTvShowByTmdbId(Long tmdbTvShowId) {
        Optional<TvShow> tvShowOptional = tvShowRepository.findByTmdbId(tmdbTvShowId);
        if (tvShowOptional.isPresent()) {
            return tvShowOptional;
        }

        try {
            String url = tmdbUrlPrefix + "tmdb/tv/" + tmdbTvShowId;
            String tvShowDetailsJson = useWebClient(url);

            if (tvShowDetailsJson == null || tvShowDetailsJson.isEmpty()) {
                System.err.println("TMDB API returned empty response for tvShow ID: " + tmdbTvShowId);
                return Optional.empty();
            }

            JsonNode tvShowNode = objectMapper.readTree(tvShowDetailsJson);
            TvShow tvShowFromTmdb = mapJsonNodeToTvShow(tvShowNode);
            return Optional.of(tvShowFromTmdb);

        } catch (NumberFormatException e) {
            System.err.println("Invalid tvShow ID format provided (should be Long): " + tmdbTvShowId + ". Error: "
                    + e.getMessage());
            return Optional.empty();
        } catch (IOException e) {
            System.err.println("Error parsing tvShow details JSON for TMDB ID " + tmdbTvShowId + ": " + e.getMessage());
            return Optional.empty();
        } catch (Exception e) {
            System.err.println(
                    "Error calling TMDB API or processing details for TMDB ID " + tmdbTvShowId + ": " + e.getMessage());
            e.printStackTrace();
            return Optional.empty();
        }
    }

    private TvShow mapJsonNodeToTvShow(JsonNode tvShowNode) {
        JsonNode genresArray = tvShowNode.path("genres");
        JsonNode genreIdsArray = tvShowNode.path("genre_ids");
        List<Genre> genres = new ArrayList<>();

        // Check if we have full genre objects with names (from TV show details
        // endpoint)
        if (genresArray.isArray() && genresArray.size() > 0) {
            for (JsonNode genreNode : genresArray) {
                long genreId = genreNode.path("id").asLong();
                String genreName = genreNode.path("name").asText();
                genres.add(new Genre(genreId, genreName));
            }
        }
        // If we only have genre IDs (from popular/search endpoints), use mapping
        else if (genreIdsArray.isArray() && genreIdsArray.size() > 0) {
            for (JsonNode genreIdNode : genreIdsArray) {
                long genreId = genreIdNode.asLong();
                String genreName = getGenreNameById(genreId);
                genres.add(new Genre(genreId, genreName));
            }
        }

        return new TvShow(
                tvShowNode.path("id").asLong(),
                tvShowNode.path("name").asText(),
                genres,
                tvShowNode.path("overview").asText(),
                tvShowNode.path("popularity").asDouble(),
                tvShowNode.path("poster_path").asText(),
                tvShowNode.path("first_air_date").asText(),
                tvShowNode.path("vote_average").asDouble(),
                tvShowNode.path("vote_count").asInt());
    }

    /**
     * Fetch tmdb reviews tmdb review page dto.
     *
     * @param tvShowId the tv show id
     * @param page     the page
     * @return the tmdb review page dto
     */
    @Transactional
    public TmdbReviewPageDTO fetchTmdbReviews(String tvShowId, int page) {
        try {
            // Build URL with query parameter
            String url = UriComponentsBuilder.fromUriString(tmdbUrlPrefix + "tmdb/tv/" + tvShowId + "/review")
                    .queryParam("page", page)
                    .toUriString();
            String tmdbReviewPage = useWebClient(url);

            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(tmdbReviewPage, TmdbReviewPageDTO.class);
        } catch (Exception e) {
            return new TmdbReviewPageDTO();
        }
    }

    /**
     * Save.
     *
     * @param tvShow the tv show
     * @return the tv show
     */
    public TvShow save(TvShow tvShow) {
        return tvShowRepository.save(tvShow);
    }

    /**
     * Get all TV show reviews by a specific username
     *
     * @param username the username
     * @return the reviews by username
     */
    public List<TvShowReview> getReviewsByUsername(String username) {
        return tvShowReviewRepository.findByUserUsername(username);
    }

    /**
     * Gets tv show credits by id.
     *
     * @param tvShowId the tv show id
     * @return the tv show credits by id
     */
    public List<PersonDTO> getTvShowCreditsById(String tvShowId) {
        try {
            String url = tmdbUrlPrefix + "tmdb/tv/" + tvShowId + "/credits";
            String creditsDetailsJson = useWebClient(url);

            if (creditsDetailsJson == null || creditsDetailsJson.isEmpty()) {
                System.err.println("TMDB API returned empty response for Tv Show ID: " + tvShowId);
                return new ArrayList<>();
            }

            JsonNode creditsNode = objectMapper.readTree(creditsDetailsJson);
            JsonNode resultsNode = creditsNode.path("cast");

            List<PersonDTO> creditsFromTmdb = new ArrayList<>();
            if (resultsNode.isArray()) {
                for (JsonNode personNode : resultsNode) {
                    PersonDTO person = new PersonDTO(
                            personNode.path("id").asLong(),
                            personNode.path("name").asText(),
                            personNode.path("adult").asBoolean(),
                            personNode.path("profile_path").asText(),
                            personNode.path("popularity").asDouble(),
                            personNode.path("known_for_department").asText());
                    creditsFromTmdb.add(person);
                }
            }
            return creditsFromTmdb;
        } catch (Exception e) {
            System.err.println("Error: " + e);
            return new ArrayList<>();
        }
    }

    /**
     * Gets person tv credits.
     *
     * @param personId the person id
     * @return the person tv credits
     */
    public List<TvShow> getPersonTvCredits(Long personId) {
        try {
            String url = tmdbUrlPrefix + "tmdb/person/" + personId + "/tv-credits";
            String tvShowJson = useWebClient(url);
            JsonNode rootNode = objectMapper.readTree(tvShowJson);
            JsonNode resultsNode = rootNode.path("cast");
            List<TvShow> tvShowsFromTmdb = new ArrayList<>();
            if (resultsNode.isArray()) {
                for (JsonNode tvShowNode : resultsNode) {
                    Long tmdbId = tvShowNode.path("id").asLong();

                    // Try to get existing TV show from database with reviews
                    Optional<TvShow> existingTvShow = tvShowRepository.findByTmdbId(tmdbId);
                    if (existingTvShow.isPresent()) {
                        // Update existing TV show with fresh TMDB data but keep reviews
                        TvShow tvShow = existingTvShow.get();
                        tvShow.setPopularity(tvShowNode.path("popularity").asDouble());
                        tvShow.setVoteAverage(tvShowNode.path("vote_average").asDouble());
                        tvShow.setVoteCount(tvShowNode.path("vote_count").asInt());
                        // Update genres if needed
                        JsonNode genreIdsArray = tvShowNode.path("genre_ids");
                        if (genreIdsArray.isArray() && genreIdsArray.size() > 0) {
                            List<Genre> genres = new ArrayList<>();
                            for (JsonNode genreIdNode : genreIdsArray) {
                                long genreId = genreIdNode.asLong();
                                String genreName = getGenreNameById(genreId);
                                genres.add(new Genre(genreId, genreName));
                            }
                            tvShow.setGenres(genres);
                        }
                        tvShowsFromTmdb.add(tvShow);
                    } else {
                        // Create new TV show for shows not in database
                        TvShow tvShow = mapJsonNodeToTvShow(tvShowNode);
                        tvShowsFromTmdb.add(tvShow);
                    }
                }
            }
            return tvShowsFromTmdb;
        } catch (IOException e) {
            System.err.println("Error parsing person tv show credits JSON: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
