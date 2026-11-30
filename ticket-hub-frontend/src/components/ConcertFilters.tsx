import { useState, type FormEvent } from "react";
import {
  ArrowRight,
  CalendarDays,
  ChevronDown,
  CircleX,
  Map,
  UserRound,
} from "lucide-react";
import { SORTS, type Filters, type SortKey } from "../features/filter/filters";

const overlay = "absolute inset-0 w-full cursor-pointer opacity-0";

interface Props {
  value: Filters;
  cities: string[];
  onSearch: (filters: Filters) => void;
  variant: "hero" | "page";
}

export default function ConcertFilters({
  value,
  cities,
  onSearch,
  variant,
}: Props) {
  const [draft, setDraft] = useState(value);
  const hero = variant === "hero";
  const field = `relative flex h-14 w-full items-center gap-3 rounded-[10px] border bg-white px-4 text-left text-base text-ink has-[:focus-visible]:ring-2 ${
    hero
      ? "border-line has-[:focus-visible]:ring-white/70"
      : "border-ink has-[:focus-visible]:ring-brand/40"
  }`;

  const pick = (patch: Partial<Filters>) => {
    const next = { ...draft, ...patch };
    setDraft(next);
    if (!hero) onSearch(next);
  };

  const submit = (event: FormEvent) => {
    event.preventDefault();
    onSearch(draft);
  };

  const clearSinger = () => {
    setDraft({ ...draft, singer: "" });
    onSearch({ ...value, singer: "" }); // keep the applied date/city, not the unsubmitted ones
  };

  return (
    <form
      onSubmit={submit}
      className={`flex flex-col gap-2 md:flex-row ${hero ? "mx-auto max-w-221" : ""}`}
    >
      <label className={`${field} md:w-75 md:shrink-0`}>
        <UserRound size={24} strokeWidth={1.5} className="shrink-0" />
        <input
          value={draft.singer}
          onChange={(event) =>
            setDraft({ ...draft, singer: event.target.value })
          }
          placeholder="Type a singer name"
          aria-label="Singer name"
          className="min-w-0 flex-1 bg-transparent outline-none placeholder:text-hint"
        />
        {hero ? (
          <button
            type="button"
            onClick={clearSinger}
            aria-label="Clear singer name"
            className="cursor-pointer"
          >
            <CircleX size={18} strokeWidth={1.5} />
          </button>
        ) : (
          <button type="submit" aria-label="Search" className="cursor-pointer">
            <ArrowRight size={18} strokeWidth={1.5} />
          </button>
        )}
      </label>

      <div className={`${field} md:w-50 md:shrink-0`}>
        <CalendarDays size={24} strokeWidth={1.5} className="shrink-0" />
        <span className={`flex-1 truncate ${draft.date ? "" : "text-hint"}`}>
          {draft.date
            ? new Date(draft.date).toLocaleDateString("en-US", {
                month: "short",
                day: "2-digit",
                year: "numeric",
                timeZone: "UTC",
              })
            : "Date"}
        </span>
        <ChevronDown size={24} strokeWidth={1.75} className="shrink-0" />
        <input
          type="date"
          value={draft.date}
          onChange={(event) => pick({ date: event.target.value })}
          onClick={(event) => event.currentTarget.showPicker?.()}
          aria-label="Date"
          className={overlay}
        />
      </div>

      <div className={`${field} md:w-50 md:shrink-0`}>
        <Map size={24} strokeWidth={1.5} className="shrink-0" />
        <span className={`flex-1 truncate ${draft.city ? "" : "text-hint"}`}>
          {draft.city || "Location"}
        </span>
        <ChevronDown size={24} strokeWidth={1.75} className="shrink-0" />
        <select
          value={draft.city}
          onChange={(event) => pick({ city: event.target.value })}
          aria-label="Location"
          className={overlay}
        >
          <option value="">All locations</option>
          {cities.map((item) => (
            <option key={item}>{item}</option>
          ))}
        </select>
      </div>

      {hero ? (
        <button
          type="submit"
          className="h-14 shrink-0 cursor-pointer rounded-[10px] bg-brand text-[15px] text-white hover:bg-[#2a2ea6] md:w-40"
        >
          Find Ticket
        </button>
      ) : (
        <div className={`${field} md:ml-auto md:w-48 md:shrink-0`}>
          <span className={`flex-1 truncate ${draft.sort ? "" : "text-hint"}`}>
            {draft.sort ? SORTS[draft.sort] : "Sort by"}
          </span>
          <ChevronDown size={24} strokeWidth={1.75} className="shrink-0" />
          <select
            value={draft.sort}
            onChange={(event) => pick({ sort: event.target.value as SortKey })}
            aria-label="Sort by"
            className={overlay}
          >
            <option value="">Default</option>
            {Object.entries(SORTS).map(([key, label]) => (
              <option key={key} value={key}>
                {label}
              </option>
            ))}
          </select>
        </div>
      )}
    </form>
  );
}
