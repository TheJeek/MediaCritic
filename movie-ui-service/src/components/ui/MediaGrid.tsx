/**
 * MediaGrid.tsx
 * Responsive grid layout component for displaying media cards.
 * @author Maximilian Stricker
 */
import {ErrorDisplay} from "@/components/ui/ErrorDisplay";
import {MediaCardSkeleton} from "@/components/ui/MediaCardSkeleton";
import {formatPosterUrl} from "@/utils";
import React from "react";

interface MediaGridProps {
  title: string;
  items: Array<{id: number; title?: string; name?: string; posterPath: string}>;
  loading?: boolean;
  error?: string | null;
  onRetry?: () => void;
  emptyMessage?: string;
  className?: string;
}

export const MediaGrid: React.FC<MediaGridProps> = ({
  title,
  items,
  loading = false,
  error = null,
  onRetry,
  emptyMessage = "No items found",
  className = "",
}) => {
  if (loading) {
    return (
      <div className={className}>
        <h2 className="mb-6 font-bold text-2xl">{title}</h2>
        <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5">
          {Array.from({length: 20}, (_, index) => (
            <MediaCardSkeleton key={index} />
          ))}
        </div>
      </div>
    );
  }

  if (error) {
    return <ErrorDisplay error={error} onRetry={onRetry} />;
  }

  if (items.length === 0) {
    return (
      <div className="py-12 text-center">
        <p className="text-muted-foreground">{emptyMessage}</p>
      </div>
    );
  }

  return (
    <div className={className}>
      <h2 className="mb-6 font-bold text-2xl">{title}</h2>
      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5">
        {items.map(item => (
          <div
            key={item.id}
            className="overflow-hidden rounded-lg bg-card shadow-md transition-shadow hover:shadow-lg"
          >
            <img
              src={formatPosterUrl(item.posterPath)}
              alt={item.title || item.name}
              className="h-[300px] w-full object-cover"
            />
            <div className="p-4">
              <h3 className="line-clamp-2 font-semibold text-sm">
                {item.title || item.name}
              </h3>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
