import axios from "axios";
import {auth} from "./auth.ts";
import type {ApiResponse} from "../types";
import type {TokenResponse} from "../types/auth.types.ts";

const baseURL = import.meta.env.VITE_API_URL ?? "/api";

export const http = axios.create({baseURL});

// no interceptors on this one: the refresh call must not wait for itself
const bare = axios.create({baseURL});
let refreshing: Promise<string | null> | null = null;

/**
 * The access token, swapped for a new pair first when it has run out. Parallel requests share one refresh:
 * the backend accepts each refresh token only once.
 */
function freshToken(): Promise<string | null> {
    const refreshToken = auth.refreshToken();
    if (!auth.isExpired() || !refreshToken) {
        return Promise.resolve(auth.isExpired() ? null : auth.token());
    }
    refreshing ??= bare.post<ApiResponse<TokenResponse>>("/identity/auth/refresh", {refreshToken})
        .then(({data}) => {
            auth.save(data.data.accessToken, auth.remembered(), data.data.refreshToken);
            return data.data.accessToken;
        })
        .catch(() => null)
        .finally(() => {
            refreshing = null;
        });
    return refreshing;
}

http.interceptors.request.use(async (config) => {
    const token = await freshToken();

    if (token) {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
})

http.interceptors.response.use(undefined, (error) => {
    const status = error.response?.status;

    if (auth.token() && (status == 401 || (status == 403 && auth.isExpired()))) {
        auth.clear();
        window.location.assign(`/login?next=${encodeURIComponent(location.pathname)}`);
    }

    return Promise.reject(error);
});

export const getData = async <T>(url: string, params?: object) =>
    (await http.get<ApiResponse<T>>(url, {params})).data.data;

export const postData = async <T>(url: string, body?: unknown, params?: object) =>
    (await http.post<ApiResponse<T>>(url, body, {params})).data.data;

export function errorMessage(error: unknown): string {
    if (!axios.isAxiosError(error)) {
        return "Error, please try again";
    }

    if (!error.response) {
        return "Dont connect to the server";
    }

    if (error.response.status === 429) {
        return `Too many servers reached!, please try again after ${error.response.headers["retry-after"]} seconds`;
    }

    // some errors (e.g. 404 of a missing endpoint) carry no message; never show an empty error
    return error.response.data?.message ?? "Error, please try again";
}
