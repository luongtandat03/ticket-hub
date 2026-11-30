import type { ReactNode } from "react";
import { Link } from "react-router-dom";

export const primaryButton =
  "flex h-12 w-full cursor-pointer items-center justify-center rounded-xl bg-brand text-sm text-white hover:bg-[#1f2173] disabled:cursor-default disabled:bg-[#cecece] disabled:text-line";
export const textLink = "mx-auto block w-fit cursor-pointer text-sm hover:underline";

/** Grey page with one white card: logo, title, a short text and the form (forgot / reset password). */
export default function AuthCard({ title, text, children }: { title: string; text: ReactNode; children: ReactNode }) {
  return (
    <main className="grid min-h-svh place-items-center bg-paper px-4 py-10">
      <div className="w-full max-w-152 rounded-3xl bg-white px-6 pt-20 pb-18 text-center">
        <Link to="/" aria-label="Ticketer home" className="inline-block">
          <img src="/logo.png" alt="TICKETER" className="h-9 w-auto" />
        </Link>
        <h1 className="mt-7.5 text-2xl text-ink">{title}</h1>
        <p className="mx-auto mt-5.5 max-w-93 text-sm text-body">{text}</p>
        <div className="mx-auto mt-9 max-w-100 text-left">{children}</div>
      </div>
    </main>
  );
}
