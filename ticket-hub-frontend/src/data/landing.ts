// Sample data for the landing page until the backend exposes these lists.
// Images were cut out of the design file (see public/images/landing).

export interface Concert {
  id: string;
  singer: string;
  city: string;
  /** ISO dates of the concert run */
  start: string;
  end: string;
  image: string;
  /** cheapest ticket, in VND */
  price?: number;
  /** epoch ms when ticket sales open; later than now = "Coming soon" */
  opensAt?: number;
  /** epoch ms when ticket sales close, shown as the "Time to end" countdown */
  endsAt?: number;
}

const IMG = "/images/landing";

const benefitText = "You can pay a ticket in 2 portions throughout a fixed period of time. Start invoicing for free.";

export const benefits = [
  { title: "Instalment Payment!", text: benefitText, image: `${IMG}/benefits/instalment.png` },
  { title: "Online Booking!", text: benefitText, image: `${IMG}/benefits/online.png` },
  { title: "Refundable Tickets!", text: benefitText, image: `${IMG}/benefits/refundable.png` },
  { title: "Cheapest Tickets!", text: benefitText, image: `${IMG}/benefits/cheapest.png` },
];

export const buySteps = [
  { title: "Choose A Concert", text: "You can see concert tickets in our website and check which one is good for you.", image: `${IMG}/steps/concert.png` },
  { title: "Choose Date & Time", text: "You Can check date and time of your favorite concert in our website", image: `${IMG}/steps/date.png` },
  { title: "Pay Your Bill", text: "After choosing your date and time and your preferred seat you can pay ticket online", image: `${IMG}/steps/bill.png` },
  { title: "Download Your Ticket!", text: "After completing checkout process you can download your ticket and get ready for concert", image: `${IMG}/steps/download.png` },
];

const faqAnswer = "Lorem ipsum dolor sit amet consectetur. Eleifend nunc habi loremut egestas. Convallis praesent egestas suscipit hendrerit sem eualiquet feugiat. Amet vulputate rhoncus falectus duis in ultricies pharetra.";

export const faqs = [
  "I haven’t received any order confirmation yet. Did my booking go through?",
  "I am not able/do not want to attend an already booked event for personal reasons. Is there a possibility to cancel/rebook the tickets?",
  "I lost my e-Ticket. What can I do?",
  "An event was canceled/postponed/relocated, and I am not able/do not want to attend the event. Is it possible to cancel my tickets?",
  "I’ve already ordered tickets and now want to add another one. Is it possible yet to sit together?",
  "Can I transfer my ticket to a friend?",
  "Which payment methods can I use?",
  "Do I need to print my ticket?",
].map((question) => ({ question, answer: faqAnswer }));

export const partners = [
  { name: "Company", logo: `${IMG}/partners/company.png` },
  { name: "Abstract", logo: `${IMG}/partners/abstract.png` },
  { name: "Aspen Online", logo: `${IMG}/partners/aspen.png` },
  { name: "Crop and Highlight", logo: `${IMG}/partners/crop.png` },
  { name: "N", logo: `${IMG}/partners/n.png` },
  { name: "Millssy", logo: `${IMG}/partners/millssy.png` },
  { name: "Peppermint", logo: `${IMG}/partners/peppermint.png` },
  { name: "Pixie Labs", logo: `${IMG}/partners/pixie.png` },
];

/** "Oct 17", "June 17", "Sep17" style labels; dates are plain ISO days, so format them in UTC. */
export const formatDay = (iso: string, month: "short" | "long") =>
  new Date(iso).toLocaleDateString("en-US", { month, day: month === "short" ? "2-digit" : "numeric", timeZone: "UTC" });
