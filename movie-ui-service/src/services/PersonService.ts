/**
 * PersonService.ts
 * Service for handling person/actor-related API operations including search and credits.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import type {Movie} from "@/types/movie.types";
import type {PersonDTO} from "@/types/person.types";
import type {TvShow} from "@/types/tvshow.types";
import {AxiosResponse} from "axios";
import {apiClient} from "./api.config";

/**
 * Searches for people matching the query.
 */
export const searchPerson = async (
  query: string,
  page?: number,
): Promise<PersonDTO[]> => {
  try {
    const response: AxiosResponse<PersonDTO[]> = await apiClient.get(
      "/person/search",
      {
        params: {
          query: query,
          ...(page && {page}),
        },
      },
    );
    return response.data;
  } catch (error) {
    console.error("Error searching for people:", error);
    throw error;
  }
};

/**
 * Gets details for a specific person by ID.
 */
export const getPersonDetails = async (
  personId: string,
): Promise<PersonDTO> => {
  try {
    const response: AxiosResponse<PersonDTO> = await apiClient.get(
      `/person/${personId}`,
    );
    return response.data;
  } catch (error) {
    console.error(`Error fetching person details for ID ${personId}:`, error);
    throw error;
  }
};

export const getPersonMovieCredits = async (
  movieId: number,
): Promise<PersonDTO[]> => {
  try {
    const response: AxiosResponse<PersonDTO[]> = await apiClient.get(
      `/person/movie/${movieId}/credits`,
    );
    return response.data;
  } catch (error) {
    console.error(`Error fetching Movie ${movieId} credits:`, error);
    throw error;
  }
};

export const getPersonTvCredits = async (
  tvShowId: number,
): Promise<PersonDTO[]> => {
  try {
    const response: AxiosResponse<PersonDTO[]> = await apiClient.get(
      `/person/tv/${tvShowId}/credits`,
    );
    return response.data;
  } catch (error) {
    console.error(`Error fetching Tv Show ${tvShowId} credits:`, error);
    throw error;
  }
};

/**
 * Gets movies that a person has appeared in.
 */
export const getPersonMovieFilmography = async (
  personId: string,
): Promise<Movie[]> => {
  try {
    const response: AxiosResponse<Movie[]> = await apiClient.get(
      `/person/${personId}/movie-credits`,
    );
    return response.data;
  } catch (error) {
    console.error(
      `Error fetching person ${personId} movie filmography:`,
      error,
    );
    throw error;
  }
};

/**
 * Gets TV shows that a person has appeared in.
 */
export const getPersonTvFilmography = async (
  personId: string,
): Promise<TvShow[]> => {
  try {
    const response: AxiosResponse<TvShow[]> = await apiClient.get(
      `/person/${personId}/tv-credits`,
    );
    return response.data;
  } catch (error) {
    console.error(`Error fetching person ${personId} TV filmography:`, error);
    throw error;
  }
};
