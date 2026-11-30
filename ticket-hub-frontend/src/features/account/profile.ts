import { useSyncExternalStore } from "react";
import { auth } from "../../lib/auth";

export interface Profile {
  name: string;
}

const listeners = new Set<() => void>();
let cache: { key: string; raw: string | null; profile: Profile } | undefined;

// shortcut: the backend has no full-name field (PUT /identity/me), so the name lives in this browser, per account;
// email and phone come from GET /identity/me (useMe)
const key = () => `profile:${auth.claims()?.sub ?? ""}`;

function read(): Profile {
  const k = key();
  const raw = localStorage.getItem(k);
  // same object while nothing changed, as useSyncExternalStore requires
  if (cache?.key === k && cache.raw === raw) return cache.profile;
  let saved: Partial<Profile> = {};
  try {
    saved = JSON.parse(raw ?? "{}");
  } catch {
    // a broken entry falls back to the defaults
  }
  const profile = { name: saved.name ?? "" };
  cache = { key: k, raw, profile };
  return profile;
}

export const profile = {
  update(patch: Partial<Profile>) {
    localStorage.setItem(key(), JSON.stringify({ ...read(), ...patch }));
    listeners.forEach((notify) => notify());
  },
};

export const useProfile = () =>
  useSyncExternalStore(
    (notify) => {
      listeners.add(notify);
      return () => listeners.delete(notify);
    },
    read,
  );
