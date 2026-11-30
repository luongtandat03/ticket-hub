import { useQuery } from "@tanstack/react-query";
import type { Concert } from "../../data/landing.ts";
import { getData } from "../../lib/api.ts";
import type {
  TicketDetailListResponse,
  TicketDetailResponse,
  TicketListResponse,
  TicketResponse,
} from "../../types/ticket.types.ts";

// the backend sends local times without a zone; Date reads them as this browser's time, like the cart countdowns
const epoch = (time: string | null) => (time ? new Date(time).getTime() : undefined);

const toConcert = (t: TicketResponse): Concert => ({
  id: t.id,
  singer: t.artist,
  city: t.city,
  start: t.startTime.slice(0, 10),
  end: t.endTime.slice(0, 10),
  image: t.imageUrl,
  price: t.minPrice ?? undefined,
  opensAt: epoch(t.saleStartTime),
  endsAt: epoch(t.saleEndTime),
});

/** On sale now, the sale that closes first comes first ("Time is Running Out!"). */
export const endingSoon = (concerts: Concert[], now = Date.now()) =>
  concerts
    .filter((c) => (c.opensAt ?? 0) <= now && (c.endsAt ?? 0) > now)
    .toSorted((a, b) => (a.endsAt ?? 0) - (b.endsAt ?? 0));

/** Sale not open yet, the first to open comes first ("Upcoming Concerts"). */
export const comingSoon = (concerts: Concert[], now = Date.now()) =>
  concerts
    .filter((c) => (c.opensAt ?? 0) > now)
    .toSorted((a, b) => (a.opensAt ?? 0) - (b.opensAt ?? 0));

export const useConcerts = () =>
  useQuery({
    queryKey: ["concerts"],
    queryFn: listTickets,
    select: (data) => data.ticketList.map(toConcert),
  });

export const listTickets = () =>
  getData<TicketListResponse>("/ticket", { status: 1 });

export const getTicket = (id: string) =>
  getData<TicketResponse>(`/ticket/${id}`);

export const getTicketDetail = (detailId: string) =>
  getData<TicketDetailResponse>(`/ticket/detail/${detailId}`);

export const getAllTicketDetail = (ticketId: string) =>
  getData<TicketDetailListResponse>(`ticket/${ticketId}/details`);
