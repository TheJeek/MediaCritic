/**
 * validation.ts
 * Validation schemas and utilities using Zod for type-safe data validation.
 * @author Maximilian Stricker
 */
import {z} from "zod";

// Movie validation schema
export const MovieSchema = z.object({
  tmdbId: z.number(),
  title: z.string(),
  overview: z.string().optional(),
  releaseDate: z.string().optional(),
  posterPath: z.string().nullable().optional(),
  backdropPath: z.string().nullable().optional(),
  voteAverage: z.number().optional(),
  voteCount: z.number().optional(),
  runtime: z.number().optional(),
  genres: z.array(z.string()).optional(),
  reviews: z.array(z.any()).optional(),
});

// TV Show validation schema
export const TvShowSchema = z.object({
  tmdbId: z.number(),
  name: z.string(),
  overview: z.string().optional(),
  firstAirDate: z.string().optional(),
  posterPath: z.string().nullable().optional(),
  backdropPath: z.string().nullable().optional(),
  voteAverage: z.number().optional(),
  voteCount: z.number().optional(),
  numberOfSeasons: z.number().optional(),
  numberOfEpisodes: z.number().optional(),
  genres: z.array(z.string()).optional(),
  reviews: z.array(z.any()).optional(),
});

// User Profile validation schema
export const UserProfileSchema = z.object({
  id: z.number(),
  username: z.string(),
  email: z.string().email().optional(),
  createdAt: z.string(),
  favoriteMovies: z.array(MovieSchema).optional(),
  favoriteTvShows: z.array(TvShowSchema).optional(),
  watchedMovies: z.array(MovieSchema).optional(),
  watchedTvShows: z.array(TvShowSchema).optional(),
  recentReviews: z.array(z.any()).optional(),
});

// API Response validation
export const ApiResponseSchema = z.object({
  success: z.boolean(),
  data: z.any().optional(),
  error: z.string().optional(),
  message: z.string().optional(),
});

// Validation helper functions
export const validateMovie = (data: unknown) => {
  try {
    return MovieSchema.parse(data);
  } catch (error) {
    console.warn("Movie validation failed:", error);
    return null;
  }
};

export const validateTvShow = (data: unknown) => {
  try {
    return TvShowSchema.parse(data);
  } catch (error) {
    console.warn("TV Show validation failed:", error);
    return null;
  }
};

export const validateUserProfile = (data: unknown) => {
  try {
    return UserProfileSchema.parse(data);
  } catch (error) {
    console.warn("User Profile validation failed:", error);
    return null;
  }
};

export const validateApiResponse = (data: unknown) => {
  try {
    return ApiResponseSchema.parse(data);
  } catch (error) {
    console.warn("API Response validation failed:", error);
    return null;
  }
};

// Array validation helpers
export const validateMoviesArray = (data: unknown[]): any[] => {
  if (!Array.isArray(data)) return [];
  return data
    .map(validateMovie)
    .filter((movie): movie is NonNullable<typeof movie> => movie !== null);
};

export const validateTvShowsArray = (data: unknown[]): any[] => {
  if (!Array.isArray(data)) return [];
  return data
    .map(validateTvShow)
    .filter((show): show is NonNullable<typeof show> => show !== null);
};
