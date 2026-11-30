import { startGoogleLogin } from "../api";
import { errorMessage } from "../../../lib/api";

export default function GoogleButton({ onError }: { onError: (message: string) => void }) {
  return (
    <button
      type="button"
      onClick={() => startGoogleLogin().catch((error) => onError(errorMessage(error)))}
      className="flex h-[51px] w-full cursor-pointer items-center justify-center gap-2.5 rounded-xl border border-line bg-white text-sm text-ink hover:bg-paper"
    >
      <img src="/images/pages/icons/google.png" alt="" className="size-[18px]" />
      Sign in with Google
    </button>
  );
}
