import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// O build vai direto para o classpath do Spring Boot (servido em http://localhost:7070).
// Em desenvolvimento (npm run dev), as chamadas /api vão para o backend via proxy.
export default defineConfig({
  plugins: [react()],
  build: {
    outDir: '../target/classes/static',
    emptyOutDir: true,
  },
  server: {
    proxy: {
      '/api': 'http://localhost:7070',
    },
  },
})
