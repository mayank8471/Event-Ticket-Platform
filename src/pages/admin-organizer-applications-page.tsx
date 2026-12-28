import NavBar from "@/components/nav-bar";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { approveOrganizerApplication, listOrganizerApplications, rejectOrganizerApplication } from "@/lib/api";
import { OrganizerApplication, OrganizerApplicationStatus } from "@/domain/domain";
import { AlertCircle } from "lucide-react";
import { useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";

const AdminOrganizerApplicationsPage: React.FC = () => {
  const { user } = useAuth();
  const [items, setItems] = useState<OrganizerApplication[]>([]);
  const [status, setStatus] = useState<OrganizerApplicationStatus | undefined>();
  const [reason, setReason] = useState<Record<string, string>>({});
  const [error, setError] = useState("");

  const refresh = async () => {
    if (!user?.access_token) return;
    try {
      setError("");
      const page = await listOrganizerApplications(user.access_token, status);
      setItems(page.content);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to load applications");
    }
  };

  useEffect(() => { void refresh(); }, [user?.access_token, status]);

  const approve = async (id: string) => {
    if (!user?.access_token) return;
    await approveOrganizerApplication(user.access_token, id);
    await refresh();
  };

  const reject = async (id: string) => {
    if (!user?.access_token) return;
    await rejectOrganizerApplication(user.access_token, id, reason[id]);
    await refresh();
  };

  return <div className="min-h-screen bg-zinc-950 text-zinc-100"><NavBar /><main className="mx-auto max-w-5xl px-4 py-10">
    <div className="mb-6 flex items-center justify-between"><div><h1 className="text-3xl font-bold">Organizer Applications</h1><p className="text-zinc-400">Review customer organizer requests</p></div>
      <select value={status || ""} onChange={(e) => setStatus(e.target.value ? e.target.value as OrganizerApplicationStatus : undefined)} className="h-10 rounded-md border border-zinc-700 bg-zinc-900 px-3">
        <option value="">All statuses</option><option value="PENDING">Pending</option><option value="APPROVED">Approved</option><option value="REJECTED">Rejected</option>
      </select>
    </div>
    {error && <Alert variant="destructive" className="mb-4 border-red-700 bg-red-950/30"><AlertCircle className="h-4 w-4" /><AlertTitle>Error</AlertTitle><AlertDescription>{error}</AlertDescription></Alert>}
    <div className="space-y-4">{items.map((item) => <article key={item.id} className="rounded-2xl border border-zinc-800 bg-zinc-900 p-5">
      <div className="flex items-start justify-between gap-4"><div><h2 className="text-lg font-semibold">{item.organizationName}</h2><p className="text-sm text-zinc-400">{item.contactNumber}</p><p className="mt-3 text-zinc-300">{item.description}</p></div><span className="rounded-full border border-zinc-700 px-3 py-1 text-xs">{item.status}</span></div>
      {item.status === "PENDING" && <div className="mt-5 flex flex-col gap-3 sm:flex-row"><Input placeholder="Optional rejection reason" value={reason[item.id] || ""} onChange={(e) => setReason({ ...reason, [item.id]: e.target.value })}/><Button onClick={() => approve(item.id)} className="bg-green-700 hover:bg-green-600">Approve</Button><Button onClick={() => reject(item.id)} variant="outline" className="border-red-700 text-red-300">Reject</Button></div>}
    </article>)}</div>
  </main></div>;
};

export default AdminOrganizerApplicationsPage;
