import { useCallback, useState, type PointerEvent } from "react";
import { money } from "../booking/cart";

type Day = { revenue: number; tickets: number };

const BRAND = "#3337bf";
// the comparison month stays neutral (one accent per chart) and dashed, so it never relies on colour alone
const PREVIOUS = "#8a8a8a";
const HEIGHT = 300;
const PAD = { top: 16, right: 44, bottom: 28, left: 48 };

const compact = new Intl.NumberFormat("en-US", {
  notation: "compact",
  maximumFractionDigits: 1,
});

/** Smallest of 1, 2, 2.5, 5 or 10 times a power of ten that is at least x */
function niceStep(x: number) {
  const pow = 10 ** Math.floor(Math.log10(x));
  return (
    [1, 2, 2.5, 5, 10].map((f) => f * pow).find((step) => step >= x) ?? 10 * pow
  );
}

/** Width of the element, kept up to date. */
function useWidth() {
  const [width, setWidth] = useState(0);
  const ref = useCallback((node: HTMLDivElement | null) => {
    if (!node) return;
    const observer = new ResizeObserver(([entry]) =>
      setWidth(entry.contentRect.width),
    );
    observer.observe(node);
    return () => observer.disconnect();
  }, []);
  return [ref, width] as const;
}

/** Paid revenue per day of one month against the month before. */
export default function RevenueChart({
  current,
  previous,
  lastDay,
  currentName,
  previousName,
  className = "",
}: {
  /** every day of the month shown */
  current: Day[];
  /** every day of the month before */
  previous: Day[];
  /** days of `current` that have happened: today for the running month */
  lastDay: number;
  /** "November" */
  currentName: string;
  /** "October" */
  previousName: string;
  className?: string;
}) {
  const [view, setView] = useState<"chart" | "table">("chart");
  const [ref, width] = useWidth();
  const [hover, setHover] = useState<number | null>(null);

  const days = current.length;
  const shown = current.slice(0, lastDay);
  const before = previous.slice(0, days);
  const max = Math.max(
    0,
    ...shown.map((day) => day.revenue),
    ...before.map((day) => day.revenue),
  );
  const step = max > 0 ? niceStep(max / 4) : 250_000;
  const top = max > 0 ? Math.ceil(max / step) * step : 4 * step;
  const ticks = Array.from(
    { length: Math.round(top / step) + 1 },
    (_, i) => i * step,
  );

  const innerWidth = Math.max(width - PAD.left - PAD.right, 1);
  const x = (i: number) =>
    PAD.left + (days > 1 ? (i / (days - 1)) * innerWidth : 0);
  const y = (value: number) =>
    PAD.top + (1 - value / top) * (HEIGHT - PAD.top - PAD.bottom);
  const path = (series: Day[]) =>
    series
      .map((day, i) => `${i ? "L" : "M"}${x(i)},${y(day.revenue)}`)
      .join("");
  const xTicks = (
    width < 480 ? [1, 10, 20, 30] : [1, 5, 10, 15, 20, 25, 30]
  ).filter((day) => day <= days);

  // direct labels at the line ends; pushed apart when both lines end close together
  const ends = [
    {
      name: currentName.slice(0, 3),
      i: shown.length - 1,
      y: y(shown.at(-1)?.revenue ?? 0),
    },
    {
      name: previousName.slice(0, 3),
      i: before.length - 1,
      y: y(before.at(-1)?.revenue ?? 0),
    },
  ].filter((end) => end.i >= 0);
  if (
    ends.length === 2 &&
    Math.abs(x(ends[0].i) - x(ends[1].i)) < 32 &&
    Math.abs(ends[0].y - ends[1].y) < 14
  ) {
    const [high, low] = ends[0].y <= ends[1].y ? ends : [ends[1], ends[0]];
    const middle = (high.y + low.y) / 2;
    high.y = middle - 7;
    low.y = middle + 7;
  }

  const onMove = (event: PointerEvent<SVGRectElement>) => {
    const box = event.currentTarget.getBoundingClientRect();
    const i = Math.round(((event.clientX - box.left) / box.width) * (days - 1));
    setHover(Math.min(days - 1, Math.max(0, i)));
  };

  const tipLeft = hover === null ? 0 : x(hover);
  const flip = tipLeft > width - 240;

  return (
    <section
      className={`min-w-0 rounded-2xl border border-neutral-900/8 bg-white p-5 sm:p-6 ${className}`}
    >
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h2 className="text-base font-medium text-neutral-900">
            Revenue by day
          </h2>
          <p className="mt-1 text-[13px] text-neutral-500">Paid orders, VND</p>
        </div>
        <div className="flex flex-wrap items-center gap-4">
          <div className="flex items-center gap-4 text-[13px] text-neutral-600">
            <span className="flex items-center gap-2">
              <span className="w-4 border-t-2" style={{ borderColor: BRAND }} />
              {currentName}
            </span>
            <span className="flex items-center gap-2">
              <span
                className="w-4 border-t-2 border-dashed"
                style={{ borderColor: PREVIOUS }}
              />
              {previousName}
            </span>
          </div>
          <div
            role="group"
            aria-label="View"
            className="flex rounded-[10px] bg-neutral-100 p-0.5"
          >
            {(["chart", "table"] as const).map((option) => (
              <button
                key={option}
                type="button"
                aria-pressed={view === option}
                onClick={() => setView(option)}
                className={`h-7 cursor-pointer rounded-lg px-3 text-[13px] capitalize transition-colors duration-150 ease-[cubic-bezier(0.22,1,0.36,1)] ${
                  view === option
                    ? "bg-white text-neutral-900 shadow-[0_1px_2px_rgba(0,0,0,0.05)]"
                    : "text-neutral-600 hover:text-neutral-900"
                }`}
              >
                {option}
              </button>
            ))}
          </div>
        </div>
      </div>

      {view === "chart" ? (
        <div ref={ref} className="relative mt-6" style={{ height: HEIGHT }}>
          {width > 0 && (
            <svg
              width={width}
              height={HEIGHT}
              role="img"
              aria-label={`Paid revenue per day in ${currentName} against ${previousName}. The table view lists every value.`}
              className="block"
            >
              {ticks.map((tick) => (
                <g key={tick}>
                  <line
                    x1={PAD.left}
                    x2={width - PAD.right}
                    y1={y(tick)}
                    y2={y(tick)}
                    className="stroke-neutral-900/8"
                  />
                  <text
                    x={PAD.left - 8}
                    y={y(tick)}
                    dy="0.32em"
                    textAnchor="end"
                    className="fill-neutral-500 text-xs tabular-nums"
                  >
                    {compact.format(tick)}
                  </text>
                </g>
              ))}
              {xTicks.map((day) => (
                <text
                  key={day}
                  x={x(day - 1)}
                  y={HEIGHT - 6}
                  textAnchor="middle"
                  className="fill-neutral-500 text-xs tabular-nums"
                >
                  {day}
                </text>
              ))}

              {shown.length > 0 && (
                <path
                  d={`${path(shown)}L${x(shown.length - 1)},${y(0)}L${x(0)},${y(0)}Z`}
                  fill={BRAND}
                  fillOpacity={0.1}
                />
              )}
              <path
                d={path(before)}
                fill="none"
                stroke={PREVIOUS}
                strokeWidth={2}
                strokeDasharray="4 4"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
              <path
                d={path(shown)}
                fill="none"
                stroke={BRAND}
                strokeWidth={2}
                strokeLinecap="round"
                strokeLinejoin="round"
              />

              {ends.map((end) => (
                // white halo: the label stays readable where the other line runs under it
                <text
                  key={end.name}
                  x={x(end.i) + 8}
                  y={end.y}
                  dy="0.32em"
                  stroke="white"
                  strokeWidth={3}
                  strokeLinejoin="round"
                  paintOrder="stroke"
                  className="fill-neutral-600 text-xs"
                >
                  {end.name}
                </text>
              ))}

              {hover !== null && (
                <g pointerEvents="none">
                  <line
                    x1={x(hover)}
                    x2={x(hover)}
                    y1={PAD.top}
                    y2={y(0)}
                    className="stroke-neutral-900/20"
                  />
                  {hover < before.length && (
                    <circle
                      cx={x(hover)}
                      cy={y(before[hover].revenue)}
                      r={4}
                      fill={PREVIOUS}
                      stroke="white"
                      strokeWidth={2}
                    />
                  )}
                  {hover < shown.length && (
                    <circle
                      cx={x(hover)}
                      cy={y(shown[hover].revenue)}
                      r={4}
                      fill={BRAND}
                      stroke="white"
                      strokeWidth={2}
                    />
                  )}
                </g>
              )}

              {/* hit area bigger than the lines: the whole plot snaps to the nearest day */}
              <rect
                x={PAD.left - 8}
                y={PAD.top}
                width={innerWidth + 16}
                height={HEIGHT - PAD.top - PAD.bottom}
                fill="transparent"
                onPointerMove={onMove}
                onPointerDown={onMove}
                onPointerLeave={() => setHover(null)}
              />
            </svg>
          )}

          {max === 0 && days > 0 && (
            <p className="pointer-events-none absolute inset-x-0 top-1/2 -translate-y-1/2 text-center text-sm text-neutral-500">
              No paid orders yet
            </p>
          )}

          {hover !== null && (
            <div
              className="pointer-events-none absolute top-2 z-10 w-56 rounded-[10px] border border-neutral-900/8 bg-white px-3 py-2.5 text-[13px] shadow-[0_8px_24px_rgba(0,0,0,0.06)]"
              style={{
                left: flip ? tipLeft - 12 : tipLeft + 12,
                transform: flip ? "translateX(-100%)" : undefined,
              }}
            >
              <p className="text-neutral-500">Day {hover + 1}</p>
              {hover < shown.length && (
                <>
                  <p className="mt-1.5 flex items-center gap-2">
                    <span
                      className="w-3 border-t-2"
                      style={{ borderColor: BRAND }}
                    />
                    <span className="text-neutral-600">{currentName}</span>
                    <span className="ml-auto font-medium tabular-nums text-neutral-900">
                      {money(shown[hover].revenue)}
                    </span>
                  </p>
                  <p className="flex justify-between pl-5 text-neutral-500 tabular-nums">
                    Tickets{" "}
                    <span>{shown[hover].tickets.toLocaleString("vi-VN")}</span>
                  </p>
                </>
              )}
              {hover < before.length && (
                <p className="mt-1.5 flex items-center gap-2">
                  <span
                    className="w-3 border-t-2 border-dashed"
                    style={{ borderColor: PREVIOUS }}
                  />
                  <span className="text-neutral-600">{previousName}</span>
                  <span className="ml-auto font-medium tabular-nums text-neutral-900">
                    {money(before[hover].revenue)}
                  </span>
                </p>
              )}
            </div>
          )}
        </div>
      ) : (
        <div className="mt-6 overflow-auto" style={{ height: HEIGHT }}>
          <table className="w-full text-[13px] tabular-nums">
            <thead className="sticky top-0 bg-white text-neutral-500">
              <tr>
                <th className="py-2 text-left font-normal">Day</th>
                <th className="py-2 text-right font-normal">{currentName}</th>
                <th className="py-2 text-right font-normal">Tickets</th>
                <th className="py-2 text-right font-normal">{previousName}</th>
              </tr>
            </thead>
            <tbody>
              {current.map((day, i) => (
                <tr key={i} className="border-t border-neutral-900/8">
                  <td className="py-2 text-neutral-600">{i + 1}</td>
                  <td className="py-2 text-right text-neutral-900">
                    {i < lastDay ? money(day.revenue) : "–"}
                  </td>
                  <td className="py-2 text-right text-neutral-900">
                    {i < lastDay ? day.tickets.toLocaleString("vi-VN") : "–"}
                  </td>
                  <td className="py-2 text-right text-neutral-600">
                    {i < before.length ? money(before[i].revenue) : "–"}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
