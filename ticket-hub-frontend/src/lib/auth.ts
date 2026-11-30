import { useSyncExternalStore } from "react";

const KEY = "token";
const REFRESH_KEY = "refreshToken";

type Claims = { sub: string; exp: number; authorities?: string[] };

const decode = (token: string): Claims => {
  return JSON.parse(
    atob(token.split(".")[1].replaceAll("-", "+").replaceAll("_", "/")),
  );
};

const expired = (token: string | null) => !token || decode(token).exp * 1000 < Date.now();

const listeners = new Set<() => void>();
const changed = () => listeners.forEach((notify) => notify());

export const auth = {
  token: () => localStorage.getItem(KEY) ?? sessionStorage.getItem(KEY),
  refreshToken: () => localStorage.getItem(REFRESH_KEY) ?? sessionStorage.getItem(REFRESH_KEY),
  /** true when the tokens live in localStorage ("Remember me"), so a refreshed pair goes back there */
  remembered: () => localStorage.getItem(KEY) !== null,
  save: (token: string, remember = true, refreshToken?: string) => {
    const store = remember ? localStorage : sessionStorage;
    store.setItem(KEY, token);
    if (refreshToken) store.setItem(REFRESH_KEY, refreshToken);
    changed();
  },
  clear: () => {
    for (const store of [localStorage, sessionStorage]) {
      store.removeItem(KEY);
      store.removeItem(REFRESH_KEY);
    }
    changed();
  },
  claims: () => {
    const token = auth.token();
    return token ? decode(token) : null;
  },
  isExpired: () => expired(auth.token()),
  isAdmin: () => auth.claims()?.authorities?.includes("ROLE_ADMIN") ?? false,
  /** still logged in when only the access token ran out: the next request swaps the refresh token for a new pair */
  loggedIn: () => !!auth.token() && (!auth.isExpired() || !expired(auth.refreshToken())),
};

/**
 * Logged-in state that re-renders on login / logout. Components must use this instead of calling
 * auth.loggedIn() in render: React Compiler keeps the first result of such calls.
 */
export const useLoggedIn = () =>
  useSyncExternalStore(
    (notify) => {
      listeners.add(notify);
      return () => listeners.delete(notify);
    },
    auth.loggedIn,
  );
