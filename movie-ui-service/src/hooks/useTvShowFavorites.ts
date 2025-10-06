/**
 * useTvShowFavorites.ts
 * Custom React hook for managing TV show favorites functionality.
 * @author Maximilian Stricker
 */
import {
  addTvShowToUserFavoriteList,
  checkIfFavoriteListContainsTvShow,
  removeTvShowFromUserFavoriteList,
} from "@/services/TvShowService";
import {useEffect, useState} from "react";

export const useTvShowFavorites = (tmdbId: number, username: string) => {
  const [isFavorite, setIsFavorite] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const checkStatus = async () => {
      if (!username) return;
      try {
        const status = await checkIfFavoriteListContainsTvShow(
          tmdbId,
          username,
        );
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
        await removeTvShowFromUserFavoriteList(tmdbId, username);
      } else {
        await addTvShowToUserFavoriteList(tmdbId, username);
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
