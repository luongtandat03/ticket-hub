import type { TicketResponse } from "../../../types/ticket.types";

/** Concert title and wide photo at the top of the time and seat pages. */
export default function EventBanner({ ticket }: { ticket: TicketResponse }) {
  return (
    <>
      <h1 className="mt-[50px] text-2xl leading-[29px] text-ink">
        {ticket.artist} Concert “{ticket.name}”
      </h1>
      <img src={ticket.imageUrl} alt="" className="mt-[18px] aspect-[1232/448] w-full rounded-[20px] object-cover" />
    </>
  );
}
