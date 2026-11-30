import { useState, type ReactNode } from "react";
import { useQuery } from "@tanstack/react-query";
import { Link, useLocation } from "react-router-dom";
import {
  ArrowLeft,
  LayoutDashboard,
  MessageSquareText,
  ReceiptText,
} from "lucide-react";
import OrderPage from "../features/admin/OrderPage";
import ReviewQueue from "../features/admin/ReviewQueue";
import RevenueChart from "../features/admin/RevenueChart";
import {
  downloadOrders,
  ExportFailedError,
  getStats,
  type OrderStats,
} from "../features/admin/api";
import { money } from "../features/booking/cart";
import { errorMessage } from "../lib/api";

/** "2026-11", the format of <input type="month">, in local time */
const toMonth = (date: Date) =>
  `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}`;
const monthName = (date: Date, month: "long" | "short" = "long") =>
  date.toLocaleString("en-US", { month });
const count = (value: number) => value.toLocaleString("vi-VN");

const sections = [
  { href: "#overview", label: "Overview", icon: LayoutDashboard },
  { href: "#orders", label: "Orders", icon: ReceiptText },
  { href: "#reviews", label: "Reviews", icon: MessageSquareText },
];

function Sidebar() {
  const { hash } = useLocation();
  const active = hash || "#overview";

  return (
    <aside className="border-b border-neutral-900/8 bg-white lg:fixed lg:inset-y-0 lg:left-0 lg:w-60 lg:border-r lg:border-b-0">
      <div className="flex items-center gap-4 px-4 lg:h-full lg:flex-col lg:items-stretch lg:gap-6 lg:px-3 lg:py-5">
        <Link
          to="/"
          aria-label="Ticketer home"
          className="flex h-14 shrink-0 items-center lg:h-8 lg:px-2.5"
        >
          <img src="/logo.png" alt="TICKETER" className="h-6 w-auto" />
        </Link>
        <nav
          aria-label="Dashboard"
          className="hide-scrollbar flex gap-1 overflow-x-auto lg:flex-col lg:gap-0.5"
        >
          {sections.map(({ href, label, icon: Icon }) => (
            <a
              key={href}
              href={href}
              aria-current={active === href ? "location" : undefined}
              className={`flex h-9 shrink-0 items-center gap-2.5 rounded-lg px-2.5 text-sm transition-colors duration-150 ease-[cubic-bezier(0.22,1,0.36,1)] ${
                active === href
                  ? "bg-neutral-100 text-neutral-900"
                  : "text-neutral-600 hover:bg-neutral-50 hover:text-neutral-900"
              }`}
            >
              <Icon size={16} strokeWidth={1.5} className="text-neutral-500" />
              {label}
            </a>
          ))}
        </nav>
        <Link
          to="/"
          className="ml-auto hidden h-9 shrink-0 items-center gap-2.5 rounded-lg px-2.5 text-sm text-neutral-600 transition-colors duration-150 hover:text-neutral-900 sm:flex lg:mt-auto lg:ml-0"
        >
          <ArrowLeft size={16} strokeWidth={1.5} className="text-neutral-500" />
          Back to site
        </Link>
      </div>
    </aside>
  );
}

/** Half-circle bite where a perforation line meets the card edge, like a torn-off ticket stub */
const Notch = ({ bottom = false }: { bottom?: boolean }) => (
  <svg
    aria-hidden
    width="12"
    height="7"
    viewBox="0 0 12 7"
    className={`absolute -left-1.5 hidden fill-neutral-50 stroke-neutral-900/8 xl:block ${bottom ? "-bottom-px rotate-180" : "-top-px"}`}
  >
    <path d="M0.5 0 A5.5 5.5 0 0 0 11.5 0" />
  </svg>
);

/** "+12% vs Oct 1–27": green when it went up, red when it went down */
function Change({
  now,
  before,
  period,
}: {
  now: number;
  before?: number;
  period: string;
}) {
  if (before === undefined)
    return <span className="text-neutral-500">&nbsp;</span>;
  const percent =
    before === 0 ? null : Math.round(((now - before) / before) * 100);
  // "Oct 1–27" never wraps in the middle
  const when = <span className="whitespace-nowrap">{period}</span>;
  if (percent === null || percent === 0) {
    return (
      <span className="text-neutral-500">
        {now === before || percent === 0 ? "Same as" : "None in"} {when}
      </span>
    );
  }
  return (
    <span className={percent > 0 ? "text-green-700" : "text-red-600"}>
      {percent > 0 ? "+" : ""}
      {percent}% vs {when}
    </span>
  );
}

function StatStrip({
  stats,
  before,
  compareDays,
  period,
}: {
  stats?: OrderStats;
  before?: OrderStats;
  compareDays?: number;
  period: string;
}) {
  // the running month is compared with the same days of the month before, not with all of it
  const sum = (key: "revenue" | "tickets") =>
    before?.days
      .slice(0, compareDays)
      .reduce((total, day) => total + day[key], 0);
  const orders = stats
    ? stats.paidOrders + stats.pendingOrders + stats.cancelledOrders
    : 0;

  const cells: { label: string; value?: string; meta: ReactNode }[] = [
    {
      label: "Revenue collected",
      value: stats && money(stats.revenue),
      meta: stats && (
        <Change now={stats.revenue} before={sum("revenue")} period={period} />
      ),
    },
    {
      label: "Tickets sold",
      value: stats && count(stats.ticketsSold),
      meta: stats && (
        <Change
          now={stats.ticketsSold}
          before={sum("tickets")}
          period={period}
        />
      ),
    },
    {
      label: "Awaiting payment",
      value: stats && count(stats.pendingOrders),
      meta: <span className="text-neutral-500">Orders not paid yet</span>,
    },
    {
      label: "Cancelled",
      value: stats && count(stats.cancelledOrders),
      meta: stats && (
        <span className="text-neutral-500">
          {orders
            ? `${Math.round((stats.cancelledOrders / orders) * 100)}% of all orders`
            : "No orders yet"}
        </span>
      ),
    },
  ];

  return (
    <section
      aria-label="Month in numbers"
      className="grid grid-cols-3 rounded-2xl border border-neutral-900/8 bg-white xl:grid-cols-[1.5fr_1fr_1fr_1fr]"
    >
      {cells.map((cell, i) => (
        <div
          key={cell.label}
          className={`relative flex min-w-0 flex-col gap-2 p-5 sm:p-6 ${
            i === 0
              ? "col-span-3 xl:col-span-1"
              : "border-t border-dashed border-neutral-900/15 xl:border-t-0 xl:border-l"
          } ${i > 1 ? "border-l" : ""}`}
        >
          {i > 0 && (
            <>
              <Notch />
              <Notch bottom />
            </>
          )}
          <p className="text-[13px] text-neutral-600">{cell.label}</p>
          {cell.value === undefined ? (
            <span className="h-7 w-24 rounded-md bg-neutral-100" />
          ) : (
            <p className="truncate text-2xl leading-7 font-medium tabular-nums text-neutral-900 sm:text-[28px]">
              {cell.value}
            </p>
          )}
          <p className="text-[13px] leading-5">{cell.meta ?? <>&nbsp;</>}</p>
        </div>
      ))}
    </section>
  );
}

function TopConcerts({ concerts }: { concerts?: OrderStats["concerts"] }) {
  const max = Math.max(
    1,
    ...(concerts ?? []).map((concert) => concert.revenue),
  );

  return (
    <section className="rounded-2xl border border-neutral-900/8 bg-white p-5 sm:p-6">
      <h2 className="text-base font-medium text-neutral-900">Top concerts</h2>
      <p className="mt-1 text-[13px] text-neutral-500">By paid revenue</p>
      {concerts?.length === 0 && (
        <p className="py-10 text-center text-sm text-neutral-500">
          No paid orders this month
        </p>
      )}
      <ol className="mt-6 flex flex-col gap-5">
        {(concerts ?? Array.from({ length: 4 }, () => undefined)).map(
          (concert, i) =>
            concert ? (
              <li
                key={concert.ticketId}
                className="grid grid-cols-[16px_minmax(0,1fr)_7.5rem] items-baseline gap-x-3 gap-y-2"
              >
                <span className="text-[13px] text-neutral-500 tabular-nums">
                  {i + 1}
                </span>
                <span
                  className="truncate text-sm text-neutral-900"
                  title={concert.name}
                >
                  {concert.name}
                </span>
                <span className="text-right text-sm text-neutral-900 tabular-nums">
                  {money(concert.revenue)}
                </span>
                <span className="col-start-2 self-center">
                  <span
                    className={`block h-1 min-w-1 rounded-full ${i === 0 ? "bg-brand" : "bg-neutral-300"}`}
                    style={{ width: `${(concert.revenue / max) * 100}%` }}
                  />
                </span>
                <span className="text-right text-xs text-neutral-500 tabular-nums">
                  {count(concert.tickets)} tickets
                </span>
              </li>
            ) : (
              <li key={i} className="h-11 rounded-lg bg-neutral-100" />
            ),
        )}
      </ol>
    </section>
  );
}

/** Admin dashboard: one month of sales, its orders and the reviews waiting for approval. */
export default function ManagerPage() {
  const [month, setMonth] = useState(() => toMonth(new Date()));
  const [exporting, setExporting] = useState(false);
  const [exportError, setExportError] = useState<string>();

  const [year, monthIndex] = month.split("-").map(Number);
  const shown = new Date(year, monthIndex - 1);
  const previous = new Date(year, monthIndex - 2);
  // the backend keeps one order table per month: nTable=202611 -> tbl_ticket_order_202611
  const nTable = month.replace("-", "");
  const previousTable = toMonth(previous).replace("-", "");

  const stats = useQuery({
    queryKey: ["admin-stats", nTable],
    queryFn: () => getStats(nTable),
  });
  const before = useQuery({
    queryKey: ["admin-stats", previousTable],
    queryFn: () => getStats(previousTable),
  });

  const running = month === toMonth(new Date());
  const today = new Date().getDate();
  const lastDay = running ? today : (stats.data?.days.length ?? 0);
  const compareDays = running
    ? Math.min(today, before.data?.days.length ?? today)
    : undefined;
  const period = running
    ? `${monthName(previous, "short")} 1–${compareDays}`
    : monthName(previous);

  const exportMonth = async () => {
    setExporting(true);
    setExportError(undefined);
    try {
      await downloadOrders(nTable);
    } catch (err) {
      setExportError(
        err instanceof ExportFailedError ? err.message : errorMessage(err),
      );
    } finally {
      setExporting(false);
    }
  };

  return (
    <div className="min-h-svh bg-neutral-50 text-neutral-900">
      <Sidebar />
      <main className="lg:pl-60">
        <div className="mx-auto flex max-w-[1440px] flex-col gap-6 px-4 py-6 sm:px-8 sm:py-8">
          <header
            id="overview"
            className="mb-2 flex scroll-mt-8 flex-wrap items-end justify-between gap-4"
          >
            <div>
              <h1 className="text-[28px] leading-tight font-medium">
                {monthName(shown)} {year}
              </h1>
              <p className="mt-1 text-sm text-neutral-500">
                Ticket sales against {monthName(previous)}{" "}
                {previous.getFullYear()}
              </p>
            </div>
            <div className="flex items-center gap-2">
              {/* uncontrolled: browsers without a month picker show a text box, which must accept partial input */}
              <input
                type="month"
                aria-label="Month"
                defaultValue={month}
                max={toMonth(new Date())}
                placeholder="YYYY-MM"
                onChange={(event) =>
                  /^\d{4}-\d{2}$/.test(event.target.value) &&
                  setMonth(event.target.value)
                }
                className="h-9 rounded-[10px] border border-neutral-900/8 bg-white px-3 text-sm text-neutral-900 tabular-nums"
              />
              <button
                type="button"
                onClick={exportMonth}
                disabled={exporting}
                className="h-9 cursor-pointer rounded-[10px] bg-brand px-4 text-sm font-medium text-white transition-colors duration-150 ease-[cubic-bezier(0.22,1,0.36,1)] hover:bg-[#2a2ea3] disabled:cursor-default disabled:opacity-60"
              >
                {exporting ? "Exporting…" : "Export to Excel"}
              </button>
            </div>
          </header>

          {(exportError || stats.isError) && (
            <p role="alert" className="-mt-2 text-sm text-red-600">
              {exportError ?? errorMessage(stats.error)}
            </p>
          )}

          <StatStrip
            stats={stats.data}
            before={before.data}
            compareDays={compareDays}
            period={period}
          />

          {/* grid-cols-1 is minmax(0, 1fr): the chart measures its own width, so the column must be allowed to shrink */}
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
            <RevenueChart
              className="lg:col-span-2"
              current={stats.data?.days ?? []}
              previous={before.data?.days ?? []}
              lastDay={lastDay}
              currentName={monthName(shown)}
              previousName={monthName(previous)}
            />
            <TopConcerts concerts={stats.data?.concerts} />
          </div>

          <OrderPage id="orders" nTable={nTable} />
          <ReviewQueue id="reviews" />
        </div>
      </main>
    </div>
  );
}
