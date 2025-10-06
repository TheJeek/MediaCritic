/**
 * MediaCardSkeleton.tsx
 * Loading skeleton for media cards.
 * @author Maximilian Stricker
 */
import React from "react";
import {Skeleton} from "./skeleton";

interface MediaCardSkeletonProps {
  count?: number;
}

export const MediaCardSkeleton: React.FC<MediaCardSkeletonProps> = React.memo(
  ({count = 1}) => {
    return (
      <>
        {Array.from({length: count}).map((_, index) => (
          <div
            key={index}
            className="overflow-hidden rounded-lg border bg-card shadow-md"
          >
            {/* Poster image skeleton */}
            <Skeleton className="h-[300px] w-full" />

            {/* Content skeleton */}
            <div className="space-y-2 p-4">
              {/* Title skeleton */}
              <Skeleton className="h-5 w-full" />

              {/* Date skeleton */}
              <Skeleton className="h-4 w-24" />

              {/* Description skeleton */}
              <div className="space-y-1">
                <Skeleton className="h-3 w-full" />
                <Skeleton className="h-3 w-full" />
                <Skeleton className="h-3 w-3/4" />
              </div>
            </div>
          </div>
        ))}
      </>
    );
  },
);

MediaCardSkeleton.displayName = "MediaCardSkeleton";
