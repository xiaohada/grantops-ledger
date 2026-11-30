import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/API': 'http://127.0.0.1:9610',
      '/v3': 'http://127.0.0.1:9610',
      '/swagger-ui': 'http://127.0.0.1:9610'
    }
  }
})
