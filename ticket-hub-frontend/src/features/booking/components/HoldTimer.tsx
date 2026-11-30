import { Timer } from "lucide-react";

const two = (n: number) => String(n).padStart(2, "0");

/** Red mm:ss chip: how long the seats in the cart stay held. */
export default function HoldTimer({ seconds }: { seconds: number }) {
  return (
    <p
      role="timer"
      aria-label="Time left to finish the booking"
      className="mx-auto mt-[22px] flex w-fit items-center gap-1.5 rounded-lg bg-paper px-3 py-2 text-lg text-[#b70404]"
    >
      <Timer size={20} strokeWidth={1.5} />
      {two(Math.floor(seconds / 60))}:{two(seconds % 60)}
    </p>
  );
}
