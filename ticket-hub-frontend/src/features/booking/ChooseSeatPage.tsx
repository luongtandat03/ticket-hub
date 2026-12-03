import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import {
  ArrowRight,
  CalendarDays,
  Clock3,
  MapIcon,
  Ticket,
} from "lucide-react";
import { showParts } from "../../data/events";
import Missing from "../../components/Missing";
import { errorMessage } from "../../lib/api";
import { useLoggedIn } from "../../lib/auth";
import {
  MAX_SEATS,
  useSeats,
  useShows,
  useTicket,
  type SeatResponse,
} from "./api";
import { cart, money, toItem, useCart } from "./cart";
import BookingSteps from "./components/BookingSteps";
import PriceSummary from "./components/PriceSummary";
import SeatMap from "./components/SeatMap";
import TicketLine from "./components/TicketLine";

/** Step 2: pick seats for one show, hold them on the backend, then go to the cart. */
export default function ChooseSeatPage() {
  const { concertId = "", showId = "" } = useParams();
  const navigate = useNavigate();
  const loggedIn = useLoggedIn();
  const ticket = useTicket(concertId);
  const shows = useShows(concertId);
  const seats = useSeats(showId);
  const { items } = useCart();
  // seats of this show already in the cart start selected, so "Edit" in the cart lands back on them
  const [picked, setPicked] = useState(() =>
    items.filter((item) => item.showId === showId).map((item) => item.id),
  );
  const [error, setError] = useState<string>();
  const [busy, setBusy] = useState(false);
  const show = shows.data?.find((s) => s.id === showId);

  if (
    ticket.isError ||
    seats.isError ||
    (ticket.isSuccess && !ticket.data) ||
    (shows.isSuccess && !show)
  ) {
    return (
      <Missing
        text="This show does not exist."
        to="/concerts"
        link="See all concerts"
      />
    );
  }
  if (!ticket.data || !show || !seats.data)
    return <p className="py-24 text-center text-body">Loading…</p>;

  const event = ticket.data;
  const when = showParts(show.startTime);
  const info = {
    concertId: event.id,
    showId,
    title: `${event.artist}: ${event.name}`,
    image: event.imageUrl,
    date: show.startTime,
  };
  const byId = new Map(seats.data.map((seat) => [seat.id, seat]));
  // a picked seat someone else has just taken drops out of the selection
  const chosen = picked
    .map((id) => byId.get(id))
    .filter(
      (seat): seat is SeatResponse => !!seat && seat.state !== "RESERVED",
    );
  const classes = [
    ...new Map(
      seats.data.map((seat) => [seat.ticketClass, seat.price]),
    ).entries(),
  ];

  const toggle = (seat: SeatResponse) => {
    setError(undefined);
    if (chosen.some((c) => c.id === seat.id)) {
      setPicked(chosen.filter((c) => c.id !== seat.id).map((c) => c.id));
    } else if (
      chosen.length > 0 &&
      chosen[0].ticketItemId !== seat.ticketItemId
    ) {
      // one order holds one ticket class
      setError("Please pick seats of one ticket class per booking.");
    } else if (chosen.length >= MAX_SEATS) {
      setError(`You can pick up to ${MAX_SEATS} seats at a time.`);
    } else {
      setPicked([...chosen.map((c) => c.id), seat.id]);
    }
  };

  const checkout = async () => {
    // holding seats needs an account; the login page brings the visitor back here
    if (!loggedIn) {
      navigate(
        `/login?next=${encodeURIComponent(`/concerts/${concertId}/shows/${showId}`)}`,
      );
      return;
    }
    setBusy(true);
    setError(undefined);
    try {
      await cart.hold(
        info,
        chosen.map((seat) => seat.id),
      );
      navigate("/cart");
    } catch (err) {
      setError(errorMessage(err));
      // someone was faster: show the map as it is now
      void seats.refetch();
    } finally {
      setBusy(false);
    }
  };

  return (
    <>
      <BookingSteps current={1} />
      <h1 className="mt-12.5 text-center text-2xl leading-7.25 text-ink">
        {event.artist} Concert “{event.name}”
      </h1>

      {/* portrait photo on the left, this show and its prices on the right; stacked on phones */}
      <div className="mt-4.5 grid items-center justify-center gap-8 text-base text-ink md:grid-cols-[360px_auto] md:gap-12">
        <img
          src={event.imageUrl}
          alt=""
          className="aspect-3/4 w-full max-w-90 rounded-[20px] object-cover"
        />
        <div className="space-y-6">
          <p className="flex items-center gap-2">
            <CalendarDays size={22} strokeWidth={1.5} className="shrink-0" />
            <span className="font-medium">Date:</span>
            {when.month} {when.day}, {new Date(show.startTime).getFullYear()}
          </p>
          <p className="flex items-center gap-2">
            <Clock3 size={22} strokeWidth={1.5} className="shrink-0" />
            <span className="font-medium">Time:</span>
            {when.time} {when.period}
          </p>
          <p className="flex items-center gap-2">
            <MapIcon size={22} strokeWidth={1.5} className="shrink-0" />
            <span className="font-medium">Location:</span>
            {event.city}
          </p>
          <div>
            <p className="flex items-center gap-2">
              <Ticket size={22} strokeWidth={1.5} className="shrink-0" />
              <span className="font-medium">Ticket Price:</span>
            </p>
            {/* one class per line, lined up under the label text */}
            <ul className="mt-3 space-y-3 pl-7.5">
              {classes.map(([name, price]) => (
                <li
                  key={name}
                  className="flex min-h-[42px] w-fit items-center gap-2 rounded-md border border-[#cecece] px-2.5 py-1.5 shadow-sm"
                >
                  {money(price)}
                  <span className="h-5 w-px shrink-0 bg-[#cecece]" />
                  {name} tickets
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>

      {seats.data.length === 0 ? (
        <p className="mt-16 text-center text-body">
          The seat map of this show is not ready yet.
        </p>
      ) : (
        <SeatMap
          seats={seats.data}
          selected={new Set(chosen.map((seat) => seat.id))}
          onToggle={toggle}
        />
      )}

      {error && (
        <p role="alert" className="mt-8 text-center text-sm text-[#b70404]">
          {error}
        </p>
      )}

      {chosen.length > 0 && (
        <section aria-label="Selected seats" className="mt-[88px]">
          <ul className="divide-y divide-[#e6e6e6] border-b border-[#e6e6e6]">
            {chosen.map((seat) => (
              <TicketLine
                key={seat.id}
                item={toItem(info, seat)}
                onRemove={() =>
                  setPicked(
                    chosen.filter((c) => c.id !== seat.id).map((c) => c.id),
                  )
                }
              />
            ))}
          </ul>
          <PriceSummary items={chosen.map((seat) => toItem(info, seat))} />
          <button
            type="button"
            onClick={checkout}
            disabled={busy}
            className="mx-auto mt-11.5 flex h-14 w-full max-w-99 cursor-pointer items-center justify-center gap-1 rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173] disabled:opacity-60"
          >
            {busy
              ? "Holding your seats..."
              : loggedIn
                ? "Checkout"
                : "Log in to checkout"}{" "}
            <ArrowRight size={14} />
          </button>
        </section>
      )}
    </>
  );
}
