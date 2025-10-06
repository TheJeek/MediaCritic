/**
 * PopularPage.tsx
 * Page component displaying popular movies and TV shows.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import MovieCard from "@/components/media/MovieCard/MovieCard.tsx";
import TvShowCard from "@/components/media/TvShowCard/TvShowCard.tsx";
import {ErrorDisplay, MediaCardSkeleton, PageContainer} from "@/components/ui";
import {Button} from "@/components/ui/button";
import {getPopularTvShows} from "@/services/TvShowService.ts";
import {Movie} from "@/types/movie.types.ts";
import {TvShow} from "@/types/tvshow.types.ts";
import type {FC} from "react";
import {useEffect, useState} from "react";
import {getPopularMovies} from "../../services/MovieService.ts";

const PopularPage: FC = () => {
  const [movies, setMovies] = useState<Movie[]>([]);
  const [tvShows, setTvShows] = useState<TvShow[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [showMovies, setShowMovies] = useState(() => {
    const stored = localStorage.getItem("popularType");
    return stored ? stored === "movie" : true; // default to 'movie'
  });

  const fetchMovies = async () => {
    try {
      setLoading(true);
      const fetchedMovies = await getPopularMovies();
      setMovies(fetchedMovies);
      setError(null);
    } catch (err) {
      console.error("Failed to fetch movies:", err);
      setError("Failed to load movies. Please try again later.");
    } finally {
      setLoading(false);
    }
  };

  const fetchTvShows = async () => {
    try {
      setLoading(true);
      const fetchedTvShows = await getPopularTvShows();
      setTvShows(fetchedTvShows);
      setError(null);
    } catch (err) {
      console.error("Failed to fetch TV shows:", err);
      setError("Failed to load TV shows. Please try again later.");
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
          Popular {showMovies ? "Movies" : "TV Shows"}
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
          onClick={() => {
            setShowMovies(true);
            localStorage.setItem("popularType", "movie");
          }}
        >
          Movies
        </Button>
        <Button
          variant={!showMovies ? "default" : "outline"}
          onClick={() => {
            setShowMovies(false);
            localStorage.setItem("popularType", "tv");
          }}
        >
          TV Shows
        </Button>
      </div>

      <h1 className="mb-6 text-center font-bold text-3xl">
        Popular {showMovies ? "Movies" : "TV Shows"}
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
};

export default PopularPage;
