/// <reference types="vite/client" />

import * as path from "node:path";
import tailwindcss from "@tailwindcss/vite";
import react from "@vitejs/plugin-react";
import dotenv from "dotenv";
import {defineConfig} from "vite";

// Load environment variables based on NODE_ENV or default to development
const envFile = process.env.NODE_ENV
  ? `.env.${process.env.NODE_ENV}`
  : ".env.development";
dotenv.config({path: envFile});

// Fallback to .env if specific env file doesn't exist
dotenv.config({path: ".env"});

console.log("Loading environment from:", envFile);
console.log("VITE_API_URL:", process.env.VITE_API_URL);
console.log("VITE_TMDB_URL:", process.env.VITE_TMDB_URL);
console.log("VITE_APP_ENV:", process.env.VITE_APP_ENV);

export default defineConfig({
  plugins: [react(), tailwindcss()],
  base: '/mediacritic/',
  esbuild: {
    drop: [],
  },
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
  server: {
    port: 3000,
    proxy: {
      "/api": {
        target: process.env.VITE_API_URL || "http://localhost:8002",
        changeOrigin: true,
        secure: false,
      },
    },
  },
  define: {
    "import.meta.env.VITE_API_URL": JSON.stringify(
      process.env.VITE_API_URL || "http://localhost:8002",
    ),
    "import.meta.env.VITE_TMDB_URL": JSON.stringify(
      process.env.VITE_TMDB_URL || "http://localhost:8001",
    ),
    "import.meta.env.VITE_APP_ENV": JSON.stringify(
      process.env.VITE_APP_ENV || "development",
    ),
  },
});
