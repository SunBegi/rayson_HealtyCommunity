// 确保在任何模块导入前执行
window.global = window; // 定义 global 为 window
global = window;
Object.assign(global, {
  process: {
    env: { NODE_ENV: 'development' }, // 模拟 Node.js process 环境（部分库依赖）
  },
});
import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import zhCn from 'element-plus/dist/locale/zh-cn.mjs';
import * as ElementPlusIconsVue from '@element-plus/icons-vue';
import { createPinia } from 'pinia';
// 引入所有 IconPark 图标
import * as IconPark from '@icon-park/vue-next';



// 创建 Pinia 实例
const pinia = createPinia();
const app = createApp(App);
// 添加全局错误处理
app.config.errorHandler = (err, instance, info) => {
  console.error('全局错误捕获:', err, info)
  // 可以在这里添加日志上报
}
// 注册 Element Plus 插件
app.use(ElementPlus, {
  locale: zhCn,
});
app.use(pinia); // 新增：将 Pinia 挂载到应用
// 注册路由
app.use(router);
// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}
// 添加全局错误处理
app.config.errorHandler = (err, vm, info) => {
  console.error('Vue错误:', err, info);
};
// 全局注册所有图标（组件名与图标名一致，如 <Bill>、<Bookmark>）
for (const iconName in IconPark) {
  app.component(iconName, IconPark[iconName]);
}
// 挂载应用
app.mount('#app');