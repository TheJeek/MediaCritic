/**
 * useFavorites.ts
 * Custom React hook for managing user favorites functionality.
 * @author Maximilian Stricker
 */
import {
  addMovieToUserFavoriteList,
  checkIfFavoriteListContainsMovie,
  removeMovieFromUserFavoriteList,
} from "@/services/MovieService";
import {useEffect, useState} from "react";

export const useMovieFavorites = (tmdbId: number, username: string) => {
  const [isFavorite, setIsFavorite] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const checkStatus = async () => {
      if (!username) return;
      try {
        const status = await checkIfFavoriteListContainsMovie(tmdbId, username);
        setIsFavorite(status);
      } catch (error) {
        console.error("Failed to check favorite status:", error);
      }
    };

    checkStatus();
  }, [tmdbId, username]);

  const toggleFavorite = async () => {
    if (!username) return;

    setLoading(true);
    try {
      if (isFavorite) {
        await removeMovieFromUserFavoriteList(tmdbId, username);
      } else {
        await addMovieToUserFavoriteList(tmdbId, username);
      }
      setIsFavorite(!isFavorite);
    } catch (error) {
      console.error("Failed to toggle favorite:", error);
    } finally {
      setLoading(false);
    }
  };

  return {isFavorite, toggleFavorite, loading};
};
