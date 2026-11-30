import { Link } from "react-router-dom";
import { formatDay, type Concert } from "../data/landing";
import { money } from "../features/booking/cart";

/** Hero "ticket" card: framed photo over a gradient stub, price line and a Book Now strip. */
export default function Ticket({ concert }: { concert: Concert }) {
  return (
    <article className="relative w-[192px] shrink-0">
      {/* the stub below is painted over the lower part of this frame */}
      <div className="absolute top-0 left-5 h-[209px] w-[152px] rounded-[14px] bg-frame" />
      <div className="relative mt-[113px] h-[176px] rounded-t-xl bg-linear-to-b from-[#cfd0f0] to-white to-[97px] px-6 pt-[106px]">
        <h3 className="truncate text-base leading-5 font-medium text-navy">{concert.singer}</h3>
        <p className="mt-1 truncate text-[10px] leading-[14px]">
          <span className="font-medium text-body">{concert.city}</span>
          <span className="ml-1.5 text-hint">
            {formatDay(concert.start, "short")}- {formatDay(concert.end, "short")}
          </span>
        </p>
        {concert.price !== undefined && (
          <p className="mt-0.5 truncate text-[15px] leading-5 text-body">From {money(concert.price)}</p>
        )}
      </div>
      <img
        src={concert.image}
        alt={concert.singer}
        className="absolute top-1 left-6 h-[205px] w-[144px] rounded-[10px] object-cover"
      />
      <Link
        to={`/concerts/${concert.id}`}
        className="block h-10 rounded-b-xl bg-lavender text-center text-[15px] leading-10 text-brand hover:bg-[#dcdcf6]"
      >
        Book Now
      </Link>
    </article>
  );
}
