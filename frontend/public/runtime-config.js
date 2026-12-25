// Runtime configuration for split-origin deployments (CSR on another port than
// the SSR backend). Leave ssrBaseUrl empty when Nginx or the Angular dev proxy
// forwards /login, /app and /api on the same origin.
window.__IM_RUNTIME_CONFIG__ = Object.assign(
  {
    ssrBaseUrl: '',
  },
  window.__IM_RUNTIME_CONFIG__ || {},
);
