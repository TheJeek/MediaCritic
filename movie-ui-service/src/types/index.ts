/**
 * index.ts
 * Barrel export file for all TypeScript type definitions.
 * @author Maximilian Stricker
 */
// Central export file for all types
export * from "./api.types";
export * from "./movie.types";
export * from "./review.types";
export * from "./tvshow.types";
export * from "./user.types";
export * from "./tmdb.types";
export * from "./person.types";
export * from "./genre.types";

// Common utility types
export interface SelectOption {
  value: string | number;
  label: string;
}

export interface TabData {
  id: string;
  label: string;
  count?: number;
}

export type ContentType = "movie" | "tv";
export type SortOrder = "asc" | "desc";
export type ReviewSortBy = "createdAt" | "rating" | "username";
