import { Loader2 } from "lucide-react";

export function LoadingScreen({ label = "Loading..." }: { label?: string }) {
  return (
    <div className="min-h-screen bg-zinc-950 text-zinc-100 flex flex-col items-center justify-center gap-3">
      <Loader2 className="h-8 w-8 animate-spin text-purple-400" />
      <p className="text-sm text-zinc-400">{label}</p>
    </div>
  );
}

export function EventCardSkeleton() {
  return (
    <div className="rounded-xl border border-zinc-800/80 bg-zinc-900/70 overflow-hidden animate-pulse">
      <div className="aspect-[16/10] w-full bg-zinc-800" />
      <div className="p-4 space-y-3">
        <div className="h-5 w-3/4 rounded bg-zinc-800" />
        <div className="h-4 w-1/2 rounded bg-zinc-800/80" />
        <div className="h-4 w-2/3 rounded bg-zinc-800/80" />
        <div className="flex justify-between pt-3 border-t border-zinc-800">
          <div className="h-4 w-16 rounded bg-zinc-800" />
          <div className="h-4 w-8 rounded bg-zinc-800" />
        </div>
      </div>
    </div>
  );
}
