/**
 * NowPlayingPage.tsx
 * Page component displaying now-playing movies and TV shows.
 * @author Maximilian Stricker
 */
import MovieCard from "@/components/media/MovieCard/MovieCard.tsx";
import TvShowCard from "@/components/media/TvShowCard/TvShowCard.tsx";
import {ErrorDisplay, MediaCardSkeleton, PageContainer} from "@/components/ui";
import {Button} from "@/components/ui/button";
import {getNowPlayingMovies} from "@/services/MovieService.ts";
import {getNowPlayingTvShows} from "@/services/TvShowService.ts";
import {Movie} from "@/types/movie.types.ts";
import {TvShow} from "@/types/tvshow.types.ts";
import {useEffect, useState} from "react";

export function NowPlayingPage() {
  const [movies, setMovies] = useState<Movie[]>([]);
  const [tvShows, setTvShows] = useState<TvShow[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [showMovies, setShowMovies] = useState(() => {
    const stored = localStorage.getItem("nowPlayingType");
    return stored ? stored === "movie" : true;
  });

  const fetchMovies = async () => {
    try {
      setLoading(true);
      const fetchedMovies = await getNowPlayingMovies();
      setMovies(fetchedMovies);
      setError(null);
    } catch (err) {
      console.error("Failed to fetch now-playing movies:", err);
      setError("Failed to load now-playing movies. Please try again later.");
    } finally {
      setLoading(false);
    }
  };

  const fetchTvShows = async () => {
    try {
      setLoading(true);
      const fetchedTvShows = await getNowPlayingTvShows();
      setTvShows(fetchedTvShows);
      setError(null);
    } catch (err) {
      console.error("Failed to fetch now-playing TV shows:", err);
      setError("Failed to load now-playing TV shows. Please try again later.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (showMovies) {
      fetchMovies();
    } else {
      fetchTvShows();
    }
  }, [showMovies]);

  const handleRetry = () => {
    if (showMovies) {
      fetchMovies();
    } else {
      fetchTvShows();
    }
  };

  const handleToggle = (type: "movie" | "tv") => {
    const isMovie = type === "movie";
    setShowMovies(isMovie);
    localStorage.setItem("nowPlayingType", type);
  };

  if (loading) {
    return (
      <PageContainer>
        <div className="mb-6 flex justify-center space-x-4">
          <Button variant={showMovies ? "default" : "outline"} disabled>
            Movies
          </Button>
          <Button variant={!showMovies ? "default" : "outline"} disabled>
            TV Shows
          </Button>
        </div>

        <h1 className="mb-6 text-center font-bold text-3xl">
          Now Playing {showMovies ? "Movies" : "TV Shows"}
        </h1>

        <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5">
          {Array.from({length: 20}, (_, index) => (
            <MediaCardSkeleton key={index} />
          ))}
        </div>
      </PageContainer>
    );
  }

  if (error) {
    return (
      <PageContainer>
        <ErrorDisplay error={error} onRetry={handleRetry} />
      </PageContainer>
    );
  }

  return (
    <PageContainer>
      <div className="mb-6 flex justify-center space-x-4">
        <Button
          variant={showMovies ? "default" : "outline"}
          onClick={() => handleToggle("movie")}
        >
          Movies
        </Button>
        <Button
          variant={!showMovies ? "default" : "outline"}
          onClick={() => handleToggle("tv")}
        >
          TV Shows
        </Button>
      </div>

      <h1 className="mb-6 text-center font-bold text-3xl">
        Now Playing {showMovies ? "Movies" : "TV Shows"}
      </h1>

      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5">
        {showMovies
          ? movies
              .filter(m => m.posterPath && m.posterPath !== "null")
              .map(movie => <MovieCard key={movie.tmdbId} movie={movie} />)
          : tvShows
              .filter(t => t.posterPath && t.posterPath !== "null")
              .map(tvShow => (
                <TvShowCard key={tvShow.tmdbId} tvShow={tvShow} />
              ))}
      </div>
    </PageContainer>
  );
}
