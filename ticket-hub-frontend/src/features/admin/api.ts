import { getData, http, postData } from "../../lib/api";
import type { PageResponse } from "../../types";

/** OrderStatsResponse: one month of orders; revenue and tickets count paid orders only */
export interface OrderStats {
  month: string;
  revenue: number;
  ticketsSold: number;
  paidOrders: number;
  pendingOrders: number;
  cancelledOrders: number;
  /** every day of the month, date as "2026-11-03" */
  days: { date: string; revenue: number; tickets: number }[];
  /** best sellers by paid revenue, at most 5 */
  concerts: { ticketId: string; name: string; revenue: number; tickets: number }[];
}

export const getStats = (nTable: string) => getData<OrderStats>("/order/stats", { nTable });

export interface WaitingReview {
  id: string;
  name: string;
  rating: number;
  comment: string;
  createdAt: string;
}

export const getWaitingReviews = () =>
  getData<PageResponse<WaitingReview>>("/reviews/waiting", { size: 50 });

export const approveReview = (reviewId: string) => http.patch(`/reviews/${reviewId}/approve`);

/** ExportJobResponse.status in the backend */
const ExportStatus = { PENDING: 0, DONE: 1, FAILED: 2 } as const;

type ExportJob = {
  jobId: string;
  status: (typeof ExportStatus)[keyof typeof ExportStatus];
  url: string | null;
  error: string | null;
};

/** The backend could not write the file; the message is its reason (ExportJobResponse.error). */
export class ExportFailedError extends Error {}

/**
 * Exports one month of orders in the background (KafkaExportConsumer writes the .xlsx to S3),
 * then downloads the file.
 */
export async function downloadOrders(nTable: string) {
  let job = await postData<ExportJob>("/export/jobs", null, { nTable });

  // ends on DONE/FAILED, or with a 404 once Redis forgets the job (15 minutes)
  while (job.status === ExportStatus.PENDING) {
    await new Promise((resolve) => setTimeout(resolve, 2000));
    job = await getData<ExportJob>(`/export/jobs/${job.jobId}`);
  }

  if (job.status === ExportStatus.FAILED || !job.url) {
    throw new ExportFailedError(job.error ?? "Export failed, please try again");
  }

  // a signed S3 link valid for 15 minutes; the browser saves it as orders-<nTable>.xlsx
  location.assign(job.url);
}