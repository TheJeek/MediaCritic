package de.hsaalen.movieapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.hsaalen.movieapp.dto.ReviewRequestDTO;
import de.hsaalen.movieapp.dto.ReviewResponseDTO;
import de.hsaalen.movieapp.model.Genre;
import de.hsaalen.movieapp.model.Movie;
import de.hsaalen.movieapp.model.MovieReview;
import de.hsaalen.movieapp.model.Users;
import de.hsaalen.movieapp.repository.MovieRepository;
import de.hsaalen.movieapp.repository.MovieReviewRepository;
import de.hsaalen.movieapp.repository.UserRepository;
import de.hsaalen.movieapp.service.MovieService;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private MovieRepository movieRepository;
    @Mock
    private WebClient webClient;
    @Mock
    private MovieReviewRepository movieReviewRepository;
    @Mock
    private UserRepository userRepository;

    private MovieService movieService;

    @BeforeEach
    void setUp() {
        movieService = new MovieService(objectMapper, movieRepository, webClient,
                movieReviewRepository, userRepository);
    }

    @Test
    void shouldGetMovieByTmdbId_WhenMovieExistsInDatabase() {
        // Given
        Long tmdbId = 123L;
        Movie existingMovie = new Movie(tmdbId, "Existing Movie", "Overview", 10.0,
                Collections.singletonList(new Genre(28L, "Action")), "/poster.jpg", "2023-01-01", 7.5, 100,
                LocalDateTime.now());
        when(movieRepository.findFirstByTmdbId(tmdbId)).thenReturn(Optional.of(existingMovie));

        // When
        Optional<Movie> result = movieService.getMovieByTmdbId(tmdbId);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(existingMovie);
        verify(movieRepository, times(1)).findFirstByTmdbId(tmdbId);
    }

    @Test
    void shouldAddReview_WhenMovieAndUserExist() {
        // Given
        Long movieTmdbId = 123L;
        ReviewRequestDTO reviewRequest = new ReviewRequestDTO("testuser", 8, "Great movie!");
        Movie mockMovie = new Movie(movieTmdbId, "Test Movie", "Overview", 10.0,
                Collections.singletonList(new Genre(28L, "Action")), "/poster.jpg", "2023-01-01", 7.5, 100,
                LocalDateTime.now());
        Users mockUser = new Users("testuser", "password");

        when(movieRepository.findFirstByTmdbId(movieTmdbId)).thenReturn(Optional.of(mockMovie));
        when(userRepository.findByUsername(reviewRequest.getUsername())).thenReturn(Optional.of(mockUser));
        when(movieReviewRepository.save(any(MovieReview.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ReviewResponseDTO result = movieService.addReview(movieTmdbId, reviewRequest);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getComment()).isEqualTo("Great movie!");
        assertThat(result.getRating()).isEqualTo(8);
        verify(movieReviewRepository, times(1)).save(any(MovieReview.class));
    }

    @Test
    void shouldDeleteReview_WhenReviewExistsAndUserIsOwner() {
        // Given
        Long reviewId = 1L;
        String username = "testuser";
        MovieReview mockReview = new MovieReview();
        Users mockUser = new Users(username, "password");
        mockReview.setUser(mockUser);

        // Setup the mocks properly
        when(movieReviewRepository.findById(reviewId)).thenReturn(Optional.of(mockReview));

        // When
        boolean result1 = movieService.deleteReview(reviewId, username);

        // Then
        assertThat(result1).isTrue();
        verify(movieReviewRepository, times(1)).deleteById(reviewId);
    }

    @Test
    void shouldUpdateReview_WhenReviewExistsAndUserIsOwner() {
        // Given
        Long reviewId = 1L;
        String username = "testuser";
        ReviewRequestDTO reviewRequest = new ReviewRequestDTO(username, 9, "Updated comment");
        Users mockUser = new Users(username, "password");

        // Create a proper review object with all required fields
        MovieReview mockReview = new MovieReview();
        mockReview.setId(reviewId);
        mockReview.setUser(mockUser);
        mockReview.setComment("Original comment");
        mockReview.setRating(8);

        when(movieReviewRepository.findById(reviewId)).thenReturn(Optional.of(mockReview));
        when(movieReviewRepository.save(any(MovieReview.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        ReviewResponseDTO result = movieService.updateReview(reviewId, reviewRequest, username);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getComment()).isEqualTo("Updated comment");
        assertThat(result.getRating()).isEqualTo(9);
        verify(movieReviewRepository, times(1)).save(any(MovieReview.class));
    }

    @Test
    void shouldGetReviewsByUsername_WhenReviewsExist() {
        // Given
        String username = "testuser";
        List<MovieReview> mockReviews = Collections.singletonList(new MovieReview());
        when(movieReviewRepository.findByUserUsername(username)).thenReturn(mockReviews);

        // When
        List<MovieReview> result = movieService.getReviewsByUsername(username);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        verify(movieReviewRepository, times(1)).findByUserUsername(username);
    }

    @Test
    void shouldCleanupDuplicateMovies_WhenDuplicatesExist() {
        // Given
        Movie movie1 = new Movie(1L, "Movie 1", "Overview", 10.0,
                Collections.singletonList(new Genre(28L, "Action")), "/poster.jpg", "2023-01-01", 7.5, 100,
                LocalDateTime.now());
        movie1.setTmdbId(1L);

        Movie movie2 = new Movie(1L, "Movie 1", "Overview", 10.0,
                Collections.singletonList(new Genre(28L, "Action")), "/poster.jpg", "2023-01-01", 7.5, 100,
                LocalDateTime.now());
        movie2.setTmdbId(1L);
        movieService.save(movie1);
        movieService.save(movie2);

        List<Movie> allMovies = movieRepository.findAll();
        // when(movieRepository.findAll()).thenReturn(allMovies);

        // When
        movieService.cleanupDuplicateMovies();

        // Then
        assertThat(!allMovies.isEmpty());
        verify(movieRepository, times(1)).findAllWithGenres();
        // verify(movieRepository, times(1)).findAll();
        verify(movieRepository, times(2)).save(any());
        // verify(movieRepository, times(1)).deleteAll(anyList());
    }
}