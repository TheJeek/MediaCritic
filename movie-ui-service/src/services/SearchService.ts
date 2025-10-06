/**
 * SearchService.ts
 * Service for handling unified search operations across movies, TV shows, and people.
 * @author Maximilian Stricker
 */
import type {Movie} from "@/types/movie.types";
import type {PersonDTO} from "@/types/person.types";
import type {
  CategorizedResults,
  CollectionResult,
  CompanyResult,
  KeywordResult,
  MultiSearchResponse,
  MultiSearchResult,
  SearchFilter,
  UnifiedSearchResults,
} from "@/types/search.types";
import type {TvShow} from "@/types/tvshow.types";
import type {AxiosResponse} from "axios";
import {apiClient} from "./api.config";

/**
 * Performs a unified search across movies, TV shows, and people
 */
export const multiSearch = async (
  query: string,
  page?: number,
): Promise<MultiSearchResponse> => {
  try {
    const trimmedQuery = query.trim();
    // Replace spaces with + since TMDB API expects + encoding for spaces
    const encodedQuery = trimmedQuery.replace(/ /g, "+");
    console.log("Searching for:", trimmedQuery);
    console.log("Encoded query:", encodedQuery);
    console.log(
      "Making request to:",
      `${apiClient.defaults.baseURL}/search/multi`,
    );
    console.log("Query params:", {query: encodedQuery, ...(page && {page})});

    const response: AxiosResponse<MultiSearchResponse> = await apiClient.get(
      "/search/multi",
      {
        params: {
          query: encodedQuery,
          ...(page && {page}),
        },
      },
    );

    console.log("Search response:", response.data);
    console.log("Number of results:", response.data.results?.length || 0);

    // The response should already be parsed JSON, not a string
    return response.data;
  } catch (error) {
    console.error("Error performing multi search:", error);
    throw error;
  }
};

/**
 * Search for movies specifically via backend service
 */
export const searchMoviesViaTMDB = async (
  query: string,
  page?: number,
): Promise<{movies: Movie[]; pagination: any}> => {
  try {
    // Use the backend multi-search and filter for movies only
    const response = await multiSearch(query, page);
    const categorized = categorizeSearchResults(response.results);

    return {
      movies: categorized.movies,
      pagination: {
        page: response.page,
        total_pages: response.total_pages,
        total_results: response.total_results,
      },
    };
  } catch (error) {
    console.error("Error searching movies via backend:", error);
    throw error;
  }
};

/**
 * Search for TV shows specifically via backend service
 */
export const searchTvShowsViaTMDB = async (
  query: string,
  page?: number,
): Promise<{tvShows: TvShow[]; pagination: any}> => {
  try {
    // Use the backend multi-search and filter for TV shows only
    const response = await multiSearch(query, page);
    const categorized = categorizeSearchResults(response.results);

    return {
      tvShows: categorized.tvShows,
      pagination: {
        page: response.page,
        total_pages: response.total_pages,
        total_results: response.total_results,
      },
    };
  } catch (error) {
    console.error("Error searching TV shows via backend:", error);
    throw error;
  }
};

/**
 * Search for people specifically via backend service
 */
export const searchPeopleViaTMDB = async (
  query: string,
  page?: number,
): Promise<{people: PersonDTO[]; pagination: any}> => {
  try {
    // Use the backend multi-search and filter for people only
    const response = await multiSearch(query, page);
    const categorized = categorizeSearchResults(response.results);

    return {
      people: categorized.people,
      pagination: {
        page: response.page,
        total_pages: response.total_pages,
        total_results: response.total_results,
      },
    };
  } catch (error) {
    console.error("Error searching people via backend:", error);
    throw error;
  }
};

/**
 * Search for collections
 * Note: Currently not supported by backend service, returns empty results
 */
export const searchCollections = async (
  _query: string,
  page?: number,
): Promise<{collections: CollectionResult[]; pagination: any}> => {
  console.warn("Collection search not supported by backend service");
  return {
    collections: [],
    pagination: {
      page: page || 1,
      total_pages: 0,
      total_results: 0,
    },
  };
};

/**
 * Search for companies
 * Note: Currently not supported by backend service, returns empty results
 */
export const searchCompanies = async (
  _query: string,
  page?: number,
): Promise<{companies: CompanyResult[]; pagination: any}> => {
  console.warn("Company search not supported by backend service");
  return {
    companies: [],
    pagination: {
      page: page || 1,
      total_pages: 0,
      total_results: 0,
    },
  };
};

/**
 * Search for keywords
 * Note: Currently not supported by backend service, returns empty results
 */
export const searchKeywords = async (
  _query: string,
  page?: number,
): Promise<{keywords: KeywordResult[]; pagination: any}> => {
  console.warn("Keyword search not supported by backend service");
  return {
    keywords: [],
    pagination: {
      page: page || 1,
      total_pages: 0,
      total_results: 0,
    },
  };
};

/**
 * Converts multi search results into categorized results
 */
export const categorizeSearchResults = (
  results: MultiSearchResult[],
): CategorizedResults => {
  console.log("Categorizing", results.length, "results");
  const movies: Movie[] = [];
  const tvShows: TvShow[] = [];
  const people: PersonDTO[] = [];

  // Keep track of IDs to avoid duplicates
  const seenMovieIds = new Set<number>();
  const seenTvShowIds = new Set<number>();

  results.forEach((result, index) => {
    console.log(
      `Processing result ${index}:`,
      result.media_type,
      result.title || result.name,
      "ID:",
      result.id,
    );

    switch (result.media_type) {
      case "movie":
        if (!seenMovieIds.has(result.id)) {
          movies.push({
            id: result.id,
            tmdbId: result.id,
            title: result.title || "",
            overview: result.overview || "",
            posterPath: result.poster_path || "",
            releaseDate: result.release_date || "",
            voteAverage: result.vote_average || 0,
            voteCount: 0,
            popularity: result.popularity || 0,
            genres: [], // Will be populated if needed
            createdAt: "", // Not available from search results
            reviews: [], // Not available from search results
          });
          seenMovieIds.add(result.id);
          console.log("Added movie:", result.title);
        }
        break;

      case "tv":
        if (!seenTvShowIds.has(result.id)) {
          tvShows.push({
            id: result.id,
            tmdbId: result.id,
            name: result.name || "",
            overview: result.overview || "",
            posterPath: result.poster_path || "",
            firstAirDate: result.first_air_date || "",
            voteAverage: result.vote_average || 0,
            voteCount: 0,
            popularity: result.popularity || 0,
            genres: [], // Will be populated if needed
            reviews: [], // Not available from search results
          });
          seenTvShowIds.add(result.id);
          console.log("Added TV show:", result.name);
        }
        break;

      case "person": {
        const personDto = {
          id: result.id,
          name: result.name || "",
          profilePath: result.profile_path || "",
          knownForDepartment: result.known_for_department || "",
          popularity: result.popularity,
          adult: result.adult || false,
        };
        people.push(personDto);
        console.log("Added person:", result.name, "with ID:", personDto.id);

        // Extract movies and TV shows from the person's known_for array
        if (result.known_for && Array.isArray(result.known_for)) {
          result.known_for.forEach((knownForItem: any) => {
            if (
              knownForItem.media_type === "movie" &&
              knownForItem.id &&
              !seenMovieIds.has(knownForItem.id)
            ) {
              movies.push({
                id: knownForItem.id,
                tmdbId: knownForItem.id,
                title: knownForItem.title || "",
                overview: knownForItem.overview || "",
                posterPath: knownForItem.poster_path || "",
                releaseDate: knownForItem.release_date || "",
                voteAverage: knownForItem.vote_average || 0,
                voteCount: 0,
                popularity: knownForItem.popularity || 0,
                genres: [],
                createdAt: "", // Not available from search results
                reviews: [], // Not available from search results
              });
              seenMovieIds.add(knownForItem.id);
              console.log("Added movie from known_for:", knownForItem.title);
            } else if (
              knownForItem.media_type === "tv" &&
              knownForItem.id &&
              !seenTvShowIds.has(knownForItem.id)
            ) {
              tvShows.push({
                id: knownForItem.id,
                tmdbId: knownForItem.id,
                name: knownForItem.name || "",
                overview: knownForItem.overview || "",
                posterPath: knownForItem.poster_path || "",
                firstAirDate: knownForItem.first_air_date || "",
                voteAverage: knownForItem.vote_average || 0,
                voteCount: 0,
                popularity: knownForItem.popularity || 0,
                genres: [],
                reviews: [], // Not available from search results
              });
              seenTvShowIds.add(knownForItem.id);
              console.log("Added TV show from known_for:", knownForItem.name);
            }
          });
        }
        break;
      }
    }
  });

  console.log("Final categorized results:", {
    movies: movies.length,
    tvShows: tvShows.length,
    people: people.length,
  });
  return {movies, tvShows, people};
};

/**
 * Unified search function that routes to appropriate endpoint based on filter
 */
export const unifiedSearch = async (
  filter: SearchFilter,
): Promise<UnifiedSearchResults> => {
  const emptyResults: UnifiedSearchResults = {
    movies: [],
    tvShows: [],
    people: [],
    collections: [],
    companies: [],
    keywords: [],
    pagination: {page: 1, total_pages: 0, total_results: 0},
  };

  if (!filter.query.trim()) return emptyResults;

  try {
    switch (filter.type) {
      case "all": {
        const response = await multiSearch(filter.query, filter.page);
        const categorized = categorizeSearchResults(response.results);
        return {
          ...categorized,
          collections: [],
          companies: [],
          keywords: [],
          pagination: {
            page: response.page,
            total_pages: response.total_pages,
            total_results: response.total_results,
          },
        };
      }
      case "movie": {
        const result = await searchMoviesViaTMDB(filter.query, filter.page);
        return {
          ...emptyResults,
          movies: result.movies,
          pagination: result.pagination,
        };
      }
      case "tv": {
        const result = await searchTvShowsViaTMDB(filter.query, filter.page);
        return {
          ...emptyResults,
          tvShows: result.tvShows,
          pagination: result.pagination,
        };
      }
      case "person": {
        const result = await searchPeopleViaTMDB(filter.query, filter.page);
        return {
          ...emptyResults,
          people: result.people,
          pagination: result.pagination,
        };
      }
      case "collection": {
        const result = await searchCollections(filter.query, filter.page);
        return {
          ...emptyResults,
          collections: result.collections,
          pagination: result.pagination,
        };
      }
      case "company": {
        const result = await searchCompanies(filter.query, filter.page);
        return {
          ...emptyResults,
          companies: result.companies,
          pagination: result.pagination,
        };
      }
      case "keyword": {
        const result = await searchKeywords(filter.query, filter.page);
        return {
          ...emptyResults,
          keywords: result.keywords,
          pagination: result.pagination,
        };
      }
      default:
        return emptyResults;
    }
  } catch (error) {
    console.error("Error in unified search:", error);
    throw error;
  }
};

/**
 * Gets preview results (top 3) for each category
 */
export const getPreviewResults = async (
  query: string,
): Promise<CategorizedResults> => {
  try {
    console.log("Searching for:", query);
    const searchResponse = await multiSearch(query, 1);
    console.log("Search response:", searchResponse);
    console.log("Number of results:", searchResponse.results.length);

    const categorized = categorizeSearchResults(searchResponse.results);
    console.log("Categorized results:", categorized);

    // Return top 3 results for each category
    const preview = {
      movies: categorized.movies.slice(0, 3),
      tvShows: categorized.tvShows.slice(0, 3),
      people: categorized.people.slice(0, 3),
    };
    console.log("Preview results:", preview);

    return preview;
  } catch (error) {
    console.error("Error getting preview results:", error);
    throw error;
  }
};
