/**
 * MovieService.ts
 * Service for handling movie-related API operations including CRUD operations,
 * user interactions (favorites, watched lists), and movie recommendations.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import type {Movie, MovieWithReviews} from "@/types/movie.types";
import type {PersonDTO} from "@/types/person.types";
import type {NewReviewData, Review} from "@/types/review.types";
import type {AxiosResponse} from "axios";
import {apiClient} from "./api.config";

/**
 * Fetches a list of all available movies.
 */
export const getPopularMovies = async (): Promise<Movie[]> => {
    try {
        const response: AxiosResponse<Movie[]> =
            await apiClient.get("/movie/popular");
        return response.data;
    } catch (error) {
        console.error("Error fetching movies:", error);
        throw error;
    }
};

/**
 * Fetches a list of movies fitting the search query.
 */
export const searchMovies = async (
    query: string,
    page?: number,
): Promise<Movie[]> => {
    try {
        const response: AxiosResponse<Movie[]> = await apiClient.get(
            "/movie/search",
            {
                params: {
                    query: query,
                    ...(page && {page}),
                },
            },
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching movies:", error);
        throw error;
    }
};

export const getMovieDetails = async (movieId: string): Promise<Movie> => {
    try {
        const response: AxiosResponse<Movie> = await apiClient.get(
            `/movie/${movieId}`,
        );
        return response.data;
    } catch (error) {
        console.error(`Error fetching movie details for ID ${movieId}:`, error);
        throw error;
    }
};

export const getMovieDetailsWithReviews = async (
    movieId: string,
    page: number,
): Promise<MovieWithReviews> => {
    try {
        const response: AxiosResponse<MovieWithReviews> = await apiClient.get(
            `/movie/${movieId}/review`,
            {
                params: {
                    page: page,
                },
            },
        );
        return response.data;
    } catch (error) {
        console.error(`Error fetching movie details for ID ${movieId}:`, error);
        throw error;
    }
};

export const getMovieRecommendations = async (
    movieId: string,
): Promise<Movie[]> => {
    try {
        const response: AxiosResponse<Movie[]> = await apiClient.get(
            `/movie/${movieId}/recommendation`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error fetching movie recommendations for ID ${movieId}:`,
            error,
        );
        throw error;
    }
};

export const addReview = async (
    movieId: string,
    reviewData: NewReviewData,
): Promise<Review> => {
    try {
        const response: AxiosResponse<Review> = await apiClient.post(
            `/movie/${movieId}/review`,
            reviewData,
        );
        return response.data;
    } catch (error) {
        console.error(`Error adding review for movie ID ${movieId}:`, error);
        throw error;
    }
};

export const deleteReview = async (reviewId: number): Promise<void> => {
    try {
        await apiClient.delete(`/movie/review/${reviewId}`);
    } catch (error) {
        console.error(`Error deleting review ID ${reviewId}:`, error);
        throw error;
    }
};

export const updateReview = async (
    reviewId: number,
    reviewData: NewReviewData,
): Promise<Review> => {
    try {
        const response: AxiosResponse<Review> = await apiClient.put(
            `/movie/review/${reviewId}`,
            reviewData,
        );
        return response.data;
    } catch (error) {
        console.error(`Error updating review ID ${reviewId}:`, error);
        throw error;
    }
};

export const checkIfWatchedListContainsMovie = async (
    movieId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.get(
            `/users/watched/${userName}/movie/${movieId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error checking if movie ${movieId} is in user ${userName} watched list:`,
            error,
        );
        throw error;
    }
};

export const checkIfFavoriteListContainsMovie = async (
    movieId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.get(
            `/users/favorite/${userName}/movie/${movieId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error checking if movie ${movieId} is in user ${userName} favorite list:`,
            error,
        );
        throw error;
    }
};

export const addMovieToUserWatchedList = async (
    movieId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.post(
            `/users/watched/${userName}/movie/${movieId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error adding movie ${movieId} to user ${userName} watched list:`,
            error,
        );
        throw error;
    }
};

export const addMovieToUserFavoriteList = async (
    movieId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.post(
            `/users/favorite/${userName}/movie/${movieId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error adding movie ${movieId} to user ${userName} favorite list:`,
            error,
        );
        throw error;
    }
};

export const removeMovieFromUserWatchedList = async (
    movieId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.delete(
            `/users/watched/${userName}/movie/${movieId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error removing movie ${movieId} from user ${userName} watched list:`,
            error,
        );
        throw error;
    }
};

export const removeMovieFromUserFavoriteList = async (
    movieId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.delete(
            `/users/favorite/${userName}/movie/${movieId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error removing movie ${movieId} from user ${userName} favorite list:`,
            error,
        );
        throw error;
    }
};

export const getMovieCreditsById = async (
    movieId: string,
): Promise<PersonDTO[]> => {
    try {
        const response: AxiosResponse<PersonDTO[]> = await apiClient.get(
            `/movie/${movieId}/credits`,
        );
        return response.data;
    } catch (error) {
        console.error(`Error fetching movie credits for ID ${movieId}:`, error);
        throw error;
    }
};

export const discoverMoviesByGenreId = async (
    genreId: string,
): Promise<Movie[]> => {
    try {
        const response: AxiosResponse<Movie[]> = await apiClient.get(
            `/movie/genre/${genreId}`,
        );
        return response.data;
    } catch (error) {
        console.error(`Error fetching movies for genre ID ${genreId}:`, error);
        throw error;
    }
};

/**
 * Fetches a list of top-rated movies.
 */
export const getTopRatedMovies = async (page?: number): Promise<Movie[]> => {
    try {
        const response: AxiosResponse<Movie[]> = await apiClient.get(
            "/movie/top-rated",
            {
                params: page ? {page} : {},
            },
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching top-rated movies:", error);
        throw error;
    }
};

/**
 * Fetches a list of now-playing movies.
 */
export const getNowPlayingMovies = async (page?: number): Promise<Movie[]> => {
    try {
        const response: AxiosResponse<Movie[]> = await apiClient.get(
            "/movie/now-playing",
            {
                params: page ? {page} : {},
            },
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching now-playing movies:", error);
        throw error;
    }
};

/**
 * Fetches a list of upcoming movies.
 */
export const getUpcomingMovies = async (page?: number): Promise<Movie[]> => {
    try {
        const response: AxiosResponse<Movie[]> = await apiClient.get(
            "/movie/upcoming",
            {
                params: page ? {page} : {},
            },
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching upcoming movies:", error);
        throw error;
    }
};
