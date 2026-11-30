import type { Concert } from "../data/landing";
import Ticket from "./Ticket";
import { useCarousel } from "./useCarousel";

export default function TrendingSingers({ concerts }: { concerts: Concert[] }) {
  const { ref } = useCarousel(concerts.length);

  if (concerts.length === 0) {
    return (
      <p className="relative py-20 text-center text-white/80">
        No concerts match your search.
      </p>
    );
  }

  return (
    <div ref={ref} className="hide-scrollbar relative overflow-x-auto">
      <div className="mx-auto flex w-max gap-4 px-4">
        {concerts.map((concert) => (
          <Ticket key={concert.id} concert={concert} />
        ))}
      </div>
    </div>
  );
}
