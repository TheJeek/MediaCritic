/**
 * TvShowService.ts
 * Service for handling TV show-related API operations including CRUD operations,
 * user interactions (favorites, watched lists), and TV show recommendations.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import type {PersonDTO} from "@/types/person.types";
import type {NewReviewData, Review} from "@/types/review.types";
import type {TvShow, TvShowWithReviews} from "@/types/tvshow.types";
import type {AxiosResponse} from "axios";
import {apiClient} from "./api.config";

/**
 * Fetches a list of all available TV shows.
 */
export const getPopularTvShows = async (): Promise<TvShow[]> => {
    try {
        const response: AxiosResponse<TvShow[]> =
            await apiClient.get("/tv/popular");
        return response.data;
    } catch (error) {
        console.error("Error fetching TV shows:", error);
        throw error;
    }
};

/**
 * Fetches a list of TV shows fitting the search query.
 */
export const searchTvShows = async (query: string, page?: number): Promise<TvShow[]> => {
    try {
        const response: AxiosResponse<TvShow[]> = await apiClient.get(
            "/tv/search",
            {
                params: {
                    query: query,
                    ...(page && {page}),
                },
            },
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching TV shows:", error);
        throw error;
    }
};

export const getTvShowDetails = async (tvShowId: string): Promise<TvShow> => {
    try {
        const response: AxiosResponse<TvShow> = await apiClient.get(
            `/tv/${tvShowId}`,
        );
        return response.data;
    } catch (error) {
        console.error(`Error fetching TV show details for ID ${tvShowId}:`, error);
        throw error;
    }
};

export const getTvShowDetailsWithReviews = async (
    tvShowId: string,
    page: number,
): Promise<TvShowWithReviews> => {
    try {
        const response: AxiosResponse<TvShowWithReviews> = await apiClient.get(
            `/tv/${tvShowId}/review`,
            {
                params: {
                    page: page,
                },
            },
        );
        return response.data;
    } catch (error) {
        console.error(`Error fetching TV show details for ID ${tvShowId}:`, error);
        throw error;
    }
};

export const addReview = async (
    tvShowId: string,
    reviewData: NewReviewData,
): Promise<Review> => {
    try {
        const response: AxiosResponse<Review> = await apiClient.post(
            `/tv/${tvShowId}/review`,
            reviewData,
        );
        return response.data;
    } catch (error) {
        console.error(`Error adding review for TV show ID ${tvShowId}:`, error);
        throw error;
    }
};

export const deleteReview = async (reviewId: number): Promise<void> => {
    try {
        await apiClient.delete(`/tv/review/${reviewId}`);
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
            `/tv/review/${reviewId}`,
            reviewData,
        );
        return response.data;
    } catch (error) {
        console.error(`Error updating review ID ${reviewId}:`, error);
        throw error;
    }
};

export const checkIfWatchedListContainsTvShow = async (
    tvShowId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.get(
            `/users/watched/${userName}/tv/${tvShowId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error checking if TV show ${tvShowId} is in user ${userName} watched list:`,
            error,
        );
        throw error;
    }
};

export const checkIfFavoriteListContainsTvShow = async (
    tvShowId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.get(
            `/users/favorite/${userName}/tv/${tvShowId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error checking if TV show ${tvShowId} is in user ${userName} favorite list:`,
            error,
        );
        throw error;
    }
};

export const addTvShowToUserWatchedList = async (
    tvShowId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.post(
            `/users/watched/${userName}/tv/${tvShowId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error adding TV show ${tvShowId} to user ${userName} watched list:`,
            error,
        );
        throw error;
    }
};

export const addTvShowToUserFavoriteList = async (
    tvShowId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.post(
            `/users/favorite/${userName}/tv/${tvShowId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error adding TV show ${tvShowId} to user ${userName} favorite list:`,
            error,
        );
        throw error;
    }
};

export const removeTvShowFromUserWatchedList = async (
    tvShowId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.delete(
            `/users/watched/${userName}/tv/${tvShowId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error removing TV show ${tvShowId} from user ${userName} watched list:`,
            error,
        );
        throw error;
    }
};

export const removeTvShowFromUserFavoriteList = async (
    tvShowId: number,
    userName: string,
): Promise<boolean> => {
    if (userName === "") return false;
    try {
        const response: AxiosResponse<boolean> = await apiClient.delete(
            `/users/favorite/${userName}/tv/${tvShowId}`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error removing TV show ${tvShowId} from user ${userName} favorite list:`,
            error,
        );
        throw error;
    }
};

export const getTvShowCreditsById = async (
    tvShowId: string,
): Promise<PersonDTO[]> => {
    try {
        const response: AxiosResponse<PersonDTO[]> = await apiClient.get(
            `/tv/${tvShowId}/credits`,
        );
        return response.data;
    } catch (error) {
        console.error(`Error fetching TV show credits for ID ${tvShowId}:`, error);
        throw error;
    }
};

export const getTvShowRecommendations = async (
    tvShowId: string,
): Promise<TvShow[]> => {
    try {
        const response: AxiosResponse<TvShow[]> = await apiClient.get(
            `/tv/${tvShowId}/recommendation`,
        );
        return response.data;
    } catch (error) {
        console.error(
            `Error fetching TV show recommendations for ID ${tvShowId}:`,
            error,
        );
        throw error;
    }
};

export const discoverTvShowsByGenreId = async (
    genreId: string,
): Promise<TvShow[]> => {
    try {
        const response: AxiosResponse<TvShow[]> = await apiClient.get(
            `/tv/genre/${genreId}`,
        );
        return response.data;
    } catch (error) {
        console.error(`Error fetching TV shows for genre ID ${genreId}:`, error);
        throw error;
    }
};

/**
 * Fetches a list of top-rated TV shows.
 */
export const getTopRatedTvShows = async (page?: number): Promise<TvShow[]> => {
    try {
        const response: AxiosResponse<TvShow[]> = await apiClient.get(
            "/tv/top-rated",
            {
                params: page ? {page} : {},
            },
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching top-rated TV shows:", error);
        throw error;
    }
};

/**
 * Fetches a list of now-playing TV shows.
 */
export const getNowPlayingTvShows = async (
    page?: number,
): Promise<TvShow[]> => {
    try {
        const response: AxiosResponse<TvShow[]> = await apiClient.get(
            "/tv/now-playing",
            {
                params: page ? {page} : {},
            },
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching now-playing TV shows:", error);
        throw error;
    }
};

/**
 * Fetches a list of upcoming TV shows.
 */
export const getUpcomingTvShows = async (page?: number): Promise<TvShow[]> => {
    try {
        const response: AxiosResponse<TvShow[]> = await apiClient.get(
            "/tv/upcoming",
            {
                params: page ? {page} : {},
            },
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching upcoming TV shows:", error);
        throw error;
    }
};
