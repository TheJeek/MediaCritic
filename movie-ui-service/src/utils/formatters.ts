/**
 * formatters.ts
 * Utility functions for formatting dates, numbers, and other display values.
 * @author Maximilian Stricker
 */

/**
 * Helper function to format poster URLs
 */
export const formatPosterUrl = (posterPath: string | null): string => {
  if (!posterPath || posterPath === "null") {
    return "/placeholder-poster.png"; // You can add a placeholder image to your public folder
  }

  if (posterPath.startsWith("http")) {
    return posterPath;
  }

  return `https://image.tmdb.org/t/p/w500${posterPath}`;
};

/**
 * Helper function to format dates
 */
export const formatDate = (dateString: string): string => {
  if (!dateString) return "Unknown";

  try {
    return new Date(dateString).toLocaleDateString("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
    });
  } catch {
    return dateString;
  }
};

/**
 * Helper function to format ratings
 */
export const formatRating = (rating: number): string => {
  return rating.toFixed(1);
};

/**
 * Helper function to truncate text
 */
export const truncateText = (text: string, maxLength: number): string => {
  if (text.length <= maxLength) return text;
  return text.substring(0, maxLength).trim() + "...";
};

/**
 * Helper function to format duration
 */
export const formatDuration = (minutes: number): string => {
  const hours = Math.floor(minutes / 60);
  const remainingMinutes = minutes % 60;

  if (hours === 0) {
    return `${remainingMinutes}m`;
  }

  return `${hours}h ${remainingMinutes}m`;
};

/**
 * Helper function to debounce function calls
 */
export const debounce = <T extends (...args: any[]) => any>(
  func: T,
  wait: number,
): ((...args: Parameters<T>) => void) => {
  let timeout: NodeJS.Timeout;

  return (...args: Parameters<T>) => {
    clearTimeout(timeout);
    timeout = setTimeout(() => func(...args), wait);
  };
};

/**
 * Helper function to generate placeholder text
 */
export const generatePlaceholder = (type: "movie" | "tv"): string => {
  const placeholders = {
    movie: [
      "Search for movies...",
      "Find your next favorite film...",
      "Discover amazing movies...",
    ],
    tv: [
      "Search for TV shows...",
      "Find your next binge-watch...",
      "Discover great series...",
    ],
  };

  const options = placeholders[type];
  return options[Math.floor(Math.random() * options.length)];
};
