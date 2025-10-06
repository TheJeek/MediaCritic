/**
 * UserStoryTracker.tsx
 * Component for tracking and displaying user stories/activity within the application.
 * @author Maximilian Stricker
 */
import {AlertCircle, CheckCircle, Circle} from "lucide-react";
import type React from "react";

interface UserStory {
  id: string;
  title: string;
  description: string;
  status: "completed" | "in-progress" | "planned";
  acceptanceCriteria: string[];
  priority: "high" | "medium" | "low";
}

const userStories: UserStory[] = [
  {
    id: "US001",
    title: "Movie Discovery",
    description:
      "As a movie enthusiast, I want to browse popular movies and search for specific titles",
    status: "completed",
    priority: "high",
    acceptanceCriteria: [
      "User can view a grid of popular movies on the homepage",
      "User can search for movies using the search bar in navigation",
      "Movie posters and basic information are displayed",
      "Search results show relevant movies based on title",
      "Users can access movie details by clicking on movie cards",
    ],
  },
  {
    id: "US002",
    title: "User Authentication",
    description: "As a new user, I want to register for an account and login",
    status: "completed",
    priority: "high",
    acceptanceCriteria: [
      "User can register with username and password",
      "User can login with valid credentials",
      "User remains logged in across browser sessions",
      "User can logout from any page",
      "Authentication status is clearly indicated in navigation",
    ],
  },
  {
    id: "US003",
    title: "Movie Reviews",
    description: "As a logged-in user, I want to rate and review movies",
    status: "completed",
    priority: "high",
    acceptanceCriteria: [
      "User can submit a rating (1-10 stars) and written review",
      "User can only review each movie once",
      "User can view their own review prominently on movie pages",
      "User can delete their own reviews",
      "User can see other users' reviews",
    ],
  },
  {
    id: "US004",
    title: "Review Editing",
    description: "As a user, I want to edit my existing reviews",
    status: "completed",
    priority: "medium",
    acceptanceCriteria: [
      "User can edit their own reviews",
      "Edited reviews show last updated timestamp",
      "Edit form pre-populates with existing data",
      "Only review owner can edit their review",
      "Edit and cancel buttons work properly",
    ],
  },
  {
    id: "US005",
    title: "User Profiles",
    description: "As a user, I want to view my profile and review history",
    status: "completed",
    priority: "medium",
    acceptanceCriteria: [
      "User can view their profile page",
      "Profile shows all user reviews",
      "Profile displays user statistics",
    ],
  },
  {
    id: "US006",
    title: "Favorite Movies",
    description:
      "As a user, I want to mark movies as favorites and view my favorites list",
    status: "planned",
    priority: "medium",
    acceptanceCriteria: [
      "User can add movies to favorites list",
      "User can remove movies from favorites",
      "User can view all favorite movies in dedicated page",
      "Favorite status is clearly indicated on movie pages",
      "Favorites persist across sessions",
    ],
  },
  {
    id: "US007",
    title: "Watched Movies Tracking",
    description: "As a user, I want to track which movies I have watched",
    status: "planned",
    priority: "medium",
    acceptanceCriteria: [
      "User can mark movies as watched",
      "User can view watched movies list",
      "User can remove movies from watched list",
      "Watched status is visible on movie cards",
      "Watch date is recorded and displayed",
    ],
  },
  {
    id: "US008",
    title: "Custom Movie Lists",
    description: "As a user, I want to create and manage custom movie lists",
    status: "planned",
    priority: "low",
    acceptanceCriteria: [
      "User can create custom named lists",
      "User can add movies to custom lists",
      "User can remove movies from lists",
      "User can delete entire lists",
      "User can view and share custom lists",
      "Lists can be made public or private",
    ],
  },
  {
    id: "US009",
    title: "Movie Recommendations",
    description:
      "As a user, I want to receive personalized movie recommendations",
    status: "planned",
    priority: "medium",
    acceptanceCriteria: [
      "System shows recommended movies based on user preferences",
      "Recommendations consider user ratings and reviews",
      "Recommendations include similar genres to user favorites",
      "User can dismiss recommendations they're not interested in",
      "Recommendations update based on new user activity",
    ],
  },
  {
    id: "US010",
    title: "AI-Powered Recommendations",
    description:
      "As a user, I want intelligent movie suggestions based on my viewing history and reviews",
    status: "planned",
    priority: "low",
    acceptanceCriteria: [
      "AI analyzes user review content for preferences",
      "AI considers watched movies and ratings patterns",
      "AI provides explanation for why movies are recommended",
      "Recommendations improve over time with more user data",
      "User can provide feedback on recommendation quality",
    ],
  },
  {
    id: "US011",
    title: "TV Show Support",
    description:
      "As a user, I want to browse, review, and track TV shows like movies",
    status: "planned",
    priority: "high",
    acceptanceCriteria: [
      "User can search for TV shows",
      "User can view TV show details and episodes",
      "User can rate and review TV shows",
      "User can mark TV shows as favorites",
      "User can track watched episodes and seasons",
    ],
  },
  {
    id: "US012",
    title: "Watchlist Management",
    description:
      "As a user, I want to maintain a watchlist of movies and shows to watch later",
    status: "planned",
    priority: "medium",
    acceptanceCriteria: [
      "User can add movies/shows to watchlist",
      "User can remove items from watchlist",
      "User can reorder watchlist items",
      "User can move items from watchlist to watched",
      "Watchlist is accessible from navigation",
    ],
  },
];

const UserStoryTracker: React.FC = () => {
  const getStatusIcon = (status: UserStory["status"]) => {
    switch (status) {
      case "completed":
        return <CheckCircle className="h-5 w-5 text-green-500" />;
      case "in-progress":
        return <AlertCircle className="h-5 w-5 text-yellow-500" />;
      case "planned":
        return <Circle className="h-5 w-5 text-gray-500" />;
    }
  };

  const getPriorityColor = (priority: UserStory["priority"]) => {
    switch (priority) {
      case "high":
        return "bg-red-100 text-red-800";
      case "medium":
        return "bg-yellow-100 text-yellow-800";
      case "low":
        return "bg-green-100 text-green-800";
    }
  };

  const getStatusStats = () => {
    const completed = userStories.filter(
      story => story.status === "completed",
    ).length;
    const inProgress = userStories.filter(
      story => story.status === "in-progress",
    ).length;
    const planned = userStories.filter(
      story => story.status === "planned",
    ).length;
    const total = userStories.length;

    return {completed, inProgress, planned, total};
  };

  const stats = getStatusStats();

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="mb-8">
        <h1 className="mb-4 font-bold text-3xl">
          User Stories - Movie Platform
        </h1>

        {/* Progress Statistics */}
        <div className="mb-6 flex gap-6 rounded-lg bg-gray-50 p-4">
          <div className="text-center">
            <div className="font-bold text-2xl text-green-600">
              {stats.completed}
            </div>
            <div className="text-gray-600 text-sm">Completed</div>
          </div>
          <div className="text-center">
            <div className="font-bold text-2xl text-yellow-600">
              {stats.inProgress}
            </div>
            <div className="text-gray-600 text-sm">In Progress</div>
          </div>
          <div className="text-center">
            <div className="font-bold text-2xl text-gray-600">
              {stats.planned}
            </div>
            <div className="text-gray-600 text-sm">Planned</div>
          </div>
          <div className="text-center">
            <div className="font-bold text-2xl text-blue-600">
              {stats.total}
            </div>
            <div className="text-gray-600 text-sm">Total</div>
          </div>
        </div>
      </div>

      {/* Grid Layout for User Stories */}
      <div className="grid grid-cols-1 gap-6 md:grid-cols-2 lg:grid-cols-3">
        {userStories.map(story => (
          <div
            key={story.id}
            className="rounded-lg border bg-card p-6 transition-shadow hover:shadow-lg"
          >
            <div className="mb-4 flex items-start justify-between">
              <div className="flex items-center gap-3">
                {getStatusIcon(story.status)}
                <div>
                  <h3 className="font-semibold text-lg leading-tight">
                    {story.id}: {story.title}
                  </h3>
                  <span
                    className={`mt-1 inline-block rounded px-2 py-1 font-medium text-xs ${getPriorityColor(
                      story.priority,
                    )}`}
                  >
                    {story.priority.toUpperCase()}
                  </span>
                </div>
              </div>
            </div>

            <p className="mb-4 text-muted-foreground text-sm italic">
              {story.description}
            </p>

            <div>
              <h4 className="mb-2 font-medium text-sm">Acceptance Criteria:</h4>
              <ul className="space-y-1">
                {story.acceptanceCriteria.map((criteria, index) => (
                  <li
                    key={`${story.id}-criteria-${index}`}
                    className="flex items-start gap-2"
                  >
                    <span className="mt-0.5 text-green-500 text-xs">✓</span>
                    <span className="text-xs leading-relaxed">{criteria}</span>
                  </li>
                ))}
              </ul>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default UserStoryTracker;
