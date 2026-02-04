import { createRouter, createWebHistory } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { openLoginDialog } from '@/utils/authDialog';
import { getMaintenanceMode } from '@/utils/maintenance';
import request from '@/utils/request.js';
import wsManager from '@/utils/websocket';

/* 用户端路由 */
const UserRoutes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: "智慧健康社区", transition: 'fade-slide', layout: 'user' }
  },
  {
    path: '/healthChat',
    name: 'HealthChat',
    meta: { title: '健康顾问', transition: 'fade', layout: 'user' },
    component: () => import('@/components/HealthChat.vue')
  },
  // {
  //   path: '/audioTest',
  //   name: 'AudioTestChat',
  //   meta: { title: '音频测试（实验）', transition: 'fade', layout: 'user' },
  //   component: () => import('@/components/AudioTestChat.vue')
  // },
  {
    path: '/community',
    name: 'Community',
    component: () => import('@/components/Community.vue'),
    meta: { title: '社区动态', layout: 'user' },
    children: [
      { path: '', name: 'CommunityArticleList', component: () => import('@/components/ArticleList.vue'), meta: { title: '社区文章列表', layout: 'user' } },
      { path: 'article/:id', name: 'ArticleDetail', component: () => import('@/components/ArticleDetail.vue'), meta: { title: '文章详情', layout: 'user' } },
      { path: 'author/:id', name: 'Author', component: () => import('@/components/AuthorProfile.vue'), meta: { title: '作者主页', layout: 'user' } },
      { path: 'user/:id', name: 'User', component: () => import('@/components/UserPanel.vue'), meta: { title: '个人主页', layout: 'user' } }
    ]
  },
  {
    path: '/dm/:id',
    name: 'DirectMessage',
    component: () => import('@/views/DirectMessage.vue'),
    meta: { title: '消息中心', layout: 'user' }
  },
  {
    path: '/directMessage',
    name: 'DirectMessage',
    component: () => import('@/views/DirectMessage.vue'),
    meta: { title: '私信', layout: 'user', requiresAuth: true }
  },
  {
    path: '/healthKnowledge',
    name: 'HealthKnowledge',
    meta: { title: '科普知识', layout: 'user' },
    component: () => import('@/components/HealthKnowledge.vue')
  },
  {
    path: '/foodAnalyzer',
    name: 'FoodAnalyzer',
    meta: { title: '食物营养分析', layout: 'user' },
    component: () => import('@/components/FoodAnalyzer.vue')
  },
  {
    path: '/mealPlanner',
    name: 'MealPlanner',
    meta: { title: '膳食计划', layout: 'user' },
    component: () => import('@/components/MealPlanner.vue')
  },
  {
    path: '/faceRegister',
    name: 'FaceRegister',
    meta: { title: '人脸注册',  layout: 'user' },
    component: () => import('@/views/FaceRegister.vue')
  },

  {
    path: '/user-center',
    name: 'UserCenter',
    meta: { title: '个人中心', layout: 'user' },
    component: () => import('@/views/UserCenter.vue')
  },
  {
    path: '/health-management',
    name: 'HealthManagement',
    meta: { title: '我的健康', layout: 'user' },
    component: () => import('@/components/HealthManagement.vue')
  },
  {
    path: '/article/:id',
    name: 'ArticleDetailPage',
    meta: { title: '文章详情', layout: 'user' },
    component: () => import('@/components/ArticleDetail.vue')
  },

  {
    path: '/websocket',
    name: 'Websocket',
    meta: { title: '消息通知', layout: 'user', requiresAuth: true },
    component: () => import('@/views/notification.vue')
  },
  {
    path: '/feedback',
    name: 'UserFeedback',
    meta: { title: '用户反馈', layout: 'user',  },
    component: () => import('@/components/UserFeedback.vue')
  },
  {
    path: '/about',
    name: 'AboutUs',
    meta: { title: '关于我们', layout: 'user' },
    component: () => import('@/components/AboutUs.vue')
  },
  {
    path: '/3d-lab',
    name: 'ThreeDLab',
    meta: { title: '3D实验室', layout: 'user' },
    component: () => import('@/views/ThreeDLab.vue')
  },
  {
    path: '/weather',
    name: 'Weather',
    meta: { title: '天气预报', layout: 'user' },
    component: () => import('@/views/Weather.vue')
  },
  {
    path: '/map',
    name: 'Map',
    meta: { title: '地图服务', layout: 'user' },
    component: () => import('@/views/Map.vue')
  },

  {
    path: '/unauthorized',
    name: 'Unauthorized',
    meta: { title: '无权限访问', layout: 'user' },
    component: () => import('@/views/Unauthorized.vue')
  },
  {
    path: '/maintenance',
    name: 'Maintenance',
    meta: { title: '系统维护中', layout: 'empty' },
    component: () => import('@/views/Maintenance.vue')
  },
];

/* 管理端路由 */
const AdminRoutes = [
  {
    path: '/admin',
    component: () => import('@/adminComponents/AdminLayout.vue'), // 管理端布局
    meta: { layout: 'admin' , requiresAuth: true},
    children: [

      {
        path: 'home',
        name: 'AdminHome',
        meta: { title: '管理后台首页', requiresAuth: true },
        component: () => import('@/adminComponents/AdminHome.vue')
      },
      {
        path: 'article-manage',
        name: 'ArticleManage',
        meta: { title: '管理中心', requiresAuth: true },
        component: () => import('@/adminComponents/article/ArticleManageCenter.vue')
      },
      {
        path: 'article-hot',
        name: 'HotArticles',
        meta: { title: '评论审核管理', requiresAuth: true },
        component: () => import('@/adminComponents/article/HotArticles.vue')
      },
      {
        path: 'comment-audit',
        name: 'CommentAudit',
        meta: { title: '评论审核管理', requiresAuth: true },
        component: () => import('@/adminComponents/article/CommentAudit.vue')
      },
      {
        path: 'audit-history',
        name: 'AuditHistory',
        meta: { title: '审核历史记录', requiresAuth: true },
        component: () => import('@/adminComponents/article/AuditHistory.vue')
      },
      {
        path: 'admin-management',
        name: 'AdminManagement',
        meta: { title: '管理员管理', requiresAuth: true },
        component: () => import('@/adminComponents/system/AdminManagement.vue')
      },
      {
        path: 'help-center',
        name: 'AdminHelpCenter',
        meta: { title: '帮助中心', requiresAuth: true },
        component: () => import('@/adminComponents/help/AdminHelpCenter.vue')
      },
      {
        path: 'admin-center',
        name: 'AdminCenter',
        meta: { title: '管理员中心', requiresAuth: true },
        component: () => import('@/adminComponents/system/AdminCenter.vue')
      },
      {
        path: 'system-settings',
        name: 'SystemSettings',
        meta: { title: '系统设置', requiresAuth: true },
        component: () => import('@/adminComponents/system/SystemSettings.vue')
      },
      {
        path: 'system-logs',
        name: 'SystemLogs',
        meta: { title: '系统设置', requiresAuth: true },
        component: () => import('@/adminComponents/system/SystemLogs.vue')
      },
      {
        path: 'ai-chatConfig',
        name: 'AiChatConfig',
        meta: { title: 'AI问答配置', requiresAuth: true },
        component: () => import('@/adminComponents/ai/AiChatConfig.vue')
      },
      {
        path: 'ai-hotQuestions',
        name: 'HotQuestions',
        meta: { title: '热门话题', requiresAuth: true },
        component: () => import('@/adminComponents/ai/HotQuestions.vue')
      },
      {
        path: 'third-party-service',
        name: 'ThirdPartyService',
        meta: { title: '第三方服务管理', requiresAuth: true },
        component: () => import('@/adminComponents/ai/AiServiceManagement.vue')
      },
      {
        path: 'face-management',
        name: 'FaceManagement',
        meta: { title: '人脸管理', requiresAuth: true },
        component: () => import('@/adminComponents/ai/FaceDataManagement.vue')
      },
      {
        path: 'user-management',
        name: 'UserManagement',
        meta: { title: '用户管理', requiresAuth: true },
        component: () => import('@/adminComponents/user/UserManagement.vue')
      },
      {
        path: 'user-permission-management',
        name: 'UserPermissionManagement',
        meta: { title: '用户权限管理', requiresAuth: true },
        component: () => import('@/adminComponents/user/UserPermissionManagement.vue')
      },
      {
        path: 'user/healthData',
        name: 'UserHealthManagement',
        meta: { title: '用户健康数据管理', requiresAuth: true },
        component: () => import('@/adminComponents/user/UserHealthManagement.vue')
      },
      {
        path: 'user/feedback',
        name: 'AdminUserFeedback',
        meta: { title: '用户反馈管理', requiresAuth: true },
        component: () => import('@/adminComponents/user/AdminUserFeedback.vue')
      },
      {
        path: 'message-management',
        name: 'MessageManagement',
        meta: { title: '消息管理', requiresAuth: true },
        component: () => import('@/adminComponents/message/MessageManagement.vue')
      },
      {
        path: 'health-science',
        name: 'HealthScienceManagement',
        meta: { title: '健康科普管理', requiresAuth: true },
        component: () => import('@/adminComponents/healthScience/HealthScienceManagement.vue')
      },

      {
        path: 'data-analytics',
        name: 'DataAnalytics',
        meta: { title: '数据分析中心', requiresAuth: true },
        component: () => import('@/adminComponents/analytics/DataAnalytics.vue')
      },
      {
        path: 'help-center',
        name: 'helpCenter',
        meta: { title: '帮助中心', requiresAuth: true },
        component: () => import('@/adminComponents/helpCenter/HelpCenter.vue')
      },
     
    ]
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    meta: { title: '管理员登录', guestOnly: true, layout: 'admin' },
    component: () => import('@/adminComponents/AdminLogin.vue')
  },
  {
    path: '/admin/register',
    name: 'AdminRegister',
    meta: { title: '管理员注册', guestOnly: true, layout: 'admin'},
    component: () => import('@/adminComponents/AdminRegister.vue')
  },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    ...UserRoutes,
    ...AdminRoutes,
    { path: '/:pathMatch(.*)*', name: 'NotFound', redirect: '/' }
  ],
  scrollBehavior(to, from, savedPosition) {
    // 如果有浏览器保存的位置，直接使用（这是最自然的方式）
    if (savedPosition) {
      return savedPosition;
    }
    
    // 默认滚动到顶部，使用平滑滚动
    return { top: 0, behavior: 'smooth' };
  }
});

// 路由守卫：严格区分用户端、管理端权限
router.beforeEach(async (to, from, next) => {
  // 0. 维护模式检查（只针对用户端路由，管理端不受影响）
  const isUserRoute = to.meta.layout === 'user';
  const isMaintenancePage = to.path === '/maintenance';
  
  if (isUserRoute && !isMaintenancePage) {
    try {
      const isMaintenance = await getMaintenanceMode();
      if (isMaintenance) {
        console.log('[路由守卫] 维护模式已开启，跳转到维护页面');
        next({ path: '/maintenance', replace: true });
        return;
      }
    } catch (error) {
      console.warn('[路由守卫] 检查维护模式失败，继续访问:', error);
      // 如果检查失败，继续正常流程，不阻止访问
    }
  }

  // 1. 区分路由类型（用户端/管理端）
  const isAdminRoute = to.meta.layout === 'admin' || to.path.startsWith('/admin');

  // 2. 认证状态（用户端用 token，管理端用 adminToken）
  const userIsAuthenticated = !!sessionStorage.getItem('token');
  const adminIsAuthenticated = !!sessionStorage.getItem('adminToken');

  // 调试信息
  if (isAdminRoute) {
    console.log('🛡️ 管理端路由守卫检查');
    console.log('目标路由:', to.path);
    console.log('来源路由:', from.path);
    console.log('管理员认证状态:', adminIsAuthenticated);
    console.log('adminToken存在:', !!sessionStorage.getItem('adminToken'));
  }

  // 3. 处理用户端路由（保持原有逻辑）
  // 注意：isUserRoute已在维护模式检查中使用，这里重新计算
  if (to.meta.layout === 'user') {
    const userRequiresAuth = to.matched.some(record => record.meta.requiresAuth);
    const userGuestOnly = to.matched.some(record => record.meta.guestOnly);

    if (userRequiresAuth && !userIsAuthenticated) {
      // 未登录用户访问需要登录的页面，跳转到无权限页面
      next({ path: '/unauthorized', query: { redirect: to.fullPath } });
      return;
    }
    if (userGuestOnly && userIsAuthenticated) {
      next(from.path || '/');
      return;
    }
  }

  // 4. 处理管理端路由（新增严格校验）
  if (isAdminRoute) {
    const adminRequiresAuth = to.matched.some(record => record.meta.requiresAuth);
    const adminGuestOnly = to.matched.some(record => record.meta.guestOnly);

    console.log('路由元信息:', { adminRequiresAuth, adminGuestOnly });

    // 管理端需要登录，但未登录 → 跳管理端登录页
    if (adminRequiresAuth && !adminIsAuthenticated) {
      console.log('❌ 需要认证但未登录，跳转到登录页');
      next({ path: '/admin/login', query: { redirect: to.fullPath } });
      return;
    }
    // 管理端仅允许未登录访问（如登录/注册），但已登录 → 跳管理端首页
    if (adminGuestOnly && adminIsAuthenticated) {
      console.log('❌ 仅允许未登录访问但已登录，跳转到首页');
      next('/admin/home');
      return;
    }

    console.log('✅ 管理端路由守卫检查通过');
  }

  // 5. 设置页面标题
  document.title = to.meta.title || '智慧健康社区';

  // 6. 清理社区页面样式（保持原有逻辑）
  if (from.path === '/community') {
    const styleElements = document.querySelectorAll('style[scoped]');
    styleElements.forEach(style => {
      style.remove();
    });
  }

  next();
});

export default router;