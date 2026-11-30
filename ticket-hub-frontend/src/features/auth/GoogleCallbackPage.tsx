import {useNavigate, useSearchParams} from "react-router-dom";
import {useEffect, useRef, useState} from "react";
import {loginGoogle} from "./api.ts";
import {errorMessage} from "../../lib/api.ts";

export default function GoogleCallbackPage() {
    const [params] = useSearchParams();
    const navigate = useNavigate();
    const code = params.get("code");
    const state = params.get("state");
    const [error, setError] = useState(code && state ? undefined : "Login google cancel");
    const sent = useRef(false);
    useEffect(() => {
        if (!code || !state || sent.current) return;

        sent.current = true;
        loginGoogle(code, state)
            .then(() => navigate("/", {replace: true}))
            .catch((e) => setError(errorMessage(e)));
    }, [code, state, navigate]);

    return <p>{error ?? "Login Google processing..."}</p>
}