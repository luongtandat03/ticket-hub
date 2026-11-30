import { useQuery } from "@tanstack/react-query";
import { useEffect } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { getData } from "../../lib/api";
import type { OrderQueue } from "../../types/order.types";

export default function QueuePage() {
  const { token = "" } = useParams();
  const navigate = useNavigate();
  const { data, isError } = useQuery({
    queryKey: ["queue", token],
    queryFn: () => getData<OrderQueue>(`/order/status/${token}`),
    refetchInterval: (query) => {
      const done = query.state.data && query.state.data.status != 0;
      return done || query.state.dataUpdateCount >= 20 ? false : 1500;
    },
  });

  useEffect(() => {
    if (data?.status === 1) {
      navigate(`/orders/${data.orderNumber}`, { replace: true });
    }
  }, [data, navigate]);

  if (isError)
    return (
      <p role="alert">An error occurred while fetching the order status.</p>
    );
  if (data?.status === 2) return <p role="alert">{data.message}</p>;
  return (
    <p aria-live="polite">Your order is being processed. Please wait...</p>
  );
}
