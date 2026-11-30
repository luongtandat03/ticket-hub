import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { ArrowRight } from "lucide-react";
import { showLabel } from "../../data/events";
import Missing from "../../components/Missing";
import { errorMessage } from "../../lib/api";
import { useLoggedIn } from "../../lib/auth";
import { MAX_SEATS, useSeats, useShows, useTicket, type SeatResponse } from "./api";
import { cart, money, toItem, useCart } from "./cart";
import BookingSteps from "./components/BookingSteps";
import EventBanner from "./components/EventBanner";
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
  const [picked, setPicked] = useState(() => items.filter((item) => item.showId === showId).map((item) => item.id));
  const [error, setError] = useState<string>();
  const [busy, setBusy] = useState(false);
  const show = shows.data?.find((s) => s.id === showId);

  if (ticket.isError || seats.isError || (ticket.isSuccess && !ticket.data) || (shows.isSuccess && !show)) {
    return <Missing text="This show does not exist." to="/concerts" link="See all concerts" />;
  }
  if (!ticket.data || !show || !seats.data) return <p className="py-24 text-center text-body">Loading…</p>;

  const event = ticket.data;
  const info = { concertId: event.id, showId, title: `${event.artist}: ${event.name}`, image: event.imageUrl, date: show.startTime };
  const byId = new Map(seats.data.map((seat) => [seat.id, seat]));
  // a picked seat someone else has just taken drops out of the selection
  const chosen = picked.map((id) => byId.get(id)).filter((seat): seat is SeatResponse => !!seat && seat.state !== "RESERVED");
  const classes = [...new Map(seats.data.map((seat) => [seat.ticketClass, seat.price])).entries()];

  const toggle = (seat: SeatResponse) => {
    setError(undefined);
    if (chosen.some((c) => c.id === seat.id)) {
      setPicked(chosen.filter((c) => c.id !== seat.id).map((c) => c.id));
    } else if (chosen.length > 0 && chosen[0].ticketItemId !== seat.ticketItemId) {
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
      navigate(`/login?next=${encodeURIComponent(`/concerts/${concertId}/shows/${showId}`)}`);
      return;
    }
    setBusy(true);
    setError(undefined);
    try {
      await cart.hold(info, chosen.map((seat) => seat.id));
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
      <div className="mx-auto max-w-316 px-4 pb-[100px]">
        <EventBanner ticket={event} />
        <h2 className="mt-5 text-xl text-ink">
          {event.name}: {event.artist}
        </h2>
        <p className="mt-1.5 text-base text-body">
          {showLabel(show.startTime)} . {event.city}.
        </p>
        <div className="mt-5 flex flex-wrap items-center gap-x-[22px] gap-y-3">
          <span className="mr-[30px] text-xl text-ink">Ticket Price:</span>
          {classes.map(([name, price]) => (
            <span
              key={name}
              className="flex h-[42px] items-center gap-2 rounded-md border border-[#cecece] px-2.5 text-base text-ink shadow-sm"
            >
              {money(price)}
              <span className="h-5 w-px bg-[#cecece]" />
              {name} tickets
            </span>
          ))}
        </div>

        {seats.data.length === 0 ? (
          <p className="mt-16 text-center text-body">The seat map of this show is not ready yet.</p>
        ) : (
          <SeatMap seats={seats.data} selected={new Set(chosen.map((seat) => seat.id))} onToggle={toggle} />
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
                  onRemove={() => setPicked(chosen.filter((c) => c.id !== seat.id).map((c) => c.id))}
                />
              ))}
            </ul>
            <PriceSummary items={chosen.map((seat) => toItem(info, seat))} />
            <button
              type="button"
              onClick={checkout}
              disabled={busy}
              className="mx-auto mt-[46px] flex h-14 w-full max-w-99 cursor-pointer items-center justify-center gap-1 rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173] disabled:opacity-60"
            >
              {busy ? "Holding your seats..." : loggedIn ? "Checkout" : "Log in to checkout"} <ArrowRight size={14} />
            </button>
          </section>
        )}
      </div>
    </>
  );
}
