interface Props {
  title: string;
  image: string;
  count: number;
  /** "1 D5, 1 D6" (section, row and number of each seat); empty for orders without seats */
  seats: string;
  /** show time, backend local time; null when the concert is gone */
  start: string | null;
}

/** Dark ticket with the singer's photo, a tear line and the seats (payment success page). */
export default function TicketPass({ title, image, count, seats, start }: Props) {
  const date = start ? new Date(start) : null;

  return (
    <div className="overflow-hidden rounded-[20px] bg-[#333] text-white">
      <div className="px-6 pt-7 text-center">
        <h2 className="text-2xl">Download Your Tickets!</h2>
        <p className="mt-1.5 text-xl">{title}</p>
      </div>
      <div className="relative">
        <img src={image} alt="" className="h-[395px] w-full object-cover object-top" />
        {/* blend the photo edges into the card */}
        <div className="absolute inset-x-0 top-0 h-16 bg-linear-to-b from-[#333] to-transparent" />
        <div className="absolute inset-x-0 bottom-0 h-24 bg-linear-to-t from-[#333] to-transparent" />
      </div>
      {/* tear line with a round notch cut out on each side */}
      <div className="relative mx-6 border-t border-dashed border-white/80">
        <span className="absolute -top-7 -left-[52px] size-14 rounded-full bg-white" />
        <span className="absolute -top-7 -right-[52px] size-14 rounded-full bg-white" />
      </div>
      <div className="px-6 pt-10 pb-7 text-xl">
        <p>
          {count} Ticket{count > 1 ? "s" : ""}
        </p>
        {seats && <p className="mt-3">Seats: {seats}</p>}
        {date && (
          <p className="mt-3 flex justify-between gap-4">
            <span>Date: {date.toLocaleDateString("en-GB", { day: "numeric", month: "long" })}</span>
            <span>Time: {date.toLocaleTimeString("en-US", { hour: "numeric", minute: "2-digit" }).toLowerCase()}</span>
          </p>
        )}
      </div>
    </div>
  );
}
