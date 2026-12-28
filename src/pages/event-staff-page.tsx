import NavBar from "@/components/nav-bar";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { createStaffInvitation, listEventStaff, removeEventStaff } from "@/lib/api";
import { EventStaffMember } from "@/domain/domain";
import { AlertCircle } from "lucide-react";
import { FormEvent, useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { useParams } from "react-router";

const EventStaffPage: React.FC = () => {
  const { eventId } = useParams();
  const { user } = useAuth();
  const [staff, setStaff] = useState<EventStaffMember[]>([]);
  const [email, setEmail] = useState("");
  const [error, setError] = useState("");

  const refresh = async () => {
    if (!user?.access_token || !eventId) return;
    try { setError(""); setStaff(await listEventStaff(user.access_token, eventId)); }
    catch (err) { setError(err instanceof Error ? err.message : "Unable to load staff"); }
  };

  useEffect(() => { void refresh(); }, [user?.access_token, eventId]);

  const invite = async (event: FormEvent) => {
    event.preventDefault();
    if (!user?.access_token || !eventId) return;
    try { await createStaffInvitation(user.access_token, eventId, email); setEmail(""); await refresh(); }
    catch (err) { setError(err instanceof Error ? err.message : "Unable to invite staff"); }
  };

  const remove = async (staffId: string) => {
    if (!user?.access_token || !eventId) return;
    await removeEventStaff(user.access_token, eventId, staffId);
    await refresh();
  };

  return <div className="min-h-screen bg-zinc-950 text-zinc-100"><NavBar /><main className="mx-auto max-w-3xl px-4 py-10">
    <h1 className="mb-6 text-3xl font-bold">Event Staff</h1>
    {error && <Alert variant="destructive" className="mb-4 border-red-700 bg-red-950/30"><AlertCircle className="h-4 w-4" /><AlertTitle>Error</AlertTitle><AlertDescription>{error}</AlertDescription></Alert>}
    <form onSubmit={invite} className="mb-6 flex gap-3"><Input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="staff@example.com" required /><Button type="submit" className="bg-purple-600 hover:bg-purple-500">Invite staff</Button></form>
    <div className="space-y-3">{staff.map((member) => <div key={member.id} className="flex items-center justify-between rounded-xl border border-zinc-800 bg-zinc-900 p-4"><div><p className="font-medium">{member.name}</p><p className="text-sm text-zinc-400">{member.email}</p></div><Button variant="outline" onClick={() => remove(member.id)} className="border-red-700 text-red-300">Remove</Button></div>)}</div>
  </main></div>;
};

export default EventStaffPage;
