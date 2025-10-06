/**
 * MovieDetailPage.tsx
 * Detailed view page for individual movie information, reviews, and user interactions.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import PersonCard from "@/components/PersonCard/PersonCard.tsx";
import EditReviewForm from "@/components/review/EditReviewForm/EditReviewForm.tsx";
import ReviewForm from "@/components/review/ReviewForm/ReviewForm.tsx";
import ReviewList from "@/components/review/ReviewList/ReviewList.tsx";
import {ActionButtons} from "@/components/ui";
import {Badge} from "@/components/ui/badge.tsx";
import {useOptimisticActions} from "@/hooks/useOptimisticActions";
import {
  addMovieToUserFavoriteList,
  addMovieToUserWatchedList,
  addReview,
  checkIfFavoriteListContainsMovie,
  checkIfWatchedListContainsMovie,
  deleteReview,
  getMovieDetailsWithReviews,
  removeMovieFromUserFavoriteList,
  removeMovieFromUserWatchedList,
  updateReview,
} from "@/services/MovieService";
import {getPersonMovieCredits} from "@/services/PersonService.ts";
import {
  Movie,
  NewReviewData,
  Person,
  Review,
  TmdbReview,
  createDefaultMovie,
} from "@/types";
import {Terminal} from "lucide-react";
import type {FC} from "react";
import {useEffect, useState} from "react";
import {Link, useParams} from "react-router-dom";
import {Alert, AlertDescription, AlertTitle} from "../../components/ui/alert";
import {Button} from "../../components/ui/button";
import {useAuth} from "../../context/AuthContext";

/**
 * Props for the MovieDetailPage component.
 */
interface MovieDetailPageProps {
  loggedInUsername: string;
}

/**
 * MovieDetailPage component displays detailed information about a specific movie.
 * Shows movie metadata, user reviews, and allows adding/editing/deleting reviews.
 */
const MovieDetailPage: FC<MovieDetailPageProps> = ({loggedInUsername}) => {
  const {movieId} = useParams<{movieId: string}>();
  const {isAuthenticated} = useAuth();
  const [movie, setMovie] = useState<Movie>(createDefaultMovie());
  const [tmdbReviews, setTmdbReviews] = useState<TmdbReview[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);
  const [isEditing, setIsEditing] = useState<boolean>(false);
  const [editingReview, setEditingReview] = useState<Review | null>(null);
  const [isFavorite, setIsFavorite] = useState(false);
  const [isWatched, setIsWatched] = useState(false);
  const [credits, setCredits] = useState<Person[]>([]);

  const userReview = movie?.reviews.find(
    review => review.username === loggedInUsername,
  );

  useEffect(() => {
    /**
     * Fetches movie details and reviews when the component mounts or movieId changes.
     */
    const fetchDetails = async () => {
      if (!movieId) {
        setError("Movie ID is missing from the URL.");
        setLoading(false);
        return;
      }

      try {
        setLoading(true);
        setError(null);
        const movieWithReviews = await getMovieDetailsWithReviews(movieId, 1);
        setMovie(movieWithReviews.movie);
        setTmdbReviews(movieWithReviews.tmdbReviews);
        await fetchStatus(movieWithReviews.movie.tmdbId);
        await fetchCredits(movieWithReviews.movie.tmdbId);
      } catch (err) {
        setError(
          "Fehler beim Laden der Filmdetails. Bitte versuchen Sie es später erneut.",
        );
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    async function fetchStatus(tmdbId: number) {
      const fav = await checkIfFavoriteListContainsMovie(
        tmdbId,
        loggedInUsername,
      );
      const watched = await checkIfWatchedListContainsMovie(
        tmdbId,
        loggedInUsername,
      );
      setIsFavorite(fav);
      setIsWatched(watched);
    }

    async function fetchCredits(tmdbId: number) {
      const credits = await getPersonMovieCredits(tmdbId);
      setCredits(credits);
    }

    fetchDetails();
  }, [movieId]);

  // Use optimistic actions for favorite and watched functionality
  const {
    isFavoriteOptimistic,
    isWatchedOptimistic,
    isLoading: actionsLoading,
    handleToggleFavorite,
    handleToggleWatched,
  } = useOptimisticActions(isFavorite, isWatched, {
    onToggleFavorite: async () => {
      if (isFavorite) {
        await removeMovieFromUserFavoriteList(movie.tmdbId, loggedInUsername);
      } else {
        await addMovieToUserFavoriteList(movie.tmdbId, loggedInUsername);
      }
      setIsFavorite(!isFavorite);
    },
    onToggleWatched: async () => {
      if (isWatched) {
        await removeMovieFromUserWatchedList(movie.tmdbId, loggedInUsername);
      } else {
        await addMovieToUserWatchedList(movie.tmdbId, loggedInUsername);
      }
      setIsWatched(!isWatched);
    },
    itemTitle: movie.title,
  });

  /**
   * Handles submitting a new review for the movie.
   */
  const handleReviewSubmit = async (reviewData: NewReviewData) => {
    if (!movieId) {
      setSubmitError("Bewertung kann nicht übermittelt werden: Film-ID fehlt.");
      return;
    }

    if (!isAuthenticated) {
      setSubmitError(
        "Sie müssen angemeldet sein, um eine Bewertung abzugeben.",
      );
      return;
    }

    try {
      setSubmitError(null);
      setDeleteError(null);
      const newReview = await addReview(movieId, reviewData);

      setMovie(prevMovie => {
        if (!prevMovie) return createDefaultMovie();
        const otherReviews = prevMovie.reviews.filter(
          r => r.id !== newReview.id,
        );
        return {...prevMovie, reviews: [...otherReviews, newReview]};
      });
    } catch (err) {
      if (!isAuthenticated) {
        setSubmitError(
          "Sie müssen angemeldet sein, um eine Bewertung abzugeben.",
        );
        console.error(err);
      } else {
        setSubmitError(
          "Bewertung konnte nicht übermittelt werden. Bitte versuchen Sie es erneut.",
        );
      }
    }
  };

  /**
   * Handles deleting a review by its ID.
   */
  const handleDeleteReview = async (reviewId: number) => {
    if (
      !window.confirm(
        "Sind Sie sicher, dass Sie Ihre Bewertung löschen möchten?",
      )
    ) {
      return;
    }
    try {
      setDeleteError(null);
      setSubmitError(null);
      await deleteReview(reviewId);
      setMovie(prevMovie => {
        if (!prevMovie) return createDefaultMovie();
        const updatedReviews = prevMovie.reviews.filter(
          review => review.id !== reviewId,
        );
        return {...prevMovie, reviews: updatedReviews};
      });
    } catch (err) {
      setDeleteError(
        "Ihre Bewertung konnte nicht gelöscht werden. Bitte versuchen Sie es erneut.",
      );
      console.error(err);
    }
  };

  /**
   * Handles starting edit mode for a review.
   */
  const handleEditReview = (review: Review) => {
    setEditingReview(review);
    setIsEditing(true);
    setSubmitError(null);
    setDeleteError(null);
  };

  /**
   * Handles updating an existing review.
   */
  const handleUpdateReview = async (reviewData: NewReviewData) => {
    if (!editingReview) {
      setSubmitError("No review selected for editing.");
      return;
    }

    try {
      setSubmitError(null);
      setDeleteError(null);
      const updatedReview = await updateReview(editingReview.id, reviewData);

      setMovie(prevMovie => {
        if (!prevMovie) return createDefaultMovie();
        const updatedReviews = prevMovie.reviews.map(review =>
          review.id === updatedReview.id ? updatedReview : review,
        );
        return {...prevMovie, reviews: updatedReviews};
      });

      setIsEditing(false);
      setEditingReview(null);
    } catch (err) {
      setSubmitError("Failed to update review. Please try again.");
      console.error(err);
    }
  };

  /**
   * Cancels edit mode.
   */
  const handleCancelEdit = () => {
    setIsEditing(false);
    setEditingReview(null);
    setSubmitError(null);
  };

  const siteReviews = movie?.reviews.filter(r => r.username) || [];
  const siteAverageRating =
    siteReviews.reduce((acc, r) => acc + r.rating, 0) /
    (siteReviews.length || 1);

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center text-xl">
        Loading movie details...
      </div>
    );
  }

  if (error) {
    return (
      <div className="container mx-auto px-4 py-8">
        <Alert variant="destructive">
          <Terminal className="h-4 w-4" />
          <AlertTitle>Error Loading Movie</AlertTitle>
          <AlertDescription>{error}</AlertDescription>
        </Alert>
      </div>
    );
  }

  if (!movie) {
    return (
      <div className="flex min-h-screen items-center justify-center text-muted-foreground text-xl">
        Movie not found.
      </div>
    );
  }
  const otherReviews = movie.reviews.filter(
    r => r.username !== loggedInUsername,
  );

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="mb-8 flex flex-col gap-8 md:flex-row">
        <img
          src={`https://image.tmdb.org/t/p/w500${movie.posterPath}`}
          alt={movie.title}
          className="h-auto w-full rounded-lg border object-cover shadow-md md:w-1/3 lg:w-1/4"
          onError={e => {
            e.currentTarget.style.display = "none";
          }}
        />
        <div className="flex-1">
          <h1 className="mb-3 font-bold text-3xl md:text-4xl">{movie.title}</h1>
          <p className="mb-2 text-lg text-muted-foreground">
            <strong>Release Date:</strong> {movie.releaseDate}
          </p>
          {movie.genres && movie.genres.length > 0 && (
            <div className="mb-4 flex flex-wrap gap-2">
              {movie.genres.map(genre => (
                <Link
                  to={`/genres?genre=${genre.id}&type=movie`}
                  key={genre.id}
                >
                  <Badge variant="outline">{genre.name}</Badge>
                </Link>
              ))}
            </div>
          )}
          <div className="mb-4 text-lg text-muted-foreground">
            <strong>Ratings:</strong>
            <div className="mt-1 ml-4">
              <p>TMDB: {movie.voteAverage.toFixed(1)} / 10</p>
              {siteReviews.length > 0 && (
                <p>
                  MovieCritic: {siteAverageRating.toFixed(1)} / 10 (
                  {siteReviews.length} review
                  {siteReviews.length !== 1 ? "s" : ""})
                </p>
              )}
            </div>
          </div>
          <p className="mb-4 text-base leading-relaxed">{movie.overview}</p>

          {isAuthenticated && (
            <ActionButtons
              isFavorite={isFavoriteOptimistic}
              isWatched={isWatchedOptimistic}
              onToggleFavorite={handleToggleFavorite}
              onToggleWatched={handleToggleWatched}
              loading={actionsLoading}
            />
          )}
        </div>
      </div>
      {credits.filter(person => person.profilePath).length > 0 && (
        <div className="overflow-x-auto">
          <h2 className="mb-3 font-semibold text-2xl">Cast</h2>
          <div className="scrollbar-thin scrollbar-thumb-gray-400 flex gap-4 overflow-x-scroll pb-2">
            {credits
              .filter(
                person => person.profilePath && person.profilePath !== "null",
              )
              .map(person => (
                <div key={person.id} className="w-40 flex-shrink-0">
                  <PersonCard person={person} />
                </div>
              ))}
          </div>
        </div>
      )}

      <div className="mt-12 border-t pt-8">
        <h2 className="mb-6 font-semibold text-2xl">Reviews</h2>

        {userReview && !isEditing && (
          <div className="mb-8 rounded-lg border bg-card p-4 shadow">
            <h3 className="mb-4 font-semibold text-xl">Your Review</h3>
            {deleteError && (
              <Alert variant="destructive" className="mb-4">
                <Terminal className="h-4 w-4" />
                <AlertTitle>Error Deleting Review</AlertTitle>
                <AlertDescription>{deleteError}</AlertDescription>
              </Alert>
            )}
            <div className="mb-4 border-border border-b pb-4">
              <p className="mb-1 font-semibold text-lg">
                {userReview.username}{" "}
                <span className="font-normal text-muted-foreground">
                  rated it:
                </span>
                {userReview.rating}/10
              </p>
              <p className="mb-1 text-foreground">{userReview.comment}</p>
              <p className="text-muted-foreground text-sm">
                Reviewed on:{" "}
                {new Date(userReview.createdAt).toLocaleDateString()}
                {userReview.updatedAt &&
                  userReview.updatedAt !== userReview.createdAt && (
                    <span>
                      {" "}
                      • Updated:{" "}
                      {new Date(userReview.updatedAt).toLocaleDateString()}
                    </span>
                  )}
              </p>
            </div>
            <div className="flex gap-2">
              <Button
                variant="outline"
                size="sm"
                onClick={() => handleEditReview(userReview)}
              >
                Edit
              </Button>
              <Button
                variant="destructive"
                size="sm"
                onClick={() => handleDeleteReview(userReview.id)}
              >
                Delete
              </Button>
            </div>
          </div>
        )}

        {isEditing && editingReview && (
          <div className="mb-8 rounded-lg border bg-card p-4 shadow">
            <h3 className="mb-4 font-semibold text-xl">Edit Your Review</h3>
            <EditReviewForm
              initialReview={editingReview}
              onSubmit={handleUpdateReview}
              onCancel={handleCancelEdit}
              submitError={submitError}
              loggedInUsername={loggedInUsername}
            />
          </div>
        )}

        {!userReview && !isEditing && isAuthenticated ? (
          <>
            <h3 className="mt-8 mb-4 font-semibold text-xl">Add Your Review</h3>
            <ReviewForm
              onSubmit={handleReviewSubmit}
              submitError={submitError}
              loggedInUsername={loggedInUsername}
            />
          </>
        ) : !userReview && !isAuthenticated ? (
          <div className="mt-8 rounded-lg border bg-muted/50 p-4">
            <h3 className="mb-2 font-semibold text-xl">
              Want to add a review?
            </h3>
            <p className="mb-4 text-muted-foreground">
              You need to be logged in to submit a review for this movie.
            </p>
            <div className="flex gap-2">
              <Link to="/login">
                <Button variant="outline" size="sm">
                  Login
                </Button>
              </Link>
              <Link to="/register">
                <Button variant="outline" size="sm">
                  Register
                </Button>
              </Link>
            </div>
          </div>
        ) : null}

        {otherReviews.length > 0 && (
          <div className="mt-8 border-t pt-8">
            <h3 className="mb-4 font-semibold text-xl">Other Reviews</h3>
            <ReviewList reviews={otherReviews} />
          </div>
        )}

        {tmdbReviews.length > 0 && (
          <div className="mt-12 border-t pt-8">
            <h3 className="mb-4 font-semibold text-xl">TMDB Reviews</h3>
            <div className="grid gap-6">
              {tmdbReviews.map(review => (
                <div
                  key={review.id}
                  className="rounded-lg border bg-muted/20 p-4 shadow"
                >
                  {review.author_details ? (
                    <div className="mb-4 flex items-center gap-4">
                      {review.author_details.avatar_path ? (
                        <img
                          src={`https://image.tmdb.org/t/p/w45${review.author_details.avatar_path}`}
                          alt={review.author_details.username}
                          className="h-10 w-10 rounded-full border"
                          onError={e => {
                            e.currentTarget.style.display = "none";
                          }}
                        />
                      ) : (
                        <div className="flex h-10 w-10 items-center justify-center rounded-full bg-gray-300 font-bold text-sm text-white">
                          {review.author_details.username
                            ?.charAt(0)
                            .toUpperCase()}
                        </div>
                      )}
                      <div>
                        <p className="font-semibold text-sm">
                          {review.author_details.username}
                        </p>
                        {review.author_details.rating !== null &&
                          review.author_details.rating !== undefined && (
                            <p className="text-muted-foreground text-sm">
                              Rating: {review.author_details.rating}/10
                            </p>
                          )}
                      </div>
                    </div>
                  ) : null}

                  <p className="mb-2">{review.content}</p>
                  <p className="text-muted-foreground text-sm">
                    Reviewed on:{" "}
                    {new Date(review.created_at).toLocaleDateString()}
                  </p>
                  <a
                    href={review.url}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="mt-1 inline-block text-blue-600 text-sm underline"
                  >
                    View on TMDB
                  </a>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default MovieDetailPage;
