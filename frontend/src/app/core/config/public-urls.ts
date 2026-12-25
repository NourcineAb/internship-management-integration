interface RuntimeConfig {
  ssrBaseUrl?: string;
}

declare global {
  interface Window {
    __IM_RUNTIME_CONFIG__?: RuntimeConfig;
  }
}

function normalizeBase(value: string | undefined): string {
  const trimmed = (value ?? '').trim();
  return trimmed.endsWith('/') ? trimmed.slice(0, -1) : trimmed;
}

/**
 * Resolves an SSR path (login, password change, admin) against the optional
 * runtime SSR base URL. Empty base keeps same-origin relative URLs.
 */
export function ssrUrl(path: string): string {
  const base = normalizeBase(window.__IM_RUNTIME_CONFIG__?.ssrBaseUrl);
  if (!base) {
    return path;
  }
  return `${base}${path.startsWith('/') ? path : `/${path}`}`;
}
