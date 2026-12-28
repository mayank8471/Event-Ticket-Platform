import NavBar from "@/components/nav-bar";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  approveStaffRequest,
  createStaffInvitation,
  listEventInvitations,
  listEventStaff,
  listEventStaffRequests,
  rejectStaffRequest,
  removeEventStaff,
  revokeStaffInvitation,
} from "@/lib/api";
import {
  EventStaffMember,
  StaffInvitation,
  StaffRequest,
  StaffRequestStatus,
} from "@/domain/domain";
import {
  AlertCircle,
  ArrowLeft,
  Check,
  Mail,
  UserCheck,
  Users,
  X,
} from "lucide-react";
import { FormEvent, useCallback, useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { Link, useParams } from "react-router";

const badgeClass = (status: string) => {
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

const EventStaffPage: React.FC = () => {
  const { eventId } = useParams();
  const { user } = useAuth();
  const [staff, setStaff] = useState<EventStaffMember[]>([]);
  const [requests, setRequests] = useState<StaffRequest[]>([]);
  const [invitations, setInvitations] = useState<StaffInvitation[]>([]);
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [busyId, setBusyId] = useState<string | null>(null);
  const [inviting, setInviting] = useState(false);

  const refresh = useCallback(async () => {
    if (!user?.access_token || !eventId) return;
    try {
      setError("");
      const [staffList, reqList, invList] = await Promise.all([
        listEventStaff(user.access_token, eventId),
        listEventStaffRequests(user.access_token, eventId),
        listEventInvitations(user.access_token, eventId),
      ]);
      setStaff(staffList);
      setRequests(reqList);
      setInvitations(invList);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load staff data");
    }
  }, [user?.access_token, eventId]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  const invite = async (event: FormEvent) => {
    event.preventDefault();
    if (!user?.access_token || !eventId || inviting) return;
    try {
      setInviting(true);
      setError("");
      setSuccess("");
      await createStaffInvitation(user.access_token, eventId, email);
      setSuccess(
        `Invitation created for ${email}. They can accept without email verification after creating an account.`,
      );
      setEmail("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to invite staff");
    } finally {
      setInviting(false);
    }
  };

  const handleApproveRequest = async (requestId: string) => {
    if (!user?.access_token || !eventId || busyId) return;
    try {
      setBusyId(requestId);
      setError("");
      setSuccess("");
      await approveStaffRequest(user.access_token, eventId, requestId);
      setSuccess("Request accepted and user added to the staff list.");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to approve request");
    } finally {
      setBusyId(null);
    }
  };

  const handleRejectRequest = async (requestId: string) => {
    if (!user?.access_token || !eventId || busyId) return;
    try {
      setBusyId(requestId);
      setError("");
      setSuccess("");
      await rejectStaffRequest(user.access_token, eventId, requestId);
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to reject request");
    } finally {
      setBusyId(null);
    }
  };

  const remove = async (staffId: string) => {
    if (!user?.access_token || !eventId || busyId) return;
    try {
      setBusyId(staffId);
      setError("");
      setSuccess("");
      await removeEventStaff(user.access_token, eventId, staffId);
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to remove staff member");
    } finally {
      setBusyId(null);
    }
  };

  const handleRevoke = async (invitationId: string) => {
    if (!user?.access_token || busyId) return;
    try {
      setBusyId(invitationId);
      setError("");
      setSuccess("");
      await revokeStaffInvitation(user.access_token, invitationId);
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to revoke invitation");
    } finally {
      setBusyId(null);
    }
  };

  const pendingRequests = requests.filter((r) => r.status === StaffRequestStatus.PENDING);

  return (
    <div className="min-h-screen bg-zinc-950 text-zinc-100">
      <NavBar />
      <main className="mx-auto max-w-4xl px-4 py-10 space-y-8">
        <div>
          <Link
            to="/dashboard/events"
            className="mb-3 inline-flex items-center gap-2 text-sm text-zinc-400 hover:text-white"
          >
            <ArrowLeft className="h-4 w-4" />
            Back to My Events
          </Link>
          <h1 className="text-3xl font-bold">Event Staff Management</h1>
          <p className="mt-1 text-zinc-400">
            Accept incoming staff requests, manage your assigned staff list, or send invitations.
          </p>
        </div>

        {error && (
          <Alert variant="destructive" className="border-red-700 bg-red-950/30">
            <AlertCircle className="h-4 w-4" />
            <AlertTitle>Error</AlertTitle>
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        )}
        {success && (
          <p className="rounded-xl border border-emerald-500/30 bg-emerald-500/10 px-4 py-3 text-sm text-emerald-300">
            {success}
          </p>
        )}

        {/* Incoming Staff Requests */}
        <section className="space-y-3">
          <div className="flex items-center gap-2">
            <UserCheck className="h-5 w-5 text-purple-400" />
            <h2 className="text-xl font-semibold">
              Staff Requests {pendingRequests.length > 0 && `(${pendingRequests.length} pending)`}
            </h2>
          </div>
          {requests.length === 0 ? (
            <div className="rounded-xl border border-dashed border-zinc-800 bg-zinc-900/40 p-6 text-sm text-zinc-400">
              No staff requests have been submitted for this event yet.
            </div>
          ) : (
            <div className="space-y-3">
              {requests.map((req) => (
                <div
                  key={req.id}
                  className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 rounded-xl border border-zinc-800 bg-zinc-900 p-4"
                >
                  <div>
                    <div className="flex items-center gap-2 flex-wrap">
                      <p className="font-semibold text-white">{req.requesterName}</p>
                      <span className={`rounded-full border px-2.5 py-0.5 text-xs font-medium ${badgeClass(req.status)}`}>
                        {req.status}
                      </span>
                    </div>
                    <p className="text-sm text-zinc-400">{req.requesterEmail}</p>
                    {req.message && (
                      <p className="mt-1.5 text-sm text-zinc-300">&ldquo;{req.message}&rdquo;</p>
                    )}
                  </div>
                  {req.status === StaffRequestStatus.PENDING && (
                    <div className="flex gap-2 shrink-0">
                      <Button
                        size="sm"
                        disabled={busyId === req.id}
                        onClick={() => handleApproveRequest(req.id)}
                        className="bg-emerald-700 hover:bg-emerald-600 cursor-pointer"
                      >
                        <Check className="h-4 w-4 mr-1" />
                        {busyId === req.id ? "Working..." : "Accept"}
                      </Button>
                      <Button
                        size="sm"
                        variant="outline"
                        disabled={busyId === req.id}
                        onClick={() => handleRejectRequest(req.id)}
                        className="border-red-700 text-red-300 cursor-pointer"
                      >
                        <X className="h-4 w-4 mr-1" />
                        Reject
                      </Button>
                    </div>
                  )}
                </div>
              ))}
            </div>
          )}
        </section>

        {/* Assigned Staff List */}
        <section className="space-y-3">
          <div className="flex items-center gap-2">
            <Users className="h-5 w-5 text-purple-400" />
            <h2 className="text-xl font-semibold">Assigned Staff ({staff.length})</h2>
          </div>
          {staff.length === 0 ? (
            <div className="rounded-xl border border-dashed border-zinc-800 bg-zinc-900/40 p-6 text-sm text-zinc-400">
              No staff members assigned to this event yet.
            </div>
          ) : (
            <div className="space-y-3">
              {staff.map((member) => (
                <div
                  key={member.id}
                  className="flex items-center justify-between rounded-xl border border-zinc-800 bg-zinc-900 p-4"
                >
                  <div>
                    <p className="font-medium text-white">{member.name}</p>
                    <p className="text-sm text-zinc-400">{member.email}</p>
                  </div>
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={busyId === member.id}
                    onClick={() => remove(member.id)}
                    className="border-red-700 text-red-300 cursor-pointer"
                  >
                    {busyId === member.id ? "Removing..." : "Remove"}
                  </Button>
                </div>
              ))}
            </div>
          )}
        </section>

        {/* Invite Staff by Email */}
        <section className="space-y-3 rounded-2xl border border-zinc-800 bg-zinc-900/60 p-6">
          <div className="flex items-center gap-2">
            <Mail className="h-5 w-5 text-purple-400" />
            <h2 className="text-xl font-semibold">Invite Staff by Email</h2>
          </div>
          <p className="text-sm text-zinc-400">
            Invitations do not require email verification. Invited users can also create an account and submit a request from the Staff Requests page.
          </p>
          <form onSubmit={invite} className="flex flex-col sm:flex-row gap-3">
            <Input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="staff@example.com"
              required
              className="bg-zinc-950 border-zinc-700"
            />
            <Button
              type="submit"
              disabled={inviting}
              className="bg-purple-600 hover:bg-purple-500 cursor-pointer shrink-0"
            >
              {inviting ? "Creating..." : "Send Invite"}
            </Button>
          </form>

          {invitations.length > 0 && (
            <div className="pt-3 space-y-2">
              <p className="text-xs uppercase tracking-wider text-zinc-500 font-medium">
                Sent Invitations
              </p>
              {invitations.map((inv) => (
                <div
                  key={inv.id}
                  className="flex items-center justify-between gap-3 rounded-lg border border-zinc-800 bg-zinc-950/70 px-4 py-3 text-sm"
                >
                  <div>
                    <p className="text-zinc-200">{inv.email}</p>
                    <p className="text-xs text-zinc-500">
                      Expires {new Date(inv.expiresAt).toLocaleString()}
                    </p>
                  </div>
                  <div className="flex items-center gap-2">
                    <span className={`rounded-full border px-2.5 py-0.5 text-xs font-medium ${badgeClass(inv.status)}`}>
                      {inv.status}
                    </span>
                    {inv.status === "PENDING" && (
                      <Button
                        size="sm"
                        variant="outline"
                        disabled={busyId === inv.id}
                        onClick={() => handleRevoke(inv.id)}
                        className="border-zinc-700 text-zinc-300 cursor-pointer"
                      >
                        Revoke
                      </Button>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  );
};

export default EventStaffPage;
