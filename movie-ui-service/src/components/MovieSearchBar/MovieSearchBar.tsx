/**
 * MovieSearchBar.tsx
 * Search input component with suggestions and autocomplete functionality.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 *
 */
import {Button} from "@/components/ui/button";
import {Input} from "@/components/ui/input";
import {Search} from "lucide-react";
import {useState} from "react";
import {useNavigate} from "react-router-dom";

interface MovieSearchBarProps {
  onSearch?: (query: string) => void;
}

export default function MovieSearchBar({onSearch}: MovieSearchBarProps) {
  const [query, setQuery] = useState("");
  const navigate = useNavigate();

  const handleSearch = () => {
    const trimmedQuery = query.trim();
    if (!trimmedQuery) return;

    if (onSearch) {
      onSearch(trimmedQuery);
    } else {
      // Default behavior: navigate to /search page with query param
      navigate(`/search?query=${encodeURIComponent(trimmedQuery)}`);
    }
  };

  return (
    <div className="flex items-center gap-2" role="search">
      <Input
        type="text"
        placeholder="Search movies and TV shows..."
        value={query}
        onChange={e => setQuery(e.target.value)}
        onKeyDown={e => {
          if (e.key === "Enter") {
            handleSearch();
          }
        }}
        className="flex-1"
        aria-label="Search for movies and TV shows"
        id="search-input"
      />
      <Button
        onClick={handleSearch}
        size="sm"
        variant="outline"
        aria-label="Search"
        disabled={!query.trim()}
      >
        <Search className="h-4 w-4" aria-hidden="true" />
        Search
      </Button>
    </div>
  );
}
