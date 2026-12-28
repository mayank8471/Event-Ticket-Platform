import NavBar from "@/components/nav-bar";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Textarea } from "@/components/ui/textarea";
import {
  acceptStaffInvitation,
  createStaffRequest,
  listMyStaffInvitations,
  listMyStaffRequests,
  listPublishedEvents,
} from "@/lib/api";
import {
  PublishedEventSummary,
  StaffInvitation,
  StaffRequest,
  StaffRequestStatus,
} from "@/domain/domain";
import { AlertCircle, CheckCircle2, Mail, Send, UserCheck } from "lucide-react";
import { FormEvent, useCallback, useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { useParams } from "react-router";

const statusBadge = (status: StaffRequestStatus | string) => {
  switch (status) {
    case "APPROVED":
    case "ACCEPTED":
      return "border-emerald-500/40 bg-emerald-500/15 text-emerald-300";
    case "REJECTED":
    case "REVOKED":
    case "EXPIRED":
      return "border-red-500/40 bg-red-500/15 text-red-300";
    default:
      return "border-amber-500/40 bg-amber-500/15 text-amber-300";
  }
};

const StaffInvitationsPage: React.FC = () => {
  const { token } = useParams();
  const { user } = useAuth();
  const [invitations, setInvitations] = useState<StaffInvitation[]>([]);
  const [requests, setRequests] = useState<StaffRequest[]>([]);
  const [events, setEvents] = useState<PublishedEventSummary[]>([]);
  const [selectedEventId, setSelectedEventId] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [feedback, setFeedback] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [accepting, setAccepting] = useState(false);

  const refresh = useCallback(async () => {
    if (!user?.access_token) return;
    try {
      const [myInvites, myReqs, published] = await Promise.all([
        listMyStaffInvitations(user.access_token),
        listMyStaffRequests(user.access_token),
        listPublishedEvents(0, 50),
      ]);
      setInvitations(myInvites);
      setRequests(myReqs);
      setEvents(published.content);
      setSelectedEventId((prev) => prev || published.content[0]?.id || "");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load staff portal");
    }
  }, [user?.access_token]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  const handleAccept = async () => {
    if (!user?.access_token || !token || accepting) return;
    try {
      setAccepting(true);
      setError("");
      setFeedback("");
      await acceptStaffInvitation(user.access_token, token);
      setFeedback("Invitation accepted! You have been added to the event staff list.");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to accept invitation");
    } finally {
      setAccepting(false);
    }
  };

  const handleRequestSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!user?.access_token || !selectedEventId || submitting) return;
    try {
      setSubmitting(true);
      setError("");
      setFeedback("");
      await createStaffRequest(user.access_token, selectedEventId, message);
      setMessage("");
      setFeedback("Staff request submitted! The organizer can now accept it and add you to the staff list.");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to submit staff request");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen bg-zinc-950 text-zinc-100">
      <NavBar />
      <main className="mx-auto max-w-4xl px-4 py-10 space-y-8">
        <div>
          <h1 className="text-3xl font-bold">Staff Requests &amp; Invitations</h1>
          <p className="mt-1 text-zinc-400">
            Request to join an event as staff or accept an organizer invitation—no email verification required.
          </p>
        </div>

        {error && (
          <Alert variant="destructive" className="border-red-700 bg-red-950/30">
            <AlertCircle className="h-4 w-4" />
            <AlertTitle>Error</AlertTitle>
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        )}

        {feedback && (
          <Alert className="border-emerald-500/40 bg-emerald-500/10 text-emerald-200">
            <CheckCircle2 className="h-4 w-4 text-emerald-400" />
            <AlertTitle>Success</AlertTitle>
            <AlertDescription>{feedback}</AlertDescription>
          </Alert>
        )}

        {token && (
          <div className="rounded-2xl border border-purple-500/40 bg-purple-500/10 p-6">
            <h2 className="text-lg font-semibold mb-1">Accept Staff Invitation</h2>
            <p className="mb-4 text-sm text-zinc-300">
              Your invitation link is ready. Accept below to join the event&apos;s staff list immediately.
            </p>
            <Button
              onClick={handleAccept}
              disabled={accepting}
              className="bg-purple-600 hover:bg-purple-500 cursor-pointer"
            >
              {accepting ? "Accepting..." : "Accept Invitation"}
            </Button>
          </div>
        )}

        {/* Request Staff Access Form */}
        <section className="rounded-2xl border border-zinc-800 bg-zinc-900/70 p-6 space-y-4">
          <div className="flex items-center gap-2">
            <Send className="h-5 w-5 text-purple-400" />
            <h2 className="text-xl font-semibold">Request to Join as Staff</h2>
          </div>
          {events.length === 0 ? (
            <p className="text-sm text-zinc-400">No published events are available right now.</p>
          ) : (
            <form onSubmit={handleRequestSubmit} className="space-y-4">
              <div>
                <label htmlFor="staff-event" className="mb-1.5 block text-sm font-medium text-zinc-300">
                  Select Event
                </label>
                <select
                  id="staff-event"
                  value={selectedEventId}
                  onChange={(e) => setSelectedEventId(e.target.value)}
                  className="h-10 w-full rounded-md border border-zinc-700 bg-zinc-950 px-3 text-sm text-zinc-100"
                  required
                >
                  {events.map((ev) => (
                    <option key={ev.id} value={ev.id}>
                      {ev.name} — {ev.venue}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label htmlFor="staff-message" className="mb-1.5 block text-sm font-medium text-zinc-300">
                  Note for organizer <span className="text-zinc-500">(optional)</span>
                </label>
                <Textarea
                  id="staff-message"
                  value={message}
                  onChange={(e) => setMessage(e.target.value)}
                  maxLength={500}
                  placeholder="e.g. Available to help scan QR codes at the main gate."
                  className="bg-zinc-950 border-zinc-700 min-h-24"
                />
              </div>
              <Button
                type="submit"
                disabled={submitting || !selectedEventId}
                className="bg-purple-600 hover:bg-purple-500 cursor-pointer"
              >
                {submitting ? "Submitting..." : "Submit Staff Request"}
              </Button>
            </form>
          )}
        </section>

        {/* My Requests */}
        <section className="space-y-3">
          <div className="flex items-center gap-2">
            <UserCheck className="h-5 w-5 text-purple-400" />
            <h2 className="text-xl font-semibold">My Staff Requests</h2>
          </div>
          {requests.length === 0 ? (
            <div className="rounded-xl border border-dashed border-zinc-800 bg-zinc-900/40 p-6 text-sm text-zinc-400">
              You have not submitted any staff requests yet.
            </div>
          ) : (
            <div className="space-y-3">
              {requests.map((req) => (
                <div
                  key={req.id}
                  className="rounded-xl border border-zinc-800 bg-zinc-900 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                >
                  <div>
                    <p className="font-semibold text-white">{req.eventName}</p>
                    {req.message && <p className="mt-1 text-sm text-zinc-300">{req.message}</p>}
                    <p className="mt-1 text-xs text-zinc-500">
                      Requested {new Date(req.createdAt).toLocaleString()}
                    </p>
                  </div>
                  <span className={`self-start sm:self-center rounded-full border px-3 py-1 text-xs font-medium ${statusBadge(req.status)}`}>
                    {req.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </section>

        {/* Pending Invitations */}
        <section className="space-y-3">
          <div className="flex items-center gap-2">
            <Mail className="h-5 w-5 text-purple-400" />
            <h2 className="text-xl font-semibold">Pending Invitations</h2>
          </div>
          {invitations.length === 0 ? (
            <div className="rounded-xl border border-dashed border-zinc-800 bg-zinc-900/40 p-6 text-sm text-zinc-400">
              No pending invitations for your email address.
            </div>
          ) : (
            <div className="space-y-3">
              {invitations.map((invitation) => (
                <div
                  key={invitation.id}
                  className="rounded-xl border border-zinc-800 bg-zinc-900 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                >
                  <div>
                    <p className="font-medium">Event ID: {invitation.eventId}</p>
                    <p className="text-sm text-zinc-400">
                      Expires {new Date(invitation.expiresAt).toLocaleString()}
                    </p>
                  </div>
                  <span className={`self-start sm:self-center rounded-full border px-3 py-1 text-xs font-medium ${statusBadge(invitation.status)}`}>
                    {invitation.status}
                  </span>
                </div>
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  );
};

export default StaffInvitationsPage;
