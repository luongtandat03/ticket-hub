import { Link } from "react-router-dom";
import { MapIcon, Ticket } from "lucide-react";
import { showParts } from "../../../data/events";
import type { TicketResponse } from "../../../types/ticket.types";
import type { ShowResponse } from "../api";
import { money } from "../cart";

/** One show in the "Choose Date And Time" grid. */
export default function ShowtimeCard({ ticket, show }: { ticket: TicketResponse; show: ShowResponse }) {
  const { day, month, weekday, time, period } = showParts(show.startTime);

  return (
    <article className="flex min-h-36 overflow-hidden rounded-[10px] border border-[#cecece]">
      <div className="flex w-[69px] shrink-0 flex-col items-center justify-center gap-[9px] bg-brand text-center text-[13px] leading-4 text-white">
        <p>
          {day}
          <br />
          {month}
        </p>
        <p>{weekday}</p>
        <p>
          {time}
          <br />
          {period}
        </p>
      </div>
      <div className="flex min-w-0 flex-1 flex-wrap items-end justify-between gap-x-4 gap-y-2 p-3.5">
        <div className="min-w-0">
          <h3 className="text-base text-ink">{ticket.artist}</h3>
          <p className="mt-1.5 text-sm text-body">{ticket.name}</p>
          <p className="mt-[13px] flex items-center gap-2 text-sm text-ink">
            <MapIcon size={18} strokeWidth={1.5} className="shrink-0" />
            {ticket.city}
          </p>
          <p className="mt-2 flex items-center gap-2 text-sm text-ink">
            <Ticket size={18} strokeWidth={1.5} className="shrink-0" />
            {show.available} Tickets Available!
          </p>
        </div>
        <div className="flex flex-col items-end gap-3">
          {show.minPrice !== null && <p className="text-sm text-body">From {money(show.minPrice)} / person</p>}
          {show.available > 0 ? (
            <Link
              to={`/concerts/${ticket.id}/shows/${show.id}`}
              className="h-8 w-[102px] rounded-[10px] border border-brand text-center text-sm leading-[30px] text-brand hover:bg-lavender"
            >
              Book Now
            </Link>
          ) : (
            <span className="h-8 w-[102px] rounded-[10px] border border-line text-center text-sm leading-[30px] text-hint">Sold Out</span>
          )}
        </div>
      </div>
    </article>
  );
}
