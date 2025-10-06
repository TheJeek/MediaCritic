/**
 * movie.types.ts
 * TypeScript type definitions for movie-related data structures and API responses.
 * @author Maximilian Stricker
 */
import type {Genre} from "./genre.types";
import type {Review} from "./review.types";
import type {TmdbReview} from "./tmdb.types";

export interface Movie {
  id: number;
  tmdbId: number;
  title: string;
  overview: string;
  popularity: number;
  genres: Genre[];
  posterPath: string;
  releaseDate: string;
  voteAverage: number;
  voteCount: number;
  createdAt: string;
  reviews: Review[];
  averageRating?: number;
  tmdbAverageRating?: number;
}

export const createDefaultMovie = (): Movie => ({
  id: 0,
  tmdbId: 0,
  title: "",
  overview: "",
  popularity: 0.0,
  genres: [],
  posterPath: "",
  releaseDate: "",
  voteAverage: 0,
  voteCount: 0,
  createdAt: "",
  reviews: [],
});

export interface MovieWithReviews {
  movie: Movie;
  tmdbReviews: TmdbReview[];
  tmdbPage: number;
  tmdbTotalPages: number;
}

export interface MovieSearchResult {
  id: number;
  title: string;
  poster_path: string;
  overview: string;
  release_date: string;
  vote_average: number;
  vote_count: number;
}
