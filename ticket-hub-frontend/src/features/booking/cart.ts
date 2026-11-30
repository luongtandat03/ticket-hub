import { useSyncExternalStore } from "react";
import { holdSeats, releaseHold, type SeatResponse } from "./api";

export interface CartItem {
  /** seat id from the backend */
  id: string;
  concertId: string;
  showId: string;
  title: string;
  image: string;
  /** show date-time, see showLabel() */
  date: string;
  ticketClass: string;
  section: string;
  row: string;
  seat: number;
  price: number;
}

/** What the seat page knows about the show, copied into every cart line. */
export type ShowInfo = Pick<CartItem, "concertId" | "showId" | "title" | "image" | "date">;

/** The seats held on the backend: one hold, so one show and one ticket class. */
interface Cart {
  holdId: string;
  items: CartItem[];
  expiresAt: number;
  /** set once the hold became an order, so a second "Pay" does not book again */
  orderNumber?: string;
}

const KEY = "cart";
// the backend sends times without a zone, so the countdowns run on this browser's clock
/** the backend holds seats for 10 minutes */
const HOLD_MS = 10 * 60_000;
/** and gives an order 5 minutes to be paid */
const PAY_MS = 5 * 60_000;
/** the backend charges the ticket prices only */
const SERVICE_FEE = 0;
const EMPTY: Cart = { holdId: "", items: [], expiresAt: 0 };

function load(): Cart {
  try {
    const saved = JSON.parse(localStorage.getItem(KEY) ?? "null") as Cart | null;
    return saved?.holdId && saved.expiresAt > Date.now() ? saved : EMPTY;
  } catch {
    return EMPTY;
  }
}

let snapshot = load();
const listeners = new Set<() => void>();

function save(next: Cart) {
  snapshot = next.items.length ? next : EMPTY;
  localStorage.setItem(KEY, JSON.stringify(snapshot));
  listeners.forEach((notify) => notify());
}

export const toItem = (show: ShowInfo, seat: SeatResponse): CartItem => ({
  ...show,
  id: seat.id,
  ticketClass: seat.ticketClass,
  section: seat.section,
  row: seat.row,
  seat: seat.number,
  price: seat.price,
});

export const cart = {
  /** Holds the seats on the backend and puts them in the cart. One booking at a time: a hold in another show is released. */
  async hold(show: ShowInfo, seatIds: string[]) {
    const old = snapshot;
    const hold = await holdSeats(show.showId, seatIds);
    // the backend already replaced an earlier hold in the same show
    if (old.holdId && old.items[0]?.showId !== show.showId) await releaseHold(old.holdId).catch(() => undefined);
    save({ holdId: hold.holdId, expiresAt: Date.now() + HOLD_MS, items: hold.seats.map((seat) => toItem(show, seat)) });
  },
  /** A hold covers all its seats, so dropping one seat holds the others again. */
  async remove(id: string) {
    const rest = snapshot.items.filter((item) => item.id !== id);
    if (rest.length === 0) return cart.release();
    const { concertId, showId, title, image, date } = rest[0];
    await cart.hold({ concertId, showId, title, image, date }, rest.map((item) => item.id));
  },
  async release() {
    const { holdId } = snapshot;
    save(EMPTY);
    // it may have run out already
    if (holdId) await releaseHold(holdId).catch(() => undefined);
  },
  setOrder: (orderNumber: string) =>
    save({ ...snapshot, orderNumber, expiresAt: Math.min(snapshot.expiresAt, Date.now() + PAY_MS) }),
  clear: () => save(EMPTY),
};

export const useCart = () =>
  useSyncExternalStore(
    (notify) => {
      listeners.add(notify);
      return () => listeners.delete(notify);
    },
    () => snapshot,
  );

export function totals(items: CartItem[]) {
  const subtotal = items.reduce((sum, item) => sum + item.price, 0);
  const fees = items.length * SERVICE_FEE;
  return { subtotal, fees, total: subtotal + fees };
}

const vnd = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" });
/** prices come from the backend in VND, the currency VNPay charges */
export const money = (amount: number) => vnd.format(amount);

/** "Taylor Swift: The Eras Tour, 2 VIP Tickets" for each concert and ticket class in the list */
export function describe(items: CartItem[]) {
  const groups = new Map<string, { title: string; ticketClass: string; count: number }>();
  for (const { title, ticketClass } of items) {
    const key = `${title}|${ticketClass}`;
    const group = groups.get(key) ?? { title, ticketClass, count: 0 };
    groups.set(key, { ...group, count: group.count + 1 });
  }
  return [...groups.values()].map(
    ({ title, ticketClass, count }) => `${title}, ${count} ${ticketClass} Ticket${count > 1 ? "s" : ""}`,
  );
}
