/**
 * review.types.ts
 * TypeScript type definitions for review-related data structures and API operations.
 * @author Maximilian Stricker
 */
import {Movie} from "./movie.types";
import {TvShow} from "./tvshow.types";

export interface Review {
  id: number;
  username: string;
  rating: number;
  comment: string;
  createdAt: string;
  updatedAt?: string;
}

export interface NewReviewData {
  username: string;
  rating: number;
  comment: string;
}

export interface ReviewFormData {
  username: string;
  rating: number;
  comment: string;
}

export interface ReviewSummary {
  reviewId: number;
  contentType: "movie" | "tv";
  contentId: number;
  contentTitle: string;
  contentPosterPath: string;
  rating: number;
  comment: string;
  createdAt: string;
  updatedAt?: string;
}

export interface ReviewWithContent extends Review {
  movie?: Movie;
  tvShow?: TvShow;
}
