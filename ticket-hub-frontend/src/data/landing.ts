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

export interface NewsItem {
  id: string;
  title: string;
  excerpt: string;
  image: string;
  author: string;
  avatar: string;
  date: string;
  readMinutes: number;
}

const excerpt = "Lorem ipsum dolor sit amet consectetur. A vivamus donec bibendum massa erat the ultrices nulla. Velit euismod gravida...";

export const news: NewsItem[] = [
  { id: "taylor-world-tour", title: "Taylor Swift in Biggest World Tour", excerpt, image: `${IMG}/news/news-1.jpg`, author: "Jonathan Wills", avatar: `${IMG}/news/author-1.jpg`, date: "July 17, 2024", readMinutes: 5 },
  { id: "royal-albert-hall", title: "Royal Albert Hall New Events", excerpt, image: `${IMG}/news/news-2.jpg`, author: "Marian Ed", avatar: `${IMG}/news/author-2.jpg`, date: "June 13, 2024", readMinutes: 10 },
  { id: "yanni-london", title: "Yanni Will Be in London", excerpt, image: `${IMG}/news/news-3.jpg`, author: "Jack Nikelson", avatar: `${IMG}/news/author-3.jpg`, date: "May 08, 2024", readMinutes: 7 },
  { id: "classic-piano-night", title: "Classic Piano Night Returns", excerpt, image: `${IMG}/news/news-3.jpg`, author: "Jack Nikelson", avatar: `${IMG}/news/author-3.jpg`, date: "April 22, 2024", readMinutes: 4 },
  { id: "stadium-tour", title: "Behind the Scenes of a Stadium Tour", excerpt, image: `${IMG}/news/news-1.jpg`, author: "Jonathan Wills", avatar: `${IMG}/news/author-1.jpg`, date: "April 02, 2024", readMinutes: 6 },
  { id: "summer-at-the-hall", title: "Summer Concerts at the Royal Albert Hall", excerpt, image: `${IMG}/news/news-2.jpg`, author: "Marian Ed", avatar: `${IMG}/news/author-2.jpg`, date: "March 15, 2024", readMinutes: 8 },
];

export interface Review {
  id: string;
  text: string;
  experienced: string;
  name: string;
  location: string;
  avatar: string;
}

export const reviewRows: Review[][] = [
  [
    { id: "olivia", text: "The music was great, we would go anytime again. We had a great time, and the price was fair. Just the location wasn't easy to find.", experienced: "02 July 2024", name: "Olivia", location: "Leeds, UK", avatar: `${IMG}/reviews/eliza.jpg` },
    { id: "emily", text: "We got tickets for Taylor Swift when noone else could. We had the best time ever at teh concert. Thanks Ticketer, your reselling site made it possible to have what seemed impossible!", experienced: "10 July 2024", name: "Emily", location: "Manchester, UK", avatar: `${IMG}/reviews/emily.jpg` },
    { id: "william", text: "Ok so credit where its due having raised the issue with  they quickly got back to me and refunded the difference. They also managed to get me the tickets so my daughter got to see Taylor Swift", experienced: "22 June 2024", name: "William", location: "Birmingham, UK", avatar: `${IMG}/reviews/william.jpg` },
    { id: "daisy", text: "I had such a great experience!!! I bought an eras tour ticket and they promised to transfer it until the upcoming concert which is 10 days away. I got the ticket the day after", experienced: "31 July 2024", name: "Daisy", location: "Liverpool, UK", avatar: `${IMG}/reviews/daisy.jpg` },
    { id: "chloe", text: "The music was a great time, the location was easy to find and the price was very great. We will be back next year.", experienced: "15 July 2024", name: "Chloe", location: "Leicester, UK", avatar: `${IMG}/reviews/sophie.jpg` },
  ],
  [
    { id: "mathias", text: "The show was great, anytime again. We had fun. Just the price was too much, and the location wasn't very close. A great time.", experienced: "28 July 2024", name: "Mathias", location: "Manchester, UK", avatar: `${IMG}/reviews/william.jpg` },
    { id: "sophie", text: "The customer rep was really friendly and helped me resolve the issue of mobile transfer tickets. He even gave me a call back once .", experienced: "01 August 2024", name: "Sophie", location: "Oxford, UK", avatar: `${IMG}/reviews/sophie.jpg` },
    { id: "james", text: "Thank you Ticketer. It explained clearly what I needed to do to ensure the process went smoothly and responded quickly to the issues I needed help with.", experienced: "01 August 2024", name: "James", location: "Porstmouth, UK", avatar: `${IMG}/reviews/james.jpg` },
    { id: "eliza", text: "Called couple of days ago. Agent Maria was extremely helpful and extremely kind. I mean stubhub sucks but at least they have good employees. Xoxo", experienced: "23 August 2024", name: "Eliza", location: "York, UK", avatar: `${IMG}/reviews/eliza.jpg` },
  ],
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
