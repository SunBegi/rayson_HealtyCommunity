import { fileURLToPath, URL } from 'node:url'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import ElementPlus from 'unplugin-element-plus/vite'

// 引入Element Plus图标解析器
import Icons from 'unplugin-icons/vite'
import IconsResolver from 'unplugin-icons/resolver'

export default defineConfig(({ mode }) => {
  // 加载环境变量
  const env = loadEnv(mode, process.cwd(), '')
  
  return {
  define: {
    'global': 'window',
  },
  plugins: [
    vue(),
    vueDevTools(),
    ElementPlus({
      // 解决图标样式问题
      importStyle: 'scss',
    }),
    AutoImport({
      resolvers: [
        ElementPlusResolver(),
        // 自动导入图标组件
        IconsResolver({
          prefix: 'Icon',
        }),
      ],
      imports: ['vue', 'vue-router']
    }),
    Components({
      resolvers: [
        ElementPlusResolver(),
        // 自动注册图标组件
        IconsResolver({
          enabledCollections: ['ep'], // 引入Element Plus官方图标库
        }),
      ],
    }),
    // 图标支持插件
    Icons({
      autoInstall: true,
    }),
  ],
  server: {
    proxy: {
      // 开发环境：直接代理 /api 路径到后端
      // 默认代理到 Spring Boot (8080)，音频测试实验室使用 Flask (5000)
      // 可以通过环境变量 VITE_API_TARGET 切换
      // 使用 loadEnv 加载的环境变量
      '/api': {
        target: env.VITE_API_TARGET || 'http://localhost:8080',
        changeOrigin: true,
      },
      // 开发环境：直接代理 /files 路径到后端
      '/files': {
        target: env.VITE_API_TARGET || 'http://localhost:8080',
        changeOrigin: true,
      },
      // 开发环境：直接代理 /ws 路径到后端（WebSocket）
      '/ws': {
        target: env.VITE_WS_TARGET || 'ws://localhost:8080',
        ws: true,
        changeOrigin: true,
      },
      // 高德地图API代理（解决CORS问题）
      '/amap-api': {
        target: 'https://webapi.amap.com',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/amap-api/, ''),
        secure: false
      },
      '/amap-rest': {
        target: 'https://restapi.amap.com',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/amap-rest/, ''),
        secure: false
      }
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: `
          @use "@/assets/index.scss" as *;
        `
      },
    },
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  }
})
