/**
 * UnifiedSearchPage.tsx
 * Search results page displaying movies, TV shows, and people based on search query.
 * @author Maximilian Stricker
 * @author Jonas Lanz
 */
import PersonCard from "@/components/PersonCard/PersonCard";
import CollectionCard from "@/components/media/CollectionCard/CollectionCard";
import CompanyCard from "@/components/media/CompanyCard/CompanyCard";
import KeywordCard from "@/components/media/KeywordCard/KeywordCard";
import MovieCard from "@/components/media/MovieCard/MovieCard";
import TvShowCard from "@/components/media/TvShowCard/TvShowCard";
import {PageContainer} from "@/components/ui/PageContainer";
import {Button} from "@/components/ui/button";
import {Input} from "@/components/ui/input";
import {cn} from "@/lib/utils";
import {unifiedSearch} from "@/services/SearchService";
import type {SearchFilter, UnifiedSearchResults} from "@/types/search.types";
import {Grid, List, Search} from "lucide-react";
import {type FormEvent, useCallback, useEffect, useState} from "react";
import {useSearchParams} from "react-router-dom";
import {Movie, Person, TvShow} from "@/types";
import {searchMovies} from "@/services/MovieService.ts";
import {searchTvShows} from "@/services/TvShowService.ts";
import {searchPerson} from "@/services/PersonService.ts";

const SEARCH_TABS = [
    {value: "all", label: "All"},
    {value: "movie", label: "Movies"},
    {value: "tv", label: "TV Shows"},
    {value: "person", label: "People"},
    {value: "collection", label: "Collections"},
    {value: "company", label: "Companies"},
    {value: "keyword", label: "Keywords"},
] as const;

export default function UnifiedSearchPage() {
    const [searchParams, setSearchParams] = useSearchParams();

    const query = searchParams.get("query") || "";
    const activeTab = (searchParams.get("type") || "all") as SearchFilter["type"];
    const page = parseInt(searchParams.get("page") || "1", 10);

    const [searchInput, setSearchInput] = useState(query);
    const [movieResults, setMovieResults] = useState<Movie[]>([]);
    const [tvResults, setTvResults] = useState<TvShow[]>([]);
    const [personResults, setPersonResults] = useState<Person[]>([]);
    const [results, setResults] = useState<UnifiedSearchResults>({
        movies: [],
        tvShows: [],
        people: [],
        collections: [],
        companies: [],
        keywords: [],
        pagination: {page: 1, total_pages: 0, total_results: 0},
    });
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [viewMode, setViewMode] = useState<"grid" | "list">("grid");

    const performSearch = useCallback(async (filter: SearchFilter) => {
        if (!filter.query.trim()) {
            setResults({
                movies: [],
                tvShows: [],
                people: [],
                collections: [],
                companies: [],
                keywords: [],
                pagination: {page: 1, total_pages: 0, total_results: 0},
            });
            return;
        }

        setLoading(true);
        setError(null);

        try {
            const searchResults = await unifiedSearch(filter);
            const searchMovieResults = await searchMovies(filter.query, filter.page);
            const searchTvResults = await searchTvShows(filter.query, filter.page);
            const searchPersonResults = await searchPerson(filter.query, filter.page);
            setMovieResults(searchMovieResults);
            setTvResults(searchTvResults);
            setPersonResults(searchPersonResults);

            setResults(searchResults);
        } catch (err) {
            console.error("Error performing search:", err);
            setError("Failed to search. Please try again.");
        } finally {
            setLoading(false);
        }
    }, []);

    // Update URL params when search changes
    const updateSearchParams = (
        newQuery: string,
        newType: SearchFilter["type"],
        newPage = 1,
    ) => {
        const params = new URLSearchParams();
        if (newQuery) params.set("query", newQuery);
        if (newType !== "all") params.set("type", newType);
        if (newPage > 1) params.set("page", newPage.toString());
        setSearchParams(params);
    };

    // Handle search input submit
    const handleSearch = (e: FormEvent) => {
        e.preventDefault();
        updateSearchParams(searchInput, activeTab, 1);
    };

    // Handle tab change
    const handleTabChange = (newTab: string) => {
        const newType = newTab as SearchFilter["type"];
        updateSearchParams(query, newType, 1);
    };

    // Handle pagination
    const handlePageChange = (newPage: number) => {
        updateSearchParams(query, activeTab, newPage);
    };

    // Perform search when URL params change
    useEffect(() => {
        if (query) {
            performSearch({type: activeTab, query, page});
        }
    }, [query, activeTab, page, performSearch]);

    // Get results for current tab
    const getCurrentResults = () => {
        switch (activeTab) {
            case "all":
                return [...results.movies, ...results.tvShows, ...results.people];
            case "movie":
                return results.movies;
            case "tv":
                return results.tvShows;
            case "person":
                return results.people;
            case "collection":
                return results.collections;
            case "company":
                return results.companies;
            case "keyword":
                return results.keywords;
            default:
                return [];
        }
    };

    const currentResults = getCurrentResults();
    const hasResults = currentResults.length > 0;

    return (
        <PageContainer>
            {/* Search Header */}
            <div className="mt-6 space-y-6">
                <div className="space-y-4">
                    <h1 className="font-bold text-2xl">Search</h1>

                    {/* Search Input */}
                    <form onSubmit={handleSearch} className="flex gap-2">
                        <div className="relative flex-1">
                            <Search className="-translate-y-1/2 absolute top-1/2 left-3 h-4 w-4 text-muted-foreground"/>
                            <Input
                                type="text"
                                placeholder="Search for movies, TV shows, people, and more..."
                                value={searchInput}
                                onChange={e => setSearchInput(e.target.value)}
                                className="pl-10"
                            />
                        </div>
                        <Button type="submit" disabled={loading}>
                            Search
                        </Button>
                    </form>
                </div>

                {/* Search Tabs */}
                <div className="space-y-4">
                    <div className="flex items-center justify-between">
                        {/* Custom Tab Implementation */}
                        <div className="grid w-full max-w-2xl grid-cols-7 rounded-lg bg-muted p-1">
                            {SEARCH_TABS.map(tab => (
                                <button
                                    key={tab.value}
                                    onClick={() => handleTabChange(tab.value)}
                                    className={cn(
                                        "relative rounded-md px-3 py-2 font-medium text-sm transition-all",
                                        activeTab === tab.value
                                            ? "bg-background text-foreground shadow-sm"
                                            : "text-muted-foreground hover:text-foreground",
                                    )}
                                >
                                    {tab.label}
                                </button>
                            ))}
                        </div>

                        {/* View Mode Toggle */}
                        {hasResults && (
                            <div className="flex items-center gap-2">
                                <Button
                                    variant={viewMode === "grid" ? "default" : "outline"}
                                    size="sm"
                                    onClick={() => setViewMode("grid")}
                                >
                                    <Grid className="h-4 w-4"/>
                                </Button>
                                <Button
                                    variant={viewMode === "list" ? "default" : "outline"}
                                    size="sm"
                                    onClick={() => setViewMode("list")}
                                >
                                    <List className="h-4 w-4"/>
                                </Button>
                            </div>
                        )}
                    </div>

                    {/* Results */}
                    <div className="mt-6">
                        {loading ? (
                            <div className="flex h-64 items-center justify-center">
                                <div className="text-center">
                                    <div
                                        className="mx-auto mb-4 h-8 w-8 animate-spin rounded-full border-4 border-primary border-t-transparent"/>
                                    <p className="text-muted-foreground">Searching...</p>
                                </div>
                            </div>
                        ) : error ? (
                            <div className="flex h-64 items-center justify-center">
                                <div className="text-center">
                                    <p className="mb-4 text-red-500">{error}</p>
                                    <Button
                                        onClick={() =>
                                            performSearch({type: activeTab, query, page})
                                        }
                                    >
                                        Try Again
                                    </Button>
                                </div>
                            </div>
                        ) : !query.trim() ? (
                            <div className="flex h-64 items-center justify-center">
                                <div className="text-center">
                                    <Search className="mx-auto mb-4 h-12 w-12 text-muted-foreground"/>
                                    <p className="text-muted-foreground">
                                        Enter a search term to get started
                                    </p>
                                </div>
                            </div>
                        ) : !hasResults ? (
                            <div className="flex h-64 items-center justify-center">
                                <div className="text-center">
                                    <p className="mb-2 text-muted-foreground">
                                        No results found for "{query}"
                                    </p>
                                    <p className="text-muted-foreground text-sm">
                                        Try a different search term or category
                                    </p>
                                </div>
                            </div>
                        ) : (
                            <div className="space-y-4">
                                {/* Results Count */}
                                <p className="text-muted-foreground text-sm">
                                    {results.pagination.total_results.toLocaleString()} results
                                    found
                                </p>

                                {/* Results Grid/List */}
                                <div
                                    className={
                                        viewMode === "grid"
                                            ? "grid grid-cols-2 gap-4 md:grid-cols-4 lg:grid-cols-6"
                                            : "space-y-4"
                                    }
                                >
                                    {activeTab === "all" && (
                                        <>
                                            {results.movies.map(movie => (
                                                <MovieCard key={`movie-${movie.id}`} movie={movie}/>
                                            ))}
                                            {results.tvShows.map(tvShow => (
                                                <TvShowCard key={`tv-${tvShow.id}`} tvShow={tvShow}/>
                                            ))}
                                            {results.people.map(person => (
                                                <PersonCard
                                                    key={`person-${person.id}`}
                                                    person={person}
                                                />
                                            ))}
                                        </>
                                    )}

                                    {activeTab === "movie" &&
                                        movieResults.map(movie => (
                                            <MovieCard key={movie.id} movie={movie}/>
                                        ))}

                                    {activeTab === "tv" &&
                                        tvResults.map(tvShow => (
                                            <TvShowCard key={tvShow.id} tvShow={tvShow}/>
                                        ))}

                                    {activeTab === "person" &&
                                        personResults.map(person => (
                                            <PersonCard key={person.id} person={person}/>
                                        ))}

                                    {activeTab === "collection" &&
                                        results.collections.map(collection => (
                                            <CollectionCard
                                                key={collection.id}
                                                collection={collection}
                                            />
                                        ))}

                                    {activeTab === "company" &&
                                        results.companies.map(company => (
                                            <CompanyCard key={company.id} company={company}/>
                                        ))}

                                    {activeTab === "keyword" &&
                                        results.keywords.map(keyword => (
                                            <KeywordCard key={keyword.id} keyword={keyword}/>
                                        ))}
                                </div>

                                {/* Pagination */}
                                {results.pagination.total_pages > 1 && (
                                    <div className="flex items-center justify-center gap-2 pt-6">
                                        <Button
                                            variant="outline"
                                            disabled={results.pagination.page === 1}
                                            onClick={() =>
                                                handlePageChange(results.pagination.page - 1)
                                            }
                                        >
                                            Previous
                                        </Button>
                                        <span className="text-muted-foreground text-sm">
                      Page {results.pagination.page} of{" "}
                                            {results.pagination.total_pages}
                    </span>
                                        <Button
                                            variant="outline"
                                            disabled={
                                                results.pagination.page ===
                                                results.pagination.total_pages
                                            }
                                            onClick={() =>
                                                handlePageChange(results.pagination.page + 1)
                                            }
                                        >
                                            Next
                                        </Button>
                                    </div>
                                )}
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </PageContainer>
    );
}
