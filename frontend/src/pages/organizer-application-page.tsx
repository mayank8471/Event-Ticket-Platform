import NavBar from "@/components/nav-bar";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { getMyOrganizerApplication, submitOrganizerApplication } from "@/lib/api";
import { OrganizerApplication } from "@/domain/domain";
import { AlertCircle, CheckCircle2 } from "lucide-react";
import { FormEvent, useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";

const OrganizerApplicationPage: React.FC = () => {
  const { user } = useAuth();
  const [application, setApplication] = useState<OrganizerApplication>();
  const [organizationName, setOrganizationName] = useState("");
  const [contactNumber, setContactNumber] = useState("");
  const [description, setDescription] = useState("");
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!user?.access_token) return;
    getMyOrganizerApplication(user.access_token)
      .then(setApplication)
      .catch(() => setApplication(undefined));
  }, [user?.access_token]);

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    if (!user?.access_token) return;
    try {
      setSaving(true);
      setError("");
      setApplication(await submitOrganizerApplication(user.access_token, {
        organizationName, contactNumber, description,
      }));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to submit application");
    } finally {
      setSaving(false);
    }
  };

  return <div className="min-h-screen bg-zinc-950 text-zinc-100">
    <NavBar />
    <main className="mx-auto max-w-2xl px-4 py-10">
      <h1 className="mb-2 text-3xl font-bold">Become an Organizer</h1>
      <p className="mb-8 text-zinc-400">Submit your organization details for administrator approval.</p>
      {application ? (
        <Alert className="border-purple-500/30 bg-purple-500/10">
          <CheckCircle2 className="h-4 w-4 text-purple-300" />
          <AlertTitle>{application.status}</AlertTitle>
          <AlertDescription>
            {application.status === "PENDING" && "Your application is awaiting administrator review."}
            {application.status === "APPROVED" && "Your application was approved. Sign out and sign back in to refresh your role."}
            {application.status === "REJECTED" && (application.rejectionReason || "Your application was rejected.")}
          </AlertDescription>
        </Alert>
      ) : (
        <form onSubmit={submit} className="space-y-4 rounded-2xl border border-zinc-800 bg-zinc-900 p-6">
          {error && <Alert variant="destructive" className="border-red-700 bg-red-950/30"><AlertCircle className="h-4 w-4" /><AlertTitle>Error</AlertTitle><AlertDescription>{error}</AlertDescription></Alert>}
          <div><label className="mb-1 block text-sm">Organization name</label><Input value={organizationName} onChange={(e) => setOrganizationName(e.target.value)} required maxLength={150} /></div>
          <div><label className="mb-1 block text-sm">Contact number</label><Input value={contactNumber} onChange={(e) => setContactNumber(e.target.value)} required maxLength={32} /></div>
          <div><label className="mb-1 block text-sm">Description</label><Textarea value={description} onChange={(e) => setDescription(e.target.value)} required maxLength={2000} className="min-h-32" /></div>
          <Button type="submit" disabled={saving} className="bg-purple-600 hover:bg-purple-500">{saving ? "Submitting..." : "Submit application"}</Button>
        </form>
      )}
    </main>
  </div>;
};

export default OrganizerApplicationPage;
