import type { ReactNode } from "react";

interface Props {
  title: string;
  subtitle: string;
  children: ReactNode;
  /** grey form panel, for the login step of the checkout (white page) */
  muted?: boolean;
}

/** Card with the form on the left and the concert photo with a greeting on the right. */
export default function AuthShell({ title, subtitle, children, muted = false }: Props) {
  return (
    <div className="grid overflow-hidden rounded-[20px] md:min-h-[918px] md:grid-cols-2">
      <div className={`flex items-center justify-center px-6 py-14 ${muted ? "bg-paper" : "bg-white"}`}>
        <div className="w-full max-w-100">
          {/* the photo panel with the greeting is hidden on phones */}
          <h1 className="mb-8 text-2xl text-ink md:hidden">{title}</h1>
          {children}
        </div>
      </div>
      <div className="relative hidden md:block">
        <img src="/images/pages/auth/concert.jpg" alt="" className="absolute inset-0 size-full object-cover" />
        <div className="relative flex h-full flex-col items-center justify-center px-6 text-center text-white">
          <h1 className="text-[32px] leading-10">{title}</h1>
          <p className="mt-0.5 text-base">{subtitle}</p>
        </div>
      </div>
    </div>
  );
}
