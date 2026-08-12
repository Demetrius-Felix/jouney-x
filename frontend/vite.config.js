import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 5173,
    proxy: {
      // AI 智能体服务（本地 Python 服务，不依赖虚拟机网关）
      '/api/agent': {
        target: 'http://127.0.0.1:8090',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
      // 前端开发服务器将 /api 代理到后端网关
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        configure: (proxy) => {
          // 剔除 Expect: 100-continue，规避 http-proxy 对 100 临时响应解析异常
          proxy.on('proxyReq', (proxyReq, req) => {
            proxyReq.removeHeader('expect')
          })
        },
      },
    },
  },
})
