import { Check } from "lucide-react";

const STEPS = ["Choose Time", "Choose Seat", "Checkout", "Get Ticket"];

/** Steps before `current` get a tick and a full line; the line after `current` is a quarter filled. */
export default function BookingSteps({ current }: { current: number }) {
  return (
    <ol aria-label="Booking steps" className="mx-auto flex max-w-[688px] px-4 pt-[30px]">
      {STEPS.map((label, i) => (
        <li
          key={label}
          aria-current={i === current ? "step" : undefined}
          className="relative flex flex-1 flex-col items-center"
        >
          {i < STEPS.length - 1 && (
            <span aria-hidden className="absolute top-[11px] left-[calc(50%+20px)] h-px w-[calc(100%-40px)] bg-[#d9d9d9]">
              <span className={`block h-full bg-ink ${i < current ? "w-full" : i === current ? "w-1/4" : "w-0"}`} />
            </span>
          )}
          <span className="grid size-[22px] place-items-center rounded-full border border-ink text-xs text-ink">
            {i < current ? <Check size={12} strokeWidth={2} aria-label="done" /> : i + 1}
          </span>
          <span className="mt-2 text-center text-[13px] text-ink">{label}</span>
        </li>
      ))}
    </ol>
  );
}
