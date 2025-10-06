/**
 * useMovieDetails.ts
 * Custom React hook for managing movie details and related state.
 * @author Maximilian Stricker
 */
import {getMovieDetailsWithReviews} from "@/services/MovieService";
import {Movie, MovieWithReviews} from "@/types";
import {useCallback, useEffect, useState} from "react";

export const useMovieDetails = (movieId: string | undefined) => {
  const [movie, setMovie] = useState<Movie | null>(null);
  const [tmdbReviews, setTmdbReviews] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchMovieDetails = useCallback(async () => {
    if (!movieId) {
      setError("Movie ID is required");
      setLoading(false);
      return;
    }

    try {
      setLoading(true);
      setError(null);

      const movieData: MovieWithReviews = await getMovieDetailsWithReviews(
        movieId,
        1,
      );
      setMovie(movieData.movie);
      setTmdbReviews(movieData.tmdbReviews);
    } catch (err) {
      setError("Failed to load movie details");
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [movieId]);

  useEffect(() => {
    fetchMovieDetails();
  }, [fetchMovieDetails]);

  const refetch = useCallback(() => {
    fetchMovieDetails();
  }, [fetchMovieDetails]);

  return {
    movie,
    setMovie,
    tmdbReviews,
    setTmdbReviews,
    loading,
    error,
    refetch,
  };
};
