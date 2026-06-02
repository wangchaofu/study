import { defineConfig } from 'vite';

export default defineConfig({
  server: {
    proxy: {
      '/large-data': {
        target: 'http://localhost:8083',
        changeOrigin: true
      }
    }
  }
});
