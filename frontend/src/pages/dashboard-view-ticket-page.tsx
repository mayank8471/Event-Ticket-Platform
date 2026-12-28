import NavBar from "@/components/nav-bar";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { TicketDetails, TicketStatus } from "@/domain/domain";
import { getTicket, getTicketQr } from "@/lib/api";
import { format } from "date-fns";
import { AlertCircle, ArrowLeft, Calendar, DollarSign, MapPin, Tag } from "lucide-react";
import { useEffect, useState } from "react";
import { useAuth } from "react-oidc-context";
import { Link, useParams } from "react-router";

const DashboardViewTicketPage: React.FC = () => {
  const [ticket, setTicket] = useState<TicketDetails | undefined>();
  const [qrCodeUrl, setQrCodeUrl] = useState<string | undefined>();
  const [isQrLoading, setIsQrCodeLoading] = useState(true);
  const [error, setError] = useState<string | undefined>();

  const { id } = useParams();
  const { isLoading, user } = useAuth();

  useEffect(() => {
    if (isLoading || !user?.access_token || !id) {
      return;
    }

    let objectUrl: string | undefined;
    let cancelled = false;

    const doUseEffect = async (accessToken: string, ticketId: string) => {
      try {
        setIsQrCodeLoading(true);
        setError(undefined);

        const ticketDetails = await getTicket(accessToken, ticketId);
        if (cancelled) return;
        setTicket(ticketDetails);

        const blob = await getTicketQr(accessToken, ticketId);
        if (cancelled) return;
        objectUrl = URL.createObjectURL(blob);
        setQrCodeUrl(objectUrl);
      } catch (err) {
        if (cancelled) return;
        if (err instanceof Error) {
          setError(err.message);
        } else if (typeof err === "string") {
          setError(err);
        } else {
          setError("An unknown error has occurred");
        }
      } finally {
        if (!cancelled) {
          setIsQrCodeLoading(false);
        }
      }
    };

    doUseEffect(user.access_token, id);

    return () => {
      cancelled = true;
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, [user?.access_token, isLoading, id]);

  const getStatusColor = (status: TicketStatus) => {
    switch (status) {
      case TicketStatus.PURCHASED:
        return "text-green-400";
      case TicketStatus.CANCELLED:
        return "text-red-400";
      default:
        return "text-gray-400";
    }
  };

  if (error && !ticket) {
    return (
      <div className="bg-black min-h-screen text-white">
        <NavBar />
        <div className="max-w-md mx-auto p-6 space-y-4">
          <Link
            to="/dashboard/tickets"
            className="inline-flex items-center gap-2 text-gray-300 hover:text-white"
          >
            <ArrowLeft className="h-4 w-4" />
            Back to Tickets
          </Link>
          <Alert variant="destructive" className="bg-gray-900 border-red-700">
            <AlertCircle className="h-4 w-4" />
            <AlertTitle>Error</AlertTitle>
            <AlertDescription>{error}</AlertDescription>
          </Alert>
        </div>
      </div>
    );
  }

  if (!ticket) {
    return (
      <div className="bg-black min-h-screen text-white">
        <NavBar />
        <div className="flex items-center justify-center p-16">
          <p>Loading...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="bg-black min-h-screen text-white">
      <NavBar />
      <div className="flex flex-col items-center justify-center p-4 py-8">
        <div className="w-full max-w-md space-y-4">
          <Link
            to="/dashboard/tickets"
            className="inline-flex items-center gap-2 text-gray-300 hover:text-white"
          >
            <ArrowLeft className="h-4 w-4" />
            Back to Tickets
          </Link>
          <div className="relative bg-gradient-to-br from-purple-900 via-purple-800 to-indigo-900 rounded-3xl p-8 shadow-2xl">
            {/* Status */}
            <div className="bg-black/30 backdrop-blur-sm px-3 py-1 rounded-full mb-8 text-center">
              <span
                className={`text-sm font-medium ${getStatusColor(ticket.status)}`}
              >
                {ticket.status}
              </span>
            </div>

            <div className="mb-2">
              <h1 className="text-2xl font-bold mb-2">{ticket.eventName}</h1>
              <div className="flex items-center gap-2 text-purple-200">
                <MapPin className="w-4 h-4 shrink-0" />
                <span>{ticket.eventVenue}</span>
              </div>
            </div>

            <div className="flex items-center gap-2 text-purple-300 mb-8">
              <Calendar className="w-4 h-4 shrink-0 text-purple-200" />
              <div>
                {ticket.eventStart || ticket.eventEnd ? (
                  <>
                    {ticket.eventStart
                      ? format(new Date(ticket.eventStart), "Pp")
                      : "TBD"}
                    {ticket.eventEnd
                      ? ` - ${format(new Date(ticket.eventEnd), "Pp")}`
                      : ""}
                  </>
                ) : (
                  <span>Dates TBD</span>
                )}
              </div>
            </div>

            <div className="flex justify-center mb-8">
              <div className="bg-white p-4 rounded-2xl shadow-lg">
                <div className="w-36 h-36 flex items-center justify-center">
                  {/* Loading */}
                  {isQrLoading && (
                    <div className="text-xs text-center p-2">
                      <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-purple-700 mb-2 mx-auto"></div>
                      <div className="text-gray-800">Loading QR...</div>
                    </div>
                  )}
                  {/* error */}
                  {error && !isQrLoading && (
                    <div className="text-red-500 text-xs text-center p-2">
                      <div className="mb-1">Unable to load QR</div>
                      {error}
                    </div>
                  )}
                  {/* Display QR */}
                  {qrCodeUrl && !isQrLoading && !error && (
                    <img
                      src={qrCodeUrl}
                      alt="QR Code for event"
                      className="w-full h-full object-contain rounded-lg"
                    />
                  )}
                </div>
              </div>
            </div>

            <div className="text-center mb-8">
              <p className="text-purple-200 text-sm">
                Present this QR code at the venue for entry
              </p>
            </div>

            <div className="space-y-2 mb-8">
              {ticket.description && (
                <div className="flex items-center gap-2">
                  <Tag className="w-5 h-5 text-purple-200 shrink-0" />
                  <span className="font-semibold">{ticket.description}</span>
                </div>
              )}
              <div className="flex items-center gap-2">
                <DollarSign className="w-5 h-5 text-purple-200 shrink-0" />
                <span className="font-semibold">${ticket.price}</span>
              </div>
            </div>

            <div className="text-center mb-2">
              <h4 className="text-sm font-semibold font-mono">Ticket ID</h4>
              <p className="text-purple-200 text-sm font-mono break-all">
                {ticket.id}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default DashboardViewTicketPage;
