import NavBar from "@/components/nav-bar";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  createStaffInvitation,
  listEventStaff,
  removeEventStaff,
} from "@/lib/api";
import { EventStaffMember } from "@/domain/domain";
import { AlertCircle, ArrowLeft } from "lucide-react";
import { FormEvent, useCallback, useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { Link, useParams } from "react-router";

const EventStaffPage: React.FC = () => {
  const { eventId } = useParams();
  const { user } = useAuth();
  const [staff, setStaff] = useState<EventStaffMember[]>([]);
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [busyId, setBusyId] = useState<string | null>(null);
  const [inviting, setInviting] = useState(false);

  const refresh = useCallback(async () => {
    if (!user?.access_token || !eventId) return;
    try {
      setError("");
      setStaff(await listEventStaff(user.access_token, eventId));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load staff");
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
      setSuccess(`Invitation sent to ${email}`);
      setEmail("");
      await refresh();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to invite staff");
    } finally {
      setInviting(false);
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
      setError(
        err instanceof Error ? err.message : "Unable to remove staff member",
      );
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="min-h-screen bg-zinc-950 text-zinc-100">
      <NavBar />
      <main className="mx-auto max-w-3xl px-4 py-10">
        <Link
          to="/dashboard/events"
          className="mb-4 inline-flex items-center gap-2 text-sm text-zinc-400 hover:text-white"
        >
          <ArrowLeft className="h-4 w-4" />
          Back to My Events
        </Link>
        <h1 className="mb-6 text-3xl font-bold">Event Staff</h1>
        {error && (
          <Alert
            variant="destructive"
            className="mb-4 border-red-700 bg-red-950/30"
          >
            <AlertCircle className="h-4 w-4" />
            <AlertTitle>Error</AlertTitle>
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        )}
        {success && (
          <p className="mb-4 rounded-xl border border-emerald-500/30 bg-emerald-500/10 px-4 py-3 text-sm text-emerald-300">
            {success}
          </p>
        )}
        <form onSubmit={invite} className="mb-6 flex gap-3">
          <Input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="staff@example.com"
            required
          />
          <Button
            type="submit"
            disabled={inviting}
            className="bg-purple-600 hover:bg-purple-500 cursor-pointer shrink-0"
          >
            {inviting ? "Sending..." : "Invite staff"}
          </Button>
        </form>
        {staff.length === 0 ? (
          <div className="rounded-xl border border-dashed border-zinc-800 bg-zinc-900/40 p-8 text-center text-sm text-zinc-400">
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
                  <p className="font-medium">{member.name}</p>
                  <p className="text-sm text-zinc-400">{member.email}</p>
                </div>
                <Button
                  variant="outline"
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
      </main>
    </div>
  );
};

export default EventStaffPage;
