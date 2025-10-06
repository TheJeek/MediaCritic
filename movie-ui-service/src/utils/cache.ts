/**
 * cache.ts
 * Utility functions for client-side caching and data management.
 * @author Maximilian Stricker
 */
interface CacheEntry<T> {
  data: T;
  timestamp: number;
  ttl: number; // Time to live in milliseconds
}

class ApiCache {
  private cache = new Map<string, CacheEntry<any>>();
  private readonly defaultTTL = 5 * 60 * 1000; // 5 minutes default

  /**
   * Get cached data if it exists and hasn't expired
   */
  get<T>(key: string): T | null {
    const entry = this.cache.get(key);

    if (!entry) {
      return null;
    }

    const now = Date.now();
    const isExpired = now - entry.timestamp > entry.ttl;

    if (isExpired) {
      this.cache.delete(key);
      return null;
    }

    return entry.data as T;
  }

  /**
   * Set cached data with optional TTL
   */
  set<T>(key: string, data: T, ttl: number = this.defaultTTL): void {
    this.cache.set(key, {
      data,
      timestamp: Date.now(),
      ttl,
    });
  }

  /**
   * Remove specific cache entry
   */
  delete(key: string): void {
    this.cache.delete(key);
  }

  /**
   * Clear all cache entries
   */
  clear(): void {
    this.cache.clear();
  }

  /**
   * Remove expired entries
   */
  cleanup(): void {
    const now = Date.now();
    for (const [key, entry] of this.cache.entries()) {
      const isExpired = now - entry.timestamp > entry.ttl;
      if (isExpired) {
        this.cache.delete(key);
      }
    }
  }

  /**
   * Get cache statistics
   */
  getStats() {
    return {
      size: this.cache.size,
      entries: Array.from(this.cache.keys()),
    };
  }
}

// Export singleton instance
export const apiCache = new ApiCache();

// Helper function to wrap API calls with caching
export async function withCache<T>(
  key: string,
  fetcher: () => Promise<T>,
  ttl?: number,
): Promise<T> {
  // Try to get from cache first
  const cached = apiCache.get<T>(key);
  if (cached !== null) {
    return cached;
  }

  // Fetch fresh data
  const data = await fetcher();
  apiCache.set(key, data, ttl);
  return data;
}

// Cache key generators for common patterns
export const cacheKeys = {
  popularMovies: () => "popular-movies",
  popularTvShows: () => "popular-tv-shows",
  movieDetails: (id: number) => `movie-details-${id}`,
  tvShowDetails: (id: number) => `tv-show-details-${id}`,
  userProfile: (username: string) => `user-profile-${username}`,
  movieSearch: (query: string) => `movie-search-${encodeURIComponent(query)}`,
  tvShowSearch: (query: string) =>
    `tv-show-search-${encodeURIComponent(query)}`,
  userFavorites: (username: string, type: "movie" | "tv") =>
    `user-favorites-${username}-${type}`,
  userWatched: (username: string, type: "movie" | "tv") =>
    `user-watched-${username}-${type}`,
};

// Auto-cleanup expired entries every 10 minutes
setInterval(
  () => {
    apiCache.cleanup();
  },
  10 * 60 * 1000,
);
