/**
 * TvShowCard.tsx
 * Reusable component for displaying TV show information in a card format.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import {Badge} from "@/components/ui/badge.tsx";
import {TvShow} from "@/types";
import {Star} from "lucide-react";
import React from "react";
import {Link} from "react-router-dom";

interface TvShowCardProps {
  tvShow: TvShow;
}

const TvShowCard: React.FC<TvShowCardProps> = React.memo(({tvShow}) => {
  // Don't render anything if posterPath is missing or "null"
  if (!tvShow.posterPath || tvShow.posterPath === "null") return null;

  return (
    <Link
      key={tvShow.tmdbId}
      to={`/tv/${tvShow.tmdbId}`}
      className="block overflow-hidden rounded-lg border bg-card text-card-foreground shadow-md transition-shadow duration-300 hover:shadow-lg"
    >
      <img
        src={`https://image.tmdb.org/t/p/w500${tvShow.posterPath}`}
        alt={tvShow.name}
        className="h-auto w-full object-cover"
        loading="lazy"
        onError={e => {
          e.currentTarget.style.display = "none";
        }}
      />
      <div className="p-4">
        <h3 className="mb-1 truncate font-semibold text-lg">{tvShow.name}</h3>
        <p className="mb-2 text-muted-foreground text-sm">
          Release: {tvShow.firstAirDate}
        </p>
        <div className="mb-2 flex flex-wrap gap-1">
          {tvShow.genres &&
            tvShow.genres.slice(0, 2).map(genre => (
              <Badge key={genre.id} variant="outline" className="text-xs">
                {genre.name}
              </Badge>
            ))}
        </div>
        <div className="mb-2 flex flex-col gap-1">
          {tvShow.averageRating !== undefined && tvShow.averageRating > 0 && (
            <div className="flex items-center gap-1">
              <Star className="h-4 w-4 fill-yellow-500 text-yellow-500" />
              <p className="text-sm">
                <span className="font-medium">Site:</span>{" "}
                {tvShow.averageRating.toFixed(1)}
                <span className="text-muted-foreground text-xs">/10</span>
              </p>
            </div>
          )}
          {tvShow.tmdbAverageRating !== undefined &&
            tvShow.tmdbAverageRating > 0 && (
              <div className="flex items-center gap-1">
                <Star className="h-4 w-4 fill-blue-500 text-blue-500" />
                <p className="text-sm">
                  <span className="font-medium">TMDB:</span>{" "}
                  {tvShow.tmdbAverageRating.toFixed(1)}
                  <span className="text-muted-foreground text-xs">/10</span>
                </p>
              </div>
            )}
        </div>
        <p className="line-clamp-3 text-muted-foreground text-sm">
          {tvShow.overview}
        </p>
      </div>
    </Link>
  );
});

TvShowCard.displayName = "TvShowCard";

export default TvShowCard;
