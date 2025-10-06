/**
 * useTvShow.ts
 * Custom React hook for fetching TV show details and reviews.
 * @author Maximilian Stricker
 */
import {getTvShowDetailsWithReviews} from "@/services/TvShowService";
import {TvShow, TvShowWithReviews} from "@/types";
import {useEffect, useState} from "react";

export const useTvShow = (tvShowId: string | undefined) => {
  const [tvShow, setTvShow] = useState<TvShow | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!tvShowId) {
      setError("TV Show ID is required");
      setLoading(false);
      return;
    }

    const fetchTvShow = async () => {
      try {
        setLoading(true);
        setError(null);
        const tvShowData: TvShowWithReviews = await getTvShowDetailsWithReviews(
          tvShowId,
          1,
        );
        setTvShow(tvShowData.tvShow);
      } catch (err) {
        setError("Failed to load TV show details");
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchTvShow();
  }, [tvShowId]);

  return {tvShow, setTvShow, loading, error};
};
