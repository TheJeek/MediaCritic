## File Author Jonas Lanz:

### 1. Spring Boot Backend modules (movie-data-service, tmdb-integration-service):

Model:

- BaseReview.java
- Genre.java
- Movie.java
- MovieReview.java
- TvShow.java
- TvShowReview.java
- Users.java (postgresdb does not allow the name User)

Controller:

- MovieController.java
- PersonController.java
- TvShowController.java
- UserController.java
- TmdbController.java

Service:

- MovieService.java
- PersonService.java
- TvShowService.java
- UserService.java
- TmdbService.java

Repository:

- MovieRepository.java
- TvShowRepository.java
- UserRepository.java

Security:

- SecurityConfig.java

DTOs:

- CustomReviewDTO.java
- MovieResponseDTO.java
- MovieWithTmdbReviewsDTO.java
- PersonDTO.java
- ReviewResponseDTO.java
- TmdbReviewDTO.java
- TmdbReviewPageDTO.java
- TvShowReponseDTO.java
- TvShowWithTmdbReviewsDTO.java

Other:

- Docker
- docker-compose.yaml
- restart-services.bat
- deploy-local.sh
- deploy.sh
- pom.xml files (maven dependencies)
- prometheus.yml
- application.property files

### 2. React, Vite Frontend (movie-ui-service):

- App.tsx
- Main.tsx
- HomePage.tsx
- GenreCard.tsx
- MovieCard.tsx
- TvShowCard.tsx
- PersonCard.tsx
- EditReviewForm.tsx
- ReviewList.tsx
- MovieDetailPage.tsx
- TvShowDetailPage.tsx
- PopularPage.tsx
- UnifiedSearchPage.tsx
- MovieService.ts
- TvShowService.ts
- PersonService.ts
- BackButton.tsx
- MovieSearchBar.tsx
- .env .env.development .env.production
- Dockerfile, Dockerfile.dev

## File Author Maximilian Stricker:

### 1. Spring Boot Backend modules (movie-data-service, tmdb-integration-service):

MovieAppApplication.java
RequestLoggingFilter.java
WebConfig.java
AuthController.java
SearchController.java
AuthResponse.java
CustomRevieDTO.java
FavoriteMovieDTO.java
FavoriteTvShowDTO.java
LoginRequest.java
MovieResponseDTO.java
PersonDTO.java
RegisterRequest.java
ReviewRequestDTO.java
ReviewResponseDTO.java
ReviewSummaryDTO.java
TmdbReviewDTO.java
TvShowResponseDTO.java
UserProfileDTO.java
WatchedMovieDTO.java
WatchedTvShowDTO.java
BaseReview.java
MovieReview.java
TvShowReview.java
UserFavoriteMovie.java
UserFavoriteTvShow.java
UserWatchedMovie.java
UserWatchedTvShow.java
MovieRepository.java
MovieReviewRepository.java
TvShowReviewRepository.java
UserFavoriteMovieRepository.java
UserFavoriteTvShowRepository.java
UserWatchedMovieRepository.java
UserWatchedTvShowRepository.java
JwtAuthenticationFilter.java
JwtUtil.java
PasswordConfig.java
SecurityConfig.java
MovieService.java
TvShowService.java
UserService.java


### 2. React, Vite Frontend (movie-ui-service):

Dockerfile
App.tsx
main.tsx
ThemeProvider.tsx
ThemeToggle.tsx
LoginForm.tsx
RegisterForm.tsx
GenreCard.tsx
ActionCards.tsx
FeaturedContent.tsx
HeroSection.tsx
index.ts
CollectionCard.tsx
CompanyCard.tsx
KeywordCard.tsx
MovieCard.tsx
TvShowCard.tsx
MovieSearchBar.tsx
UserDropdown.tsx
PersonCard.tsx
EditReviewForm.tsx
ReviewForm.tx
ReviewList.tsx
ActionButtons.tsx
DetailPageSkeleton.tsx
ErrorBoundary.tsx
ErrorDisplay.tsx
index.ts
LoadingSpinner.tsx
MediaCardSkeleton.tsx
MediaGrid.tsx
PageContainer.tsx
UserProfileSkeleton.tsx
UserStoryTacker.tsx
AuthContext.tsx
useAsyncOperation.ts
useFavorites.ts
useMovie.ts
useMovieDetails.ts
useOptimisticActions.ts
useRecommendations.ts
useSearch.ts
useTvShow.ts
useTvShowDetails.ts
useTvShowFavorites.ts
utils.ts
GenrePage.tsx
HomePage.tsx
index.ts
LandingPage.tsx
LoginPage.tsx
MovieDetailPage.tsx
NowPlayingPage.tsx
PersonDetailPage.tsx
PopularPage.tsx
TopRatedPage.tsx
TvShowDetailPage.tsx
UnifiedSearchPage.tsx
UpcomingPage.tsx
UserProfilePage.tsx
api.config.ts
AuthService.ts
MovieService.ts
PersonService.ts
SearchService.ts
TvShowService.ts
UserService.ts
api.types.ts
genre.types.ts
index.ts
movie.types.ts
person.types.ts
review.types.ts
search.types.ts
tmdb.types.ts
tvshow.types.ts
user.types.ts
cache.ts
formatters.ts
index.ts
validation.ts