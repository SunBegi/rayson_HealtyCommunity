// 确保在任何模块导入前执行
window.global = window;
Object.assign(global, {
  process: {
    env: { NODE_ENV: 'development' },
  },
});
import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import zhCn from 'element-plus/dist/locale/zh-cn.mjs';
import '@/assets/css/responsive.css'; // 引入全局响应式样式
import * as ElementPlusIconsVue from '@element-plus/icons-vue';
import { createPinia } from 'pinia';
// 引入 IconPark 图标（注意：只引入需要的，或添加前缀）
import * as IconPark from '@icon-park/vue-next';

// 创建 Pinia 实例
const pinia = createPinia();
const app = createApp(App);

// 全局错误处理
app.config.errorHandler = (err, instance, info) => {
  console.error('全局错误捕获:', err, info)
};

// 注册 Element Plus 插件
app.use(ElementPlus, {
  locale: zhCn,
});
app.use(pinia);
app.use(router);

// 1. 注册 Element Plus 图标（保持默认）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

// 2. 关键修复：为 IconPark 图标添加前缀，避免冲突
for (const iconName in IconPark) {
  // 添加 "Park" 前缀，如 "Link" 变为 "ParkLink"
  app.component(`Park${iconName}`, IconPark[iconName]);
}

app.mount('#app');
