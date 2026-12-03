import { useQuery } from "@tanstack/react-query";
import { getData, http, postData } from "../../lib/api";
import { getTicket } from "../tickets/api";

/** GET /ticket/{ticketId}/shows */
export interface ShowResponse {
  id: string;
  /** backend local time, e.g. "2026-12-31T20:00:00" */
  startTime: string;
  available: number;
  minPrice: number | null;
}

/** GET /shows/{showId}/seats; MINE = held by the caller */
export interface SeatResponse {
  id: string;
  section: string;
  row: string;
  number: number;
  ticketItemId: string;
  ticketClass: string;
  price: number;
  state: "AVAILABLE" | "MINE" | "RESERVED";
}

export interface HoldResponse {
  holdId: string;
  expiresAt: string;
  seats: SeatResponse[];
  total: number;
}

export interface SeatBookingResponse {
  orderNumber: string;
  totalAmount: number;
  expiresAt: string;
}

/** at most this many seats per hold (HoldSeatRequest @Size(max = 5)) */
export const MAX_SEATS = 5;

export const useTicket = (ticketId: string) =>
  useQuery({ queryKey: ["ticket", ticketId], queryFn: () => getTicket(ticketId), retry: false });

export const useShows = (ticketId: string) =>
  useQuery({ queryKey: ["shows", ticketId], queryFn: () => getData<ShowResponse[]>(`/ticket/${ticketId}/shows`) });

// other buyers keep picking seats: refresh the map now and then
export const useSeats = (showId: string) =>
  useQuery({
    queryKey: ["seats", showId],
    queryFn: () => getData<SeatResponse[]>(`/shows/${showId}/seats`),
    staleTime: 0,
    refetchInterval: 15_000,
  });

/** Holds the seats for 10 minutes; replaces the caller's earlier hold in the same show. */
export const holdSeats = (showId: string, seatIds: string[]) =>
  postData<HoldResponse>(`/shows/${showId}/holds`, { seatIds });

export const releaseHold = (holdId: string) => http.delete(`/holds/${holdId}`);

/** Turns the hold into an order waiting for payment (5 minutes). */
export const bookHold = (holdId: string) => postData<SeatBookingResponse>(`/holds/${holdId}/order`);

/** The VNPay page to send the buyer to; a discount code is taken off the amount VNPay asks for. */
export const createPayment = (orderNumber: string, discountCode?: string) =>
  postData<string>("/payment/create", undefined, { orderNumber, method: "VNPAY", discountCode });

/** DiscountResponse: what a code takes off an amount */
export interface DiscountQuote {
  code: string;
  percentOff: number;
  discount: number;
  total: number;
}

/** Preview only: the code is used up when the payment is created. */
export const checkDiscount = (code: string, amount: number) =>
  postData<DiscountQuote>("/discounts/check", { code, amount });
