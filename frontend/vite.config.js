import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// =============================================================================
// VITE DEV PROXY -> SPRING BOOT BACKEND (http://localhost:8082)
// IMPORTANT FOR ALL DEVELOPERS:
// Every prefix ends with a trailing slash ('/') ON PURPOSE!
// Why? Without the trailing slash, refreshing browser pages like /services,
// /counters, /customers, /notifications, /feedback, or /analytics would match
// the backend path and return raw JSON instead of the React page!
// Always call API paths WITH a sub-path (e.g. '/service/fetchall').
// =============================================================================
const BACKEND = "http://localhost:8082";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      // Dev 1 & Dev 3 workflow routes
      "/api/": { target: BACKEND, changeOrigin: true },

      // Dev 2 CRUD routes
      "/service/": { target: BACKEND, changeOrigin: true },
      "/serviceedge/": { target: BACKEND, changeOrigin: true },
      "/counter/": { target: BACKEND, changeOrigin: true },
      "/tokenreadiness/": { target: BACKEND, changeOrigin: true },

      // Dev 3 CRUD routes
      "/tokens/": { target: BACKEND, changeOrigin: true },
      "/token-events/": { target: BACKEND, changeOrigin: true },
      "/service-sequences/": { target: BACKEND, changeOrigin: true },
      "/wait-predictions/": { target: BACKEND, changeOrigin: true },

      // Dev 4 CRUD routes
      "/customer/": { target: BACKEND, changeOrigin: true },
      "/notification/": { target: BACKEND, changeOrigin: true },
      "/feedback/": { target: BACKEND, changeOrigin: true },
      "/analytics/": { target: BACKEND, changeOrigin: true },
    },
  },
});
