import { useQuery } from "@tanstack/react-query";
import { getData, http } from "../../lib/api";
import { auth } from "../../lib/auth";
import type { ApiResponse } from "../../types";
import type { TokenResponse } from "../../types/auth.types";

/** GET /identity/me */
export interface Me {
  username: string;
  email: string;
  phoneNumber: string | null;
}

// staleTime 0: after a logout and another login in the same tab, the account pages refetch at once
export const useMe = () => useQuery({ queryKey: ["me"], queryFn: () => getData<Me>("/identity/me"), staleTime: 0 });

/** The backend ends every other session and answers with a new token pair for this one. */
export async function changePassword(currentPassword: string, newPassword: string) {
  const { data } = await http.put<ApiResponse<TokenResponse>>("/identity/me/password", { currentPassword, newPassword });
  auth.save(data.data.accessToken, auth.remembered(), data.data.refreshToken);
}

export async function deleteAccount(password: string) {
  await http.delete("/identity/me", { data: { password } });
  auth.clear();
}
