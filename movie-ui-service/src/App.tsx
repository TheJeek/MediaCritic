/**
 * App.tsx
 * Main application component that sets up routing, authentication, and global providers.
 * @author Jonas Lanz
 * @author Maximilian Stricker
 */
import UserDropdown from "@/components/navigation/UserDropdown/UserDropdown";
import {GenrePage} from "@/pages/GenrePage/GenrePage.tsx";
import {NowPlayingPage} from "@/pages/NowPlayingPage/NowPlayingPage.tsx";
import PersonDetailPage from "@/pages/PersonDetailPage/PersonDetailPage.tsx";
import PopularPage from "@/pages/PopularPage/PopularPage.tsx";
import {TopRatedPage} from "@/pages/TopRatedPage/TopRatedPage.tsx";
import TvShowDetailPage from "@/pages/TvShowDetailPage/TvShowDetailPage.tsx";
import UnifiedSearchPage from "@/pages/UnifiedSearchPage/UnifiedSearchPage";
import {UpcomingPage} from "@/pages/UpcomingPage/UpcomingPage.tsx";
import UserProfilePage from "@/pages/UserProfilePage/UserProfilePage.tsx";
import {type FormEvent, useState} from "react";
import {
  Link,
  Navigate,
  Route,
  BrowserRouter as Router,
  Routes,
  useNavigate,
} from "react-router-dom";
import {ThemeProvider} from "./components/ThemeProvider";
import {ThemeToggle} from "./components/ThemeToggle";
import UserStoryTracker from "./components/UserStories/UserStoryTracker";
import LoginForm from "./components/auth/LoginForm/LoginForm";
import RegisterForm from "./components/auth/RegisterForm/RegisterForm";
import {Toaster} from "./components/ui";
import {Button} from "./components/ui/button";
import {Input} from "./components/ui/input";
import {AuthProvider, useAuth} from "./context/AuthContext";
import {cn} from "./lib/utils";
import HomePage from "./pages/HomePage/HomePage";
import LandingPage from "./pages/LandingPage/LandingPage";
import MovieDetailPage from "./pages/MovieDetailPage/MovieDetailPage";

function AppContent() {
  const {isAuthenticated, username, logout, isLoading} = useAuth();
  const [searchQuery, setSearchQuery] = useState("");
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);
  const navigate = useNavigate();

  const handleSearch = (e: FormEvent) => {
    e.preventDefault();
    const trimmedQuery = searchQuery.trim();
    if (!trimmedQuery) return;
    navigate(`/search?query=${encodeURIComponent(trimmedQuery)}`);
    setSearchQuery("");
    setIsMobileMenuOpen(false);
  };

  const toggleMobileMenu = () => {
    setIsMobileMenuOpen(!isMobileMenuOpen);
  };

  const closeMobileMenu = () => {
    setIsMobileMenuOpen(false);
  };

  if (isLoading) {
    return (
      <div className="flex min-h-screen items-center justify-center">
        Loading...
      </div>
    );
  }

  const navLinkClasses = cn(
    "inline-flex h-9 items-center justify-center whitespace-nowrap rounded-md border border-input bg-background px-3 font-medium text-sm ring-offset-background transition-colors hover:bg-accent hover:text-accent-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50",
  );

  return (
    <>
      <nav className="border-b bg-background text-card-foreground">
        <div className="flex items-center justify-between p-4">
          {/* Left side - Logo and Desktop Navigation */}
          <div className="flex items-center gap-4">
            <Link to="/" className={navLinkClasses}>
              MovieHub
            </Link>

            {/* Desktop Navigation - Hidden on mobile */}
            <div className="hidden items-center gap-4 lg:flex">
              {isAuthenticated && (
                <Link to="/home" className={navLinkClasses}>
                  Dashboard
                </Link>
              )}
              <Link to="/popular" className={navLinkClasses}>
                Popular
              </Link>
              <Link to="/top-rated" className={navLinkClasses}>
                Top Rated
              </Link>
              <Link to="/now-playing" className={navLinkClasses}>
                Now Playing
              </Link>
              <Link to="/upcoming" className={navLinkClasses}>
                Upcoming
              </Link>
              <Link to="/genres" className={navLinkClasses}>
                Genres
              </Link>
            </div>

            {/* Desktop Search - Hidden on mobile */}
            <form
              onSubmit={handleSearch}
              className="hidden items-center gap-2 md:flex"
            >
              <Input
                type="text"
                placeholder="Search..."
                value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)}
                className="w-64"
              />
            </form>
          </div>

          {/* Right side - Desktop Actions */}
          <div className="hidden items-center gap-4 md:flex">
            <ThemeToggle />
            {isAuthenticated ? (
              <UserDropdown username={username || ""} onLogout={logout} />
            ) : (
              <>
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
              </>
            )}
          </div>

          {/* Mobile Controls */}
          <div className="flex items-center gap-2 md:hidden">
            <ThemeToggle />
            {isAuthenticated ? (
              <UserDropdown username={username || ""} onLogout={logout} />
            ) : (
              <Link to="/login">
                <Button variant="outline" size="sm">
                  Login
                </Button>
              </Link>
            )}
            {/* Hamburger Menu Button */}
            <Button
              variant="outline"
              size="sm"
              onClick={toggleMobileMenu}
              className="p-2"
              aria-label="Toggle mobile menu"
            >
              <svg
                className="h-4 w-4"
                fill="none"
                stroke="currentColor"
                viewBox="0 0 24 24"
              >
                {isMobileMenuOpen ? (
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M6 18L18 6M6 6l12 12"
                  />
                ) : (
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth={2}
                    d="M4 6h16M4 12h16M4 18h16"
                  />
                )}
              </svg>
            </Button>
          </div>
        </div>

        {/* Mobile Menu - Shows when hamburger is clicked */}
        {isMobileMenuOpen && (
          <div className="border-t bg-background md:hidden">
            <div className="flex flex-col space-y-2 p-4">
              {/* Mobile Search */}
              <form
                onSubmit={handleSearch}
                className="mb-4 flex items-center gap-2"
              >
                <Input
                  type="text"
                  placeholder="Search..."
                  value={searchQuery}
                  onChange={e => setSearchQuery(e.target.value)}
                  className="flex-1"
                />
                <Button type="submit" size="sm">
                  Search
                </Button>
              </form>

              {/* Mobile Navigation Links */}
              {isAuthenticated && (
                <Link
                  to="/home"
                  className={cn(navLinkClasses, "w-full justify-start")}
                  onClick={closeMobileMenu}
                >
                  Dashboard
                </Link>
              )}
              <Link
                to="/popular"
                className={cn(navLinkClasses, "w-full justify-start")}
                onClick={closeMobileMenu}
              >
                Popular
              </Link>
              <Link
                to="/top-rated"
                className={cn(navLinkClasses, "w-full justify-start")}
                onClick={closeMobileMenu}
              >
                Top Rated
              </Link>
              <Link
                to="/now-playing"
                className={cn(navLinkClasses, "w-full justify-start")}
                onClick={closeMobileMenu}
              >
                Now Playing
              </Link>
              <Link
                to="/upcoming"
                className={cn(navLinkClasses, "w-full justify-start")}
                onClick={closeMobileMenu}
              >
                Upcoming
              </Link>
              <Link
                to="/genres"
                className={cn(navLinkClasses, "w-full justify-start")}
                onClick={closeMobileMenu}
              >
                Genres
              </Link>

              {/* Mobile Auth Links for non-authenticated users */}
              {!isAuthenticated && (
                <div className="flex gap-2 pt-4">
                  <Link
                    to="/register"
                    className="flex-1"
                    onClick={closeMobileMenu}
                  >
                    <Button variant="outline" size="sm" className="w-full">
                      Register
                    </Button>
                  </Link>
                </div>
              )}
            </div>
          </div>
        )}
      </nav>

      <Routes>
        <Route path="/" element={<LandingPage />} />
        <Route path="/home" element={<HomePage />} />
        <Route path="/popular" element={<PopularPage />} />
        <Route path="/top-rated" element={<TopRatedPage />} />
        <Route path="/now-playing" element={<NowPlayingPage />} />
        <Route path="/upcoming" element={<UpcomingPage />} />
        <Route path="/genres" element={<GenrePage />} />
        <Route path="/search" element={<UnifiedSearchPage />} />
        <Route path="/userstories" element={<UserStoryTracker />} />
        <Route
          path="/movie/:movieId"
          element={<MovieDetailPage loggedInUsername={username || ""} />}
        />
        <Route
          path="/tv/:tvShowId"
          element={<TvShowDetailPage loggedInUsername={username || ""} />}
        />
        <Route path="/genre/:genreId" element={<GenrePage />} />
        <Route
          path="/login"
          element={
            isAuthenticated ? <Navigate to="/home" replace /> : <LoginForm />
          }
        />
        <Route
          path="/register"
          element={
            isAuthenticated ? <Navigate to="/home" replace /> : <RegisterForm />
          }
        />
        <Route path="/profile/:username" element={<UserProfilePage />} />
        <Route path="/person/:personId" element={<PersonDetailPage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </>
  );
}

function App() {
  return (
    <ThemeProvider defaultTheme="dark" storageKey="vite-ui-theme">
      <Router basename="/mediacritic">
        <AuthProvider>
          <AppContent />
          <Toaster />
        </AuthProvider>
      </Router>
    </ThemeProvider>
  );
}

export default App;
