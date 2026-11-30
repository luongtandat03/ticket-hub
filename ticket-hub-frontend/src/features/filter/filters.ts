import type { Concert } from "../../data/landing";

export const SORTS = {
  date: "Date",
  "price-asc": "Price: low to high",
  "price-desc": "Price: high to low",
  name: "Name",
} as const;
export type SortKey = keyof typeof SORTS | "";
export interface Filters {
  singer: string;
  date: string;
  city: string;
  sort: SortKey;
}

const compare: Record<keyof typeof SORTS, (a: Concert, b: Concert) => number> =
  {
    date: (a, b) => a.start.localeCompare(b.start),
    "price-asc": (a, b) => (a.price ?? 0) - (b.price ?? 0),
    "price-desc": (a, b) => (b.price ?? 0) - (a.price ?? 0),
    name: (a, b) => a.singer.localeCompare(b.singer),
  };

export function applyFilters(list: Concert[], f: Filters) {
  const q = f.singer.trim().toLowerCase();
  const found = list.filter(
    (c) =>
      c.singer.toLowerCase().includes(q) &&
      (!f.date || c.end >= f.date) &&
      (!f.city || c.city === f.city),
  );
  return f.sort ? found.toSorted(compare[f.sort]) : found;
}
