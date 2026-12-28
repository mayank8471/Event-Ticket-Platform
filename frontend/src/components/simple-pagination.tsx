import { SpringBootPagination } from "@/domain/domain";
import { Button } from "./ui/button";
import { ChevronLeft, ChevronRight } from "lucide-react";

interface SimplePaginationProps<T> {
  pagination: SpringBootPagination<T>;
  onPageChange: (page: number) => void;
}

export function SimplePagination<T>({
  pagination,
  onPageChange,
}: SimplePaginationProps<T>) {
  const currentPage = pagination.number;
  const totalPages = pagination.totalPages;

  if (totalPages <= 1) {
    return null;
  }

  return (
    <div className="flex gap-3 items-center rounded-xl border border-zinc-800 bg-zinc-900/80 px-3 py-2">
      <Button
        size="sm"
        variant="ghost"
        className="cursor-pointer text-zinc-200 hover:bg-zinc-800 hover:text-white disabled:opacity-40"
        onClick={() => onPageChange(currentPage - 1)}
        disabled={pagination.first}
      >
        <ChevronLeft className="h-4 w-4 mr-1" />
        Prev
      </Button>
      <div className="text-sm text-zinc-400 px-2">
        Page{" "}
        <span className="font-semibold text-white">{currentPage + 1}</span> of{" "}
        <span className="font-semibold text-white">{totalPages}</span>
      </div>
      <Button
        size="sm"
        variant="ghost"
        className="cursor-pointer text-zinc-200 hover:bg-zinc-800 hover:text-white disabled:opacity-40"
        onClick={() => onPageChange(currentPage + 1)}
        disabled={pagination.last}
      >
        Next
        <ChevronRight className="h-4 w-4 ml-1" />
      </Button>
    </div>
  );
}
