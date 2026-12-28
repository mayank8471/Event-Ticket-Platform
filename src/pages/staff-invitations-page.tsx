import NavBar from "@/components/nav-bar";
import { Button } from "@/components/ui/button";
import { acceptStaffInvitation, listMyStaffInvitations } from "@/lib/api";
import { StaffInvitation } from "@/domain/domain";
import { useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { useParams } from "react-router";

const StaffInvitationsPage: React.FC = () => {
  const { token } = useParams();
  const { user } = useAuth();
  const [invitations, setInvitations] = useState<StaffInvitation[]>([]);
  const [message, setMessage] = useState("");

  useEffect(() => {
    if (!user?.access_token) return;
    listMyStaffInvitations(user.access_token).then(setInvitations).catch((err) => setMessage(err.message));
  }, [user?.access_token]);

  const accept = async () => {
    if (!user?.access_token || !token) return;
    try { await acceptStaffInvitation(user.access_token, token); setMessage("Invitation accepted. Staff role assigned."); }
    catch (err) { setMessage(err instanceof Error ? err.message : "Unable to accept invitation"); }
  };

  return <div className="min-h-screen bg-zinc-950 text-zinc-100"><NavBar /><main className="mx-auto max-w-3xl px-4 py-10">
    <h1 className="mb-6 text-3xl font-bold">Staff Invitations</h1>
    {token && <div className="mb-6 rounded-xl border border-purple-500/30 bg-purple-500/10 p-5"><p className="mb-4">An invitation token is ready to accept.</p><Button onClick={accept} className="bg-purple-600 hover:bg-purple-500">Accept invitation</Button></div>}
    {message && <p className="mb-4 text-sm text-purple-300">{message}</p>}
    <div className="space-y-3">{invitations.map((invitation) => <div key={invitation.id} className="rounded-xl border border-zinc-800 bg-zinc-900 p-4"><p className="font-medium">Event {invitation.eventId}</p><p className="text-sm text-zinc-400">Status: {invitation.status} · Expires {new Date(invitation.expiresAt).toLocaleString()}</p></div>)}</div>
  </main></div>;
};

export default StaffInvitationsPage;
