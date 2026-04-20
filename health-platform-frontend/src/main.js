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
import '@/assets/css/mobile-menu-fix.css'; // 引入移动端菜单修复样式
import '@/assets/css/mobile-2026.css'; // 2026 移动端 UI 规范（按钮微缩放、涟漪、字体）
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

// 配置 ElMessage 全局 z-index，确保始终显示在最上层
// 弹窗的 z-index 最高为 2147483647，ElMessage 需要更高
import { ElMessage } from 'element-plus';
// 设置全局默认配置（Element Plus 2.x+ 使用这种方式）
if (ElMessage.setDefaultOptions) {
  ElMessage.setDefaultOptions({
    zIndex: 2147483647, // 使用最大 z-index 值，确保在所有弹窗之上
    duration: 3000, // 默认显示时长
  });
}

// 同时通过 CSS 全局设置，确保覆盖所有情况
// CSS z-index 最大值是 2147483647，但我们可以通过更高的选择器优先级来确保
const style = document.createElement('style');
style.textContent = `
  /* 确保 ElMessage 始终显示在最上层 - 使用最高优先级选择器 */
  html body .el-message,
  body .el-message,
  #app .el-message,
  .el-message {
    z-index: 2147483647 !important;
  }
  html body .el-message-box__wrapper,
  body .el-message-box__wrapper,
  #app .el-message-box__wrapper,
  .el-message-box__wrapper {
    z-index: 2147483646 !important;
  }
  /* 确保 ElMessage 容器也在最上层 */
  html body .el-message-container,
  body .el-message-container,
  #app .el-message-container {
    z-index: 2147483647 !important;
  }
`;
document.head.appendChild(style);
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
