/**
 * UserProfileSkeleton.tsx
 * Loading skeleton for user profile page.
 * @author Maximilian Stricker
 */
import React from "react";
import {Skeleton} from "./skeleton";

/**
 * UserProfileSkeleton - Loading skeleton for user profile page
 */
export const UserProfileSkeleton: React.FC = React.memo(() => {
  return (
    <div className="container mx-auto px-4 py-8">
      {/* Profile Header Skeleton */}
      <div className="mb-8 rounded-lg bg-card p-6 shadow-lg">
        <div className="flex items-center gap-6">
          <Skeleton className="h-20 w-20 rounded-full" />
          <div className="flex-1">
            <Skeleton className="mb-2 h-8 w-48" />
            <Skeleton className="mb-4 h-4 w-32" />
            <div className="flex gap-4">
              <Skeleton className="h-4 w-20" />
              <Skeleton className="h-4 w-20" />
              <Skeleton className="h-4 w-20" />
            </div>
          </div>
        </div>
      </div>

      {/* Stats Section Skeleton */}
      <div className="mb-8 grid grid-cols-2 gap-4 md:grid-cols-4">
        {Array.from({length: 4}, (_, index) => (
          <div key={index} className="rounded-lg bg-card p-4 text-center">
            <Skeleton className="mx-auto mb-2 h-6 w-6" />
            <Skeleton className="mx-auto mb-1 h-8 w-12" />
            <Skeleton className="mx-auto h-4 w-16" />
          </div>
        ))}
      </div>

      {/* Tab Navigation Skeleton */}
      <div className="mb-6 flex gap-4">
        {Array.from({length: 4}, (_, index) => (
          <Skeleton key={index} className="h-10 w-24" />
        ))}
      </div>

      {/* Content Area Skeleton */}
      <div className="space-y-6">
        <div className="rounded-lg bg-card p-6">
          <Skeleton className="mb-4 h-6 w-32" />
          <div className="space-y-4">
            {Array.from({length: 3}, (_, index) => (
              <div key={index} className="flex gap-4 rounded-lg border p-4">
                <Skeleton className="h-24 w-16 rounded" />
                <div className="flex-1">
                  <div className="mb-2 flex items-start justify-between">
                    <Skeleton className="h-5 w-48" />
                    <Skeleton className="h-5 w-12" />
                  </div>
                  <Skeleton className="mb-2 h-4 w-full" />
                  <Skeleton className="h-3 w-24" />
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
});

UserProfileSkeleton.displayName = "UserProfileSkeleton";
