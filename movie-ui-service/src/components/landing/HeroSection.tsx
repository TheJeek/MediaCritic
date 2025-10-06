/**
 * HeroSection.tsx
 * Component for the hero section of the landing page.
 * @author Maximilian Stricker
 */
import {Button} from "@/components/ui/button";
import {Input} from "@/components/ui/input";
import {Bookmark, Play, Search, Star} from "lucide-react";
import React, {useState} from "react";
import {Link, useNavigate} from "react-router-dom";

/**
 * Hero section component for the landing page with search functionality
 * and main action buttons
 */
const HeroSection = () => {
  const [searchQuery, setSearchQuery] = useState("");
  const navigate = useNavigate();

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      navigate(`/search?query=${encodeURIComponent(searchQuery.trim())}`);
    }
  };

  return (
    <section className="relative overflow-hidden bg-gradient-to-br from-primary/20 via-primary/10 to-background py-20 lg:py-32">
      <div className="absolute inset-0 bg-[size:60px_60px] bg-grid-white/[0.02]" />
      <div className="relative mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        <div className="text-center">
          <h1 className="mx-auto max-w-4xl font-bold text-4xl tracking-tight sm:text-6xl lg:text-7xl">
            Your Ultimate{" "}
            <span className="bg-gradient-to-r from-primary to-primary/60 bg-clip-text text-transparent">
              Movie & TV
            </span>{" "}
            Destination
          </h1>
          <p className="mx-auto mt-6 max-w-2xl text-lg text-muted-foreground sm:text-xl">
            Discover millions of movies and TV shows, track your favorites,
            write reviews, and connect with fellow movie enthusiasts worldwide.
          </p>

          {/* Main Search Bar */}
          <form onSubmit={handleSearch} className="mx-auto mt-10 max-w-2xl">
            <div className="relative">
              <Search className="-translate-y-1/2 absolute top-1/2 left-4 h-5 w-5 text-muted-foreground" />
              <Input
                type="text"
                placeholder="Search movies, TV shows, or people..."
                value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)}
                className="h-14 pr-4 pl-12 text-lg"
              />
              <Button
                type="submit"
                className="-translate-y-1/2 absolute top-1/2 right-2 h-10"
              >
                Search
              </Button>
            </div>
          </form>

          {/* Action Buttons */}
          <div className="mt-10 flex flex-col gap-4 sm:flex-row sm:justify-center">
            <Link to="/popular">
              <Button
                variant="outline"
                size="lg"
                className="group w-full sm:w-auto"
              >
                <Play className="mr-2 h-5 w-5 transition-transform group-hover:scale-110" />
                Explore Popular
              </Button>
            </Link>
            <Link to="/search?type=movie">
              <Button
                variant="outline"
                size="lg"
                className="group w-full sm:w-auto"
              >
                <Star className="mr-2 h-5 w-5 transition-transform group-hover:scale-110" />
                Browse Movies
              </Button>
            </Link>
            <Link to="/search?type=tv">
              <Button
                variant="outline"
                size="lg"
                className="group w-full sm:w-auto"
              >
                <Bookmark className="mr-2 h-5 w-5 transition-transform group-hover:scale-110" />
                TV Shows
              </Button>
            </Link>
          </div>

          {/* Quick Stats */}
          <div className="mt-16 grid grid-cols-2 gap-8 sm:grid-cols-4">
            <div className="text-center">
              <div className="font-bold text-2xl text-primary sm:text-3xl">
                Latest
              </div>
              <div className="text-muted-foreground text-sm">Movies</div>
            </div>
            <div className="text-center">
              <div className="font-bold text-2xl text-primary sm:text-3xl">
                Popular
              </div>
              <div className="text-muted-foreground text-sm">TV Shows</div>
            </div>
            <div className="text-center">
              <div className="font-bold text-2xl text-primary sm:text-3xl">
                Your
              </div>
              <div className="text-muted-foreground text-sm">Reviews</div>
            </div>
            <div className="text-center">
              <div className="font-bold text-2xl text-primary sm:text-3xl">
                Trending
              </div>
              <div className="text-muted-foreground text-sm">Content</div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
};

export default HeroSection;
