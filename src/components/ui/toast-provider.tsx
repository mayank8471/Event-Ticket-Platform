import { CheckCircle2, Info, AlertCircle, X } from "lucide-react";
import {
  createContext,
  ReactNode,
  useCallback,
  useContext,
  useRef,
  useState,
} from "react";

type ToastVariant = "success" | "info" | "error";

interface ToastItem {
  id: number;
  message: string;
  variant: ToastVariant;
}

interface ToastContextValue {
  toast: (message: string, variant?: ToastVariant) => void;
}

const ToastContext = createContext<ToastContextValue | null>(null);

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<ToastItem[]>([]);
  const nextIdRef = useRef(1);

  const dismiss = useCallback((id: number) => {
    setToasts((prev) => prev.filter((item) => item.id !== id));
  }, []);

  const toast = useCallback(
    (message: string, variant: ToastVariant = "success") => {
      const id = nextIdRef.current++;
      setToasts((prev) => [...prev.slice(-3), { id, message, variant }]);
      window.setTimeout(() => {
        dismiss(id);
      }, 2800);
    },
    [dismiss],
  );

  const getStyles = (variant: ToastVariant) => {
    switch (variant) {
      case "success":
        return {
          border: "border-emerald-500/40",
          icon: <CheckCircle2 className="h-4 w-4 text-emerald-400 shrink-0" />,
        };
      case "error":
        return {
          border: "border-red-500/40",
          icon: <AlertCircle className="h-4 w-4 text-red-400 shrink-0" />,
        };
      default:
        return {
          border: "border-purple-500/40",
          icon: <Info className="h-4 w-4 text-purple-400 shrink-0" />,
        };
    }
  };

  return (
    <ToastContext.Provider value={{ toast }}>
      {children}
      <div
        className="fixed bottom-5 right-5 z-50 flex flex-col gap-2 max-w-sm w-[calc(100vw-2.5rem)] pointer-events-none"
        aria-live="polite"
      >
        {toasts.map((item) => {
          const styles = getStyles(item.variant);
          return (
            <div
              key={item.id}
              className={`pointer-events-auto flex items-center gap-3 rounded-xl border ${styles.border} bg-zinc-900/95 backdrop-blur-md px-4 py-3 text-sm text-zinc-100 shadow-2xl shadow-black/50`}
            >
              {styles.icon}
              <span className="flex-1 leading-snug">{item.message}</span>
              <button
                type="button"
                aria-label="Dismiss notification"
                onClick={() => dismiss(item.id)}
                className="text-zinc-500 hover:text-zinc-200 transition-colors cursor-pointer"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
          );
        })}
      </div>
    </ToastContext.Provider>
  );
}

export function useToast() {
  const ctx = useContext(ToastContext);
  if (!ctx) {
    throw new Error("useToast must be used within a ToastProvider");
  }
  return ctx;
}
