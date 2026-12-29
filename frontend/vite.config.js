import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

const gateway = "http://localhost:8888";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 4200,
    strictPort: true,
    proxy: {
      "/CatalogueService": gateway,
      "/CatalogueAvis": gateway,
      "/api": gateway,
      "/ws": { target: gateway, ws: true },
    },
  },
});
