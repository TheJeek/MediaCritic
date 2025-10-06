/**
 * CollectionCard.tsx
 * Component for displaying collection information in a card format.
 * @author Maximilian Stricker
 */
import type {CollectionResult} from "@/types/search.types";

interface CollectionCardProps {
  collection: CollectionResult;
  onClick?: (collection: CollectionResult) => void;
}

export default function CollectionCard({
  collection,
  onClick,
}: CollectionCardProps) {
  const handleClick = () => {
    onClick?.(collection);
  };

  return (
    <div
      className="cursor-pointer rounded-lg border bg-card text-card-foreground shadow-sm transition-all hover:scale-105 hover:shadow-lg"
      onClick={handleClick}
    >
      <div className="relative aspect-[2/3] overflow-hidden rounded-t-lg">
        {collection.poster_path ? (
          <img
            src={`https://image.tmdb.org/t/p/w500${collection.poster_path}`}
            alt={collection.name}
            className="h-full w-full object-cover"
          />
        ) : (
          <div className="flex h-full w-full items-center justify-center bg-muted">
            <span className="text-muted-foreground">No Image</span>
          </div>
        )}
      </div>
      <div className="p-4">
        <h3 className="mb-2 line-clamp-2 font-semibold text-sm">
          {collection.name}
        </h3>
        {collection.overview && (
          <p className="line-clamp-3 text-muted-foreground text-xs">
            {collection.overview}
          </p>
        )}
      </div>
    </div>
  );
}
