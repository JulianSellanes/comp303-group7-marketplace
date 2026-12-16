/*
 * COMP303-402 Group 7, Final Group Project: Online Marketplace
 * Julian Sellanes (301494667), Josefina Sellanes (301494647),
 * Alice Huynh (301341638), Adrian Myers (301214610)
 * Submission date: 12/15/2026
 */

import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Vite's settings: the React plugin, and always port 5173 (https://vite.dev/config/)
export default defineConfig({
  plugins: [react()],
  // strictPort makes Vite stop when 5173 is busy, instead of moving to 5174, where api-gateway's CORS would block every call
  server: {
    port: 5173,
    strictPort: true,
  },
})
