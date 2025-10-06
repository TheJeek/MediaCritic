/**
 * useRecommendations.ts
 * Hook for managing TMDB-based recommendations
 * @author Maximilian Stricker
 */
import {getMovieRecommendations} from "@/services/MovieService";
import {getTvShowRecommendations} from "@/services/TvShowService";
import type {Movie, TvShow, UserProfile} from "@/types";
import {useEffect, useState} from "react";

interface RecommendationsState {
  movies: Movie[];
  tvShows: TvShow[];
  loading: boolean;
  error: string | null;
}

export const useRecommendations = (profile: UserProfile | null) => {
  const [state, setState] = useState<RecommendationsState>({
    movies: [],
    tvShows: [],
    loading: false,
    error: null,
  });

  useEffect(() => {
    const fetchRecommendations = async () => {
      if (
        !profile ||
        (!profile.favoriteMovies?.length && !profile.favoriteTvShows?.length)
      ) {
        return;
      }

      setState(prev => ({...prev, loading: true, error: null}));

      try {
        const movieRecommendations: Movie[] = [];
        const tvShowRecommendations: TvShow[] = [];

        if (profile.favoriteMovies?.length) {
          const recentFavoriteMovies = profile.favoriteMovies
            .sort(
              (a, b) =>
                new Date(b.favoritedAt).getTime() -
                new Date(a.favoritedAt).getTime(),
            )
            .slice(0, 5);

          for (const favoriteMovie of recentFavoriteMovies) {
            try {
              const recommendations = await getMovieRecommendations(
                favoriteMovie.movie.tmdbId.toString(),
              );
              movieRecommendations.push(...recommendations.slice(0, 5));
            } catch (error) {
              console.error(
                `Failed to get recommendations for movie ${favoriteMovie.movie.tmdbId}:`,
                error,
              );
            }
          }
        }

        if (profile.favoriteTvShows?.length) {
          const recentFavoriteTvShows = profile.favoriteTvShows
            .sort(
              (a, b) =>
                new Date(b.favoritedAt).getTime() -
                new Date(a.favoritedAt).getTime(),
            )
            .slice(0, 5);

          for (const favoriteTvShow of recentFavoriteTvShows) {
            try {
              const recommendations = await getTvShowRecommendations(
                favoriteTvShow.tvShow.tmdbId.toString(),
              );
              tvShowRecommendations.push(...recommendations.slice(0, 5));
            } catch (error) {
              console.error(
                `Failed to get recommendations for TV show ${favoriteTvShow.tvShow.tmdbId}:`,
                error,
              );
            }
          }
        }

        const watchedMovieIds = new Set(
          profile.watchedMovies?.map(wm => wm.movie.tmdbId) || [],
        );
        const watchedTvShowIds = new Set(
          profile.watchedTvShows?.map(wts => wts.tvShow.tmdbId) || [],
        );
        const favoriteMovieIds = new Set(
          profile.favoriteMovies?.map(fm => fm.movie.tmdbId) || [],
        );
        const favoriteTvShowIds = new Set(
          profile.favoriteTvShows?.map(fts => fts.tvShow.tmdbId) || [],
        );

        const uniqueMovies = movieRecommendations
          .filter(
            (movie, index, self) =>
              index === self.findIndex(m => m.tmdbId === movie.tmdbId),
          )
          .filter(movie => movie.posterPath && movie.posterPath !== "null")
          .filter(movie => !watchedMovieIds.has(movie.tmdbId)) // Filter out watched movies
          .filter(movie => !favoriteMovieIds.has(movie.tmdbId)) // Filter out favorite movies
          .slice(0, 12);

        const uniqueTvShows = tvShowRecommendations
          .filter(
            (tvShow, index, self) =>
              index === self.findIndex(tv => tv.tmdbId === tvShow.tmdbId),
          )
          .filter(tvShow => tvShow.posterPath && tvShow.posterPath !== "null")
          .filter(tvShow => !watchedTvShowIds.has(tvShow.tmdbId)) // Filter out watched TV shows
          .filter(tvShow => !favoriteTvShowIds.has(tvShow.tmdbId)) // Filter out favorite TV shows
          .slice(0, 12);

        setState({
          movies: uniqueMovies,
          tvShows: uniqueTvShows,
          loading: false,
          error: null,
        });
      } catch {
        setState(prev => ({
          ...prev,
          loading: false,
          error: "Failed to load recommendations",
        }));
      }
    };

    fetchRecommendations();
  }, [profile]);

  return state;
};
