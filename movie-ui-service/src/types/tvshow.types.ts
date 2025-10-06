/**
 * tvshow.types.ts
 * TypeScript type definitions for TV show-related data structures and API responses.
 * @author Maximilian Stricker
 */
import type {Genre} from "./genre.types";
import {Review} from "./review.types";
import {TmdbReview} from "./tmdb.types";

export interface TvShow {
  id: number;
  tmdbId: number;
  name: string;
  overview: string;
  genres: Genre[];
  posterPath: string;
  firstAirDate: string;
  voteAverage: number;
  voteCount: number;
  popularity: number;
  reviews: Review[];
  averageRating?: number;
  tmdbAverageRating?: number;
}

export const createDefaultTvShow = (): TvShow => ({
  id: 0,
  tmdbId: 0,
  name: "",
  overview: "",
  genres: [],
  posterPath: "",
  firstAirDate: "",
  voteAverage: 0,
  voteCount: 0,
  popularity: 0.0,
  reviews: [],
});

export interface TvShowSearchResult {
  id: number;
  name: string;
  poster_path: string;
  overview: string;
  first_air_date: string;
  vote_average: number;
  vote_count: number;
}

export interface TvShowWithReviews {
  tvShow: TvShow;
  tmdbReviews: TmdbReview[];
  tmdbPage: number;
  tmdbTotalPages: number;
}

export interface TvShowListResponse {
  content: TvShow[];
  pageable: {
    pageNumber: number;
    pageSize: number;
  };
  totalElements: number;
  totalPages: number;
  last: boolean;
  first: boolean;
}
