import { Ticket } from "lucide-react";
import { Link } from "react-router";

export function PageFooter() {
  return (
    <footer className="no-print border-t border-zinc-800/80 bg-zinc-950/90 mt-auto">
      <div className="container mx-auto px-4 py-6 flex flex-col sm:flex-row items-center justify-between gap-4 text-sm text-zinc-400">
        <div className="flex items-center gap-2">
          <div className="flex h-6 w-6 items-center justify-center rounded-md bg-purple-600/20 border border-purple-500/30">
            <Ticket className="h-3.5 w-3.5 text-purple-400" />
          </div>
          <span className="font-medium text-zinc-300">
            Event Ticket Platform
          </span>
        </div>

        <div className="flex flex-wrap items-center gap-5">
          <Link to="/" className="hover:text-white transition-colors">
            Browse Events
          </Link>
          <Link to="/organizers" className="hover:text-white transition-colors">
            For Organizers
          </Link>
          <Link
            to="/dashboard/tickets"
            className="hover:text-white transition-colors"
          >
            My Tickets
          </Link>
        </div>
      </div>
    </footer>
  );
}
