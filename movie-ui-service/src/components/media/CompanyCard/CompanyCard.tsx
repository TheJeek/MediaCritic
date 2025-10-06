/**
 * CompanyCard.tsx
 * Component for displaying company information in a card format.
 * @author Maximilian Stricker
 */
import type {CompanyResult} from "@/types/search.types";

interface CompanyCardProps {
  company: CompanyResult;
  onClick?: (company: CompanyResult) => void;
}

export default function CompanyCard({company, onClick}: CompanyCardProps) {
  const handleClick = () => {
    onClick?.(company);
  };

  return (
    <div
      className="cursor-pointer rounded-lg border bg-card p-4 text-card-foreground shadow-sm transition-all hover:scale-105 hover:shadow-lg"
      onClick={handleClick}
    >
      <div className="flex items-center gap-4">
        {company.logo_path ? (
          <img
            src={`https://image.tmdb.org/t/p/w200${company.logo_path}`}
            alt={company.name}
            className="h-12 w-12 object-contain"
          />
        ) : (
          <div className="flex h-12 w-12 items-center justify-center rounded bg-muted">
            <span className="text-muted-foreground text-xs">No Logo</span>
          </div>
        )}
        <div className="flex-1">
          <h3 className="font-semibold text-sm">{company.name}</h3>
          {company.origin_country && (
            <p className="text-muted-foreground text-xs">
              {company.origin_country}
            </p>
          )}
        </div>
      </div>
    </div>
  );
}
