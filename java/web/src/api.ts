import { t } from "./i18n";
import type { ApiErrorBody } from "./types";

const API_BASE = import.meta.env.VITE_API_BASE ?? "http://localhost:8080";

let csrfToken = "";
let csrfHeader = "X-XSRF-TOKEN";

export class ApiError extends Error {
  readonly code: string;
  readonly status: number;

  constructor(status: number, code: string, message: string) {
    super(message);
    this.status = status;
    this.code = code;
  }
}

function csrfCookie(): string {
  const match = document.cookie.match(/(?:^|; )XSRF-TOKEN=([^;]*)/);
  return match ? decodeURIComponent(match[1]) : "";
}

export async function ensureCsrf() {
  const response = await fetch(`${API_BASE}/api/v1/auth/csrf`, {
    credentials: "include",
    headers: { Accept: "application/json" },
  });
  if (!response.ok) {
    throw new ApiError(response.status, "CSRF", t("common.unknownError"));
  }
  const body = (await response.json()) as { token: string; headerName: string };
  csrfHeader = body.headerName || "X-XSRF-TOKEN";
  // Spring SPA để token gốc trên cookie XSRF-TOKEN; JSON /csrf trả token đã mã hóa BREACH.
  csrfToken = csrfCookie() || body.token;
}

async function send(path: string, init: RequestInit | undefined, method: string): Promise<Response> {
  return fetch(`${API_BASE}/api/v1${path}`, {
    ...init,
    credentials: "include",
    headers: {
      Accept: "application/json",
      ...(init?.body ? { "Content-Type": "application/json" } : {}),
      ...(method !== "GET" && method !== "HEAD" && csrfToken ? { [csrfHeader]: csrfToken } : {}),
      ...init?.headers,
    },
  });
}

export async function api<T>(path: string, init?: RequestInit): Promise<T> {
  const method = (init?.method ?? "GET").toUpperCase();
  if (method !== "GET" && method !== "HEAD") {
    await ensureCsrf();
  }

  let response: Response;
  try {
    response = await send(path, init, method);
    if (response.status === 403 && method !== "GET" && method !== "HEAD") {
      const peek = await response.clone().text();
      const peekBody = peek ? (JSON.parse(peek) as ApiErrorBody) : null;
      if (peekBody?.code === "CSRF") {
        await ensureCsrf();
        response = await send(path, init, method);
      }
    }
  } catch {
    throw new ApiError(0, "NETWORK", t("common.network"));
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const text = await response.text();
  const body = text ? (JSON.parse(text) as unknown) : null;

  if (!response.ok) {
    const error = body as ApiErrorBody | null;
    if (response.status === 401 && !path.startsWith("/auth/login")) {
      window.dispatchEvent(new Event("pantrykeep:unauthenticated"));
    }
    throw new ApiError(
      response.status,
      error?.code ?? "UNKNOWN",
      error?.message ?? t("common.unknownError"),
    );
  }

  return body as T;
}

export function errorMessage(err: unknown): string {
  if (err instanceof ApiError) {
    return err.message;
  }
  if (err instanceof Error) {
    return err.message;
  }
  return t("common.unknownError");
}

export function apiOrigin() {
  return API_BASE;
}
