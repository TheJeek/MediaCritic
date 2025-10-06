/**
 * useMovie.ts
 * Custom React hook for fetching movie details and reviews.
 * @author Maximilian Stricker
 */
import {getMovieDetailsWithReviews} from "@/services/MovieService";
import {Movie, MovieWithReviews} from "@/types";
import {useEffect, useState} from "react";

export const useMovie = (movieId: string | undefined) => {
  const [movie, setMovie] = useState<Movie | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!movieId) {
      setError("Movie ID is required");
      setLoading(false);
      return;
    }

    const fetchMovie = async () => {
      try {
        setLoading(true);
        setError(null);
        const movieData: MovieWithReviews = await getMovieDetailsWithReviews(
          movieId,
          1,
        );
        setMovie(movieData.movie);
      } catch (err) {
        setError("Failed to load movie details");
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchMovie();
  }, [movieId]);

  return {movie, setMovie, loading, error};
};
