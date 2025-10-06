/**
 * HomePage.tsx
 * Main dashboard page component displaying popular content and user-specific features.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import {PageContainer} from "@/components/ui";
import {Button} from "@/components/ui/button";
import {useAuth} from "@/context/AuthContext";
import {getUserProfile} from "@/services/UserService";
import {useRecommendations} from "@/hooks/useRecommendations";
import MovieCard from "@/components/media/MovieCard/MovieCard";
import TvShowCard from "@/components/media/TvShowCard/TvShowCard";
import {MediaCardSkeleton, ErrorDisplay} from "@/components/ui";
import type {UserProfile} from "@/types";
import {
  Calendar,
  Clock,
  Heart,
  Search,
  Star,
  TrendingUp,
  User,
} from "lucide-react";
import type {FC} from "react";
import {useEffect, useState} from "react";
import {Link} from "react-router-dom";

const HomePage: FC = () => {
  const {username, isAuthenticated} = useAuth();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const recommendations = useRecommendations(profile);

  // Fetch user profile data for dashboard stats
  useEffect(() => {
    const fetchProfileData = async () => {
      if (!isAuthenticated || !username) {
        setLoading(false);
        return;
      }

      try {
        const profileData = await getUserProfile(username);
        setProfile(profileData);
      } catch (error) {
        console.error("Error fetching profile data:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchProfileData();
  }, [username, isAuthenticated]);

  // If not authenticated, redirect to landing page content
  if (!isAuthenticated) {
    return (
      <div className="min-h-screen bg-background">
        <PageContainer>
          <div className="py-20 text-center">
            <h1 className="mb-6 font-bold text-4xl">Welcome to MovieHub</h1>
            <p className="mb-8 text-muted-foreground text-xl">
              Please log in to access your personal dashboard
            </p>
            <Link to="/login">
              <Button size="lg">Sign In</Button>
            </Link>
          </div>
        </PageContainer>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <PageContainer>
        <div className="py-8">
          {/* Welcome Header */}
          <div className="mb-8">
            <h1 className="mb-2 font-bold text-3xl">
              Welcome back, {username}!
            </h1>
            <p className="text-muted-foreground">
              Here's what's happening in your entertainment world
            </p>
          </div>

          {/* Quick Stats Cards */}
          <div className="mb-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
            <div className="rounded-lg border bg-card p-6">
              <div className="flex items-center gap-3">
                <Heart className="h-8 w-8 text-red-500" />
                <div>
                  <p className="font-semibold text-2xl">
                    {loading
                      ? "..."
                      : (profile?.totalFavoriteMovies || 0) +
                        (profile?.totalFavoriteTvShows || 0)}
                  </p>
                  <p className="text-muted-foreground text-sm">Favorites</p>
                </div>
              </div>
            </div>
            <div className="rounded-lg border bg-card p-6">
              <div className="flex items-center gap-3">
                <Clock className="h-8 w-8 text-blue-500" />
                <div>
                  <p className="font-semibold text-2xl">
                    {loading
                      ? "..."
                      : (profile?.totalWatchedMovies || 0) +
                        (profile?.totalWatchedTvShows || 0)}
                  </p>
                  <p className="text-muted-foreground text-sm">Watched</p>
                </div>
              </div>
            </div>
            <div className="rounded-lg border bg-card p-6">
              <div className="flex items-center gap-3">
                <Star className="h-8 w-8 text-yellow-500" />
                <div>
                  <p className="font-semibold text-2xl">
                    {loading
                      ? "..."
                      : (profile?.totalMovieReviews || 0) +
                        (profile?.totalTvShowReviews || 0)}
                  </p>
                  <p className="text-muted-foreground text-sm">Reviews</p>
                </div>
              </div>
            </div>
            <div className="rounded-lg border bg-card p-6">
              <div className="flex items-center gap-3">
                <TrendingUp className="h-8 w-8 text-green-500" />
                <div>
                  <p className="font-semibold text-2xl">
                    {loading ? "..." : profile?.recentReviews?.length || 0}
                  </p>
                  <p className="text-muted-foreground text-sm">Recent</p>
                </div>
              </div>
            </div>
          </div>

          {/* Main Dashboard Content */}
          <div className="grid gap-8 lg:grid-cols-3">
            {/* Left Column - Main Content */}
            <div className="space-y-6 lg:col-span-2">
              {/* Recent Activity */}
              <div className="rounded-lg border bg-card p-6">
                <h2 className="mb-4 font-semibold text-xl">Recent Activity</h2>
                {loading ? (
                  <div className="py-8 text-center text-muted-foreground">
                    <p>Loading...</p>
                  </div>
                ) : profile?.recentReviews &&
                  profile.recentReviews.length > 0 ? (
                  <div className="space-y-4">
                    {profile.recentReviews.slice(0, 3).map(review => (
                      <div
                        key={`${review.contentType}-${review.reviewId}`}
                        className="rounded-lg border p-4"
                      >
                        <div className="flex gap-3">
                          {review.contentPosterPath && (
                            <img
                              src={`https://image.tmdb.org/t/p/w92${review.contentPosterPath}`}
                              alt={review.contentTitle}
                              className="h-16 w-12 rounded object-cover"
                            />
                          )}
                          <div className="flex-1">
                            <div className="mb-1 flex items-start justify-between">
                              <Link
                                to={`/${review.contentType}/${review.contentId}`}
                                className="font-medium text-sm hover:text-primary"
                              >
                                {review.contentTitle}
                              </Link>
                              <div className="flex items-center gap-1">
                                <Star className="h-3 w-3 fill-yellow-400 text-yellow-400" />
                                <span className="text-xs">
                                  {review.rating}/10
                                </span>
                              </div>
                            </div>
                            <p className="mb-1 text-muted-foreground text-xs">
                              {review.comment?.slice(0, 100)}
                              {review.comment &&
                                review.comment.length > 100 &&
                                "..."}
                            </p>
                            <p className="text-muted-foreground text-xs">
                              {new Date(review.createdAt).toLocaleDateString()}
                            </p>
                          </div>
                        </div>
                      </div>
                    ))}
                    <Link to={`/profile/${username}?tab=reviews`}>
                      <Button variant="outline" size="sm" className="w-full">
                        View All Activity
                      </Button>
                    </Link>
                  </div>
                ) : (
                  <div className="py-8 text-center text-muted-foreground">
                    <Calendar className="mx-auto mb-4 h-12 w-12" />
                    <p>No recent activity yet</p>
                    <p className="text-sm">
                      Start watching movies and TV shows to see your activity
                      here
                    </p>
                  </div>
                )}
              </div>

              {/* Recently Watched */}
              <div className="rounded-lg border bg-card p-6">
                <h2 className="mb-4 font-semibold text-xl">Recently Watched</h2>
                {loading ? (
                  <div className="py-8 text-center text-muted-foreground">
                    <p>Loading...</p>
                  </div>
                ) : (
                  (() => {
                    // Combine and sort watched movies and TV shows by watch date
                    const allWatched = [
                      ...(profile?.watchedMovies?.map(watchedMovie => ({
                        ...watchedMovie.movie,
                        type: "movie" as const,
                        watchedAt: watchedMovie.watchedAt,
                      })) || []),
                      ...(profile?.watchedTvShows?.map(watchedTvShow => ({
                        ...watchedTvShow.tvShow,
                        type: "tv" as const,
                        watchedAt: watchedTvShow.watchedAt,
                      })) || []),
                    ].sort(
                      (a, b) =>
                        new Date(b.watchedAt).getTime() -
                        new Date(a.watchedAt).getTime(),
                    );

                    return allWatched.length > 0 ? (
                      <div>
                        <div className="grid grid-cols-2 gap-4 md:grid-cols-3">
                          {allWatched.slice(0, 3).map(item => (
                            <Link
                              key={`${item.type}-${item.tmdbId}`}
                              to={`/${item.type}/${item.tmdbId}`}
                              className="group"
                            >
                              <img
                                src={`https://image.tmdb.org/t/p/w200${item.posterPath}`}
                                alt={
                                  item.type === "movie"
                                    ? (item as any).title
                                    : (item as any).name
                                }
                                className="w-full rounded-lg shadow-md transition-shadow group-hover:shadow-lg"
                              />
                              <p className="mt-2 truncate text-center text-xs">
                                {item.type === "movie"
                                  ? (item as any).title
                                  : (item as any).name}
                              </p>
                            </Link>
                          ))}
                        </div>
                        <Link to={`/profile/${username}?tab=watched`}>
                          <Button
                            variant="outline"
                            size="sm"
                            className="mt-4 w-full"
                          >
                            View All Watched
                          </Button>
                        </Link>
                      </div>
                    ) : (
                      <div className="py-8 text-center text-muted-foreground">
                        <Clock className="mx-auto mb-4 h-12 w-12" />
                        <p>Nothing watched recently</p>
                        <p className="text-sm">
                          Your recently watched content will appear here
                        </p>
                      </div>
                    );
                  })()
                )}
              </div>
            </div>

            {/* Right Column - Sidebar */}
            <div className="space-y-6">
              {/* Quick Actions */}
              <div className="rounded-lg border bg-card p-6">
                <h3 className="mb-4 font-semibold text-lg">Quick Actions</h3>
                <div className="flex flex-col space-y-3">
                  <Link to="/search">
                    <Button variant="outline" className="w-full justify-start">
                      <Search className="mr-2 h-4 w-4" />
                      Search Movies & TV
                    </Button>
                  </Link>
                  <Link to="/popular">
                    <Button variant="outline" className="w-full justify-start">
                      <TrendingUp className="mr-2 h-4 w-4" />
                      Browse Popular
                    </Button>
                  </Link>
                  <Link to={`/profile/${username}`}>
                    <Button variant="outline" className="w-full justify-start">
                      <User className="mr-2 h-4 w-4" />
                      View Profile
                    </Button>
                  </Link>
                </div>
              </div>

              {/* Favorites Preview */}
              <div className="rounded-lg border bg-card p-6">
                <h3 className="mb-4 font-semibold text-lg">Your Favorites</h3>
                {loading ? (
                  <div className="py-4 text-center text-muted-foreground">
                    <p className="text-sm">Loading...</p>
                  </div>
                ) : (
                  (() => {
                    // Combine and sort favorites by favorited date
                    const allFavorites = [
                      ...(profile?.favoriteMovies?.map(favoriteMovie => ({
                        ...favoriteMovie.movie,
                        type: "movie" as const,
                        favoritedAt: favoriteMovie.favoritedAt,
                      })) || []),
                      ...(profile?.favoriteTvShows?.map(favoriteTvShow => ({
                        ...favoriteTvShow.tvShow,
                        type: "tv" as const,
                        favoritedAt: favoriteTvShow.favoritedAt,
                      })) || []),
                    ].sort(
                      (a, b) =>
                        new Date(b.favoritedAt).getTime() -
                        new Date(a.favoritedAt).getTime(),
                    );

                    return allFavorites.length > 0 ? (
                      <div>
                        <div className="grid grid-cols-2 gap-2">
                          {allFavorites.slice(0, 2).map(item => (
                            <Link
                              key={`fav-${item.type}-${item.tmdbId}`}
                              to={`/${item.type}/${item.tmdbId}`}
                              className="group"
                            >
                              <img
                                src={`https://image.tmdb.org/t/p/w200${item.posterPath}`}
                                alt={
                                  item.type === "movie"
                                    ? (item as any).title
                                    : (item as any).name
                                }
                                className="w-full rounded-lg shadow-md transition-shadow group-hover:shadow-lg"
                              />
                              <p className="mt-1 truncate text-center text-xs">
                                {item.type === "movie"
                                  ? (item as any).title
                                  : (item as any).name}
                              </p>
                            </Link>
                          ))}
                        </div>
                        <Link to={`/profile/${username}?tab=favorites`}>
                          <Button
                            variant="outline"
                            size="sm"
                            className="mt-3 w-full"
                          >
                            View All Favorites
                          </Button>
                        </Link>
                      </div>
                    ) : (
                      <div className="py-4 text-center text-muted-foreground">
                        <Heart className="mx-auto mb-2 h-8 w-8" />
                        <p className="text-sm">Your favorites are empty</p>
                        <Link to="/search">
                          <Button variant="outline" size="sm" className="mt-2">
                            Add Movies
                          </Button>
                        </Link>
                      </div>
                    );
                  })()
                )}
              </div>

              {/* Recommendations */}
              <div className="rounded-lg border bg-card p-6">
                <h3 className="mb-4 font-semibold text-lg">
                  Recommended for You
                </h3>
                {recommendations.loading ? (
                  <div className="grid grid-cols-2 gap-2">
                    {Array.from({length: 4}, (_, index) => (
                      <MediaCardSkeleton key={index} />
                    ))}
                  </div>
                ) : recommendations.error ? (
                  <div className="py-4 text-center text-muted-foreground">
                    <Star className="mx-auto mb-2 h-8 w-8" />
                    <p className="text-sm">{recommendations.error}</p>
                  </div>
                ) : recommendations.movies.length === 0 &&
                  recommendations.tvShows.length === 0 ? (
                  <div className="py-4 text-center text-muted-foreground">
                    <Star className="mx-auto mb-2 h-8 w-8" />
                    <p className="text-sm">No recommendations yet</p>
                    <p className="text-xs">
                      Add some favorites to get personalized recommendations
                    </p>
                  </div>
                ) : (
                  <div>
                    <div className="grid grid-cols-2 gap-2">
                      {[...recommendations.movies, ...recommendations.tvShows]
                        .slice(0, 4)
                        .map(item => (
                          <Link
                            key={`rec-${"tmdbId" in item ? "movie" : "tv"}-${item.tmdbId}`}
                            to={`/${"title" in item ? "movie" : "tv"}/${item.tmdbId}`}
                            className="group"
                          >
                            <img
                              src={`https://image.tmdb.org/t/p/w200${item.posterPath}`}
                              alt={"title" in item ? item.title : item.name}
                              className="w-full rounded-lg shadow-md transition-shadow group-hover:shadow-lg"
                            />
                            <p className="mt-1 truncate text-center text-xs">
                              {"title" in item ? item.title : item.name}
                            </p>
                          </Link>
                        ))}
                    </div>
                    {recommendations.movies.length +
                      recommendations.tvShows.length >
                      4 && (
                      <Link to={`/profile/${username}?tab=recommendations`}>
                        <Button
                          variant="outline"
                          size="sm"
                          className="mt-3 w-full"
                        >
                          View All Recommendations
                        </Button>
                      </Link>
                    )}
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </PageContainer>
    </div>
  );
};

export default HomePage;
