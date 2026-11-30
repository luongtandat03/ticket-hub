import { Link } from "react-router-dom";

/** One line for a link to something that does not exist, with a way back. */
export default function Missing({ text, to, link }: { text: string; to: string; link: string }) {
  return (
    <p className="py-24 text-center text-body">
      {text}{" "}
      <Link to={to} className="text-brand hover:underline">
        {link}
      </Link>
    </p>
  );
}
