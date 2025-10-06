/**
 * ActionCards.tsx
 * Component for displaying action cards on the landing page.
 * @author Maximilian Stricker
 */
import {
  Calendar,
  Film,
  Gamepad2,
  Star,
  TrendingUp,
  Tv,
  Users,
} from "lucide-react";
import {Link} from "react-router-dom";

/**
 * Action cards component displaying different features and sections
 * of the application in a grid layout
 */
const ActionCards = () => {
  const actionItems = [
    {
      title: "Browse Movies",
      description:
        "Discover thousands of movies from classics to latest releases",
      icon: Film,
      href: "/search?type=movie",
      gradient: "from-blue-500/20 to-cyan-500/20",
    },
    {
      title: "TV Shows",
      description: "Explore popular series and binge-worthy shows",
      icon: Tv,
      href: "/search?type=tv",
      gradient: "from-purple-500/20 to-pink-500/20",
    },
    {
      title: "Trending Now",
      description: "See what's hot and trending in entertainment",
      icon: TrendingUp,
      href: "/popular",
      gradient: "from-orange-500/20 to-red-500/20",
    },
    {
      title: "Top Rated",
      description: "Discover the highest rated content by critics and users",
      icon: Star,
      href: "/top-rated",
      gradient: "from-yellow-500/20 to-amber-500/20",
    },
    {
      title: "People",
      description: "Find actors, directors, and other industry professionals",
      icon: Users,
      href: "/search?type=person",
      gradient: "from-indigo-500/20 to-blue-500/20",
    },
    {
      title: "Now Playing",
      description: "See what's currently playing in theaters",
      icon: Calendar,
      href: "/now-playing",
      gradient: "from-teal-500/20 to-cyan-500/20",
    },
    {
      title: "Upcoming",
      description: "Get a sneak peek at upcoming movies and shows",
      icon: Gamepad2,
      href: "/upcoming",
      gradient: "from-violet-500/20 to-purple-500/20",
    },
    {
      title: "Browse by Genre",
      description: "Explore movies and TV shows by your favorite genres",
      icon: Film,
      href: "/genres",
      gradient: "from-rose-500/20 to-pink-500/20",
    },
  ];

  return (
    <section className="py-16">
      <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
        <div className="text-center">
          <h2 className="font-bold text-3xl tracking-tight sm:text-4xl">
            Explore Everything
          </h2>
          <p className="mx-auto mt-4 max-w-2xl text-lg text-muted-foreground">
            Discover movies, TV shows, and more with our comprehensive
            entertainment platform
          </p>
        </div>

        <div className="mt-12 grid gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
          {actionItems.map(item => {
            const IconComponent = item.icon;
            return (
              <Link key={item.title} to={item.href} className="group">
                <div className="h-full rounded-lg border-2 bg-card p-6 transition-all duration-200 hover:border-primary/50 hover:shadow-lg group-hover:scale-[1.02]">
                  <div className="pb-4">
                    <div
                      className={`mb-4 flex h-12 w-12 items-center justify-center rounded-lg bg-gradient-to-br ${item.gradient}`}
                    >
                      <IconComponent className="h-6 w-6 text-primary" />
                    </div>
                    <h3 className="font-semibold text-xl transition-colors group-hover:text-primary">
                      {item.title}
                    </h3>
                  </div>
                  <div>
                    <p className="text-base text-muted-foreground leading-relaxed">
                      {item.description}
                    </p>
                  </div>
                </div>
              </Link>
            );
          })}
        </div>
      </div>
    </section>
  );
};

export default ActionCards;
