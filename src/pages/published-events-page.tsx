import { LoadingScreen } from "@/components/loading-screen";
import NavBar from "@/components/nav-bar";
import { PageFooter } from "@/components/page-footer";
import RandomEventImage from "@/components/random-event-image";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import { useToast } from "@/components/ui/toast-provider";
import {
  PublishedEventDetails,
  PublishedEventTicketTypeDetails,
} from "@/domain/domain";
import { useSavedEvents } from "@/hooks/use-saved-events";
import { useRoles } from "@/hooks/use-roles";
import { createStaffRequest, getPublishedEvent } from "@/lib/api";
import {
  copyToClipboard,
  downloadCalendarInvite,
  formatCurrency,
} from "@/lib/event-utils";
import { format } from "date-fns";
import {
  AlertCircle,
  ArrowLeft,
  Calendar,
  CalendarPlus,
  Check,
  Heart,
  MapPin,
  Share2,
  ShieldCheck,
  Ticket,
  UserPlus,
} from "lucide-react";
import { useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { Link, useParams } from "react-router";

const PublishedEventsPage: React.FC = () => {
  const { id } = useParams();
  const { isAuthenticated, user, signinRedirect } = useAuth();
  const { isOrganizer } = useRoles();
  const { isSaved, toggleSaved } = useSavedEvents();
  const { toast } = useToast();

  const [error, setError] = useState<string | undefined>();
  const [publishedEvent, setPublishedEvent] = useState<
    PublishedEventDetails | undefined
  >();
  const [selectedTicketType, setSelectedTicketType] = useState<
    PublishedEventTicketTypeDetails | undefined
  >();
  const [copied, setCopied] = useState(false);
  const [requestingStaff, setRequestingStaff] = useState(false);

  useEffect(() => {
    if (!id) {
      setError("Event ID must be provided.");
      return;
    }

    const fetchDetails = async () => {
      try {
        setError(undefined);
        const eventData = await getPublishedEvent(id);
        setPublishedEvent(eventData);
        if (eventData.ticketTypes.length > 0) {
          setSelectedTicketType(eventData.ticketTypes[0]);
        }
      } catch (err) {
        if (err instanceof Error) {
          setError(err.message);
        } else if (typeof err === "string") {
          setError(err);
        } else {
          setError("An unknown error has occurred");
        }
      }
    };
    fetchDetails();
  }, [id]);

  const handleShare = async () => {
    if (!publishedEvent) return;
    const url = `${window.location.origin}/events/${publishedEvent.id}`;
    const ok = await copyToClipboard(url);
    if (ok) {
      setCopied(true);
      toast("Event link copied to clipboard");
      window.setTimeout(() => setCopied(false), 1800);
    } else {
      toast("Could not copy event link", "error");
    }
  };

  const handleAddToCalendar = () => {
    if (!publishedEvent) return;
    const ok = downloadCalendarInvite({
      id: publishedEvent.id,
      title: publishedEvent.name,
      venue: publishedEvent.venue,
      description: publishedEvent.description,
      start: publishedEvent.start,
      end: publishedEvent.end,
    });
    if (ok) {
      toast("Calendar invite (.ics) downloaded");
    } else {
      toast("This event does not have a start date yet", "info");
    }
  };

  const handleSave = () => {
    if (!publishedEvent) return;
    const savedNow = toggleSaved(publishedEvent.id);
    toast(
      savedNow
        ? `Saved "${publishedEvent.name}"`
        : "Removed from saved events",
      "info",
    );
  };

  const handleRequestStaff = async () => {
    if (!publishedEvent) return;
    if (!isAuthenticated || !user?.access_token) {
      void signinRedirect();
      return;
    }
    try {
      setRequestingStaff(true);
      await createStaffRequest(user.access_token, publishedEvent.id);
      toast("Staff request submitted! Waiting for organizer approval.");
    } catch (err) {
      toast(
        err instanceof Error ? err.message : "Unable to submit staff request",
        "error",
      );
    } finally {
      setRequestingStaff(false);
    }
  };

  if (error) {
    return (
      <div className="min-h-screen flex flex-col bg-zinc-950 text-zinc-100">
        <NavBar variant="public" />
        <main className="flex-1 container mx-auto px-4 py-12 max-w-xl space-y-5">
          <Link
            to="/"
            className="inline-flex items-center gap-2 text-sm text-zinc-400 hover:text-white transition-colors"
          >
            <ArrowLeft className="h-4 w-4" />
            Back to Events
          </Link>
          <Alert
            variant="destructive"
            className="bg-zinc-900 border-red-500/40 text-red-200"
          >
            <AlertCircle className="h-4 w-4 text-red-400" />
            <AlertTitle>Event unavailable</AlertTitle>
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        </main>
        <PageFooter />
      </div>
    );
  }

  if (!publishedEvent) {
    return <LoadingScreen label="Loading event details..." />;
  }

  const saved = isSaved(publishedEvent.id);

  return (
    <div className="min-h-screen flex flex-col bg-zinc-950 text-zinc-100">
      <NavBar variant="public" />

      <main className="flex-1 container mx-auto px-4 py-8 max-w-6xl">
        <Link
          to="/"
          className="inline-flex items-center gap-2 text-sm text-zinc-400 hover:text-white transition-colors mb-6"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to Events
        </Link>

        {/* Event Hero */}
        <section className="rounded-2xl border border-zinc-800 bg-zinc-900/70 overflow-hidden mb-10">
          <div className="grid grid-cols-1 lg:grid-cols-12">
            <div className="lg:col-span-7 p-6 sm:p-8 flex flex-col justify-between gap-6">
              <div className="space-y-4">
                <div className="inline-flex items-center gap-1.5 rounded-full border border-emerald-500/30 bg-emerald-500/10 px-3 py-1 text-xs font-medium text-emerald-300">
                  <Ticket className="h-3.5 w-3.5" />
                  <span>Tickets Available</span>
                </div>

                <h1 className="text-3xl sm:text-4xl font-bold tracking-tight text-white">
                  {publishedEvent.name}
                </h1>

                <div className="space-y-2.5 text-sm sm:text-base text-zinc-300">
                  <p className="flex items-start gap-2.5">
                    <MapPin className="h-5 w-5 shrink-0 text-purple-400 mt-0.5" />
                    <span>{publishedEvent.venue}</span>
                  </p>
                  <p className="flex items-start gap-2.5">
                    <Calendar className="h-5 w-5 shrink-0 text-purple-400 mt-0.5" />
                    <span>
                      {publishedEvent.start
                        ? format(new Date(publishedEvent.start), "PPP 'at' p")
                        : "Date TBD"}
                      {publishedEvent.end
                        ? ` — ${format(new Date(publishedEvent.end), "PPP 'at' p")}`
                        : ""}
                    </span>
                  </p>
                </div>

                {publishedEvent.description && (
                  <p className="text-sm sm:text-base text-zinc-400 leading-relaxed pt-2 whitespace-pre-line">
                    {publishedEvent.description}
                  </p>
                )}
              </div>

              <div className="flex flex-wrap gap-2.5 pt-2">
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={handleSave}
                  className={`cursor-pointer ${
                    saved
                      ? "border-rose-500/50 bg-rose-500/15 text-rose-200 hover:bg-rose-500/25"
                      : "border-zinc-700 bg-zinc-900 text-zinc-200 hover:bg-zinc-800"
                  }`}
                >
                  <Heart
                    className={`h-4 w-4 mr-1.5 ${saved ? "fill-current" : ""}`}
                  />
                  {saved ? "Saved" : "Save Event"}
                </Button>

                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={handleShare}
                  className="border-zinc-700 bg-zinc-900 text-zinc-200 hover:bg-zinc-800 cursor-pointer"
                >
                  {copied ? (
                    <Check className="h-4 w-4 mr-1.5 text-emerald-400" />
                  ) : (
                    <Share2 className="h-4 w-4 mr-1.5" />
                  )}
                  {copied ? "Link Copied" : "Share"}
                </Button>

                {publishedEvent.start && (
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={handleAddToCalendar}
                    className="border-zinc-700 bg-zinc-900 text-zinc-200 hover:bg-zinc-800 cursor-pointer"
                  >
                    <CalendarPlus className="h-4 w-4 mr-1.5" />
                    Add to Calendar
                  </Button>
                )}

                {!isOrganizer && (
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    disabled={requestingStaff}
                    onClick={handleRequestStaff}
                    className="border-purple-500/40 bg-purple-500/10 text-purple-200 hover:bg-purple-500/20 cursor-pointer"
                  >
                    <UserPlus className="h-4 w-4 mr-1.5" />
                    {requestingStaff ? "Requesting..." : "Join as Staff"}
                  </Button>
                )}
              </div>
            </div>

            <div className="lg:col-span-5 relative min-h-[240px] lg:min-h-full bg-zinc-800">
              <RandomEventImage
                seed={publishedEvent.id}
                alt={publishedEvent.name}
                className="w-full h-full object-cover"
              />
              <div className="absolute inset-0 bg-gradient-to-t lg:bg-gradient-to-l from-transparent via-transparent to-zinc-900/50" />
            </div>
          </div>
        </section>

        {/* Ticket Selection */}
        <section>
          <div className="mb-6">
            <h2 className="text-2xl font-bold text-white">Select a Ticket</h2>
            <p className="text-sm text-zinc-400 mt-1">
              Choose your preferred tier to continue to checkout.
            </p>
          </div>

          {publishedEvent.ticketTypes.length === 0 ? (
            <div className="rounded-xl border border-dashed border-zinc-800 bg-zinc-900/40 p-10 text-center text-zinc-400">
              No tickets are currently available for this event.
            </div>
          ) : (
            <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
              {/* Tiers List */}
              <div className="lg:col-span-7 space-y-3">
                {publishedEvent.ticketTypes.map((ticketType) => {
                  const isSelected = selectedTicketType?.id === ticketType.id;
                  return (
                    <Card
                      key={ticketType.id}
                      onClick={() => setSelectedTicketType(ticketType)}
                      className={`py-0 cursor-pointer transition-all ${
                        isSelected
                          ? "bg-purple-950/30 border-purple-500 ring-1 ring-purple-500/40 text-white"
                          : "bg-zinc-900/80 border-zinc-800 hover:border-zinc-700 hover:bg-zinc-900 text-zinc-100"
                      }`}
                    >
                      <CardHeader className="p-5 pb-2">
                        <div className="flex justify-between items-start gap-4">
                          <div className="flex items-center gap-3">
                            <span
                              className={`flex h-5 w-5 shrink-0 items-center justify-center rounded-full border ${
                                isSelected
                                  ? "border-purple-400 bg-purple-500 text-white"
                                  : "border-zinc-600"
                              }`}
                            >
                              {isSelected && <Check className="h-3 w-3" />}
                            </span>
                            <h3 className="text-lg font-semibold">
                              {ticketType.name}
                            </h3>
                          </div>
                          <span className="text-xl font-bold text-white shrink-0">
                            {formatCurrency(ticketType.price)}
                          </span>
                        </div>
                      </CardHeader>
                      {ticketType.description && (
                        <CardContent className="px-5 pb-5 pl-13">
                          <p className="text-zinc-400 text-sm leading-relaxed">
                            {ticketType.description}
                          </p>
                        </CardContent>
                      )}
                    </Card>
                  );
                })}
              </div>

              {/* Sticky Summary */}
              <div className="lg:col-span-5 lg:sticky lg:top-24">
                {selectedTicketType && (
                  <div className="rounded-2xl border border-zinc-800 bg-zinc-900/90 p-6 space-y-5 shadow-xl shadow-black/40">
                    <div>
                      <p className="text-xs uppercase tracking-wider text-zinc-400 font-medium mb-1">
                        Selected Ticket
                      </p>
                      <h3 className="text-2xl font-bold text-white">
                        {selectedTicketType.name}
                      </h3>
                    </div>

                    {selectedTicketType.description && (
                      <p className="text-sm text-zinc-400 leading-relaxed">
                        {selectedTicketType.description}
                      </p>
                    )}

                    <div className="border-t border-zinc-800 pt-4 flex items-baseline justify-between">
                      <span className="text-sm text-zinc-400">
                        Price per ticket
                      </span>
                      <span className="text-3xl font-bold text-white">
                        {formatCurrency(selectedTicketType.price)}
                      </span>
                    </div>

                    <Link
                      to={`/events/${publishedEvent.id}/purchase/${selectedTicketType.id}`}
                      className="block"
                    >
                      <Button className="w-full h-11 bg-purple-600 hover:bg-purple-500 text-white font-semibold cursor-pointer">
                        Continue to Checkout
                      </Button>
                    </Link>

                    <div className="flex items-center justify-center gap-2 text-xs text-zinc-400">
                      <ShieldCheck className="h-4 w-4 text-emerald-400 shrink-0" />
                      <span>Instant digital QR code delivered after checkout</span>
                    </div>
                  </div>
                )}
              </div>
            </div>
          )}
        </section>
      </main>

      <PageFooter />
    </div>
  );
};

export default PublishedEventsPage;
