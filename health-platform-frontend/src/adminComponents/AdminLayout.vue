<template>
  <div id="app">
    <!-- 侧边栏 -->
    <div :class="['sidebar', {'sidebar-collapsed': sidebarCollapsed}]">
      <div class="sidebar-overlay" v-if="sidebarCollapsed" @click="toggleSidebar"></div>

      <div class="sidebar-content">
        <div class="sidebar-header">
          <div class="logo-icon">
            <img src="@/assets/picture/logo/logo.png" class="logo" alt="系统Logo" />
          </div>
          <span class="logo-text">健康管理系统</span>
<!--          <div class="sidebar-toggle" @click="toggleSidebar">
            <i :class="['fas', sidebarCollapsed ? 'fa-angle-right' : 'fa-angle-left']"></i>
          </div>-->
        </div>

        <el-menu
            router
            :default-active="currentPath"
            :collapse="sidebarCollapsed"
            :unique-opened="true"
            class="el-menu-vertical-demo sidebar-menu"
            background-color="#e6f4ff"
            text-color="#1890ff"
            active-text-color="#096dd9"
            active-background-color="#91caff"
        >
          <!-- 系统首页 -->
          <el-menu-item index="/admin/home">
            <template #title>
              <el-icon class="menu-icon"><House /></el-icon>
              <span class="menu-text" :class="{'hidden': sidebarCollapsed}">系统首页</span>
            </template>
          </el-menu-item>

          <!-- 文章管理 -->
          <el-sub-menu index="article">
            <template #title>
              <el-icon class="menu-icon"><Document /></el-icon>
              <span class="menu-text" :class="{'hidden': sidebarCollapsed}">文章管理</span>
            </template>
            <el-menu-item index="/admin/article/category">
              <el-icon><List /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">文章分类</span>
            </el-menu-item>
            <el-menu-item index="/admin/article/hot">
              <el-icon><Fire /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">热门文章</span>
            </el-menu-item>
            <el-menu-item index="/admin/article/review">
              <el-icon><Check /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">文章审核</span>
            </el-menu-item>
            <el-menu-item index="/admin/article/commentReview">
              <el-icon><ChatLineSquare /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">评论审核</span>
            </el-menu-item>
          </el-sub-menu>

          <!-- 健康管理 -->
          <el-sub-menu index="health">
            <template #title>
              <el-icon class="menu-icon"><Health /></el-icon>
              <span class="menu-text" :class="{'hidden': sidebarCollapsed}">健康管理</span>
            </template>
            <el-menu-item index="/admin/health/data">
              <el-icon><DataAnalysis /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">健康数据</span>
            </el-menu-item>
            <el-menu-item index="/admin/health/records">
              <el-icon><Notebook /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">健康记录</span>
            </el-menu-item>
            <el-menu-item index="/admin/health/reports">
              <el-icon><Document /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">健康报告</span>
            </el-menu-item>
            <el-menu-item index="/admin/health/reminders">
              <el-icon><AlarmClock /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">健康提醒</span>
            </el-menu-item>
          </el-sub-menu>

          <!-- 用户管理 -->
          <el-sub-menu index="user">
            <template #title>
              <el-icon class="menu-icon"><User /></el-icon>
              <span class="menu-text" :class="{'hidden': sidebarCollapsed}">用户管理</span>
            </template>
            <el-menu-item index="/admin/user/info">
              <el-icon><UserFilled /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">用户基本信息</span>
            </el-menu-item>
            <el-menu-item index="/admin/user/healthData">
              <el-icon><BarChart /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">用户健康数据</span>
            </el-menu-item>
            <el-menu-item index="/admin/user/comments">
              <el-icon><ChatLineSquare /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">用户评论</span>
            </el-menu-item>
            <el-menu-item index="/admin/user/feedback">
              <el-icon><Feedback /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">用户反馈</span>
            </el-menu-item>
          </el-sub-menu>

          <!-- 系统管理 -->
          <el-sub-menu index="system">
            <template #title>
              <el-icon class="menu-icon"><Setting /></el-icon>
              <span class="menu-text" :class="{'hidden': sidebarCollapsed}">系统管理</span>
            </template>
            <el-menu-item index="/admin/system/settings">
              <el-icon><Setting /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">系统设置</span>
            </el-menu-item>
            <el-menu-item index="/admin/system/users">
              <el-icon><User /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">管理员管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/system/roles">
              <el-icon><Key /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">角色权限</span>
            </el-menu-item>
            <el-menu-item index="/admin/system/logs">
              <el-icon><Document /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">操作日志</span>
            </el-menu-item>
            <el-menu-item index="/admin/system/updates">
              <el-icon><Refresh /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">系统更新</span>
            </el-menu-item>
          </el-sub-menu>

          <!-- AI助手 -->
          <el-sub-menu index="ai">
            <template #title>
              <el-icon class="menu-icon"><Robot /></el-icon>
              <span class="menu-text" :class="{'hidden': sidebarCollapsed}">AI 助手</span>
            </template>
            <el-menu-item index="/admin/ai/questions">
              <el-icon><Question /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">常见问题</span>
            </el-menu-item>
            <el-menu-item index="/admin/ai/hotTopics">
              <el-icon><Hot /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">热门话题</span>
            </el-menu-item>
            <el-menu-item index="/admin/ai/keywords">
              <el-icon><Tickets /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">关键词管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/ai/responses">
              <el-icon><ChatLineRound /></el-icon>
              <span :class="{'hidden': sidebarCollapsed}">回复模板</span>
            </el-menu-item>
          </el-sub-menu>

          <!-- 数据分析 -->
          <el-menu-item index="/admin/analytics">
            <template #title>
              <el-icon class="menu-icon"><DataAnalysis /></el-icon>
              <span class="menu-text" :class="{'hidden': sidebarCollapsed}">数据分析</span>
            </template>
          </el-menu-item>

          <!-- 帮助中心 -->
          <el-menu-item index="/admin/help">
            <template #title>
              <el-icon class="menu-icon"><HelpCircle /></el-icon>
              <span class="menu-text" :class="{'hidden': sidebarCollapsed}">帮助中心</span>
            </template>
          </el-menu-item>
        </el-menu>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content">
      <!-- 顶部导航 -->
      <div class="header">
        <div class="header-left">
          <div class="sidebar-toggle-mobile" @click="toggleSidebar">
            <i class="fas fa-bars"></i>
          </div>
          <div class="header-title">健康管理系统 - 管理后台</div>
        </div>

        <!-- 顶部导航动态流水效果 -->
        <div class="header-flow-container">
          <div class="header-flow"></div>
        </div>

        <div class="header-right">
          <!-- 通知中心 -->
          <div class="header-action" @click="showNotifications = !showNotifications">
            <i class="fas fa-bell"></i>
            <div class="badge" v-if="notificationCount > 0">{{ notificationCount }}</div>
            <div v-show="showNotifications" class="notification-dropdown">
              <div class="dropdown-header">
                <h3>通知中心</h3>
                <span @click.stop="markAllAsRead">全部标为已读</span>
              </div>
              <div class="dropdown-content">
                <div v-for="(n, i) in notifications" :key="i" class="notification-item" :class="{'unread': !n.read}">
                  <div class="item-icon" :class="n.type"></div>
                  <div class="item-content">
                    <p>{{ n.message }}</p>
                    <span class="time">{{ n.time }}</span>
                  </div>
                </div>
              </div>
              <div class="dropdown-footer" v-if="notifications.length > 0">
                <a href="#">查看全部通知</a>
              </div>
            </div>
          </div>

          <!-- 用户信息 -->
          <div class="user-info" @click="showUserMenu = !showUserMenu">
            <div class="avatar">
              <img src="https://picsum.photos/id/237/200/200" alt="管理员头像" />
            </div>
            <div class="user-details">
              <div class="user-name">管理员</div>
              <div class="user-role">系统管理员</div>
            </div>
            <i class="fas fa-chevron-down"></i>
            <div v-show="showUserMenu" class="user-dropdown">
              <div class="user-profile">
                <div class="avatar">
                  <img src="https://picsum.photos/id/237/200/200" alt="管理员头像" />
                </div>
                <div class="user-info-dropdown">
                  <h3>管理员</h3>
                  <p>系统管理员</p>
                  <p>admin@healthsystem.com</p>
                </div>
              </div>
              <div class="dropdown-divider"></div>
              <a href="#" class="dropdown-item">
                <i class="fas fa-user"></i> 个人资料
              </a>
              <a href="#" class="dropdown-item">
                <i class="fas fa-cog"></i> 账户设置
              </a>
              <div class="dropdown-divider"></div>
              <a href="#" class="dropdown-item logout" @click="logout">
                <i class="fas fa-sign-out-alt"></i> 退出登录
              </a>
            </div>
          </div>
        </div>
      </div>

      <!-- 路由视图 - 显示子页面内容 -->
      <div class="content">
        <router-view />
      </div>

      <!-- 页脚 -->
      <div class="footer">
        <div class="footer-content">
          <div class="footer-left">
            © {{ currentYear }} 个性化健康管理平台 | 基于SpringBoot + Vue3开发
          </div>
          <div class="footer-right">
            <a href="#">使用帮助</a>
            <a href="#">隐私政策</a>
            <a href="#">联系我们</a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue';
import { useRouter } from 'vue-router';
import {
  House,
  User,
  List,
  Check,
  Document,
  DataAnalysis,
  Notebook,
  AlarmClock,
  UserFilled,
  ChatLineSquare,
  Setting,
  Tickets,
  ChatLineRound,
  Key,
  Refresh,

} from '@element-plus/icons-vue';

const router = useRouter();
const sidebarCollapsed = ref(false);
const currentYear = new Date().getFullYear();
const showNotifications = ref(false);
const showUserMenu = ref(false);
const notificationCount = ref(5);

// 模拟通知数据
const notifications = ref([
  { id: 1, message: '有5条新评论需要审核', time: '10分钟前', type: 'comment', read: false },
  { id: 2, message: '3个新用户注册', time: '1小时前', type: 'user', read: true },
  { id: 3, message: '系统生成2份健康报告', time: '3小时前', type: 'report', read: true }
]);

// 获取当前路由路径
const currentPath = computed(() => {
  return router.currentRoute.value.path;
});

// 切换侧边栏展开/收起
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value;
};

// 标记所有通知为已读
const markAllAsRead = () => {
  notifications.value.forEach(notification => {
    notification.read = true;
  });
  notificationCount.value = 0;
};

// 退出登录
const logout = () => {
  console.log('退出登录');
};

// 点击页面其他区域关闭下拉菜单
const closeDropdowns = (e) => {
  const isClickOnNotification = e.target.closest('.header-action');
  const isClickOnUserInfo = e.target.closest('.user-info');

  if (!isClickOnNotification && !isClickOnUserInfo) {
    showNotifications.value = false;
    showUserMenu.value = false;
  }
};

// 添加点击事件监听
onMounted(() => {
  document.addEventListener('click', closeDropdowns);
});

// 组件销毁时移除事件监听
onBeforeUnmount(() => {
  document.removeEventListener('click', closeDropdowns);
});
</script>

<style scoped lang="scss">
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Inter', 'Microsoft YaHei', sans-serif;
}

body {
  background-color: #f0f7ff;
  color: #1e3a8a;
  overflow-x: hidden;
}

#app {
  display: flex;
  min-height: 100vh;
  position: relative;
}

/* 侧边栏样式 - 优化的蓝色主题 */
.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  width: 200px;
  background: #e6f4ff;
  color: #1890ff;
  transition: left 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 1000;
  box-shadow: 2px 0 15px rgba(0, 0, 0, 0.05);

  &-collapsed {
    left: -160px;
  }

  &-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100vh;
    background-color: rgba(0, 0, 0, 0.3);
    z-index: 999;
    display: none;
  }
}

.sidebar-content {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 12px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #bae0ff;
  background: #bae0ff;

  .logo {
    display: flex;
    align-items: center;
    gap: 12px;
    cursor: pointer;
    width: 40px;
  }

  .logo img {
    width: 24px;
    height: 24px;
    object-fit: contain;
  }

  .logo-text {
    font-size: 16px;
    font-weight: 600;
    color: #096dd9;
    transition: all 0.3s ease;
  }

  .sidebar-toggle {
    width: 30px;
    height: 30px;
    border-radius: 50%;
    background: white;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s ease;
    color: #1890ff;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
}

.sidebar-menu {
  border-right: none !important;
  flex: 1;
  overflow-y: auto;

  .el-menu-item,
  .el-sub-menu__title {
    height: 56px !important;
    line-height: 56px !important;
    padding: 0 20px !important;
    font-size: 14px;
    color: #1890ff;
    transition: all 0.2s ease;
    display: flex;
    align-items: center;

    &:hover {
      background-color: #bae0ff !important;
      color: #096dd9;
    }
  }

  .el-sub-menu__title {
    .menu-icon {
      margin-right: 16px;
    }
  }

  .el-menu-item.is-active {
    background-color: #91caff !important;
    border-left: 4px solid #096dd9 !important;
    color: white !important;
    font-weight: 500;
  }

  .el-icon {
    font-size: 20px;
    width: 24px;
    text-align: center;
    color: #1890ff;
  }

  .el-menu-item.is-active .el-icon {
    color: white;
  }
}

.menu-icon {
  font-size: 20px;
  width: 24px;
  text-align: center;
}

.hidden {
  display: none;
}

/* 主内容区域样式 */
.main-content {
  flex: 1;
  margin-left: 200px;
  transition: margin 0.3s cubic-bezier(0.4, 0, 0.2, 1);

  .sidebar-collapsed + & {
    margin-left: 40px;
  }
}

.header {
  height: 64px;
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 100;
  position: relative;
  overflow: hidden;

  .header-left {
    display: flex;
    align-items: center;
    gap: 24px;

    .sidebar-toggle-mobile {
      font-size: 24px;
      cursor: pointer;
      color: #1e3a8a;
      display: none;
    }

    .header-title {
      font-size: 20px;
      font-weight: 600;
      color: #1e3a8a;
    }
  }

  /* 优化的顶部导航动态流水效果 */
  .header-flow-container {
    flex: 1;
    max-width: 480px;
    margin: 0 32px;
    position: relative;
    height: 40px;
    overflow: hidden;

    .header-flow {
      position: absolute;
      top: 0;
      left: 0;
      width: 200%;
      height: 100%;
      background: linear-gradient(
              to right,
              transparent,
              rgba(24, 144, 255, 0.3),
              transparent
      );
      animation: flowAnimation 3s infinite linear;
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 24px;
    margin-left: auto;

    .header-action {
      position: relative;
      cursor: pointer;
      color: #64748b;
      font-size: 20px;
      transition: all 0.3s ease;
      width: 40px;
      height: 40px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;

      &:hover {
        background-color: #e6f4ff;
        color: #1890ff;
      }

      .badge {
        position: absolute;
        top: -8px;
        right: -8px;
        background: #ff4d4f;
        color: white;
        font-size: 10px;
        width: 20px;
        height: 20px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: bold;
      }

      .notification-dropdown {
        position: absolute;
        top: 70px;
        right: 0;
        width: 380px;
        background: white;
        border-radius: 12px;
        box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
        z-index: 100;
        overflow: hidden;
        transform-origin: top right;
        transform: scale(0.95);
        opacity: 0;
        visibility: hidden;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        display: none;

        &.show {
          transform: scale(1);
          opacity: 1;
          visibility: visible;
          display: block;
        }

        .dropdown-header {
          padding: 20px 28px;
          border-bottom: 1px solid #e2e8f0;
          display: flex;
          align-items: center;
          justify-content: space-between;

          h3 {
            font-size: 18px;
            font-weight: 600;
            color: #1e3a8a;
          }

          span {
            font-size: 14px;
            color: #1890ff;
            cursor: pointer;
            font-weight: 500;

            &:hover {
              text-decoration: underline;
            }
          }
        }

        .dropdown-content {
          max-height: 360px;
          overflow-y: auto;

          .notification-item {
            padding: 18px 28px;
            display: flex;
            gap: 18px;
            border-bottom: 1px solid #f1f5f9;
            transition: all 0.3s ease;

            &:hover {
              background-color: #f0f7ff;
            }

            &.unread {
              background-color: #e6f4ff;

              .item-content p {
                font-weight: 600;
              }
            }

            .item-icon {
              width: 40px;
              height: 40px;
              border-radius: 50%;
              background-color: #e6f4ff;
              display: flex;
              align-items: center;
              justify-content: center;
              color: #1890ff;
              flex-shrink: 0;
              font-size: 18px;

              &.comment {
                background-color: #e6f4ff;
                color: #1890ff;
              }

              &.user {
                background-color: #f6ffed;
                color: #52c41a;
              }

              &.report {
                background-color: #fff3e0;
                color: #fa8c16;
              }
            }

            .item-content {
              flex: 1;

              p {
                font-size: 14px;
                color: #1e3a8a;
                margin-bottom: 6px;
                line-height: 1.5;
              }

              .time {
                font-size: 12px;
                color: #94a3b8;
              }
            }
          }
        }

        .dropdown-footer {
          padding: 16px 28px;
          border-top: 1px solid #e2e8f0;
          text-align: center;

          a {
            color: #1890ff;
            text-decoration: none;
            font-size: 14px;
            font-weight: 500;

            &:hover {
              text-decoration: underline;
            }
          }
        }
      }
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 16px;
      cursor: pointer;
      position: relative;

      .avatar {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        overflow: hidden;
        display: flex;
        align-items: center;
        justify-content: center;
        background-color: #e2e8f0;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
      }

      .user-details {
        display: flex;
        flex-direction: column;

        .user-name {
          font-weight: 600;
          color: #1e3a8a;
          font-size: 15px;
        }

        .user-role {
          font-size: 12px;
          color: #64748b;
        }
      }

      .user-dropdown {
        position: absolute;
        top: 70px;
        right: 0;
        width: 320px;
        background: white;
        border-radius: 12px;
        box-shadow: 0 15px 30px rgba(0, 0, 0, 0.1);
        z-index: 100;
        overflow: hidden;
        transform-origin: top right;
        transform: scale(0.95);
        opacity: 0;
        visibility: hidden;
        transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        display: none;

        &.show {
          transform: scale(1);
          opacity: 1;
          visibility: visible;
          display: block;
        }

        .user-profile {
          padding: 24px;
          display: flex;
          gap: 18px;
          border-bottom: 1px solid #e2e8f0;

          .avatar {
            width: 60px;
            height: 60px;
          }

          .user-info-dropdown {
            flex: 1;
            display: flex;
            flex-direction: column;
            align-items: flex-start;
            gap: 4px;

            h3 {
              font-size: 17px;
              font-weight: 600;
              color: #1e3a8a;
            }

            p {
              font-size: 14px;
              color: #64748b;
            }
          }
        }

        .dropdown-divider {
          height: 1px;
          background-color: #e2e8f0;
          margin: 0;
        }

        .dropdown-item {
          padding: 16px 24px;
          display: flex;
          align-items: center;
          gap: 16px;
          color: #1e3a8a;
          text-decoration: none;
          font-size: 14px;
          transition: all 0.3s ease;

          &:hover {
            background-color: #f0f7ff;
          }

          i {
            width: 24px;
            text-align: center;
            color: #64748b;
          }
        }

        .logout {
          color: #ff4d4f;
        }
      }
    }
  }
}

@keyframes flowAnimation {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(100%);
  }
}

.content {
  flex: 1;
  padding: 32px;
  overflow-y: auto;
  background-color: #f0f7ff;
}

.footer {
  text-align: center;
  padding: 20px 36px;
  color: #64748b;
  font-size: 14px;
  border-top: 1px solid #e2e8f0;
  background: white;

  .footer-content {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .footer-left {
      flex: 1;
      text-align: left;
    }

    .footer-right {
      display: flex;
      gap: 24px;

      a {
        color: #64748b;
        text-decoration: none;
        transition: color 0.3s ease;

        &:hover {
          color: #1890ff;
        }
      }
    }
  }
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .sidebar {
    transform: translateX(-240px);
    box-shadow: 2px 0 15px rgba(0, 0, 0, 0.1);
  }

  .sidebar-active {
    transform: translateX(0);
  }

  .sidebar-overlay {
    display: block;
  }

  .main-content {
    margin-left: 0;
  }

  .sidebar-toggle-mobile {
    display: block;
  }

  .header-title {
    display: none;
  }

  .header-flow-container {
    display: none;
  }

  .notification-dropdown,
  .user-dropdown {
    right: -60px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 0 18px;
  }

  .header-right {
    gap: 18px;
  }

  .content {
    padding: 24px;
  }

  .footer-content {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }

  .footer-left,
  .footer-right {
    text-align: center !important;
  }

  .notification-dropdown,
  .user-dropdown {
    width: 340px;
    right: -80px;
  }
}
</style>