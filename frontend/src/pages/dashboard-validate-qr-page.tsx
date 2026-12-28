import NavBar from "@/components/nav-bar";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useState } from "react";
import { Scanner } from "@yudiel/react-qr-scanner";
import {
  TicketValidationMethod,
  TicketValidationStatus,
} from "@/domain/domain";
import { AlertCircle, Check, X } from "lucide-react";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { validateTicket } from "@/lib/api";
import { useAuth } from "react-oidc-context";

const DashboardValidateQrPage: React.FC = () => {
  const { isLoading, user } = useAuth();
  const [isManual, setIsManual] = useState(false);
  const [isValidating, setIsValidating] = useState(false);
  const [data, setData] = useState<string>("");
  const [error, setError] = useState<string | undefined>();
  const [validationStatus, setValidationStatus] = useState<
    TicketValidationStatus | undefined
  >();

  const handleReset = () => {
    setIsManual(false);
    setIsValidating(false);
    setData("");
    setError(undefined);
    setValidationStatus(undefined);
  };

  const handleError = (err: unknown) => {
    if (err instanceof Error) {
      setError(err.message);
    } else if (typeof err === "string") {
      setError(err);
    } else {
      setError("An unknown error occurred");
    }
  };

  const handleValidate = async (id: string, method: TicketValidationMethod) => {
    const trimmed = id.trim();
    if (!user?.access_token || !trimmed || isValidating) {
      return;
    }
    try {
      setIsValidating(true);
      setError(undefined);
      const response = await validateTicket(user.access_token, {
        id: trimmed,
        method,
      });
      setValidationStatus(response.status);
    } catch (err) {
      handleError(err);
    } finally {
      setIsValidating(false);
    }
  };

  if (isLoading || !user?.access_token) {
    return (
      <div className="min-h-screen bg-black text-white">
        <NavBar />
        <div className="flex items-center justify-center p-16">
          <p>Loading...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-black text-white">
      <NavBar />
      <div className="flex justify-center items-center p-4 py-8">
        <div className="border border-gray-700 rounded-lg max-w-sm w-full p-4 space-y-4">
          {error && (
            <Alert variant="destructive" className="bg-gray-900 border-red-700">
              <AlertCircle className="h-4 w-4" />
              <AlertTitle>Error</AlertTitle>
              <AlertDescription>{error}</AlertDescription>
            </Alert>
          )}
          {/* Scanner Viewport */}
          <div className="rounded-lg overflow-hidden mx-auto relative">
            <Scanner
              key={`scanner-${data}-${validationStatus}`}
              paused={isValidating || !!validationStatus || isManual}
              onScan={(result) => {
                if (result && result.length > 0 && !isValidating && !validationStatus) {
                  const qrCodeId = result[0].rawValue;
                  setData(qrCodeId);
                  handleValidate(qrCodeId, TicketValidationMethod.QR_SCAN);
                }
              }}
              onError={handleError}
            />

            {validationStatus && (
              <div className="absolute inset-0 bg-black/60 flex flex-col items-center justify-center gap-3">
                {validationStatus === TicketValidationStatus.VALID ? (
                  <div className="bg-green-500 rounded-full p-4">
                    <Check className="w-16 h-16" />
                  </div>
                ) : (
                  <div className="bg-red-500 rounded-full p-4">
                    <X className="w-16 h-16" />
                  </div>
                )}
                <span className="text-xl font-bold tracking-wide">
                  {validationStatus}
                </span>
              </div>
            )}
          </div>

          {isManual ? (
            <div className="space-y-4">
              <Input
                className="w-full text-white text-lg bg-gray-900 border-gray-700"
                placeholder="Enter Ticket ID"
                value={data}
                onChange={(e) => setData(e.target.value)}
              />
              <Button
                className="bg-purple-600 w-full h-[64px] hover:bg-purple-700 text-lg cursor-pointer"
                disabled={!data.trim() || isValidating}
                onClick={() =>
                  handleValidate(data, TicketValidationMethod.MANUAL)
                }
              >
                {isValidating ? "Validating..." : "Submit"}
              </Button>
            </div>
          ) : (
            <div className="space-y-4">
              <div className="border-gray-600 border-2 min-h-12 px-2 rounded-md font-mono flex justify-center items-center text-sm break-all">
                <span>{data || "Scan for Result"}</span>
              </div>
              <Button
                className="bg-gray-900 hover:bg-gray-700 border-gray-600 border-2 w-full h-[64px] text-lg cursor-pointer"
                onClick={() => setIsManual(true)}
              >
                Manual
              </Button>
            </div>
          )}

          <Button
            className="bg-gray-600 hover:bg-gray-700 w-full h-[64px] text-lg cursor-pointer"
            onClick={handleReset}
          >
            Reset
          </Button>
        </div>
      </div>
    </div>
  );
};

export default DashboardValidateQrPage;
