/**
 * search.types.ts
 * TypeScript type definitions for search-related data structures and API responses.
 * @author Maximilian Stricker
 */
import type {Movie} from "./movie.types";
import type {PersonDTO} from "./person.types";
import type {TvShow} from "./tvshow.types";

export interface MultiSearchResult {
  media_type: "movie" | "tv" | "person";
  id: number;
  // Movie/TV fields
  title?: string;
  name?: string;
  overview?: string;
  poster_path?: string;
  backdrop_path?: string;
  release_date?: string;
  first_air_date?: string;
  vote_average?: number;
  profile_path?: string;
  known_for_department?: string;
  known_for?: Array<{
    id?: number;
    title?: string;
    name?: string;
    media_type: string;
    overview?: string;
    poster_path?: string;
    backdrop_path?: string;
    release_date?: string;
    first_air_date?: string;
    vote_average?: number;
    popularity?: number;
    adult?: boolean;
    genre_ids?: number[];
  }>;
  popularity: number;
  adult?: boolean;
  genre_ids?: number[];
}

export interface MultiSearchResponse {
  page: number;
  results: MultiSearchResult[];
  total_pages: number;
  total_results: number;
}

export interface CategorizedResults {
  movies: Movie[];
  tvShows: TvShow[];
  people: PersonDTO[];
}

// Additional search result types for specific endpoints
export interface CollectionResult {
  id: number;
  name: string;
  overview: string;
  poster_path: string | null;
  backdrop_path: string | null;
  adult: boolean;
}

export interface CompanyResult {
  id: number;
  name: string;
  logo_path: string | null;
  origin_country: string;
}

export interface KeywordResult {
  id: number;
  name: string;
}

export interface SearchFilter {
  type:
    | "all"
    | "movie"
    | "tv"
    | "person"
    | "collection"
    | "company"
    | "keyword";
  query: string;
  page?: number;
}

export interface UnifiedSearchResults {
  movies: Movie[];
  tvShows: TvShow[];
  people: PersonDTO[];
  collections: CollectionResult[];
  companies: CompanyResult[];
  keywords: KeywordResult[];
  pagination: {
    page: number;
    total_pages: number;
    total_results: number;
  };
}
