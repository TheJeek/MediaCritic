/**
 * DetailPageSkeleton.tsx
 * Loading skeleton for movie/TV show detail pages.
 * @author Maximilian Stricker
 */
import React from "react";
import {Skeleton} from "./skeleton";

/**
 * DetailPageSkeleton - Loading skeleton for movie/TV show detail pages
 */
export const DetailPageSkeleton: React.FC = React.memo(() => {
  return (
    <div className="container mx-auto px-4 py-8">
      {/* Hero Section Skeleton */}
      <div className="mb-8 rounded-lg bg-card p-6 shadow-lg">
        <div className="flex flex-col gap-6 md:flex-row">
          {/* Poster Skeleton */}
          <div className="flex-shrink-0">
            <Skeleton className="h-[450px] w-[300px] rounded-lg" />
          </div>

          {/* Content Skeleton */}
          <div className="flex-1">
            {/* Title */}
            <Skeleton className="mb-4 h-10 w-3/4" />

            {/* Tagline */}
            <Skeleton className="mb-4 h-6 w-1/2" />

            {/* Rating and Year */}
            <div className="mb-4 flex items-center gap-4">
              <Skeleton className="h-6 w-24" />
              <Skeleton className="h-6 w-16" />
              <Skeleton className="h-6 w-20" />
            </div>

            {/* Genres */}
            <div className="mb-4 flex flex-wrap gap-2">
              {Array.from({length: 4}, (_, index) => (
                <Skeleton key={index} className="h-6 w-16" />
              ))}
            </div>

            {/* Overview */}
            <div className="mb-6">
              <Skeleton className="mb-2 h-6 w-24" />
              <Skeleton className="mb-2 h-4 w-full" />
              <Skeleton className="mb-2 h-4 w-full" />
              <Skeleton className="h-4 w-3/4" />
            </div>

            {/* Action Buttons */}
            <div className="flex gap-2">
              <Skeleton className="h-10 w-32" />
              <Skeleton className="h-10 w-32" />
            </div>
          </div>
        </div>
      </div>

      {/* Additional Info Skeleton */}
      <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
        {/* Details Card */}
        <div className="rounded-lg bg-card p-6">
          <Skeleton className="mb-4 h-6 w-32" />
          <div className="space-y-3">
            {Array.from({length: 6}, (_, index) => (
              <div key={index} className="flex justify-between">
                <Skeleton className="h-4 w-24" />
                <Skeleton className="h-4 w-32" />
              </div>
            ))}
          </div>
        </div>

        {/* Cast/Crew Card */}
        <div className="rounded-lg bg-card p-6">
          <Skeleton className="mb-4 h-6 w-24" />
          <div className="space-y-3">
            {Array.from({length: 6}, (_, index) => (
              <div key={index} className="flex justify-between">
                <Skeleton className="h-4 w-32" />
                <Skeleton className="h-4 w-24" />
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
});

DetailPageSkeleton.displayName = "DetailPageSkeleton";
