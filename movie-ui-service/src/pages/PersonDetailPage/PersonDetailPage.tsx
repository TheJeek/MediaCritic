/**
 * PersonDetailPage.tsx
 * Detailed view page for person/actor information and their filmography.
 * @author Maximilian Stricker
 */
import MovieCard from "@/components/media/MovieCard/MovieCard.tsx";
import TvShowCard from "@/components/media/TvShowCard/TvShowCard.tsx";
import BackButton from "@/components/navigation/BackButton/BackButton.tsx";
import {PageContainer} from "@/components/ui/PageContainer.tsx";
import {
  getPersonDetails,
  getPersonMovieFilmography,
  getPersonTvFilmography,
} from "@/services/PersonService.ts";
import type {Movie} from "@/types/movie.types.ts";
import type {PersonDTO} from "@/types/person.types.ts";
import type {TvShow} from "@/types/tvshow.types.ts";
import {useEffect, useState} from "react";
import {useParams} from "react-router-dom";

export default function PersonDetailPage() {
  const {personId} = useParams<{personId: string}>();
  const [person, setPerson] = useState<PersonDTO | null>(null);
  const [movieCredits, setMovieCredits] = useState<Movie[]>([]);
  const [tvCredits, setTvCredits] = useState<TvShow[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  console.log("PersonDetailPage - personId:", personId);

  useEffect(() => {
    if (!personId) {
      console.log("PersonDetailPage - no personId, returning early");
      return;
    }

    const fetchPersonData = async () => {
      setLoading(true);
      setError(null);

      try {
        const [personData, movieCreditsData, tvCreditsData] = await Promise.all(
          [
            getPersonDetails(personId),
            getPersonMovieFilmography(personId),
            getPersonTvFilmography(personId),
          ],
        );

        setPerson(personData);
        setMovieCredits(movieCreditsData);
        setTvCredits(tvCreditsData);
      } catch (err) {
        console.error("Error fetching person data:", err);
        setError("Failed to load person details. Please try again.");
      } finally {
        setLoading(false);
      }
    };

    fetchPersonData();
  }, [personId]);

  if (loading) {
    return (
      <PageContainer>
        <div className="flex min-h-[400px] items-center justify-center">
          <div className="text-lg">Loading person details...</div>
        </div>
      </PageContainer>
    );
  }

  if (error || !person) {
    return (
      <PageContainer>
        <BackButton />
        <div className="mt-4 rounded-lg bg-red-50 p-4 dark:bg-red-900/20">
          <p className="text-red-700 dark:text-red-400">
            {error || "Person not found"}
          </p>
        </div>
      </PageContainer>
    );
  }

  const profileImageUrl = person.profilePath
    ? `https://image.tmdb.org/t/p/w300${person.profilePath}`
    : "/placeholder-person.png";

  return (
    <PageContainer>
      <BackButton />

      <div className="mt-6 space-y-8">
        {/* Person Header */}
        <div className="flex flex-col gap-6 md:flex-row">
          <div className="flex-shrink-0">
            <img
              src={profileImageUrl}
              alt={person.name}
              className="h-96 w-64 rounded-lg object-cover shadow-lg"
              onError={e => {
                const target = e.target as HTMLImageElement;
                target.src = "/placeholder-person.png";
              }}
            />
          </div>

          <div className="flex-1 space-y-4">
            <h1 className="font-bold text-3xl text-gray-900 dark:text-white">
              {person.name}
            </h1>

            {person.knownForDepartment && (
              <p className="text-gray-600 text-lg dark:text-gray-400">
                <span className="font-semibold">Known for:</span>{" "}
                {person.knownForDepartment}
              </p>
            )}

            {person.popularity && (
              <p className="text-gray-500 text-sm dark:text-gray-500">
                <span className="font-semibold">Popularity:</span>{" "}
                {person.popularity.toFixed(1)}
              </p>
            )}
          </div>
        </div>

        {/* Movie Credits */}
        {movieCredits.length > 0 && (
          <div className="space-y-4">
            <h2 className="font-bold text-2xl text-gray-900 dark:text-white">
              Movie Credits ({movieCredits.length})
            </h2>
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 xl:grid-cols-6">
              {movieCredits.map(movie => (
                <MovieCard key={movie.id} movie={movie} />
              ))}
            </div>
          </div>
        )}

        {/* TV Show Credits */}
        {tvCredits.length > 0 && (
          <div className="space-y-4">
            <h2 className="font-bold text-2xl text-gray-900 dark:text-white">
              TV Show Credits ({tvCredits.length})
            </h2>
            <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 xl:grid-cols-6">
              {tvCredits.map(tvShow => (
                <TvShowCard key={tvShow.id} tvShow={tvShow} />
              ))}
            </div>
          </div>
        )}

        {/* No Credits Message */}
        {movieCredits.length === 0 && tvCredits.length === 0 && (
          <div className="flex min-h-[200px] items-center justify-center">
            <div className="text-center">
              <h3 className="font-semibold text-gray-900 text-lg dark:text-white">
                No credits found
              </h3>
              <p className="mt-2 text-gray-600 dark:text-gray-400">
                This person doesn't have any movie or TV show credits available.
              </p>
            </div>
          </div>
        )}
      </div>
    </PageContainer>
  );
}
