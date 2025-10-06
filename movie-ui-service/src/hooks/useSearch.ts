/**
 * useSearch.ts
 * Custom React hook for managing search functionality and state.
 * @author Maximilian Stricker
 */
import {searchMovies} from "@/services/MovieService";
import {searchTvShows} from "@/services/TvShowService";
import {Movie, TvShow} from "@/types";
import {debounce} from "@/utils";
import {useCallback, useState} from "react";
import {useAsyncOperation} from "./useAsyncOperation";

export const useSearch = () => {
  const [searchType, setSearchType] = useState<"movie" | "tv">("movie");
  const [query, setQuery] = useState("");
  const movieSearch = useAsyncOperation<Movie[]>();
  const tvShowSearch = useAsyncOperation<TvShow[]>();

  const debouncedSearch = useCallback(
    debounce(async (searchQuery: string, type: "movie" | "tv") => {
      if (!searchQuery.trim()) {
        return;
      }

      if (type === "movie") {
        await movieSearch.execute(() => searchMovies(searchQuery));
      } else {
        await tvShowSearch.execute(() => searchTvShows(searchQuery));
      }
    }, 300),
    [movieSearch, tvShowSearch],
  );

  const handleSearch = useCallback(
    (searchQuery: string) => {
      setQuery(searchQuery);
      if (searchQuery.trim()) {
        debouncedSearch(searchQuery, searchType);
      } else {
        movieSearch.reset();
        tvShowSearch.reset();
      }
    },
    [searchType, debouncedSearch, movieSearch, tvShowSearch],
  );

  const handleTypeChange = useCallback(
    (type: "movie" | "tv") => {
      setSearchType(type);
      movieSearch.reset();
      tvShowSearch.reset();
      if (query.trim()) {
        debouncedSearch(query, type);
      }
    },
    [query, debouncedSearch, movieSearch, tvShowSearch],
  );

  const currentResults = searchType === "movie" ? movieSearch : tvShowSearch;

  return {
    query,
    searchType,
    results: currentResults.data || [],
    loading: currentResults.loading,
    error: currentResults.error,
    handleSearch,
    handleTypeChange,
    reset: () => {
      setQuery("");
      movieSearch.reset();
      tvShowSearch.reset();
    },
  };
};
