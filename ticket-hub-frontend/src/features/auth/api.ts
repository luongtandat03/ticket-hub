import type {
    CreationRequest,
    SignInRequest,
    TokenResponse,
    UserResponse,
    VerifyRequest
} from "../../types/auth.types.ts";
import {http, postData} from "../../lib/api.ts";
import {auth} from "../../lib/auth.ts";
import type {ApiResponse} from "../../types";

const GOOGLE_STATE = "google_state";
export const register = (body: CreationRequest) => postData<UserResponse>(
    "/identity/auth/register", body
);

/** Keeps both tokens: the refresh token gets a new access token when this one runs out (see lib/api.ts). */
const keep = (tokens: TokenResponse, remember = true) => auth.save(tokens.accessToken, remember, tokens.refreshToken);

export async function confirm(body: VerifyRequest) {
    keep(await postData<TokenResponse>("/identity/auth/confirm", body));
}

export const resend = (email: string) => postData<void>("/identity/auth/resend", {email});

/** Emails a reset code; the backend answers OK for unknown emails too, so nobody can probe accounts. */
export const forgotPassword = (email: string) => postData<void>("/identity/auth/forgot-password", {email});

/** Checks the emailed code and saves the new password; every session of the account ends. */
export const resetPassword = (body: {email: string; code: string; newPassword: string}) =>
    postData<void>("/identity/auth/reset-password", body);

export async function login(body: SignInRequest, remember = true) {
    keep(await postData<TokenResponse>("/identity/auth/login", body), remember);
}

export async function logout() {
    try {
        await http.post("/identity/logout");
    } finally {
        auth.clear();
    }
}

export async function startGoogleLogin() {
    const url = (await http.get<ApiResponse<string>>("/identity/auth/google/start")).data.data;
    sessionStorage.setItem(GOOGLE_STATE, new URL(url).searchParams.get("state") ?? "");
    window.location.assign(url);
}

export async function loginGoogle(code: string, state: string) {
    const expected = sessionStorage.getItem(GOOGLE_STATE);
    sessionStorage.removeItem(GOOGLE_STATE);
    if (!expected || expected != state) {
        throw new Error("Invalid Google login state");
    }
    keep(await postData<TokenResponse>("/identity/auth/google/callback", {code, state}));
}
