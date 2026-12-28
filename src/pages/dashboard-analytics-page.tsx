import NavBar from "@/components/nav-bar";
import { PageFooter } from "@/components/page-footer";
import { LoadingScreen } from "@/components/loading-screen";
import { OrganizerAnalytics } from "@/domain/domain";
import { getOrganizerAnalytics } from "@/lib/api";
import { BarChart3, CalendarDays, IndianRupee, Ticket, TrendingUp } from "lucide-react";
import { useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";

const formatCurrency = (value: number) =>
  new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 0 }).format(value);

const DashboardAnalyticsPage: React.FC = () => {
  const { isLoading: authLoading, user } = useAuth();
  const [analytics, setAnalytics] = useState<OrganizerAnalytics>();
  const [error, setError] = useState<string>();

  useEffect(() => {
    if (authLoading || !user?.access_token) return;
    getOrganizerAnalytics(user.access_token)
      .then(setAnalytics)
      .catch((cause: unknown) => setError(cause instanceof Error ? cause.message : "Unable to load analytics"));
  }, [authLoading, user?.access_token]);

  if (authLoading || (!analytics && !error)) {
    return <LoadingScreen label="Loading analytics..." />;
  }

  if (error) {
    return (
      <div className="min-h-screen bg-zinc-950 text-zinc-100 flex items-center justify-center">
        <p className="rounded-xl border border-red-500/30 bg-red-500/10 px-4 py-3 text-red-300">{error}</p>
      </div>
    );
  }

  const maxEventTickets = Math.max(1, ...analytics!.eventSales.map((item) => item.ticketsSold));
  const maxDailyTickets = Math.max(1, ...analytics!.dailyBookings.map((item) => item.tickets));
  const maxMonthlyTickets = Math.max(1, ...analytics!.monthlyBookings.map((item) => item.tickets));

  const cards = [
    { label: "Total events", value: analytics!.totalEvents.toString(), icon: CalendarDays, color: "text-purple-300" },
    { label: "Tickets sold", value: analytics!.ticketsSold.toString(), icon: Ticket, color: "text-blue-300" },
    { label: "Total revenue", value: formatCurrency(analytics!.totalRevenue), icon: IndianRupee, color: "text-emerald-300" },
    { label: "Available tickets", value: analytics!.availableTickets.toString(), icon: TrendingUp, color: "text-amber-300" },
  ];

  return (
    <div className="min-h-screen flex flex-col bg-zinc-950 text-zinc-100">
      <NavBar variant="dashboard" />
      <main className="container mx-auto flex-1 px-4 py-8">
        <div className="mb-7">
          <p className="mb-1 text-sm font-medium text-purple-400">Organizer overview</p>
          <h1 className="text-3xl font-bold">Analytics dashboard</h1>
        </div>

        <section className="grid grid-cols-2 gap-3 lg:grid-cols-4">
          {cards.map(({ label, value, icon: Icon, color }) => (
            <div key={label} className="rounded-2xl border border-zinc-800 bg-zinc-900/70 p-4 sm:p-5">
              <div className="flex items-center justify-between">
                <p className="text-xs text-zinc-400 sm:text-sm">{label}</p>
                <Icon className={`size-5 ${color}`} />
              </div>
              <p className="mt-3 text-xl font-bold sm:text-3xl">{value}</p>
            </div>
          ))}
        </section>

        <section className="mt-5 grid gap-5 lg:grid-cols-2">
          <ChartCard title="Event-wise ticket sales" icon={BarChart3}>
            {analytics!.eventSales.length === 0 ? <EmptyChart /> : (
              <div className="space-y-4">
                {analytics!.eventSales.map((item) => (
                  <div key={item.eventId}>
                    <div className="mb-1.5 flex items-center justify-between gap-3 text-sm">
                      <span className="truncate text-zinc-300">{item.eventName}</span>
                      <span className="shrink-0 text-zinc-400">{item.ticketsSold} sold</span>
                    </div>
                    <div className="h-3 overflow-hidden rounded-full bg-zinc-800">
                      <div className="h-full rounded-full bg-purple-500" style={{ width: `${(item.ticketsSold / maxEventTickets) * 100}%` }} />
                    </div>
                  </div>
                ))}
              </div>
            )}
          </ChartCard>

          <ChartCard title="Daily bookings" icon={CalendarDays}>
            {analytics!.dailyBookings.length === 0 ? <EmptyChart /> : (
              <ReportBars items={analytics!.dailyBookings} max={maxDailyTickets} />
            )}
          </ChartCard>

          <ChartCard title="Monthly bookings" icon={TrendingUp}>
            {analytics!.monthlyBookings.length === 0 ? <EmptyChart /> : (
              <ReportBars items={analytics!.monthlyBookings} max={maxMonthlyTickets} />
            )}
          </ChartCard>

          <ChartCard title="Event sales details" icon={Ticket}>
            {analytics!.eventSales.length === 0 ? <EmptyChart /> : (
              <div className="space-y-2">
                {analytics!.eventSales.map((item) => (
                  <div key={item.eventId} className="grid grid-cols-[1fr_auto] gap-3 rounded-xl border border-zinc-800 px-3 py-3">
                    <div className="min-w-0">
                      <p className="truncate font-medium">{item.eventName}</p>
                      <p className="mt-1 text-xs text-zinc-500">{item.availableTickets} available</p>
                    </div>
                    <div className="text-right">
                      <p className="font-semibold text-emerald-300">{formatCurrency(item.revenue)}</p>
                      <p className="mt-1 text-xs text-zinc-500">{item.ticketsSold} sold</p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </ChartCard>
        </section>
      </main>
      <PageFooter />
    </div>
  );
};

const ChartCard: React.FC<{ title: string; icon: React.ComponentType<{ className?: string }>; children: React.ReactNode }> = ({ title, icon: Icon, children }) => (
  <div className="rounded-2xl border border-zinc-800 bg-zinc-900/60 p-5">
    <div className="mb-5 flex items-center gap-2">
      <Icon className="size-5 text-purple-400" />
      <h2 className="font-semibold">{title}</h2>
    </div>
    {children}
  </div>
);

const EmptyChart = () => <p className="py-8 text-center text-sm text-zinc-500">No sales data yet</p>;

const ReportBars: React.FC<{ items: { period: string; tickets: number; revenue: number }[]; max: number }> = ({ items, max }) => (
  <div className="space-y-4">
    {items.map((item) => (
      <div key={item.period}>
        <div className="mb-1.5 flex justify-between gap-3 text-sm">
          <span className="text-zinc-400">{item.period}</span>
          <span>{item.tickets} tickets · {formatCurrency(item.revenue)}</span>
        </div>
        <div className="h-3 overflow-hidden rounded-full bg-zinc-800">
          <div className="h-full rounded-full bg-blue-500" style={{ width: `${(item.tickets / max) * 100}%` }} />
        </div>
      </div>
    ))}
  </div>
);

export default DashboardAnalyticsPage;
