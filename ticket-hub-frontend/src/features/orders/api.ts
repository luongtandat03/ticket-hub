import { useQuery } from "@tanstack/react-query";
import { getData, http } from "../../lib/api";
import { OrderStatus } from "../../types/order.types";

/** GET /order/me: an order of the caller with the event it is for */
export interface MyOrderResponse {
  orderNumber: string;
  status: (typeof OrderStatus)[keyof typeof OrderStatus];
  quantity: number;
  totalAmount: number;
  orderDate: string;
  /** when a pending order is cancelled; null once paid or cancelled */
  expiresAt: string | null;
  /** the concert, for /concerts/{ticketId}; null when it was deleted */
  ticketId: string | null;
  eventName: string | null;
  artist: string | null;
  city: string | null;
  imageUrl: string | null;
  eventStart: string | null;
  ticketClass: string | null;
  /** "1 D5, 1 D6" for seat orders, empty otherwise */
  seats: string;
}

/** The caller's orders of the last 12 months, newest first. */
export const useMyOrders = () =>
  useQuery({ queryKey: ["my-orders"], queryFn: () => getData<MyOrderResponse[]>("/order/me"), staleTime: 0 });

export const isPaid = (order: MyOrderResponse) => order.status === OrderStatus.PAID;

/** "Adele Concert, 2 VIP tickets, seats 1 D5, 1 D6" */
export function orderLabel(order: MyOrderResponse) {
  const event = order.eventName ?? order.orderNumber;
  const kind = order.ticketClass ? `${order.ticketClass} ticket` : "ticket";
  const tickets = `${order.quantity} ${kind}${order.quantity > 1 ? "s" : ""}`;
  return order.seats ? `${event}, ${tickets}, seats ${order.seats}` : `${event}, ${tickets}`;
}

/**
 * PNG QR code of a paid order of the caller, as a data URL (an <img> src and a download link alike).
 * A data URL needs no revokeObjectURL, so nothing leaks when the query cache drops it.
 */
export const useTicketQr = (orderNumber: string) =>
  useQuery({
    queryKey: ["ticket-qr", orderNumber],
    queryFn: async () => {
      const { data } = await http.get<Blob>(`/order/${orderNumber}/qr`, { responseType: "blob" });
      return await new Promise<string>((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(reader.result as string);
        reader.onerror = () => reject(reader.error);
        reader.readAsDataURL(data);
      });
    },
    // the code never changes for an order
    staleTime: Infinity,
    retry: false,
  });
