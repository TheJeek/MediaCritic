/**
 * PersonController.java
 *
 * @author Jonas Lanz
 */

package de.hsaalen.movieapp.controller;

import de.hsaalen.movieapp.dto.MovieResponseDTO;
import de.hsaalen.movieapp.dto.PersonDTO;
import de.hsaalen.movieapp.dto.TvShowResponseDTO;
import de.hsaalen.movieapp.model.Movie;
import de.hsaalen.movieapp.model.TvShow;
import de.hsaalen.movieapp.service.MovieService;
import de.hsaalen.movieapp.service.PersonService;
import de.hsaalen.movieapp.service.TvShowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for handling person-related endpoints.
 * Provides endpoints for retrieving person information.
 */
@RestController
@RequestMapping("/api/person")
public class PersonController {

    private static final Logger logger = LoggerFactory.getLogger(PersonController.class);
    private final PersonService personService;
    private final MovieService movieService;
    private final TvShowService tvShowService;

    /**
     * Instantiates a new Person controller.
     *
     * @param personService the person service
     * @param movieService  the movie service
     * @param tvShowService the tv show service
     */
    @Autowired
    public PersonController(PersonService personService, MovieService movieService, TvShowService tvShowService) {
        this.personService = personService;
        this.movieService = movieService;
        this.tvShowService = tvShowService;
    }

    /**
     * Search person response entity.
     *
     * @param query the query
     * @param page  the page
     * @return the response entity
     */
    @GetMapping("/search")
    public ResponseEntity<List<PersonDTO>> searchPerson(
            @RequestParam String query,
            @RequestParam(required = false) Integer page
    ) {
        try {
            if (query == null || query.trim().isEmpty()) {
                logger.warn("Empty search query provided");
                return ResponseEntity.badRequest().build();
            }

            List<PersonDTO> searchResults = personService.searchPerson(query.trim(), page);
            return ResponseEntity.ok(searchResults);
        } catch (Exception e) {
            logger.error("Error searching Person with query: {}", query, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets person.
     *
     * @param personId the person id
     * @return the person
     */
    @GetMapping("/{personId}")
    public ResponseEntity<PersonDTO> getPerson(@PathVariable Long personId) {
        try {
            PersonDTO personResult = personService.getPerson(personId);
            return ResponseEntity.ok(personResult);
        } catch (Exception e) {
            logger.error("Error searching Person with ID: {}", personId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets person movie credits.
     *
     * @param personId the person id
     * @return the person movie credits
     */
    @GetMapping("/{personId}/movie-credits")
    public ResponseEntity<List<MovieResponseDTO>> getPersonMovieCredits(@PathVariable Long personId) {
        try {
            List<Movie> personMovieCredits = movieService.getPersonMovieCredits(personId);
            List<MovieResponseDTO> movieDTOs = personMovieCredits.stream()
                    .map(movie -> MovieResponseDTO.fromEntity(movie))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(movieDTOs);
        } catch (Exception e) {
            logger.error("Error searching Person Movie Credits with ID: {}", personId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets person tv credits.
     *
     * @param personId the person id
     * @return the person tv credits
     */
    @GetMapping("/{personId}/tv-credits")
    public ResponseEntity<List<TvShowResponseDTO>> getPersonTvCredits(@PathVariable Long personId) {
        try {
            List<TvShow> personMovieCredits = tvShowService.getPersonTvCredits(personId);
            List<TvShowResponseDTO> tvShowDTOs = personMovieCredits.stream()
                    .map(tvShow -> TvShowResponseDTO.fromEntity(tvShow))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(tvShowDTOs);
        } catch (Exception e) {
            logger.error("Error searching Person Tv Show Credits with ID: {}", personId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets movie credits.
     *
     * @param movieId the movie id
     * @return the movie credits
     */
    @GetMapping("/movie/{movieId}/credits")
    public ResponseEntity<List<PersonDTO>> getMovieCredits(@PathVariable String movieId) {
        try {
            List<PersonDTO> movieCredits = movieService.getMovieCreditsById(movieId);
            return ResponseEntity.ok(movieCredits);
        } catch (Exception e) {
            logger.error("Error searching movie credits: {}", movieId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets tv show credits.
     *
     * @param tvShowId the tv show id
     * @return the tv show credits
     */
    @GetMapping("/tv/{tvShowId}/credits")
    public ResponseEntity<List<PersonDTO>> getTvShowCredits(@PathVariable String tvShowId) {
        try {
            List<PersonDTO> tvShowCredits = tvShowService.getTvShowCreditsById(tvShowId);
            return ResponseEntity.ok(tvShowCredits);
        } catch (Exception e) {
            logger.error("Error searching Tv Show credits: {}", tvShowId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
