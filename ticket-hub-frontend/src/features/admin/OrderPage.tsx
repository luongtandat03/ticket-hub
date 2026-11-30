import { useInfiniteQuery } from "@tanstack/react-query";
import type { TicketOrderResponse } from "../../types/order.types";
import type { PageResponse } from "../../types";
import { errorMessage, getData } from "../../lib/api";
import { money } from "../booking/cart";

/** TicketOrderResponse.orderStatus 0, 1, 2; the dot is the colour, the word carries the meaning */
const STATUS = [
  { label: "Pending", dot: "bg-amber-500" },
  { label: "Paid", dot: "bg-green-600" },
  { label: "Cancelled", dot: "bg-neutral-400" },
];

const when = (iso: string) =>
  new Date(iso).toLocaleString("en-GB", {
    day: "numeric",
    month: "short",
    hour: "2-digit",
    minute: "2-digit",
  });

/** Admin: the orders of one month, 50 at a time. */
export default function OrderPage({
  nTable,
  id,
}: {
  nTable: string;
  id?: string;
}) {
  const orders = useInfiniteQuery({
    queryKey: ["admin-orders", nTable],
    queryFn: ({ pageParam }) =>
      getData<PageResponse<TicketOrderResponse>>("/order/list/page", {
        nTable,
        cursor: pageParam,
        limit: 50,
      }),
    initialPageParam: "", // backend treats an empty cursor as the first page
    getNextPageParam: (last) => (last.hasMore ? last.nextCursor : undefined),
  });

  const rows = orders.data?.pages.flatMap((page) => page.content) ?? [];
  const empty = orders.isPending
    ? "Loading orders"
    : orders.isError
      ? errorMessage(orders.error)
      : "No orders this month";

  return (
    <section
      id={id}
      className="scroll-mt-6 rounded-2xl border border-neutral-900/8 bg-white"
    >
      <div className="flex items-baseline justify-between px-5 pt-5 sm:px-6 sm:pt-6">
        <h2 className="text-base font-medium text-neutral-900">Orders</h2>
        {rows.length > 0 && (
          <p className="text-[13px] text-neutral-500 tabular-nums">
            {rows.length}
            {orders.hasNextPage ? "+" : ""} orders
          </p>
        )}
      </div>

      <div className="mt-3 overflow-x-auto">
        <table className="w-full text-sm tabular-nums">
          <thead>
            <tr className="text-left text-[13px] text-neutral-500">
              <th className="px-5 py-2 font-normal sm:px-6">Order</th>
              <th className="hidden px-3 py-2 text-right font-normal sm:table-cell">
                Tickets
              </th>
              <th className="px-3 py-2 text-right font-normal">Total</th>
              <th className="px-3 py-2 font-normal">Status</th>
              <th className="hidden px-5 py-2 text-right font-normal sm:table-cell sm:px-6">
                Date
              </th>
            </tr>
          </thead>
          <tbody>
            {rows.map((order) => (
              <tr
                key={order.id}
                className="h-11 border-t border-neutral-900/8 transition-colors duration-150 hover:bg-neutral-50"
              >
                <td
                  className="max-w-28 truncate px-5 font-mono text-[13px] text-neutral-900 sm:max-w-56 sm:px-6"
                  title={order.orderNumber}
                >
                  {order.orderNumber}
                </td>
                <td className="hidden px-3 text-right text-neutral-900 sm:table-cell">
                  {order.quantity}
                </td>
                <td className="px-3 text-right whitespace-nowrap text-neutral-900">
                  {money(order.totalAmount)}
                </td>
                <td className="px-3 whitespace-nowrap text-neutral-600">
                  <span
                    className={`mr-2 inline-block size-1.5 rounded-full align-middle ${STATUS[order.orderStatus]?.dot}`}
                  />
                  {STATUS[order.orderStatus]?.label ?? order.orderStatus}
                </td>
                <td className="hidden px-5 text-right whitespace-nowrap text-neutral-600 sm:table-cell sm:px-6">
                  {when(order.orderDate)}
                </td>
              </tr>
            ))}
            {rows.length === 0 && (
              <tr className="border-t border-neutral-900/8">
                <td
                  colSpan={5}
                  className="px-5 py-10 text-center text-neutral-500 sm:px-6"
                >
                  {empty}
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {orders.hasNextPage && (
        <div className="border-t border-neutral-900/8 px-5 py-3 sm:px-6">
          <button
            type="button"
            onClick={() => orders.fetchNextPage()}
            disabled={orders.isFetchingNextPage}
            className="h-8 cursor-pointer rounded-lg border border-neutral-900/8 bg-neutral-100 px-3 text-[13px] text-neutral-900 transition-colors duration-150 hover:bg-neutral-200/70 disabled:cursor-default disabled:text-neutral-500"
          >
            {orders.isFetchingNextPage ? "Loading" : "Load more"}
          </button>
        </div>
      )}
    </section>
  );
}
