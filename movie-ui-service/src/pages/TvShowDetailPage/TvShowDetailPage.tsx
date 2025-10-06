/**
 * TvShowDetailPage.tsx
 * Detailed view page for individual TV show information, reviews, and user interactions.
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
import {getPersonTvCredits} from "@/services/PersonService.ts";
import {
  addReview,
  addTvShowToUserFavoriteList,
  addTvShowToUserWatchedList,
  checkIfFavoriteListContainsTvShow,
  checkIfWatchedListContainsTvShow,
  deleteReview,
  getTvShowDetailsWithReviews,
  removeTvShowFromUserFavoriteList,
  removeTvShowFromUserWatchedList,
  updateReview,
} from "@/services/TvShowService.ts";
import {createDefaultTvShow, NewReviewData, Person, Review, TmdbReview, TvShow,} from "@/types";
import {Terminal} from "lucide-react";
import type {FC} from "react";
import {useEffect, useState} from "react";
import {Link, useParams} from "react-router-dom";
import {Alert, AlertDescription, AlertTitle} from "../../components/ui/alert";
import {useAuth} from "../../context/AuthContext";

/**
 * Props for the TvShowDetailPage component.
 */
interface TvShowDetailPageProps {
    loggedInUsername: string;
}

/**
 * TvShowDetailPage.tsx
 * Detailed view page for individual TV show information, reviews, and user interactions.
 * @author Jonas Lanz
 */
const TvShowDetailPage: FC<TvShowDetailPageProps> = ({loggedInUsername}) => {
    const {tvShowId} = useParams<{ tvShowId: string }>();
    const {isAuthenticated} = useAuth();
    const [tvShow, setTvShow] = useState<TvShow>(createDefaultTvShow());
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

    const userReview = tvShow?.reviews.find(
        review => review.username === loggedInUsername,
    );

    const otherReviews =
        tvShow?.reviews.filter(review => review.username !== loggedInUsername) ||
        [];

    useEffect(() => {
        /**
         * Fetches tvShow details and reviews when the component mounts or tvShowId changes.
         */
        const fetchDetails = async () => {
            if (!tvShowId) {
                setError("TvShow ID is missing from the URL.");
                setLoading(false);
                return;
            }

            try {
                setLoading(true);
                setError(null);
                const tvShowWithReviews = await getTvShowDetailsWithReviews(
                    tvShowId,
                    1,
                );
                setTvShow(tvShowWithReviews.tvShow);
                setTmdbReviews(tvShowWithReviews.tmdbReviews);
                await fetchStatus(tvShowWithReviews.tvShow.tmdbId);
                await fetchCredits(tvShowWithReviews.tvShow.tmdbId);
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
            const fav = await checkIfFavoriteListContainsTvShow(
                tmdbId,
                loggedInUsername,
            );
            const watched = await checkIfWatchedListContainsTvShow(
                tmdbId,
                loggedInUsername,
            );
            setIsFavorite(fav);
            setIsWatched(watched);
        }

        async function fetchCredits(tmdbId: number) {
            const credits = await getPersonTvCredits(tmdbId);
            setCredits(credits);
        }

        fetchDetails();
    }, [tvShowId]);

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
                await removeTvShowFromUserFavoriteList(tvShow.tmdbId, loggedInUsername);
            } else {
                await addTvShowToUserFavoriteList(tvShow.tmdbId, loggedInUsername);
            }
            setIsFavorite(!isFavorite);
        },
        onToggleWatched: async () => {
            if (isWatched) {
                await removeTvShowFromUserWatchedList(tvShow.tmdbId, loggedInUsername);
            } else {
                await addTvShowToUserWatchedList(tvShow.tmdbId, loggedInUsername);
            }
            setIsWatched(!isWatched);
        },
        itemTitle: tvShow.name,
    });

    /**
     * Handles submitting a new review for the tvShow.
     */
    const handleReviewSubmit = async (reviewData: NewReviewData) => {
        if (!tvShowId) {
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
            const newReview = await addReview(tvShowId, reviewData);

            setTvShow(prevTvShow => {
                if (!prevTvShow) return createDefaultTvShow();
                const otherReviews = prevTvShow.reviews.filter(
                    r => r.id !== newReview.id,
                );
                return {...prevTvShow, reviews: [...otherReviews, newReview]};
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
            setTvShow(prevTvShow => {
                if (!prevTvShow) return createDefaultTvShow();
                const updatedReviews = prevTvShow.reviews.filter(
                    review => review.id !== reviewId,
                );
                return {...prevTvShow, reviews: updatedReviews};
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

            setTvShow(prevTvShow => {
                if (!prevTvShow) return createDefaultTvShow();
                const updatedReviews = prevTvShow.reviews.map(review =>
                    review.id === updatedReview.id ? updatedReview : review,
                );
                return {...prevTvShow, reviews: updatedReviews};
            });

            setIsEditing(false);
            setEditingReview(null);
        } catch (err) {
            setSubmitError("Failed to update review. Please try again.");
            console.error(err);
        }
    };

    const handleCancelEdit = () => {
        setIsEditing(false);
        setEditingReview(null);
        setSubmitError(null);
    };

    if (loading) {
        return (
            <div className="flex min-h-screen items-center justify-center">
                <p className="text-xl">Lade...</p>
            </div>
        );
    }

    if (error) {
        return (
            <div className="flex min-h-screen items-center justify-center">
                <p className="text-red-500 text-xl">{error}</p>
            </div>
        );
    }

    if (!tvShow) {
        return (
            <div className="flex min-h-screen items-center justify-center">
                <p>Serie nicht gefunden.</p>
            </div>
        );
    }

    return (
        <div className="p-4 sm:p-6 md:p-8">
            <div className="mx-auto max-w-6xl">
                <div className="grid gap-8 md:grid-cols-3">
                    <div className="md:col-span-1">
                        <img
                            src={`https://image.tmdb.org/t/p/w500${tvShow.posterPath}`}
                            alt={tvShow.name}
                            className="w-full rounded-lg object-cover"
                        />
                    </div>
                    <div className="md:col-span-2">
                        <div className="flex-1">
                            <h1 className="mb-3 font-bold text-3xl md:text-4xl">
                                {tvShow.name}
                            </h1>
                            <p className="mb-2 text-lg text-muted-foreground">
                                <strong>Release Date:</strong> {tvShow.firstAirDate}
                            </p>
                            {tvShow.genres && tvShow.genres.length > 0 && (
                                <div className="mb-4 flex flex-wrap gap-2">
                                    {tvShow.genres.map(genre => (
                                        <Link
                                            to={`/genres?genre=${genre.id}&type=tv`}
                                            key={genre.id}
                                        >
                                            <Badge variant="outline">{genre.name}</Badge>
                                        </Link>
                                    ))}
                                </div>
                            )}
                            <div className="mb-4 text-lg text-muted-foreground">
                                <strong>Ratings:</strong>
                                <div className="mt-1 ml-4">{/* Ratings content */}</div>
                            </div>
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
                        <p className="mt-6">{tvShow.overview}</p>
                    </div>
                </div>

                <div className="mt-12">
                    <h2 className="mb-4 font-bold text-3xl">Besetzung</h2>
                    <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
                        {credits
                            .filter(person => person.profilePath)
                            .map(person => (
                                <PersonCard person={person} key={person.id}/>
                            ))}
                    </div>
                </div>

                <div className="mt-12 border-t pt-8">
                    <h2 className="mb-6 font-semibold text-2xl">Reviews</h2>

                    {userReview && !isEditing && (
                        <div className="mb-8 rounded-lg border bg-card p-4 shadow">
                            <h3 className="mb-4 font-semibold text-xl">Your Review</h3>
                            {deleteError && (
                                <Alert variant="destructive" className="mb-4">
                                    <Terminal className="h-4 w-4"/>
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
                                <button
                                    className="rounded bg-gray-200 px-3 py-1 text-sm"
                                    onClick={() => handleEditReview(userReview)}
                                >
                                    Edit
                                </button>
                                <button
                                    className="rounded bg-red-500 px-3 py-1 text-sm text-white"
                                    onClick={() => handleDeleteReview(userReview.id)}
                                >
                                    Delete
                                </button>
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

                    {!userReview && !isEditing && isAuthenticated && (
                        <>
                            <h3 className="mt-8 mb-4 font-semibold text-xl">
                                Add Your Review
                            </h3>
                            <ReviewForm
                                onSubmit={handleReviewSubmit}
                                submitError={submitError}
                                loggedInUsername={loggedInUsername}
                            />
                        </>
                    )}

                    {!userReview && !isAuthenticated && (
                        <div className="mt-8 rounded-lg border bg-muted/50 p-4">
                            <h3 className="mb-2 font-semibold text-xl">
                                Want to add a review?
                            </h3>
                            <p className="mb-4 text-muted-foreground">
                                You need to be logged in to submit a review for this TV show.
                            </p>
                        </div>
                    )}

                    {otherReviews.length > 0 && (
                        <div className="mt-8 border-t pt-8">
                            <h3 className="mb-4 font-semibold text-xl">Other Reviews</h3>
                            <ReviewList reviews={otherReviews}/>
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
                                                    <div
                                                        className="flex h-10 w-10 items-center justify-center rounded-full bg-gray-300 font-bold text-sm text-white">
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
        </div>
    );
};
export default TvShowDetailPage;
