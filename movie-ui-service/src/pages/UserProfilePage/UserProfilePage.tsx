/**
 * UserProfilePage.tsx
 * User profile page displaying user statistics, favorites, and watched content.
 * @author Maximilian Stricker
 */
import {
  ErrorDisplay,
  UserProfileSkeleton,
  MediaCardSkeleton,
} from "@/components/ui";
import {Button} from "@/components/ui/button";
import {getUserProfile} from "@/services/UserService";
import {useRecommendations} from "@/hooks/useRecommendations";
import MovieCard from "@/components/media/MovieCard/MovieCard";
import TvShowCard from "@/components/media/TvShowCard/TvShowCard";
import type {UserProfile} from "@/types";
import {
  Award,
  Calendar,
  ChevronDown,
  ChevronUp,
  Eye,
  Heart,
  Star,
  Sparkles,
} from "lucide-react";
import React, {useState, useEffect} from "react";
import {Link, useParams, useSearchParams} from "react-router-dom";

const UserProfilePage: React.FC = () => {
  const {username} = useParams<{username: string}>();
  const [searchParams, setSearchParams] = useSearchParams();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const recommendations = useRecommendations(profile);

  // State for controlling expanded sections
  const [expandedSections, setExpandedSections] = useState({
    favoriteMovies: false,
    favoriteTvShows: false,
    watchedMovies: false,
    watchedTvShows: false,
  });

  // Get tab from URL search params, default to "overview"
  const activeTab = (searchParams.get("tab") || "overview") as
    | "overview"
    | "reviews"
    | "favorites"
    | "watched"
    | "recommendations";

  // Function to change tab and update URL
  const setActiveTab = (
    tab: "overview" | "reviews" | "favorites" | "watched" | "recommendations",
  ) => {
    const newSearchParams = new URLSearchParams(searchParams);
    if (tab === "overview") {
      newSearchParams.delete("tab"); // Remove tab param for default overview
    } else {
      newSearchParams.set("tab", tab);
    }
    setSearchParams(newSearchParams);
  };

  useEffect(() => {
    const fetchProfile = async () => {
      if (!username) {
        setError("Username is required");
        setLoading(false);
        return;
      }

      try {
        const profileData = await getUserProfile(username);
        console.log("Profile data received:", profileData);
        setProfile(profileData);
        setError(null); // Clear any previous errors
      } catch (err) {
        console.error("Error fetching profile:", err);
        setError("Failed to load user profile");
        setProfile(null);
      } finally {
        setLoading(false);
      }
    };

    fetchProfile();
  }, [username]);

  // Debug log
  console.log("Current profile state:", profile);

  if (loading) {
    return <UserProfileSkeleton />;
  }

  if (error) {
    return (
      <ErrorDisplay
        error={error}
        title="Failed to load user profile"
        onRetry={() => {
          setLoading(true);
          setError(null);
          // Retry logic will be handled by useEffect
          if (username) {
            getUserProfile(username)
              .then(profileData => {
                setProfile(profileData);
                setError(null);
              })
              .catch(err => {
                console.error("Error fetching profile:", err);
                setError("Failed to load user profile");
                setProfile(null);
              })
              .finally(() => setLoading(false));
          }
        }}
      />
    );
  }

  if (!profile) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="text-center">
          <h1 className="mb-4 font-bold text-2xl text-yellow-600">
            Profile Not Found
          </h1>
          <p className="text-muted-foreground">No profile data available</p>
        </div>
      </div>
    );
  }

  // At this point, we know profile exists and has data
  return (
    <div className="container mx-auto px-4 py-8">
      {/* Profile Header */}
      <div className="mb-8 rounded-lg bg-card p-6 shadow-lg">
        <div className="flex items-center gap-6">
          <div className="flex h-20 w-20 items-center justify-center rounded-full bg-primary">
            <span className="font-bold text-2xl text-white">
              {profile.username?.charAt(0).toUpperCase() || "U"}
            </span>
          </div>
          <div>
            <h1 className="font-bold text-3xl">{profile.username}</h1>
            {profile.joinDate && (
              <p className="mt-2 flex items-center gap-2 text-muted-foreground">
                <Calendar className="h-4 w-4" />
                Member since {new Date(profile.joinDate).toLocaleDateString()}
              </p>
            )}
          </div>
        </div>
      </div>

      {/* Statistics Grid */}
      <div className="mb-8 grid grid-cols-2 gap-4 md:grid-cols-4">
        <div className="rounded-lg bg-card p-4 text-center">
          <div className="font-bold text-2xl text-blue-600">
            {(profile.totalMovieReviews || 0) +
              (profile.totalTvShowReviews || 0)}
          </div>
          <div className="text-muted-foreground text-sm">Total Reviews</div>
        </div>
        <div className="rounded-lg bg-card p-4 text-center">
          <div className="font-bold text-2xl text-red-600">
            {(profile.totalFavoriteMovies || 0) +
              (profile.totalFavoriteTvShows || 0)}
          </div>
          <div className="text-muted-foreground text-sm">Favorites</div>
        </div>
        <div className="rounded-lg bg-card p-4 text-center">
          <div className="font-bold text-2xl text-green-600">
            {(profile.totalWatchedMovies || 0) +
              (profile.totalWatchedTvShows || 0)}
          </div>
          <div className="text-muted-foreground text-sm">Watched</div>
        </div>
        <div className="rounded-lg bg-card p-4 text-center">
          <div className="font-bold text-2xl text-yellow-600">
            {profile.averageMovieRating
              ? (
                  (profile.averageMovieRating *
                    (profile.totalMovieReviews || 0) +
                    (profile.averageTvShowRating || 0) *
                      (profile.totalTvShowReviews || 0)) /
                  ((profile.totalMovieReviews || 0) +
                    (profile.totalTvShowReviews || 0))
                ).toFixed(1)
              : "N/A"}
          </div>
          <div className="text-muted-foreground text-sm">Avg Rating</div>
        </div>
      </div>

      {/* Tab Navigation */}
      <div className="mb-6 border-b">
        <div className="flex gap-8">
          {[
            {key: "overview", label: "Overview", icon: Award},
            {key: "reviews", label: "Reviews", icon: Star},
            {key: "favorites", label: "Favorites", icon: Heart},
            {key: "watched", label: "Watched", icon: Eye},
            {key: "recommendations", label: "Recommendations", icon: Sparkles},
          ].map(({key, label, icon: Icon}) => (
            <button
              key={key}
              onClick={() => setActiveTab(key as any)}
              className={`flex items-center gap-2 border-b-2 px-4 py-2 transition-colors ${
                activeTab === key
                  ? "border-primary text-primary"
                  : "border-transparent text-muted-foreground hover:text-foreground"
              }`}
            >
              <Icon className="h-4 w-4" />
              {label}
            </button>
          ))}
        </div>
      </div>

      {/* Tab Content */}
      {activeTab === "overview" && (
        <div className="space-y-6">
          <div className="rounded-lg bg-card p-6">
            <h2 className="mb-4 flex items-center gap-2 font-semibold text-xl">
              <Star className="h-5 w-5" />
              Recent Reviews
            </h2>
            {profile.recentReviews && profile.recentReviews.length > 0 ? (
              <div className="space-y-4">
                {profile.recentReviews.slice(0, 5).map(review => (
                  <div
                    key={`${review.contentType}-${review.reviewId}`}
                    className="rounded-lg border p-4"
                  >
                    <div className="flex gap-4">
                      {review.contentPosterPath && (
                        <img
                          src={`https://image.tmdb.org/t/p/w92${review.contentPosterPath}`}
                          alt={review.contentTitle}
                          className="h-24 w-16 rounded object-cover"
                        />
                      )}
                      <div className="flex-1">
                        <div className="mb-2 flex items-start justify-between">
                          <Link
                            to={`/${review.contentType}/${review.contentId}`}
                            className="font-semibold hover:text-primary"
                          >
                            {review.contentTitle}
                          </Link>
                          <div className="flex items-center gap-1">
                            <Star className="h-4 w-4 fill-yellow-400 text-yellow-400" />
                            <span>{review.rating}/10</span>
                          </div>
                        </div>
                        <p className="mb-2 text-muted-foreground text-sm">
                          {review.comment}
                        </p>
                        <p className="text-muted-foreground text-xs">
                          {new Date(review.createdAt).toLocaleDateString()}
                        </p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-muted-foreground">No reviews yet.</p>
            )}
          </div>
        </div>
      )}

      {activeTab === "reviews" && (
        <div className="rounded-lg bg-card p-6">
          <h2 className="mb-4 font-semibold text-xl">All Reviews</h2>
          {profile.recentReviews && profile.recentReviews.length > 0 ? (
            <div className="space-y-4">
              {profile.recentReviews.map(review => (
                <div
                  key={`${review.contentType}-${review.reviewId}`}
                  className="rounded-lg border p-4"
                >
                  <div className="flex gap-4">
                    {review.contentPosterPath && (
                      <img
                        src={`https://image.tmdb.org/t/p/w92${review.contentPosterPath}`}
                        alt={review.contentTitle}
                        className="h-24 w-16 rounded object-cover"
                      />
                    )}
                    <div className="flex-1">
                      <div className="mb-2 flex items-start justify-between">
                        <Link
                          to={`/${review.contentType}/${review.contentId}`}
                          className="font-semibold hover:text-primary"
                        >
                          {review.contentTitle}
                        </Link>
                        <div className="flex items-center gap-1">
                          <Star className="h-4 w-4 fill-yellow-400 text-yellow-400" />
                          <span>{review.rating}/10</span>
                        </div>
                      </div>
                      <p className="mb-2 text-muted-foreground text-sm">
                        {review.comment}
                      </p>
                      <p className="text-muted-foreground text-xs">
                        Reviewed on{" "}
                        {new Date(review.createdAt).toLocaleDateString()}
                        {review.updatedAt &&
                          review.updatedAt !== review.createdAt && (
                            <span>
                              {" "}
                              • Updated on{" "}
                              {new Date(review.updatedAt).toLocaleDateString()}
                            </span>
                          )}
                      </p>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <p className="text-muted-foreground">No reviews yet.</p>
          )}
        </div>
      )}

      {activeTab === "favorites" && (
        <div className="space-y-6">
          {(() => {
            const favoriteMovies = (profile.favoriteMovies || [])
              .map(favMovie => ({
                ...favMovie.movie,
                type: "movie" as const,
                favoritedAt: favMovie.favoritedAt,
              }))
              .sort(
                (a, b) =>
                  new Date(b.favoritedAt).getTime() -
                  new Date(a.favoritedAt).getTime(),
              );

            const favoriteTvShows = (profile.favoriteTvShows || [])
              .map(favTvShow => ({
                ...favTvShow.tvShow,
                type: "tv" as const,
                favoritedAt: favTvShow.favoritedAt,
              }))
              .sort(
                (a, b) =>
                  new Date(b.favoritedAt).getTime() -
                  new Date(a.favoritedAt).getTime(),
              );

            if (favoriteMovies.length === 0 && favoriteTvShows.length === 0) {
              return (
                <div className="rounded-lg bg-card p-6 text-center text-muted-foreground">
                  <Heart className="mx-auto mb-2 h-10 w-10" />
                  <p className="mb-4 text-lg">No favorites yet.</p>
                  <Link to="/search">
                    <Button variant="outline">Find Movies & TV Shows</Button>
                  </Link>
                </div>
              );
            }

            const moviesToShow = expandedSections.favoriteMovies
              ? favoriteMovies
              : favoriteMovies.slice(0, 6);
            const tvShowsToShow = expandedSections.favoriteTvShows
              ? favoriteTvShows
              : favoriteTvShows.slice(0, 6);

            return (
              <>
                {favoriteMovies.length > 0 && (
                  <div className="rounded-lg bg-card p-6">
                    <div className="mb-4 flex items-center justify-between">
                      <h2 className="font-semibold text-xl">
                        Favorite Movies ({favoriteMovies.length})
                      </h2>
                      {favoriteMovies.length > 6 && (
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() =>
                            setExpandedSections(prev => ({
                              ...prev,
                              favoriteMovies: !prev.favoriteMovies,
                            }))
                          }
                          className="flex items-center gap-2"
                        >
                          {expandedSections.favoriteMovies ? (
                            <>
                              Show Less <ChevronUp className="h-4 w-4" />
                            </>
                          ) : (
                            <>
                              Show All ({favoriteMovies.length}){" "}
                              <ChevronDown className="h-4 w-4" />
                            </>
                          )}
                        </Button>
                      )}
                    </div>
                    <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
                      {moviesToShow.map(item => (
                        <Link
                          key={`fav-movie-${item.tmdbId}`}
                          to={`/movie/${item.tmdbId}`}
                          className="group"
                        >
                          <img
                            src={`https://image.tmdb.org/t/p/w200${item.posterPath}`}
                            alt={item.title}
                            className="w-full rounded-lg shadow-md transition-shadow group-hover:shadow-lg"
                          />
                          <p className="mt-2 truncate text-center text-sm">
                            {item.title}
                          </p>
                          <p className="text-center text-muted-foreground text-xs">
                            Favorited:{" "}
                            {new Date(item.favoritedAt).toLocaleDateString()}
                          </p>
                        </Link>
                      ))}
                    </div>
                  </div>
                )}

                {favoriteTvShows.length > 0 && (
                  <div className="rounded-lg bg-card p-6">
                    <div className="mb-4 flex items-center justify-between">
                      <h2 className="font-semibold text-xl">
                        Favorite TV Shows ({favoriteTvShows.length})
                      </h2>
                      {favoriteTvShows.length > 6 && (
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() =>
                            setExpandedSections(prev => ({
                              ...prev,
                              favoriteTvShows: !prev.favoriteTvShows,
                            }))
                          }
                          className="flex items-center gap-2"
                        >
                          {expandedSections.favoriteTvShows ? (
                            <>
                              Show Less <ChevronUp className="h-4 w-4" />
                            </>
                          ) : (
                            <>
                              Show All ({favoriteTvShows.length}){" "}
                              <ChevronDown className="h-4 w-4" />
                            </>
                          )}
                        </Button>
                      )}
                    </div>
                    <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
                      {tvShowsToShow.map(item => (
                        <Link
                          key={`fav-tv-${item.tmdbId}`}
                          to={`/tv/${item.tmdbId}`}
                          className="group"
                        >
                          <img
                            src={`https://image.tmdb.org/t/p/w200${item.posterPath}`}
                            alt={item.name}
                            className="w-full rounded-lg shadow-md transition-shadow group-hover:shadow-lg"
                          />
                          <p className="mt-2 truncate text-center text-sm">
                            {item.name}
                          </p>
                          <p className="text-center text-muted-foreground text-xs">
                            Favorited:{" "}
                            {new Date(item.favoritedAt).toLocaleDateString()}
                          </p>
                        </Link>
                      ))}
                    </div>
                  </div>
                )}
              </>
            );
          })()}
        </div>
      )}

      {activeTab === "watched" && (
        <div className="space-y-6">
          {(() => {
            const watchedMovies = (profile.watchedMovies || [])
              .map(watchedMovie => ({
                ...watchedMovie.movie,
                type: "movie" as const,
                watchedAt: watchedMovie.watchedAt,
              }))
              .sort(
                (a, b) =>
                  new Date(b.watchedAt).getTime() -
                  new Date(a.watchedAt).getTime(),
              );

            const watchedTvShows = (profile.watchedTvShows || [])
              .map(watchedTvShow => ({
                ...watchedTvShow.tvShow,
                type: "tv" as const,
                watchedAt: watchedTvShow.watchedAt,
              }))
              .sort(
                (a, b) =>
                  new Date(b.watchedAt).getTime() -
                  new Date(a.watchedAt).getTime(),
              );

            if (watchedMovies.length === 0 && watchedTvShows.length === 0) {
              return (
                <div className="rounded-lg bg-card p-6 text-center text-muted-foreground">
                  <Eye className="mx-auto mb-2 h-10 w-10" />
                  <p className="mb-4 text-lg">No watched items yet.</p>
                  <Link to="/search">
                    <Button variant="outline">Find Movies & TV Shows</Button>
                  </Link>
                </div>
              );
            }

            const moviesToShow = expandedSections.watchedMovies
              ? watchedMovies
              : watchedMovies.slice(0, 6);
            const tvShowsToShow = expandedSections.watchedTvShows
              ? watchedTvShows
              : watchedTvShows.slice(0, 6);

            return (
              <>
                {watchedMovies.length > 0 && (
                  <div className="rounded-lg bg-card p-6">
                    <div className="mb-4 flex items-center justify-between">
                      <h2 className="font-semibold text-xl">
                        Watched Movies ({watchedMovies.length})
                      </h2>
                      {watchedMovies.length > 6 && (
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() =>
                            setExpandedSections(prev => ({
                              ...prev,
                              watchedMovies: !prev.watchedMovies,
                            }))
                          }
                          className="flex items-center gap-2"
                        >
                          {expandedSections.watchedMovies ? (
                            <>
                              Show Less <ChevronUp className="h-4 w-4" />
                            </>
                          ) : (
                            <>
                              Show All ({watchedMovies.length}){" "}
                              <ChevronDown className="h-4 w-4" />
                            </>
                          )}
                        </Button>
                      )}
                    </div>
                    <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
                      {moviesToShow.map(item => (
                        <Link
                          key={`watched-movie-${item.tmdbId}`}
                          to={`/movie/${item.tmdbId}`}
                          className="group"
                        >
                          <img
                            src={`https://image.tmdb.org/t/p/w200${item.posterPath}`}
                            alt={item.title}
                            className="w-full rounded-lg shadow-md transition-shadow group-hover:shadow-lg"
                          />
                          <p className="mt-2 truncate text-center text-sm">
                            {item.title}
                          </p>
                          <p className="text-center text-muted-foreground text-xs">
                            Watched:{" "}
                            {new Date(item.watchedAt).toLocaleDateString()}
                          </p>
                        </Link>
                      ))}
                    </div>
                  </div>
                )}

                {watchedTvShows.length > 0 && (
                  <div className="rounded-lg bg-card p-6">
                    <div className="mb-4 flex items-center justify-between">
                      <h2 className="font-semibold text-xl">
                        Watched TV Shows ({watchedTvShows.length})
                      </h2>
                      {watchedTvShows.length > 6 && (
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() =>
                            setExpandedSections(prev => ({
                              ...prev,
                              watchedTvShows: !prev.watchedTvShows,
                            }))
                          }
                          className="flex items-center gap-2"
                        >
                          {expandedSections.watchedTvShows ? (
                            <>
                              Show Less <ChevronUp className="h-4 w-4" />
                            </>
                          ) : (
                            <>
                              Show All ({watchedTvShows.length}){" "}
                              <ChevronDown className="h-4 w-4" />
                            </>
                          )}
                        </Button>
                      )}
                    </div>
                    <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
                      {tvShowsToShow.map(item => (
                        <Link
                          key={`watched-tv-${item.tmdbId}`}
                          to={`/tv/${item.tmdbId}`}
                          className="group"
                        >
                          <img
                            src={`https://image.tmdb.org/t/p/w200${item.posterPath}`}
                            alt={item.name}
                            className="w-full rounded-lg shadow-md transition-shadow group-hover:shadow-lg"
                          />
                          <p className="mt-2 truncate text-center text-sm">
                            {item.name}
                          </p>
                          <p className="text-center text-muted-foreground text-xs">
                            Watched:{" "}
                            {new Date(item.watchedAt).toLocaleDateString()}
                          </p>
                        </Link>
                      ))}
                    </div>
                  </div>
                )}
              </>
            );
          })()}
        </div>
      )}

      {activeTab === "recommendations" && (
        <div className="space-y-6">
          {recommendations.loading ? (
            <div className="rounded-lg bg-card p-6">
              <h2 className="mb-4 font-semibold text-xl">
                Recommendations for You
              </h2>
              <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
                {Array.from({length: 12}, (_, index) => (
                  <MediaCardSkeleton key={index} />
                ))}
              </div>
            </div>
          ) : recommendations.error ? (
            <div className="rounded-lg bg-card p-6 text-center text-muted-foreground">
              <Sparkles className="mx-auto mb-2 h-10 w-10" />
              <p className="mb-4 text-lg">{recommendations.error}</p>
              <p className="text-sm">Please try again later</p>
            </div>
          ) : recommendations.movies.length === 0 &&
            recommendations.tvShows.length === 0 ? (
            <div className="rounded-lg bg-card p-6 text-center text-muted-foreground">
              <Sparkles className="mx-auto mb-2 h-10 w-10" />
              <p className="mb-4 text-lg">No recommendations yet</p>
              <p className="mb-4 text-sm">
                Add some movies or TV shows to your favorites to get
                personalized recommendations
              </p>
              <Link to="/search">
                <Button variant="outline">Find Movies & TV Shows</Button>
              </Link>
            </div>
          ) : (
            <>
              {recommendations.movies.length > 0 && (
                <div className="rounded-lg bg-card p-6">
                  <h2 className="mb-4 font-semibold text-xl">
                    Recommended Movies ({recommendations.movies.length})
                  </h2>
                  <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
                    {recommendations.movies.map(movie => (
                      <MovieCard
                        key={`rec-movie-${movie.tmdbId}`}
                        movie={movie}
                      />
                    ))}
                  </div>
                </div>
              )}

              {recommendations.tvShows.length > 0 && (
                <div className="rounded-lg bg-card p-6">
                  <h2 className="mb-4 font-semibold text-xl">
                    Recommended TV Shows ({recommendations.tvShows.length})
                  </h2>
                  <div className="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6">
                    {recommendations.tvShows.map(tvShow => (
                      <TvShowCard
                        key={`rec-tv-${tvShow.tmdbId}`}
                        tvShow={tvShow}
                      />
                    ))}
                  </div>
                </div>
              )}
            </>
          )}
        </div>
      )}
    </div>
  );
};

export default UserProfilePage;
