import { useParams } from "react-router-dom";
import { ArrowRight, CalendarDays, Clock3, MapIcon } from "lucide-react";
import { showParts } from "../../data/events";
import Missing from "../../components/Missing";
import SectionHeading from "../../components/SectionHeading";
import { useShows, useTicket } from "./api";
import BookingSteps from "./components/BookingSteps";
import EventBanner from "./components/EventBanner";
import ShowtimeCard from "./components/ShowtimeCard";

const dayMonth = (iso: string) => new Date(iso).toLocaleDateString("en-GB", { day: "numeric", month: "long" });

/** Step 1: the concert and its shows. */
export default function ChooseTimePage() {
  const { concertId = "" } = useParams();
  const ticket = useTicket(concertId);
  const shows = useShows(concertId);
  if (ticket.isError || (ticket.isSuccess && !ticket.data)) {
    return <Missing text="This concert does not exist." to="/concerts" link="See all concerts" />;
  }
  if (shows.isError) return <Missing text="The show times could not be loaded." to="/concerts" link="See all concerts" />;
  if (!ticket.data || !shows.data) return <p className="py-24 text-center text-body">Loading…</p>;

  const event = ticket.data;
  const list = shows.data;
  const first = list[0]?.startTime ?? event.startTime;
  const last = list.at(-1)?.startTime ?? event.endTime;
  const times = [...new Set(list.map((show) => showParts(show.startTime)).map((p) => `${p.time} ${p.period}`))];
  // the backend has no venue yet, only the city
  const directions = `https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(event.city)}`;

  return (
    <>
      <BookingSteps current={0} />
      <div className="mx-auto max-w-316 px-4">
        <EventBanner ticket={event} />

        <div className="mt-[22px] grid gap-x-4 gap-y-6 text-base text-ink md:grid-cols-[520px_1fr]">
          <div className="space-y-6">
            <p className="flex items-center gap-2">
              <CalendarDays size={22} strokeWidth={1.5} className="shrink-0" />
              <span className="font-medium">Date:</span>
              {dayMonth(first)} until {dayMonth(last)}, {new Date(last).getFullYear()}
            </p>
            <p className="flex items-center gap-2">
              <Clock3 size={22} strokeWidth={1.5} className="shrink-0" />
              <span className="font-medium">Time:</span>
              {times.join(" & ") || "To be announced"}
            </p>
          </div>
          <div>
            <p className="flex items-center gap-2">
              <MapIcon size={22} strokeWidth={1.5} className="shrink-0" />
              <span className="font-medium">Location:</span>
              {event.city}
            </p>
            <a
              href={directions}
              target="_blank"
              rel="noopener noreferrer"
              className="mt-[18px] flex h-10 w-[191px] items-center justify-center gap-1.5 rounded-xl border border-brand text-sm text-brand hover:bg-lavender"
            >
              Get Direction <ArrowRight size={14} />
            </a>
          </div>
        </div>
      </div>

      <section className="pt-[78px] pb-[104px]">
        <SectionHeading title="Choose Date And Time" subtitle="All Available Tickets Are here." />
        {list.length === 0 && <p className="mt-11 text-center text-body">No show times yet. Please check back later.</p>}
        <div className="mx-auto mt-11 grid max-w-316 gap-x-5 gap-y-6 px-4 md:grid-cols-2">
          {list.map((show) => (
            <ShowtimeCard key={show.id} ticket={event} show={show} />
          ))}
        </div>
      </section>
    </>
  );
}
