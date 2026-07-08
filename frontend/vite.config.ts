import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5174,
    proxy: {
      "/api/v1/agent": { target: "http://localhost:8082", changeOrigin: true },
      "/api/v1/eval": { target: "http://localhost:8083", changeOrigin: true },
      "/api/v1/cost": { target: "http://localhost:8083", changeOrigin: true },
      "/api/v1/auth": { target: "http://localhost:8083", changeOrigin: true }
    }
  }
});
