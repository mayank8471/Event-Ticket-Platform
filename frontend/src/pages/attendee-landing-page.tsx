import { Link, useSearchParams } from "react-router";
import { Button } from "../components/ui/button";
import { Input } from "@/components/ui/input";
import {
  AlertCircle,
  ArrowUpDown,
  CalendarDays,
  Heart,
  Search,
  Sparkles,
  X,
} from "lucide-react";
import { useCallback, useEffect, useMemo, useState } from "react";
import { PublishedEventSummary, SpringBootPagination } from "@/domain/domain";
import { listPublishedEvents, searchPublishedEvents } from "@/lib/api";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import PublishedEventCard from "@/components/published-event-card";
import { SimplePagination } from "@/components/simple-pagination";
import NavBar from "@/components/nav-bar";
import { PageFooter } from "@/components/page-footer";
import { EventCardSkeleton } from "@/components/loading-screen";
import { useSavedEvents } from "@/hooks/use-saved-events";

type FilterMode = "all" | "saved";
type SortMode = "default" | "soonest" | "name";

const AttendeeLandingPage: React.FC = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const initialFilter: FilterMode =
    searchParams.get("filter") === "saved" ? "saved" : "all";

  const { savedIds, savedCount } = useSavedEvents();

  const [page, setPage] = useState(0);
  const [publishedEvents, setPublishedEvents] = useState<
    SpringBootPagination<PublishedEventSummary> | undefined
  >();
  const [isEventsLoading, setIsEventsLoading] = useState(true);
  const [error, setError] = useState<string | undefined>();
  const [query, setQuery] = useState<string>("");
  const [activeQuery, setActiveQuery] = useState<string>("");
  const [filterMode, setFilterMode] = useState<FilterMode>(initialFilter);
  const [sortMode, setSortMode] = useState<SortMode>("default");

  useEffect(() => {
    const paramFilter = searchParams.get("filter");
    if (paramFilter === "saved") {
      setFilterMode("saved");
    } else if (!paramFilter) {
      setFilterMode("all");
    }
  }, [searchParams]);

  const loadEvents = useCallback(
    async (searchQuery: string, targetPage: number) => {
      try {
        setIsEventsLoading(true);
        setError(undefined);
        const trimmed = searchQuery.trim();
        if (trimmed.length > 0) {
          setPublishedEvents(await searchPublishedEvents(trimmed, targetPage));
        } else {
          setPublishedEvents(await listPublishedEvents(targetPage));
        }
      } catch (err) {
        if (err instanceof Error) {
          setError(err.message);
        } else if (typeof err === "string") {
          setError(err);
        } else {
          setError("An unknown error has occurred");
        }
      } finally {
        setIsEventsLoading(false);
      }
    },
    [],
  );

  // Debounce live search input
  useEffect(() => {
    const timer = window.setTimeout(() => {
      const trimmed = query.trim();
      if (trimmed !== activeQuery) {
        setPage(0);
        setActiveQuery(trimmed);
      }
    }, 300);
    return () => window.clearTimeout(timer);
  }, [query, activeQuery]);

  useEffect(() => {
    loadEvents(activeQuery, page);
  }, [activeQuery, page, loadEvents]);

  const handleSearchSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = query.trim();
    if (page !== 0) {
      setPage(0);
    }
    if (trimmed === activeQuery && page === 0) {
      loadEvents(trimmed, 0);
    } else {
      setActiveQuery(trimmed);
    }
  };

  const handleClearSearch = () => {
    setQuery("");
    setActiveQuery("");
    setPage(0);
  };

  const handleFilterChange = (mode: FilterMode) => {
    setFilterMode(mode);
    if (mode === "saved") {
      setSearchParams({ filter: "saved" });
    } else {
      setSearchParams({});
    }
  };

  const displayedEvents = useMemo(() => {
    const items = [...(publishedEvents?.content ?? [])];
    const filtered =
      filterMode === "saved"
        ? items.filter((event) => savedIds.includes(event.id))
        : items;

    if (sortMode === "soonest") {
      return filtered.sort((a, b) => {
        const aTime = a.start ? new Date(a.start).getTime() : Infinity;
        const bTime = b.start ? new Date(b.start).getTime() : Infinity;
        return aTime - bTime;
      });
    }
    if (sortMode === "name") {
      return filtered.sort((a, b) => a.name.localeCompare(b.name));
    }
    return filtered;
  }, [publishedEvents?.content, filterMode, savedIds, sortMode]);

  return (
    <div className="min-h-screen flex flex-col bg-zinc-950 text-zinc-100">
      <NavBar variant="public" />

      <main className="flex-1">
        {/* Hero Section */}
        <section className="container mx-auto px-4 pt-6 pb-8">
          <div className="relative overflow-hidden rounded-2xl border border-zinc-800/80 bg-[url(/organizers-landing-hero.png)] bg-cover bg-center">
            <div className="bg-gradient-to-r from-zinc-950/92 via-zinc-950/80 to-purple-950/60 px-6 py-12 sm:px-10 sm:py-16 md:px-14 md:py-20">
              <div className="max-w-2xl space-y-5">
                <div className="inline-flex items-center gap-2 rounded-full border border-purple-500/30 bg-purple-500/15 px-3 py-1 text-xs font-medium text-purple-200">
                  <Sparkles className="h-3.5 w-3.5" />
                  <span>Instant QR Tickets</span>
                </div>

                <h1 className="text-3xl sm:text-4xl md:text-5xl font-bold tracking-tight text-white leading-tight">
                  Discover &amp; Book Your Next{" "}
                  <span className="bg-gradient-to-r from-purple-400 to-indigo-300 bg-clip-text text-transparent">
                    Live Experience
                  </span>
                </h1>

                <p className="text-sm sm:text-base text-zinc-300 max-w-xl">
                  Browse upcoming concerts, conferences, and local gatherings.
                  Grab your pass in seconds and enter effortlessly with a QR
                  code.
                </p>

                <form
                  onSubmit={handleSearchSubmit}
                  className="flex flex-col sm:flex-row gap-2.5 max-w-xl pt-1"
                >
                  <div className="relative flex-1">
                    <Search className="pointer-events-none absolute left-3.5 top-1/2 -translate-y-1/2 h-4 w-4 text-zinc-400" />
                    <Input
                      className="h-11 bg-zinc-950/85 border-zinc-700/80 pl-10 pr-9 text-white placeholder:text-zinc-400 focus-visible:border-purple-500 focus-visible:ring-purple-500/30"
                      placeholder="Search by event name, venue, or description..."
                      value={query}
                      onChange={(e) => setQuery(e.target.value)}
                    />
                    {query && (
                      <button
                        type="button"
                        aria-label="Clear search"
                        onClick={handleClearSearch}
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-zinc-400 hover:text-white cursor-pointer"
                      >
                        <X className="h-4 w-4" />
                      </button>
                    )}
                  </div>
                  <Button
                    type="submit"
                    className="h-11 px-6 bg-purple-600 hover:bg-purple-500 text-white font-medium cursor-pointer shrink-0"
                  >
                    Search
                  </Button>
                </form>
              </div>
            </div>
          </div>
        </section>

        {/* Events Toolbar + Grid */}
        <section className="container mx-auto px-4 pb-12">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
            <div className="flex items-center gap-2 flex-wrap">
              <button
                type="button"
                onClick={() => handleFilterChange("all")}
                className={`inline-flex items-center gap-1.5 rounded-full px-4 py-1.5 text-sm font-medium border transition-colors cursor-pointer ${
                  filterMode === "all"
                    ? "bg-purple-600 border-purple-500 text-white"
                    : "bg-zinc-900 border-zinc-800 text-zinc-300 hover:border-zinc-700 hover:text-white"
                }`}
              >
                <CalendarDays className="h-3.5 w-3.5" />
                <span>All Events</span>
                {publishedEvents && (
                  <span className="ml-0.5 text-xs opacity-80">
                    ({publishedEvents.totalElements})
                  </span>
                )}
              </button>

              <button
                type="button"
                onClick={() => handleFilterChange("saved")}
                className={`inline-flex items-center gap-1.5 rounded-full px-4 py-1.5 text-sm font-medium border transition-colors cursor-pointer ${
                  filterMode === "saved"
                    ? "bg-rose-600 border-rose-500 text-white"
                    : "bg-zinc-900 border-zinc-800 text-zinc-300 hover:border-zinc-700 hover:text-white"
                }`}
              >
                <Heart
                  className={`h-3.5 w-3.5 ${
                    filterMode === "saved" || savedCount > 0
                      ? "fill-current"
                      : ""
                  }`}
                />
                <span>Saved</span>
                <span className="ml-0.5 text-xs opacity-80">
                  ({savedCount})
                </span>
              </button>

              {activeQuery && (
                <span className="inline-flex items-center gap-1.5 rounded-full bg-zinc-900 border border-zinc-800 px-3 py-1 text-xs text-zinc-300">
                  Results for &ldquo;{activeQuery}&rdquo;
                  <button
                    type="button"
                    aria-label="Remove search filter"
                    onClick={handleClearSearch}
                    className="text-zinc-500 hover:text-white cursor-pointer"
                  >
                    <X className="h-3 w-3" />
                  </button>
                </span>
              )}
            </div>

            <div className="flex items-center gap-2 text-sm text-zinc-400">
              <ArrowUpDown className="h-4 w-4 shrink-0" />
              <select
                aria-label="Sort events"
                value={sortMode}
                onChange={(e) => setSortMode(e.target.value as SortMode)}
                className="rounded-lg border border-zinc-800 bg-zinc-900 px-3 py-1.5 text-sm text-zinc-200 focus:border-purple-500 focus:outline-none cursor-pointer"
              >
                <option value="default">Sort: Featured</option>
                <option value="soonest">Sort: Soonest first</option>
                <option value="name">Sort: Name (A–Z)</option>
              </select>
            </div>
          </div>

          {error && (
            <Alert
              variant="destructive"
              className="bg-zinc-900 border-red-500/40 text-red-200 max-w-2xl mx-auto mb-6"
            >
              <AlertCircle className="h-4 w-4 text-red-400" />
              <AlertTitle>Could not load events</AlertTitle>
              <AlertDescription className="flex items-center justify-between gap-4">
                <span>{error}</span>
                <Button
                  size="sm"
                  variant="outline"
                  className="border-red-500/40 bg-transparent text-red-200 hover:bg-red-500/10 cursor-pointer"
                  onClick={() => loadEvents(activeQuery, page)}
                >
                  Retry
                </Button>
              </AlertDescription>
            </Alert>
          )}

          {isEventsLoading ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
              {Array.from({ length: 4 }).map((_, index) => (
                <EventCardSkeleton key={index} />
              ))}
            </div>
          ) : displayedEvents.length === 0 ? (
            <div className="rounded-2xl border border-dashed border-zinc-800 bg-zinc-900/40 px-6 py-16 text-center">
              <div className="mx-auto mb-4 flex h-12 w-12 items-center justify-center rounded-full bg-zinc-800/80 text-zinc-400">
                {filterMode === "saved" ? (
                  <Heart className="h-6 w-6" />
                ) : (
                  <CalendarDays className="h-6 w-6" />
                )}
              </div>
              <h2 className="text-lg font-semibold text-white mb-1">
                {filterMode === "saved"
                  ? "No saved events on this page"
                  : "No events found"}
              </h2>
              <p className="text-sm text-zinc-400 max-w-md mx-auto mb-5">
                {filterMode === "saved"
                  ? "Tap the heart icon on any event card to bookmark it here for quick access later."
                  : activeQuery
                    ? `We couldn't find any published events matching "${activeQuery}". Try another search term.`
                    : "There are no published events available right now. Check back soon!"}
              </p>
              <div className="flex justify-center gap-3">
                {filterMode === "saved" && (
                  <Button
                    variant="outline"
                    className="border-zinc-700 bg-zinc-900 text-zinc-100 hover:bg-zinc-800 cursor-pointer"
                    onClick={() => handleFilterChange("all")}
                  >
                    Show All Events
                  </Button>
                )}
                {activeQuery && (
                  <Button
                    variant="outline"
                    className="border-zinc-700 bg-zinc-900 text-zinc-100 hover:bg-zinc-800 cursor-pointer"
                    onClick={handleClearSearch}
                  >
                    Clear search
                  </Button>
                )}
                {!activeQuery && filterMode === "all" && (
                  <Link to="/organizers">
                    <Button className="bg-purple-600 hover:bg-purple-500 text-white cursor-pointer">
                      Host an Event
                    </Button>
                  </Link>
                )}
              </div>
            </div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
              {displayedEvents.map((publishedEvent) => (
                <PublishedEventCard
                  publishedEvent={publishedEvent}
                  key={publishedEvent.id}
                />
              ))}
            </div>
          )}

          {publishedEvents && !isEventsLoading && (
            <div className="w-full flex justify-center pt-10">
              <SimplePagination
                pagination={publishedEvents}
                onPageChange={setPage}
              />
            </div>
          )}
        </section>
      </main>

      <PageFooter />
    </div>
  );
};

export default AttendeeLandingPage;
