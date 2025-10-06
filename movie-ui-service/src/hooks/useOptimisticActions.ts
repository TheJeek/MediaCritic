/**
 * useOptimisticActions.ts
 * Custom React hook for managing optimistic UI updates during async operations.
 * @author Maximilian Stricker
 */
import {useState} from "react";
import {toast} from "sonner";

interface UseOptimisticActionsOptions {
  onToggleFavorite: () => Promise<void>;
  onToggleWatched: () => Promise<void>;
  itemTitle?: string;
}

interface UseOptimisticActionsReturn {
  isFavoriteOptimistic: boolean;
  isWatchedOptimistic: boolean;
  isLoading: boolean;
  handleToggleFavorite: () => void;
  handleToggleWatched: () => void;
}

export const useOptimisticActions = (
  isFavorite: boolean,
  isWatched: boolean,
  {
    onToggleFavorite,
    onToggleWatched,
    itemTitle = "item",
  }: UseOptimisticActionsOptions,
): UseOptimisticActionsReturn => {
  const [optimisticFavorite, setOptimisticFavorite] = useState<boolean | null>(
    null,
  );
  const [optimisticWatched, setOptimisticWatched] = useState<boolean | null>(
    null,
  );
  const [isLoading, setIsLoading] = useState(false);

  const isFavoriteOptimistic =
    optimisticFavorite !== null ? optimisticFavorite : isFavorite;
  const isWatchedOptimistic =
    optimisticWatched !== null ? optimisticWatched : isWatched;

  const handleToggleFavorite = async () => {
    if (isLoading) return;

    const newFavoriteState = !isFavoriteOptimistic;
    setOptimisticFavorite(newFavoriteState);
    setIsLoading(true);

    try {
      await onToggleFavorite();
      setOptimisticFavorite(null);

      if (newFavoriteState) {
        toast.success(`Added "${itemTitle}" to favorites`);
      } else {
        toast.success(`Removed "${itemTitle}" from favorites`);
      }
    } catch (error) {
      setOptimisticFavorite(!newFavoriteState);
      toast.error(
        `Failed to ${newFavoriteState ? "add to" : "remove from"} favorites`,
      );
      console.error("Failed to toggle favorite:", error);
    } finally {
      setIsLoading(false);
    }
  };

  const handleToggleWatched = async () => {
    if (isLoading) return;

    const newWatchedState = !isWatchedOptimistic;
    setOptimisticWatched(newWatchedState);
    setIsLoading(true);

    try {
      await onToggleWatched();
      setOptimisticWatched(null);

      if (newWatchedState) {
        toast.success(`Marked "${itemTitle}" as watched`);
      } else {
        toast.success(`Marked "${itemTitle}" as unwatched`);
      }
    } catch (error) {
      setOptimisticWatched(!newWatchedState);
      toast.error(
        `Failed to mark as ${newWatchedState ? "watched" : "unwatched"}`,
      );
      console.error("Failed to toggle watched:", error);
    } finally {
      setIsLoading(false);
    }
  };

  return {
    isFavoriteOptimistic,
    isWatchedOptimistic,
    isLoading,
    handleToggleFavorite,
    handleToggleWatched,
  };
};
