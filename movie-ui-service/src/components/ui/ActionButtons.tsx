/**
 * ActionButtons.tsx
 * Collection of action button components for user interactions like favorites and watchlist.
 * @author Maximilian Stricker
 */
import {Eye, EyeOff, Heart} from "lucide-react";
import React from "react";
import {Button} from "./button";

interface ActionButtonsProps {
  isFavorite: boolean;
  isWatched: boolean;
  onToggleFavorite: () => void;
  onToggleWatched: () => void;
  loading?: boolean;
  disabled?: boolean;
}

export const ActionButtons: React.FC<ActionButtonsProps> = ({
  isFavorite,
  isWatched,
  onToggleFavorite,
  onToggleWatched,
  loading = false,
  disabled = false,
}) => {
  return (
    <div
      className="flex flex-wrap gap-3"
      role="group"
      aria-label="Movie actions"
    >
      <Button
        variant={isFavorite ? "default" : "outline"}
        onClick={onToggleFavorite}
        disabled={loading || disabled}
        className="flex items-center gap-2"
        aria-label={isFavorite ? "Remove from favorites" : "Add to favorites"}
        aria-pressed={isFavorite}
      >
        <Heart
          className={`h-4 w-4 ${isFavorite ? "fill-current" : ""}`}
          aria-hidden="true"
        />
        {isFavorite ? "Remove from Favorites" : "Add to Favorites"}
      </Button>

      <Button
        variant={isWatched ? "default" : "outline"}
        onClick={onToggleWatched}
        disabled={loading || disabled}
        className="flex items-center gap-2"
        aria-label={isWatched ? "Mark as unwatched" : "Mark as watched"}
        aria-pressed={isWatched}
      >
        {isWatched ? (
          <EyeOff className="h-4 w-4" aria-hidden="true" />
        ) : (
          <Eye className="h-4 w-4" aria-hidden="true" />
        )}
        {isWatched ? "Mark as Unwatched" : "Mark as Watched"}
      </Button>
    </div>
  );
};
