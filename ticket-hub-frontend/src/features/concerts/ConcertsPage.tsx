import { useState } from "react";
import { useSearchParams } from "react-router-dom";
import { ChevronDown } from "lucide-react";
import {
  applyFilters,
  SORTS,
  type Filters,
  type SortKey,
} from "../filter/filters";
import { useConcerts } from "../tickets/api";
import ConcertFilters from "../../components/ConcertFilters";
import SectionHeading from "../../components/SectionHeading";
import BigCard from "../../components/BigCard";
import ConcertCarousel from "../../components/ConcertCarousel";

const PAGE = 8;

export default function ConcertsPage() {
  const [params, setParams] = useSearchParams();
  const sort = params.get("sort") ?? "";
  const filters: Filters = {
    singer: params.get("singer") ?? "",
    date: params.get("date") ?? "",
    city: params.get("city") ?? "",
    sort: sort in SORTS ? (sort as SortKey) : "",
  };
  const [visible, setVisible] = useState(PAGE);
  // tickets on sale from the backend, so every card opens a concert that can be booked
  const { data: concerts = [], isPending } = useConcerts();
  const cities = [...new Set(concerts.map((c) => c.city))];
  const results = applyFilters(concerts, filters);

  const search = (next: Filters) => {
    setParams(Object.fromEntries(Object.entries(next).filter(([, v]) => v)));
    setVisible(PAGE);
  };

  return (
    <>
      <div className="mx-auto max-w-316 px-4 pt-14">
        <ConcertFilters
          key={params.toString()}
          value={filters}
          cities={cities}
          onSearch={search}
          variant="page"
        />
      </div>

      <section className="pt-15">
        <SectionHeading
          title="Concerts"
          subtitle="You can see all available concerts here"
        />
        <div className="mx-auto mt-8 grid max-w-316 grid-cols-1 gap-x-4 gap-y-6 px-4 sm:grid-cols-2 lg:grid-cols-4">
          {results.slice(0, visible).map((c) => (
            <BigCard
              key={c.id}
              concert={c}
              action="View Details"
              className="w-full"
            />
          ))}
        </div>
        {!isPending && results.length === 0 && (
          <p className="mt-10 text-center text-body">
            No concerts match your search.
          </p>
        )}
        {visible < results.length && (
          <button
            type="button"
            onClick={() => setVisible((v) => v + PAGE)}
            className="mx-auto mt-8 flex h-10 items-center gap-2 rounded-[10px] bg-brand px-4 text-sm text-white"
          >
            View More Concerts <ChevronDown size={14} />
          </button>
        )}
      </section>

      <ConcertCarousel
        title="This week"
        subtitle="check out concerts that will hold in the next week"
        concerts={concerts}
        card={{ action: "View Details" }}
        className="pt-24.25 pb-24.25"
      />
    </>
  );
}
