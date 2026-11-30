export interface TicketDetailResponse {
  id: string;
  name: string;
  description: string;
  stockInitial: number;
  stockAvailable: number;
  stockPrepared: boolean;
  priceOriginal: number;
  priceFlash: number;
  saleStartTime: string;
  saleEndTime: string;
  status: number;
  activityId: string;
  createdAt: string;
  updatedAt: string;
  version: number;
}

export interface TicketDetailListResponse {
  ticketDetailList: TicketDetailResponse[];
  version: number;
}

export interface TicketListResponse {
  ticketList: TicketResponse[];
  version: number;
}

export interface TicketResponse {
  id: string;
  name: string;
  description: string;
  artist: string;
  city: string;
  imageUrl: string;
  startTime: string;
  endTime: string;
  status: number;
  /** cheapest ticket class (its flash price when set); null without classes */
  minPrice: number | null;
  /** first ticket class to open / last one to close its sale */
  saleStartTime: string | null;
  saleEndTime: string | null;
  createdAt: string;
  updatedAt: string;
}
