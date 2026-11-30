import { useEffect, useState } from "react";

export function useCountDown(deadline: number) {
  const [now, setNow] = useState(Date.now);

  useEffect(() => {
    const id = setInterval(() => setNow(Date.now()), 1000);
    return () => clearInterval(id);
  }, []);

  return Math.max(0, Math.ceil((deadline - now) / 1000));
}
