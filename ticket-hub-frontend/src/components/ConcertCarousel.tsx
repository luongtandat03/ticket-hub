import type { ComponentProps } from "react";
import type { Concert } from "../data/landing";
import BigCard from "./BigCard";
import CarouselArrows from "./CarouselArrows";
import SectionHeading from "./SectionHeading";
import { useCarousel } from "./useCarousel";

interface Props {
  title: string;
  subtitle: string;
  concerts: Concert[];
  className?: string;
  /** passed to every card, e.g. { comingSoon: true, action: "View Details" } */
  card?: Omit<ComponentProps<typeof BigCard>, "concert">;
}

/** Heading, arrows and a row of big cards ("Time is Running Out!", "Upcoming Concerts", "This week"). */
export default function ConcertCarousel({
  title,
  subtitle,
  concerts,
  className = "",
  card,
}: Props) {
  const { ref, prev, next } = useCarousel(concerts.length);

  return (
    <section className={className}>
      <SectionHeading title={title} subtitle={subtitle} />
      <CarouselArrows onPrev={prev} onNext={next} />
      <div ref={ref} className="hide-scrollbar mt-[22px] overflow-x-auto">
        <div className="mx-auto flex w-max gap-4 px-4">
          {concerts.map((concert) => (
            <BigCard key={concert.id} concert={concert} {...card} />
          ))}
        </div>
      </div>
    </section>
  );
}
