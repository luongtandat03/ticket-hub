import { Link } from "react-router-dom";
import { Timer } from "lucide-react";
import { formatDay, type Concert } from "../data/landing";
import { money } from "../features/booking/cart";
import { useCountDown } from "../features/orders/useCountDown";

const two = (n: number) => String(n).padStart(2, "0");

interface Props {
  concert: Concert;
  /** dark "Coming soon" overlay on the photo, price hidden */
  comingSoon?: boolean;
  /** "Time to end" bar until concert.endsAt (the "Time is Running Out!" carousel) */
  countdown?: boolean;
  action?: string;
  /** "Sep10 - Sep13" | "June 14 - June 19" */
  dates?: "short" | "long";
  /** card width: fixed in carousels, "w-full" in grids */
  className?: string;
}

function Countdown({ endsAt }: { endsAt: number }) {
  const left = useCountDown(endsAt);
  const days = Math.floor(left / 86_400);
  const time = [
    Math.floor(left / 3600) % 24,
    Math.floor(left / 60) % 60,
    left % 60,
  ]
    .map(two)
    .join(":");

  return (
    <div className="absolute inset-x-0 bottom-0 flex h-9 items-center justify-between bg-[#772021] px-3.5 text-[11px] text-white">
      <span className="flex items-center gap-1.5">
        <Timer size={16} strokeWidth={1.5} />
        Time to end
      </span>
      <span className="font-medium" aria-label={`${days} days ${time} left`}>
        {days}D , {time}
      </span>
    </div>
  );
}

export default function BigCard({
  concert,
  comingSoon = false,
  countdown = false,
  action = "Book Now",
  dates = "short",
  className = "w-[296px]",
}: Props) {
  const day = (iso: string) =>
    dates === "short"
      ? formatDay(iso, "short").replace(" ", "")
      : formatDay(iso, "long");

  return (
    <article className={`relative shrink-0 ${className}`}>
      {/* the stub below is painted over the lower part of this frame */}
      <div className="absolute inset-x-5 top-0 h-[357px] rounded-2xl bg-lavender" />
      <div className="relative mt-[261px] rounded-t-xl bg-linear-to-b from-[#e7e7f8] to-white to-[95px] px-6 pt-[106px] pb-[11px]">
        <h3 className="truncate text-base leading-5 font-medium text-navy">
          {concert.singer}
        </h3>
        <p className="mt-[9px] truncate text-[13px] leading-4 text-body">
          {`${day(concert.start)} - ${day(concert.end)}`}
          <span className="ml-1.5">{concert.city}</span>
        </p>
        {!comingSoon && concert.price !== undefined && (
          <p className="mt-[5px] text-[15px] leading-5 text-body">
            From {money(concert.price)}
          </p>
        )}
      </div>
      <div className="absolute inset-x-6 top-1 h-[353px] overflow-hidden rounded-xl">
        <img
          src={concert.image}
          alt={concert.singer}
          className="size-full object-cover"
        />
        {comingSoon && (
          <div className="absolute inset-0 flex flex-col items-center justify-center bg-black/60 pt-6 text-white">
            <span className="text-xl leading-6">Coming soon</span>
            <span className="mt-1 text-[10px] leading-3">
              {new Date(concert.start).toLocaleDateString("en-GB", {
                day: "2-digit",
                month: "long",
                year: "numeric",
                timeZone: "UTC",
              })}
            </span>
          </div>
        )}
        {countdown && concert.endsAt !== undefined && <Countdown endsAt={concert.endsAt} />}
      </div>
      <Link
        to={`/concerts/${concert.id}`}
        className="block h-10 rounded-b-xl bg-lavender text-center text-[15px] leading-10 text-brand hover:bg-[#dcdcf6]"
      >
        {action}
      </Link>
    </article>
  );
}
