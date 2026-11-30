import { useState } from "react";
import TrendingSingers from "./TrendingSingers";
import { applyFilters, type Filters } from "../features/filter/filters";
import { useConcerts } from "../features/tickets/api";
import ConcertFilters from "./ConcertFilters";

export default function Hero() {
  const [filters, setFilters] = useState<Filters>({
    singer: "",
    date: "",
    city: "",
    sort: "",
  });

  const { data: concerts = [], isPending } = useConcerts();
  const cities = [...new Set(concerts.map((concert) => concert.city))];
  const results = applyFilters(concerts, filters);

  return (
    <section id="find-tickets">
      <div className="bg-[linear-gradient(to_bottom,#0f1139_calc(100%-126px),#0a0556)] px-4 pt-10 pb-[252px] text-center text-white md:pt-[82px]">
        <h1 className="text-[28px] leading-9 md:text-[40px] md:leading-12">
          Book Tickets Of Your Favorite Singers!
        </h1>
        <p className="mt-0.75 text-base md:text-xl md:leading-6">
          Make Sure Don’t Miss These 5 Up Coming's Concerts!
        </p>

        <div className="mt-10 md:mt-[71px]">
          <ConcertFilters
            value={filters}
            cities={cities}
            onSearch={setFilters}
            variant="hero"
          />
        </div>
      </div>

      <div className="-mt-46">
        {/* not "No concerts match" while the list is still loading */}
        {!isPending && <TrendingSingers concerts={results} />}
      </div>
    </section>
  );
}
