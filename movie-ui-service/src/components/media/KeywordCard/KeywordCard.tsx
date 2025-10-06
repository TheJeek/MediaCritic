/**
 * KeywordCard.tsx
 * Component for displaying keyword information in a card format.
 * @author Maximilian Stricker
 */
import type {KeywordResult} from "@/types/search.types";

interface KeywordCardProps {
  keyword: KeywordResult;
  onClick?: (keyword: KeywordResult) => void;
}

export default function KeywordCard({keyword, onClick}: KeywordCardProps) {
  const handleClick = () => {
    onClick?.(keyword);
  };

  return (
    <div
      className="cursor-pointer rounded-lg border bg-card p-3 text-card-foreground shadow-sm transition-all hover:scale-105 hover:shadow-lg"
      onClick={handleClick}
    >
      <h3 className="font-medium text-sm">#{keyword.name}</h3>
    </div>
  );
}
