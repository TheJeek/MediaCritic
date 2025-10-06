/**
 * useTvShowDetails.ts
 * Custom React hook for managing TV show details and related state.
 * @author Maximilian Stricker
 */
import {getTvShowDetailsWithReviews} from "@/services/TvShowService";
import {TvShow, TvShowWithReviews} from "@/types";
import {useCallback, useEffect, useState} from "react";

export const useTvShowDetails = (tvShowId: string | undefined) => {
  const [tvShow, setTvShow] = useState<TvShow | null>(null);
  const [tmdbReviews, setTmdbReviews] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchTvShowDetails = useCallback(async () => {
    if (!tvShowId) {
      setError("TV Show ID is required");
      setLoading(false);
      return;
    }

    try {
      setLoading(true);
      setError(null);

      const tvShowData: TvShowWithReviews = await getTvShowDetailsWithReviews(
        tvShowId,
        1,
      );
      setTvShow(tvShowData.tvShow);
      setTmdbReviews(tvShowData.tmdbReviews);
    } catch (err) {
      setError("Failed to load TV show details");
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [tvShowId]);

  useEffect(() => {
    fetchTvShowDetails();
  }, [fetchTvShowDetails]);

  const refetch = useCallback(() => {
    fetchTvShowDetails();
  }, [fetchTvShowDetails]);

  return {
    tvShow,
    setTvShow,
    tmdbReviews,
    setTmdbReviews,
    loading,
    error,
    refetch,
  };
};
