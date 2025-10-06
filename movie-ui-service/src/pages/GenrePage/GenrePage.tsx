/**
 * GenrePage.tsx
 * Page component for browsing movies and TV shows by genre.
 * Shows all available genres as clickable buttons and displays content based on selection.
 * @author Maximilian Stricker
 */
import MovieCard from "@/components/media/MovieCard/MovieCard.tsx";
import TvShowCard from "@/components/media/TvShowCard/TvShowCard.tsx";
import {ErrorDisplay, MediaCardSkeleton, PageContainer} from "@/components/ui";
import {Button} from "@/components/ui/button";
import {discoverMoviesByGenreId} from "@/services/MovieService.ts";
import {discoverTvShowsByGenreId} from "@/services/TvShowService.ts";
import {Movie, TvShow} from "@/types";
import {Genre} from "@/types/genre.types.ts";
import {useEffect, useState} from "react";
import {useNavigate, useSearchParams} from "react-router-dom";

const MOVIE_GENRES: Genre[] = [
  {id: 28, name: "Action"},
  {id: 12, name: "Adventure"},
  {id: 16, name: "Animation"},
  {id: 35, name: "Comedy"},
  {id: 80, name: "Crime"},
  {id: 99, name: "Documentary"},
  {id: 18, name: "Drama"},
  {id: 10751, name: "Family"},
  {id: 14, name: "Fantasy"},
  {id: 36, name: "History"},
  {id: 27, name: "Horror"},
  {id: 10402, name: "Music"},
  {id: 9648, name: "Mystery"},
  {id: 10749, name: "Romance"},
  {id: 878, name: "Science Fiction"},
  {id: 10770, name: "TV Movie"},
  {id: 53, name: "Thriller"},
  {id: 10752, name: "War"},
  {id: 37, name: "Western"},
];

const TV_GENRES: Genre[] = [
  {id: 10759, name: "Action & Adventure"},
  {id: 16, name: "Animation"},
  {id: 35, name: "Comedy"},
  {id: 80, name: "Crime"},
  {id: 99, name: "Documentary"},
  {id: 18, name: "Drama"},
  {id: 10751, name: "Family"},
  {id: 10762, name: "Kids"},
  {id: 9648, name: "Mystery"},
  {id: 10763, name: "News"},
  {id: 10764, name: "Reality"},
  {id: 10765, name: "Sci-Fi & Fantasy"},
  {id: 10766, name: "Soap"},
  {id: 10767, name: "Talk"},
  {id: 53, name: "Thriller"},
  {id: 10768, name: "War & Politics"},
  {id: 37, name: "Western"},
];

export function GenrePage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  const [selectedGenre, setSelectedGenre] = useState<Genre | null>(null);
  const [contentType, setContentType] = useState<"movie" | "tv">("movie");
  const [movies, setMovies] = useState<Movie[]>([]);
  const [tvShows, setTvShows] = useState<TvShow[]>([]);
  const [loading, setLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const genreIdParam = searchParams.get("genre");
    const typeParam = searchParams.get("type") as "movie" | "tv" | null;

    const newContentType = typeParam === "tv" ? "tv" : "movie";
    setContentType(newContentType);

    if (genreIdParam) {
      const allGenres = [...MOVIE_GENRES, ...TV_GENRES];
      const genre = allGenres.find(g => g.id.toString() === genreIdParam);
      if (genre) {
        setSelectedGenre(genre);
      }
    }
  }, [searchParams]);

  useEffect(() => {
    if (!selectedGenre) return;

    const fetchContent = async () => {
      try {
        setLoading(true);
        setError(null);

        if (contentType === "movie") {
          const fetchedMovies = await discoverMoviesByGenreId(
            selectedGenre.id.toString(),
          );
          setMovies(
            fetchedMovies.filter(m => m.posterPath && m.posterPath !== "null"),
          );
          setTvShows([]);
        } else {
          const fetchedTvShows = await discoverTvShowsByGenreId(
            selectedGenre.id.toString(),
          );
          setTvShows(
            fetchedTvShows.filter(
              tv => tv.posterPath && tv.posterPath !== "null",
            ),
          );
          setMovies([]);
        }
      } catch (err) {
        console.error("Failed to fetch content by genre:", err);
        setError(
          `Failed to load ${contentType === "movie" ? "movies" : "TV shows"} for this genre.`,
        );
      } finally {
        setLoading(false);
      }
    };

    fetchContent();
  }, [selectedGenre, contentType]);

  const updateURL = (genreId?: number, type?: "movie" | "tv") => {
    const params = new URLSearchParams();
    if (genreId) {
      params.set("genre", genreId.toString());
    }
    if (type) {
      params.set("type", type);
    }

    if (params.toString()) {
      navigate(`/genres?${params.toString()}`, {replace: true});
    } else {
      navigate("/genres", {replace: true});
    }
  };

  const handleGenreSelect = (genre: Genre) => {
    setSelectedGenre(genre);
    updateURL(genre.id, contentType);
  };

  const handleContentTypeChange = (newType: "movie" | "tv") => {
    setContentType(newType);
    updateURL(selectedGenre?.id, newType);
  };

  const currentGenres = contentType === "movie" ? MOVIE_GENRES : TV_GENRES;
  const content = contentType === "movie" ? movies : tvShows;

  return (
    <PageContainer>
      <div className="mb-8">
        <h1 className="mb-6 text-center font-bold text-4xl">Browse by Genre</h1>

        <div className="mb-8 flex justify-center">
          <div className="inline-flex rounded-lg bg-muted p-1">
            <Button
              variant={contentType === "movie" ? "default" : "ghost"}
              size="sm"
              onClick={() => handleContentTypeChange("movie")}
              className="rounded-md px-6 py-2"
            >
              Movies
            </Button>
            <Button
              variant={contentType === "tv" ? "default" : "ghost"}
              size="sm"
              onClick={() => handleContentTypeChange("tv")}
              className="rounded-md px-6 py-2"
            >
              TV Shows
            </Button>
          </div>
        </div>

        <div className="mb-8">
          <h2 className="mb-4 text-center font-semibold text-2xl">
            {contentType === "movie" ? "Movie" : "TV Show"} Genres
          </h2>
          <div className="flex flex-wrap justify-center gap-3">
            {currentGenres.map(genre => (
              <Button
                key={genre.id}
                variant={selectedGenre?.id === genre.id ? "default" : "outline"}
                size="sm"
                onClick={() => handleGenreSelect(genre)}
                className="rounded-full px-4 py-2 text-sm transition-all hover:scale-105"
              >
                {genre.name}
              </Button>
            ))}
          </div>
        </div>
      </div>

      {!selectedGenre ? (
        <div className="text-center text-muted-foreground">
          <p className="text-lg">Select a genre to start exploring!</p>
        </div>
      ) : loading ? (
        <div>
          <h2 className="mb-4 font-bold text-2xl">
            {selectedGenre.name}{" "}
            {contentType === "movie" ? "Movies" : "TV Shows"}
          </h2>
          <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5">
            {Array.from({length: 20}, (_, index) => (
              <MediaCardSkeleton key={index} />
            ))}
          </div>
        </div>
      ) : error ? (
        <div>
          <h2 className="mb-4 font-bold text-2xl">
            {selectedGenre.name}{" "}
            {contentType === "movie" ? "Movies" : "TV Shows"}
          </h2>
          <ErrorDisplay
            error={error}
            onRetry={() => handleGenreSelect(selectedGenre)}
          />
        </div>
      ) : (
        <div>
          <h2 className="mb-4 font-bold text-2xl">
            {selectedGenre.name}{" "}
            {contentType === "movie" ? "Movies" : "TV Shows"}
          </h2>
          {content.length === 0 ? (
            <div className="py-12 text-center text-muted-foreground">
              <p className="text-lg">
                No {contentType === "movie" ? "movies" : "TV shows"} found for
                this genre.
              </p>
            </div>
          ) : (
            <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 xl:grid-cols-5">
              {contentType === "movie"
                ? movies.map(movie => (
                    <MovieCard key={movie.tmdbId} movie={movie} />
                  ))
                : tvShows.map(tvShow => (
                    <TvShowCard key={tvShow.tmdbId} tvShow={tvShow} />
                  ))}
            </div>
          )}
        </div>
      )}
    </PageContainer>
  );
}
