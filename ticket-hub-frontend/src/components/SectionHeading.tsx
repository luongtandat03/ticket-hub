import type { ReactNode } from "react";

interface Props {
  title: string;
  subtitle: ReactNode;
  /** "h1" when it is the page title (cart, checkout) */
  as?: "h1" | "h2";
}

export default function SectionHeading({ title, subtitle, as: Title = "h2" }: Props) {
  return (
    <div className="px-4 text-center">
      <Title className="text-2xl leading-[29px] text-ink">{title}</Title>
      <p className="mt-[5px] text-sm leading-[18px] text-body">{subtitle}</p>
    </div>
  );
}
