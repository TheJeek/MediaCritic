/**
 * FeaturedContent.tsx
 * Component for displaying featured content on the landing page.
 * @author Maximilian Stricker
 */
import MovieCard from "@/components/media/MovieCard/MovieCard.tsx";
import TvShowCard from "@/components/media/TvShowCard/TvShowCard.tsx";
import {ErrorDisplay, MediaCardSkeleton} from "@/components/ui";
import {Button} from "@/components/ui/button";
import type {Movie, TvShow} from "@/types";
import {ChevronRight} from "lucide-react";
import type {FC} from "react";
import {useEffect, useState} from "react";
import {Link} from "react-router-dom";
import {getPopularMovies} from "../../services/MovieService.ts";
import {getPopularTvShows} from "../../services/TvShowService.ts";

/**
 * Featured content component showing popular movies and TV shows
 * in a clean layout with loading states and error handling
 */
const FeaturedContent: FC = () => {
  const [movies, setMovies] = useState<Movie[]>([]);
  const [tvShows, setTvShows] = useState<TvShow[]>([]);
  const [moviesLoading, setMoviesLoading] = useState<boolean>(true);
  const [tvShowsLoading, setTvShowsLoading] = useState<boolean>(true);
  const [moviesError, setMoviesError] = useState<string | null>(null);
  const [tvShowsError, setTvShowsError] = useState<string | null>(null);

  useEffect(() => {
    const fetchMovies = async () => {
      try {
        setMoviesLoading(true);
        const fetchedMovies = await getPopularMovies();
        setMovies(fetchedMovies.slice(0, 8)); // Show only top 8
        setMoviesError(null);
      } catch (err) {
        console.error("Failed to fetch movies:", err);
        setMoviesError("Failed to load movies. Please try again later.");
      } finally {
        setMoviesLoading(false);
      }
    };

    const fetchTvShows = async () => {
      try {
        setTvShowsLoading(true);
        const fetchedTvShows = await getPopularTvShows();
        setTvShows(fetchedTvShows.slice(0, 8)); // Show only top 8
        setTvShowsError(null);
      } catch (err) {
        console.error("Failed to fetch TV shows:", err);
        setTvShowsError("Failed to load TV shows. Please try again later.");
      } finally {
        setTvShowsLoading(false);
      }
    };

    fetchMovies();
    fetchTvShows();
  }, []);

  const handleMoviesRetry = () => {
    const fetchMovies = async () => {
      try {
        setMoviesLoading(true);
        const fetchedMovies = await getPopularMovies();
        setMovies(fetchedMovies.slice(0, 8));
        setMoviesError(null);
      } catch (err) {
        console.error("Failed to fetch movies:", err);
        setMoviesError("Failed to load movies. Please try again later.");
      } finally {
        setMoviesLoading(false);
      }
    };
    fetchMovies();
  };

  const handleTvShowsRetry = () => {
    const fetchTvShows = async () => {
      try {
        setTvShowsLoading(true);
        const fetchedTvShows = await getPopularTvShows();
        setTvShows(fetchedTvShows.slice(0, 8));
        setTvShowsError(null);
      } catch (err) {
        console.error("Failed to fetch TV shows:", err);
        setTvShowsError("Failed to load TV shows. Please try again later.");
      } finally {
        setTvShowsLoading(false);
      }
    };
    fetchTvShows();
  };

  return (
    <div className="space-y-16">
      {/* Popular Movies Section */}
      <section>
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <div className="mb-8 flex items-center justify-between">
            <div>
              <h2 className="font-bold text-3xl tracking-tight">
                Popular Movies
              </h2>
              <p className="mt-2 text-muted-foreground">
                The most popular movies right now
              </p>
            </div>
            <Link to="/search?type=movie">
              <Button variant="outline" className="group">
                View All
                <ChevronRight className="ml-2 h-4 w-4 transition-transform group-hover:translate-x-1" />
              </Button>
            </Link>
          </div>

          {moviesLoading ? (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 xl:grid-cols-8">
              {Array.from({length: 8}, (_, index) => (
                <MediaCardSkeleton key={index} />
              ))}
            </div>
          ) : moviesError ? (
            <ErrorDisplay error={moviesError} onRetry={handleMoviesRetry} />
          ) : (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 xl:grid-cols-8">
              {movies
                .filter(m => m.posterPath && m.posterPath !== "null")
                .map(movie => (
                  <MovieCard key={movie.tmdbId} movie={movie} />
                ))}
            </div>
          )}
        </div>
      </section>

      {/* Popular TV Shows Section */}
      <section className="bg-muted/30">
        <div className="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8">
          <div className="mb-8 flex items-center justify-between">
            <div>
              <h2 className="font-bold text-3xl tracking-tight">
                Popular TV Shows
              </h2>
              <p className="mt-2 text-muted-foreground">
                Binge-worthy series everyone's talking about
              </p>
            </div>
            <Link to="/search?type=tv">
              <Button variant="outline" className="group">
                View All
                <ChevronRight className="ml-2 h-4 w-4 transition-transform group-hover:translate-x-1" />
              </Button>
            </Link>
          </div>

          {tvShowsLoading ? (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 xl:grid-cols-8">
              {Array.from({length: 8}, (_, index) => (
                <MediaCardSkeleton key={index} />
              ))}
            </div>
          ) : tvShowsError ? (
            <ErrorDisplay error={tvShowsError} onRetry={handleTvShowsRetry} />
          ) : (
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 xl:grid-cols-8">
              {tvShows
                .filter(tv => tv.posterPath && tv.posterPath !== "null")
                .map(tvShow => (
                  <TvShowCard key={tvShow.tmdbId} tvShow={tvShow} />
                ))}
            </div>
          )}
        </div>
      </section>
    </div>
  );
};

export default FeaturedContent;
