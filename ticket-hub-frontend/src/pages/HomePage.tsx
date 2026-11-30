import {
  Benefits,
  BuySteps,
  ConcertCarousel,
  Faq,
  Hero,
  Newsletter,
  Partners,
  Testimonials,
} from "../components";
import { comingSoon, endingSoon, useConcerts } from "../features/tickets/api";

export default function HomePage() {
  const { data: concerts = [] } = useConcerts();
  const ending = endingSoon(concerts);
  const upcoming = comingSoon(concerts);

  return (
    <>
      <Hero />
      <Benefits />
      {/* a carousel without concerts would be an empty row under its heading */}
      {ending.length > 0 && (
        <ConcertCarousel
          title="Time is Running Out!"
          subtitle="Explore nearby concerts and events here."
          concerts={ending}
          card={{ dates: "long", countdown: true }}
          className="pt-[105px]"
        />
      )}
      <BuySteps />
      {upcoming.length > 0 && (
        <ConcertCarousel
          title="Upcoming Concerts"
          subtitle="The best concerts will be held soon!"
          concerts={upcoming}
          card={{ comingSoon: true, action: "View Details" }}
          className="pt-[95px]"
        />
      )}
      <Newsletter />
      <Testimonials />
      <Faq />
      <Partners />
    </>
  );
}
