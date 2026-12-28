import { useAuth } from "react-oidc-context";
import { Avatar, AvatarFallback } from "./ui/avatar";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "./ui/dropdown-menu";
import { Button } from "./ui/button";
import {
  BarChart3,
  CalendarDays,
  Heart,
  LogOut,
  Menu,
  QrCode,
  Ticket,
  X,
} from "lucide-react";
import { useRoles } from "@/hooks/use-roles";
import { useSavedEvents } from "@/hooks/use-saved-events";
import { Link, useLocation } from "react-router";
import { useState } from "react";

interface NavBarProps {
  variant?: "auto" | "public" | "dashboard";
}

const NavBar: React.FC<NavBarProps> = ({ variant = "auto" }) => {
  const { isAuthenticated, user, signinRedirect, signoutRedirect } = useAuth();
  const { isOrganizer, isStaff, isCustomer, isAdmin } = useRoles();
  const { savedCount } = useSavedEvents();
  const location = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);

  const isDashboard =
    variant === "dashboard" ||
    (variant === "auto" && location.pathname.startsWith("/dashboard"));

  const isActive = (path: string, exact = false) => {
    if (exact) return location.pathname === path;
    return (
      location.pathname === path || location.pathname.startsWith(`${path}/`)
    );
  };

  const navLinkClass = (active: boolean) =>
    `inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-sm font-medium transition-colors ${
      active
        ? "bg-purple-500/15 text-purple-300 border border-purple-500/30"
        : "text-zinc-300 hover:text-white hover:bg-zinc-800/70 border border-transparent"
    }`;

  const links = (
    <>
      <Link
        to="/"
        onClick={() => setMobileOpen(false)}
        className={navLinkClass(isActive("/", true))}
      >
        <CalendarDays className="h-4 w-4" />
        <span>Browse Events</span>
      </Link>
      {!isDashboard && (
        <Link
          to="/organizers"
          onClick={() => setMobileOpen(false)}
          className={navLinkClass(isActive("/organizers"))}
        >
          <span>For Organizers</span>
        </Link>
      )}
      {isAuthenticated && isOrganizer && (
        <Link
          to="/dashboard/events"
          onClick={() => setMobileOpen(false)}
          className={navLinkClass(isActive("/dashboard/events"))}
        >
          <span>My Events</span>
        </Link>
      )}
      {isAuthenticated && (isStaff || isOrganizer) && (
        <Link
          to="/dashboard/validate-qr"
          onClick={() => setMobileOpen(false)}
          className={navLinkClass(isActive("/dashboard/validate-qr"))}
        >
          <QrCode className="h-4 w-4" />
          <span>Validate QR</span>
        </Link>
      )}
      {isAuthenticated && (
        <Link
          to="/dashboard/tickets"
          onClick={() => setMobileOpen(false)}
          className={navLinkClass(isActive("/dashboard/tickets"))}
        >
          <Ticket className="h-4 w-4" />
          <span>My Tickets</span>
        </Link>
      )}
      {isAuthenticated && isCustomer && !isOrganizer && (
        <Link
          to="/organizer/application"
          onClick={() => setMobileOpen(false)}
          className={navLinkClass(isActive("/organizer/application"))}
        >
          <span>Become an Organizer</span>
        </Link>
      )}
      {isAuthenticated && isAdmin && (
        <Link
          to="/admin/organizer-applications"
          onClick={() => setMobileOpen(false)}
          className={navLinkClass(isActive("/admin/organizer-applications"))}
        >
          <span>Review Applications</span>
        </Link>
      )}
      {isAuthenticated && (isCustomer || isStaff) && (
        <Link
          to="/staff/invitations"
          onClick={() => setMobileOpen(false)}
          className={navLinkClass(isActive("/staff/invitations"))}
        >
          <span>Staff Requests</span>
        </Link>
      )}
    </>
  );

  const initials =
    user?.profile?.preferred_username?.slice(0, 2).toUpperCase() || "EV";

  const primaryRoleLabel = isOrganizer
    ? "Organizer"
    : isStaff
      ? "Staff"
      : "Attendee";

  return (
    <header className="no-print sticky top-0 z-40 border-b border-zinc-800/80 bg-zinc-950/85 backdrop-blur-md">
      <div className="container mx-auto px-4">
        <div className="flex h-16 items-center justify-between gap-4">
          <div className="flex items-center gap-6">
            <Link
              to="/"
              className="flex items-center gap-2.5 text-white group shrink-0"
            >
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-gradient-to-br from-purple-500 to-indigo-600 shadow-lg shadow-purple-500/20 group-hover:shadow-purple-500/40 transition-shadow">
                <Ticket className="h-4 w-4 text-white" />
              </div>
              <span className="text-base sm:text-lg font-bold tracking-tight">
                Event Ticket Platform
              </span>
            </Link>

            <nav className="hidden md:flex items-center gap-1">{links}</nav>
          </div>

          <div className="flex items-center gap-2.5">
            {savedCount > 0 && (
              <Link
                to="/?filter=saved"
                title="Saved events"
                className="hidden sm:inline-flex items-center gap-1.5 rounded-lg border border-zinc-800 bg-zinc-900/70 px-2.5 py-1.5 text-xs font-medium text-zinc-300 hover:border-purple-500/40 hover:text-white transition-colors"
              >
                <Heart className="h-3.5 w-3.5 text-rose-400 fill-rose-400" />
                <span>{savedCount}</span>
              </Link>
            )}

            {isAuthenticated ? (
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <button
                    type="button"
                    aria-label="Account menu"
                    className="flex items-center gap-2 rounded-full p-0.5 ring-1 ring-zinc-700/80 hover:ring-purple-500/60 transition-all cursor-pointer"
                  >
                    <Avatar className="h-8 w-8">
                      <AvatarFallback className="bg-gradient-to-br from-zinc-700 to-zinc-800 text-xs font-semibold text-white">
                        {initials}
                      </AvatarFallback>
                    </Avatar>
                  </button>
                </DropdownMenuTrigger>
                <DropdownMenuContent
                  className="w-60 bg-zinc-900 border-zinc-800 text-zinc-100 shadow-2xl"
                  align="end"
                >
                  <DropdownMenuLabel className="font-normal space-y-1">
                    <div className="flex items-center justify-between gap-2">
                      <p className="text-sm font-semibold truncate">
                        {user?.profile?.preferred_username || "Account"}
                      </p>
                      <span className="rounded-full bg-purple-500/15 border border-purple-500/30 px-2 py-0.5 text-[10px] font-medium text-purple-300">
                        {primaryRoleLabel}
                      </span>
                    </div>
                    {user?.profile?.email && (
                      <p className="text-xs text-zinc-400 truncate">
                        {user.profile.email}
                      </p>
                    )}
                  </DropdownMenuLabel>
                  <DropdownMenuSeparator className="bg-zinc-800" />
                  <DropdownMenuItem asChild className="focus:bg-zinc-800 focus:text-white cursor-pointer">
                    <Link to="/dashboard/tickets" className="flex items-center gap-2">
                      <Ticket className="h-4 w-4 text-zinc-400" />
                      <span>My Tickets</span>
                    </Link>
                  </DropdownMenuItem>
                  {isOrganizer && (
                    <>
                    <DropdownMenuItem asChild className="focus:bg-zinc-800 focus:text-white cursor-pointer">
                      <Link to="/dashboard/analytics" className="flex items-center gap-2">
                        <BarChart3 className="h-4 w-4 text-zinc-400" />
                        <span>Analytics</span>
                      </Link>
                    </DropdownMenuItem>
                    <DropdownMenuItem asChild className="focus:bg-zinc-800 focus:text-white cursor-pointer">
                      <Link to="/dashboard/events" className="flex items-center gap-2">
                        <CalendarDays className="h-4 w-4 text-zinc-400" />
                        <span>Manage Events</span>
                      </Link>
                    </DropdownMenuItem>
                    </>
                  )}
                  {(isStaff || isOrganizer) && (
                    <DropdownMenuItem asChild className="focus:bg-zinc-800 focus:text-white cursor-pointer">
                      <Link to="/dashboard/validate-qr" className="flex items-center gap-2">
                        <QrCode className="h-4 w-4 text-zinc-400" />
                        <span>Validate QR</span>
                      </Link>
                    </DropdownMenuItem>
                  )}
                  <DropdownMenuSeparator className="bg-zinc-800" />
                  <DropdownMenuItem
                    className="focus:bg-red-500/15 focus:text-red-300 text-red-400 cursor-pointer"
                    onClick={() => signoutRedirect()}
                  >
                    <LogOut className="h-4 w-4" />
                    <span>Log Out</span>
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            ) : (
              <Button
                size="sm"
                onClick={() => signinRedirect()}
                className="bg-purple-600 hover:bg-purple-500 text-white cursor-pointer"
              >
                Log in
              </Button>
            )}

            <button
              type="button"
              aria-label="Toggle navigation menu"
              className="md:hidden inline-flex h-9 w-9 items-center justify-center rounded-lg border border-zinc-800 text-zinc-300 hover:bg-zinc-800 hover:text-white cursor-pointer"
              onClick={() => setMobileOpen((prev) => !prev)}
            >
              {mobileOpen ? (
                <X className="h-4 w-4" />
              ) : (
                <Menu className="h-4 w-4" />
              )}
            </button>
          </div>
        </div>

        {mobileOpen && (
          <nav className="md:hidden flex flex-col gap-1 pb-4 pt-2 border-t border-zinc-800/80">
            {links}
            {savedCount > 0 && (
              <Link
                to="/?filter=saved"
                onClick={() => setMobileOpen(false)}
                className={navLinkClass(false)}
              >
                <Heart className="h-4 w-4 text-rose-400 fill-rose-400" />
                <span>Saved Events ({savedCount})</span>
              </Link>
            )}
          </nav>
        )}
      </div>
    </header>
  );
};

export default NavBar;
