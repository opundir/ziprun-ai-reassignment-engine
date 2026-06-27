import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: false,
    proxy: {
      '/api': 'http://localhost:8080',
      '/actuator': 'http://localhost:8080',
      '/agents': 'http://localhost:8080',
      '/orders': 'http://localhost:8080',
      '/suggestions': 'http://localhost:8080'
    }
  }
});
