import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig({
  plugins: [react()],
  build: {
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes('node_modules')) return
          if (id.includes('/recharts/') || id.includes('/d3-')) return 'charts-vendor'
          if (id.includes('/framer-motion/')) return 'motion-vendor'
          if (id.includes('/lucide-react/')) return 'icons-vendor'
          if (id.includes('/@tanstack/') || id.includes('/axios/')) return 'data-vendor'
          if (id.includes('/react-hook-form/') || id.includes('/@hookform/') || id.includes('/zod/')) return 'forms-vendor'
          if (id.includes('/react/') || id.includes('/react-dom/') || id.includes('/react-router')) return 'react-vendor'
        },
      },
    },
  },
  server: {
    proxy: {
      '/auth': 'http://localhost:8080',
      '/expenses': 'http://localhost:8080',
      '/api': 'http://localhost:8080',
    },
  },
})
