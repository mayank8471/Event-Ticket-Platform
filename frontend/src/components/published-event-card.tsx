import { PublishedEventSummary } from "@/domain/domain";
import { Card } from "./ui/card";
import { ArrowUpRight, Calendar, Check, Heart, MapPin, Share2 } from "lucide-react";
import { format } from "date-fns";
import { Link } from "react-router";
import RandomEventImage from "./random-event-image";
import { useState } from "react";
import { useSavedEvents } from "@/hooks/use-saved-events";
import { useToast } from "./ui/toast-provider";
import { copyToClipboard } from "@/lib/event-utils";

interface PublishedEventCardProperties {
  publishedEvent: PublishedEventSummary;
}

const PublishedEventCard: React.FC<PublishedEventCardProperties> = ({
  publishedEvent,
}) => {
  const { isSaved, toggleSaved } = useSavedEvents();
  const { toast } = useToast();
  const [copied, setCopied] = useState(false);

  const liked = isSaved(publishedEvent.id);

  const handleToggleLike = (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();
    const nowSaved = toggleSaved(publishedEvent.id);
    toast(
      nowSaved ? `Saved "${publishedEvent.name}"` : `Removed from saved events`,
      "info",
    );
  };

  const handleShare = async (e: React.MouseEvent) => {
    e.preventDefault();
    e.stopPropagation();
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

  const dateLabel = (() => {
    if (publishedEvent.start && publishedEvent.end) {
      const start = format(new Date(publishedEvent.start), "MMM d, yyyy");
      const end = format(new Date(publishedEvent.end), "MMM d, yyyy");
      return start === end ? start : `${format(new Date(publishedEvent.start), "MMM d")} – ${end}`;
    }
    if (publishedEvent.start) {
      return format(new Date(publishedEvent.start), "MMM d, yyyy");
    }
    return "Dates TBD";
  })();

  const isUpcoming = publishedEvent.start
    ? new Date(publishedEvent.start).getTime() > Date.now()
    : false;

  return (
    <Link to={`/events/${publishedEvent.id}`} className="group block h-full">
      <Card className="h-full flex flex-col py-0 gap-0 overflow-hidden bg-zinc-900/90 border-zinc-800 text-zinc-100 hover:border-purple-500/60 hover:bg-zinc-900 hover:-translate-y-0.5 hover:shadow-xl hover:shadow-purple-950/30 transition-all duration-200">
        {/* Card Image */}
        <div className="relative aspect-[16/10] w-full overflow-hidden bg-zinc-800">
          <RandomEventImage
            seed={publishedEvent.id}
            alt={publishedEvent.name}
            className="w-full h-full object-cover transition-transform duration-300 group-hover:scale-105"
          />
          <div className="absolute inset-0 bg-gradient-to-t from-zinc-950/80 via-transparent to-transparent" />

          {isUpcoming && (
            <span className="absolute top-3 left-3 rounded-full bg-zinc-950/75 backdrop-blur-sm border border-purple-500/40 px-2.5 py-0.5 text-[11px] font-medium text-purple-200">
              Upcoming
            </span>
          )}

          <button
            type="button"
            aria-label={liked ? "Remove from saved events" : "Save event"}
            onClick={handleToggleLike}
            className={`absolute top-3 right-3 flex h-8 w-8 items-center justify-center rounded-full backdrop-blur-sm border transition-all cursor-pointer ${
              liked
                ? "bg-rose-500/90 border-rose-400 text-white"
                : "bg-zinc-950/70 border-zinc-700/70 text-zinc-200 hover:bg-zinc-900 hover:text-rose-400"
            }`}
          >
            <Heart className={`h-4 w-4 ${liked ? "fill-current" : ""}`} />
          </button>
        </div>

        {/* Body */}
        <div className="flex flex-1 flex-col p-4">
          <h3 className="text-base font-semibold text-white group-hover:text-purple-300 transition-colors line-clamp-1 mb-2.5">
            {publishedEvent.name}
          </h3>

          <div className="space-y-1.5 text-sm text-zinc-400 flex-1">
            <div className="flex gap-2 items-center">
              <MapPin className="w-4 h-4 shrink-0 text-purple-400/90" />
              <span className="truncate">{publishedEvent.venue}</span>
            </div>
            <div className="flex gap-2 items-center">
              <Calendar className="w-4 h-4 shrink-0 text-purple-400/90" />
              <span className="truncate">{dateLabel}</span>
            </div>
          </div>

          {/* Footer */}
          <div className="mt-4 pt-3 border-t border-zinc-800/90 flex items-center justify-between">
            <span className="inline-flex items-center gap-1 text-xs font-medium text-purple-300 group-hover:text-purple-200">
              View tickets
              <ArrowUpRight className="h-3.5 w-3.5 transition-transform group-hover:translate-x-0.5 group-hover:-translate-y-0.5" />
            </span>

            <button
              type="button"
              aria-label="Copy event link"
              onClick={handleShare}
              className={`inline-flex items-center gap-1 rounded-md px-2 py-1 text-xs transition-colors cursor-pointer ${
                copied
                  ? "text-emerald-400 bg-emerald-500/10"
                  : "text-zinc-400 hover:text-white hover:bg-zinc-800"
              }`}
            >
              {copied ? (
                <>
                  <Check className="h-3.5 w-3.5" />
                  <span>Copied</span>
                </>
              ) : (
                <>
                  <Share2 className="h-3.5 w-3.5" />
                  <span>Share</span>
                </>
              )}
            </button>
          </div>
        </div>
      </Card>
    </Link>
  );
};

export default PublishedEventCard;
