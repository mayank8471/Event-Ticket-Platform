import NavBar from "@/components/nav-bar";
import { PageFooter } from "@/components/page-footer";
import { Button } from "@/components/ui/button";
import {
  ArrowRight,
  CalendarPlus,
  QrCode,
  ShieldCheck,
  Ticket,
} from "lucide-react";
import { useNavigate } from "react-router";

const FEATURES = [
  {
    icon: CalendarPlus,
    title: "Launch Events Fast",
    description:
      "Configure dates, venue details, sales windows, and multiple ticket tiers in one clean workflow.",
  },
  {
    icon: Ticket,
    title: "Digital QR Tickets",
    description:
      "Every purchase automatically generates a unique QR code pass ready to display, download, or print.",
  },
  {
    icon: QrCode,
    title: "Live Entry Scanning",
    description:
      "Check attendees in using your device camera or manual ticket ID lookup with instant validation status.",
  },
];

const OrganizersLandingPage: React.FC = () => {
  const navigate = useNavigate();

  return (
    <div className="min-h-screen flex flex-col bg-zinc-950 text-zinc-100">
      <NavBar variant="public" />

      <main className="flex-1 container mx-auto px-4 py-12 md:py-20">
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-12 max-w-6xl mx-auto items-center">
          {/* Left Column */}
          <div className="space-y-6">
            <div className="inline-flex items-center gap-2 rounded-full border border-purple-500/30 bg-purple-500/10 px-3 py-1 text-xs font-medium text-purple-300">
              <ShieldCheck className="h-3.5 w-3.5" />
              <span>Built for Organizers &amp; Venue Staff</span>
            </div>

            <h1 className="text-4xl sm:text-5xl font-bold tracking-tight text-white leading-[1.1]">
              Create, Manage, and Sell Event Tickets with Ease
            </h1>

            <p className="text-lg text-zinc-400 leading-relaxed max-w-xl">
              A complete platform for event organizers to publish events, manage
              ticket inventory, and validate attendees at the door using QR
              codes.
            </p>

            <div className="flex flex-wrap gap-3 pt-2">
              <Button
                size="lg"
                className="bg-purple-600 hover:bg-purple-500 text-white cursor-pointer"
                onClick={() => navigate("/dashboard/events")}
              >
                Create an Event
                <ArrowRight className="ml-2 h-4 w-4" />
              </Button>
              <Button
                size="lg"
                variant="outline"
                className="border-zinc-700 bg-zinc-900 text-zinc-100 hover:bg-zinc-800 cursor-pointer"
                onClick={() => navigate("/")}
              >
                Browse Events
              </Button>
            </div>
          </div>

          {/* Right Column */}
          <div className="relative">
            <div className="absolute -inset-4 rounded-3xl bg-purple-600/15 blur-3xl pointer-events-none" />
            <div className="relative rounded-2xl overflow-hidden border border-zinc-800 aspect-[4/3] w-full shadow-2xl shadow-black/60">
              <img
                src="/organizers-landing-hero.png"
                alt="A live concert event"
                className="w-full h-full object-cover"
              />
              <div className="absolute inset-0 bg-gradient-to-t from-zinc-950/70 via-transparent to-transparent" />
            </div>
          </div>
        </div>

        {/* Highlights */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-5 max-w-6xl mx-auto mt-16 md:mt-24">
          {FEATURES.map(({ icon: Icon, title, description }) => (
            <div
              key={title}
              className="rounded-2xl border border-zinc-800 bg-zinc-900/60 p-6 space-y-3 hover:border-purple-500/40 transition-colors"
            >
              <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-purple-500/15 border border-purple-500/30 text-purple-300">
                <Icon className="h-5 w-5" />
              </div>
              <h2 className="text-lg font-semibold text-white">{title}</h2>
              <p className="text-sm text-zinc-400 leading-relaxed">
                {description}
              </p>
            </div>
          ))}
        </div>
      </main>

      <PageFooter />
    </div>
  );
};

export default OrganizersLandingPage;
