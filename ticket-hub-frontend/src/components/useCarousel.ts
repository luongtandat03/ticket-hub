import { useEffect, useRef } from "react";

const GAP = 16;

/**
 * Horizontal card row (`ref` on the scroll box, cards inside one flex track).
 * By default starts centred so the edge cards are cut evenly, as in the design; prev/next move one card.
 */
export function useCarousel(itemCount: number, centered = true) {
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const el = ref.current;
    if (!el || !centered) return;
    // fires once on observe and again whenever the row width changes (window resize, scrollbar appearing)
    const observer = new ResizeObserver(() => {
      el.scrollLeft = (el.scrollWidth - el.clientWidth) / 2;
    });
    observer.observe(el);
    return () => observer.disconnect();
  }, [itemCount, centered]);

  const scroll = (dir: 1 | -1) => {
    const el = ref.current;
    const card = el?.firstElementChild?.firstElementChild;
    if (el && card instanceof HTMLElement) {
      el.scrollBy({ left: dir * (card.offsetWidth + GAP), behavior: "smooth" });
    }
  };

  return { ref, prev: () => scroll(-1), next: () => scroll(1) };
}
