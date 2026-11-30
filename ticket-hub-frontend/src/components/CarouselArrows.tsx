import { ChevronLeft, ChevronRight } from "lucide-react";

export default function CarouselArrows({ onPrev, onNext }: { onPrev: () => void; onNext: () => void }) {
  return (
    <div className="mt-[25px] flex justify-center gap-2">
      <button
        type="button"
        onClick={onPrev}
        aria-label="Previous"
        className="grid size-9 cursor-pointer place-items-center rounded-full border-2 border-ink text-ink transition-colors hover:bg-ink hover:text-white"
      >
        <ChevronLeft size={22} strokeWidth={1.75} />
      </button>
      <button
        type="button"
        onClick={onNext}
        aria-label="Next"
        className="grid size-9 cursor-pointer place-items-center rounded-full border-[1.5px] border-body text-body transition-colors hover:border-ink hover:bg-ink hover:text-white"
      >
        <ChevronRight size={22} strokeWidth={1.5} />
      </button>
    </div>
  );
}
