import { createRouter, createWebHistory } from 'vue-router';

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 主页布局
    {
      path: '/',
      name:'Home',
      component: () => import('@/views/Home.vue'),
      meta: { title: "健康科普社区"},
      children: [
        { path: '', name: 'ArticleList', component: () => import('@/components/ArticleList.vue'), meta: { title: '健康科普社区' } },
        // 作者主页路由
        { path: 'author/:id', name: 'Author', component: () => import('@/components/AuthorProfile.vue'), meta: { title: '作者主页' } },
        { path: 'user/:id', name: 'User', component: () => import('@/components/UserPanel.vue'), meta: { title: '个人主页' } },

      ]
    },
    { path: '/login', name: 'Login', meta: { title: '用户登录' }, component: () => import('@/views/Login.vue') },
    { path: '/register', name: 'Register', meta: { title: '用户注册' }, component: () => import('@/views/Register.vue') },
    { path: '/communityHeatmap', name: 'communityHeatmap', meta: { title: '用户注册' }, component: () => import('@/components/CommunityHeatmap.vue') },
    { path: '/humanHealthChart', name: 'humanHealthChart', meta: { title: '用户注册' }, component: () => import('@/components/HumanHealthChart.vue') },
    { path: '/websocket', name: 'Websocket', meta: { title: '用户注册' }, component: () => import('@/views/websocket.vue') },
    // 404处理
    {
      path: '/:pathMatch(.*)*',
      redirect: '/'
    }
  ],
  scrollBehavior(to, from, savedPosition) {
    // 跳转到作者页面时始终滚动到顶部
/*    if (to.name === 'Author') {
      return { top: 0, behavior: 'smooth' }
    }*/
    return savedPosition || { top: 500 }
  }
});

// 增强版路由守卫
router.beforeEach((to, from, next) => {
  const isLoggedIn = !!sessionStorage.getItem('token');
  // 增强退出后的处理
  if (to.path === '/logout') {
    next(false); // 阻止默认跳转
    return;
  }
 /* // 需要登录且未认证 vuex Pinia
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!isLoggedIn) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      });
    } else {
      document.title = to.meta.title || '健康科普平台';
      next();
    }
  }
  // 已登录访问游客页面
  else if (to.matched.some(record => record.meta.guestOnly)) {
    if (isLoggedIn) {
      next(from.path || '/');
    } else {
      document.title = to.meta.title || '健康科普平台';
      next();
    }
  }
  // 其他情况
  else {
    document.title = to.meta.title || '健康科普平台';
    next();
  }
});*/
  // 修改后的认证检查逻辑
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!isLoggedIn) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      });
    } else {
      handleNormalFlow();
    }
  } else {
    handleNormalFlow();
  }

  function handleNormalFlow() {
    document.title = to.meta.title || '健康科普平台';
    next();
  }
});


export default router;