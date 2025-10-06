/**
 * user.types.ts
 * TypeScript type definitions for user-related data structures and authentication.
 * @author Maximilian Stricker
 */
import {Movie} from "./movie.types";
import {ReviewSummary} from "./review.types";
import {TvShow} from "./tvshow.types";

export interface User {
  id: number;
  username: string;
  email?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface WatchedMovie {
  movie: Movie;
  watchedAt: string;
}

export interface WatchedTvShow {
  tvShow: TvShow;
  watchedAt: string;
}

export interface FavoriteMovie {
  movie: Movie;
  favoritedAt: string;
}

export interface FavoriteTvShow {
  tvShow: TvShow;
  favoritedAt: string;
}

export interface UserProfile {
  id: number;
  username: string;
  joinDate?: string;
  totalMovieReviews: number;
  totalTvShowReviews: number;
  totalFavoriteMovies: number;
  totalFavoriteTvShows: number;
  totalWatchedMovies: number;
  totalWatchedTvShows: number;
  averageMovieRating?: number;
  averageTvShowRating?: number;
  favoriteMovies: FavoriteMovie[];
  favoriteTvShows: FavoriteTvShow[];
  watchedMovies: WatchedMovie[];
  watchedTvShows: WatchedTvShow[];
  recentReviews: ReviewSummary[];
}

export interface LoginCredentials {
  username: string;
  password: string;
}

export interface RegisterData {
  username: string;
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  username: string;
  message: string;
}
