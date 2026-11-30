import { useQuery } from "@tanstack/react-query";
import type { Concert } from "../../data/landing";
import { getData } from "../../lib/api";

/** GET /singers: each artist with their next concert that has not ended */
export interface SingerResponse {
  name: string;
  imageUrl: string;
  ticketId: string;
  city: string;
  startTime: string;
  endTime: string;
  minPrice: number | null;
}

/** a singer card is their next concert; "View Details" opens it */
const toCard = (s: SingerResponse): Concert => ({
  id: s.ticketId,
  singer: s.name,
  city: s.city,
  start: s.startTime.slice(0, 10),
  end: s.endTime.slice(0, 10),
  image: s.imageUrl,
  price: s.minPrice ?? undefined,
});

/** the backend filters by name (q), from its cached list of tickets on sale */
export const useSingers = (q: string) =>
  useQuery({
    queryKey: ["singers", q],
    queryFn: () => getData<SingerResponse[]>("/singers", q ? { q } : undefined),
    select: (singers) => singers.map(toCard),
  });
