import { fileURLToPath, URL } from 'node:url'

import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, import.meta.dirname, 'VITE_API_TARGET')
  const target = env.VITE_API_TARGET?.trim() || 'http://localhost:8002'

  return {
    server: {
      proxy: {
        '/api/': {
          target,
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api\//, '/'),
        },
      },
    },
    plugins: [vue(), vueDevTools()],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url)),
      },
    },
  }
})
