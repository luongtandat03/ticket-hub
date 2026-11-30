import { useQuery } from "@tanstack/react-query";
import { useSearchParams } from "react-router-dom";
import { getData, http } from "../../lib/api";
import type { TicketOrderResponse } from "../../types/order.types";
import PaymentSuccessPage from "../booking/PaymentSuccessPage";

type VnPayReply = { RspCode: string; Message: string };

export default function PaymentResultPage() {
  const [params] = useSearchParams();
  const orderNumber = sessionStorage.getItem("paying-order");

  const confirm = useQuery({
    queryKey: ["vnpay-return", params.toString()],
    queryFn: async () =>
      (await http.get<VnPayReply>("/payment/callback", { params })).data,
    staleTime: Infinity,
    retry: false,
  });

  const order = useQuery({
    queryKey: ["order", orderNumber],
    queryFn: () => getData<TicketOrderResponse>(`/order/${orderNumber}`),
    enabled: !!orderNumber && confirm.isSuccess,
    refetchInterval: (q) =>
      q.state.data?.orderStatus === 0 && q.state.dataUpdateCount < 10
        ? 2000
        : false,
  });

  if (params.get("vnp_ResponseCode") === "24")
    return <p>You have cancelled the payment</p>;

  if (confirm.data && !["00", "02"].includes(confirm.data.RspCode)) {
    return <p role="alert">Invalid payment result.</p>;
  }
  // step 4 of the booking: the ticket and its QR code
  if (orderNumber && order.data?.orderStatus === 1) return <PaymentSuccessPage orderNumber={orderNumber} />;

  if (order.data?.orderStatus === 2)
    return <p>Đơn đã huỷ. Nếu tiền đã bị trừ, hệ thống sẽ hoàn lại.</p>;

  return <p aria-live="polite">Đang xác nhận thanh toán...</p>;
}
