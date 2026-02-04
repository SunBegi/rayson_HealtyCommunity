<template>
  <div id="app">
    <!-- 侧边栏 -->
    <div :class="['sidebar', {'sidebar-collapsed': sidebarCollapsed}]" ref="sidebarRef">
      <div class="sidebar-overlay" v-if="sidebarCollapsed && isMobile" @click="toggleSidebar"></div>

      <div class="sidebar-content">
        <!-- 优化的侧边栏头部 -->
        <div class="sidebar-header">
          <div class="logo-container" @click="handleLogoClick">
            <div class="logo-icon">
              <img src="@/assets/picture/logo/logo.png" class="logo" alt="系统Logo" />
              <div class="logo-glow"></div>
            </div>
            <transition name="logo-text">
              <span v-show="!sidebarCollapsed" class="logo-text">健康管理系统</span>
            </transition>
          </div>
          <div class="sidebar-toggle" @click="toggleSidebar" v-show="!sidebarCollapsed">
            <svg t="1768393078601" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="32413" width="128" height="128"><path d="M905.846154 236.307692h-787.692308a118.153846 118.153846 0 0 1 0-236.307692h787.692308a118.153846 118.153846 0 0 1 0 236.307692z m-787.692308 157.538462h551.384616a118.153846 118.153846 0 0 1 0 236.307692h-551.384616a118.153846 118.153846 0 0 1 0-236.307692zM78.769231 551.384615h630.153846V472.615385H78.769231v78.76923z m39.384615 236.307693h315.076923a118.153846 118.153846 0 0 1 0 236.307692h-315.076923a118.153846 118.153846 0 0 1 0-236.307692zM78.769231 945.230769h393.846154v-78.769231H78.769231v78.769231z" fill="#d4f1d4" p-id="32414"></path></svg>          </div>
        </div>

        <!-- 优化的菜单 -->
        <el-menu
            :default-active="currentPath"
            :collapse="sidebarCollapsed"
            :unique-opened="true"
            class="sidebar-menu"
            background-color="transparent"
            text-color="#64748b"
            active-text-color="#ffffff"
            @select="handleMenuSelect"
        >
          <!-- 系统首页 -->
          <el-menu-item index="/admin/home" class="menu-item-enhanced">
            <div class="menu-item-content">
              <el-icon class="menu-icon"><House /></el-icon>
              <span class="menu-text">系统首页</span>
              <div class="menu-indicator"></div>
            </div>
          </el-menu-item>

          <!-- 文章管理 -->
          <el-sub-menu index="article" class="sub-menu-enhanced">
            <template #title>
            <div class="menu-item-content">
              <el-icon class="menu-icon">
                <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="8" y="4" width="32" height="40" rx="2" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M16 4H25V20L20.5 16L16 20V4Z" fill="none" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M16 28H26" stroke="#333" stroke-width="4" stroke-linecap="round"/><path d="M16 34H32" stroke="#333" stroke-width="4" stroke-linecap="round"/></svg>
              </el-icon>
              <span class="menu-text">文章管理</span>
              <div class="menu-indicator"></div>
            </div>
          </template>
            <el-menu-item index="/admin/article-manage" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon><List /></el-icon>-->
                <span>管理中心</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/article-hot" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon>
                  <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M8 15V6C8 4.89543 8.89543 4 10 4H38C39.1046 4 40 4.89543 40 6V42C40 43.1046 39.1046 44 38 44H10C8.89543 44 8 43.1046 8 42V33" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M31 15H34" stroke="#333" stroke-width="4" stroke-linecap="round"/><path d="M28 23H34" stroke="#333" stroke-width="4" stroke-linecap="round"/><path d="M28 31H34" stroke="#333" stroke-width="4" stroke-linecap="round"/><rect x="4" y="15" width="18" height="18" fill="none" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M10 21L16 27" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M16 21L10 27" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </el-icon>-->
                <span>热门文章</span>
              </div>
            </el-menu-item>
<!--            <el-menu-item index="/admin/article/review" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Check /></el-icon>
                <span>文章审核</span>
              </div>
            </el-menu-item>-->
            <el-menu-item index="/admin/comment-audit" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon><ChatLineSquare /></el-icon>-->
                <span>评论审核</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/audit-history" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon><Clock /></el-icon>-->
                <span>审核历史</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/health-science" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon>
                  <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M24 44C35.0457 44 44 35.0457 44 24C44 12.9543 35.0457 4 24 4C12.9543 4 4 12.9543 4 24C4 35.0457 12.9543 44 24 44Z" fill="none" stroke="#333" stroke-width="4" stroke-linejoin="round"/><path d="M16 24L22 30L32 18" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </el-icon>-->
                <span>健康科普管理</span>
              </div>
            </el-menu-item>
          </el-sub-menu>


          <!-- 用户管理 -->
          <el-sub-menu index="user" class="sub-menu-enhanced">
            <template #title>
              <div class="menu-item-content">
                <el-icon class="menu-icon"><User /></el-icon>
                <span class="menu-text">用户管理</span>
                <div class="menu-indicator"></div>
              </div>
            </template>
            <el-menu-item index="/admin/user-management" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon><UserFilled /></el-icon>-->
                <span>用户基本信息</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/user/healthData" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon >
                   <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M36 8H9C7.34315 8 6 9.34315 6 11V39C6 40.6569 7.34315 42 9 42H39C40.6569 42 42 40.6569 42 39V25V18" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M32.2427 12.4854L36.4853 8.24271L32.2427 4.00007" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M24 17V34" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M32 24V34" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M16 24V34" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </el-icon>-->
                <span>用户健康数据</span>
              </div>
            </el-menu-item>
<!--            <el-menu-item index="/admin/user/comments" class="sub-menu-item">
              <div class="sub-menu-content">
&lt;!&ndash;                <el-icon><ChatLineSquare /></el-icon>&ndash;&gt;
                <span>用户评论</span>
              </div>
            </el-menu-item>-->
            <el-menu-item index="/admin/user/feedback" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon>
                  <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M19 20C22.866 20 26 16.866 26 13C26 9.13401 22.866 6 19 6C15.134 6 12 9.13401 12 13C12 16.866 15.134 20 19 20Z" fill="none" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M33 8C33 8 35.25 12.5 33 18" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M40 4C40 4 44.5 12.1 40 22" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M4 40.8V42H34V40.8C34 36.3196 34 34.0794 33.1281 32.3681C32.3611 30.8628 31.1372 29.6389 29.6319 28.8719C27.9206 28 25.6804 28 21.2 28H16.8C12.3196 28 10.0794 28 8.36808 28.8719C6.86278 29.6389 5.63893 30.8628 4.87195 32.3681C4 34.0794 4 36.3196 4 40.8Z" fill="none" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </el-icon>-->
                <span>用户反馈</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/user-permission-management" class="sub-menu-item">
              <div class="sub-menu-content">
                <span>用户权限管理</span>
              </div>
            </el-menu-item>
          </el-sub-menu>

          <!-- 系统管理 -->
          <el-sub-menu index="system" class="sub-menu-enhanced">
            <template #title>
              <div class="menu-item-content">
                <el-icon class="menu-icon"><Setting /></el-icon>
                <span class="menu-text">系统管理</span>
                <div class="menu-indicator"></div>
              </div>
            </template>
            <el-menu-item index="/admin/system-settings" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon><Setting /></el-icon>-->
                <span>系统设置</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/admin-management" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon><User /></el-icon>-->
                <span>管理员管理</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/message-management" class="sub-menu-item">
              <div class="sub-menu-content">
                <span>消息管理</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/third-party-service" class="sub-menu-item">
              <div class="sub-menu-content">
                <span>第三方服务管理</span>
              </div>
            </el-menu-item>
<!--            <el-menu-item index="/admin/admin-center" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon>
                  <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M24 20C28.4183 20 32 16.4183 32 12C32 7.58172 28.4183 4 24 4C19.5817 4 16 7.58172 16 12C16 16.4183 19.5817 20 24 20Z" fill="none" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M10 44C10 35.1634 16.268 28 24 28C31.732 28 38 35.1634 38 44" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M33 8L35 6L37 8" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M41 12L43 10L45 12" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M41 20L43 18L45 20" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                </el-icon>
                <span>管理员中心</span>
              </div>
            </el-menu-item>-->
<!--            <el-menu-item index="/admin/system/roles" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Key /></el-icon>
                <span>角色权限</span>
              </div>
            </el-menu-item>-->
            <el-menu-item index="/admin/system-logs" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon><Document /></el-icon>-->
                <span>操作日志</span>
              </div>
            </el-menu-item>
<!--            <el-menu-item index="/admin/system/updates" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Refresh /></el-icon>
                <span>系统更新</span>
              </div>
            </el-menu-item>-->
          </el-sub-menu>

          <!-- AI助手 -->
          <el-sub-menu index="ai" class="sub-menu-enhanced">
            <template #title>
              <div class="menu-item-content">
                <el-icon class="menu-icon"><svg t="1761100393828" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="1844" width="200" height="200"><path d="M512 85.333333a85.333333 85.333333 0 0 1 85.333333 85.333334c0 31.573333-17.066667 59.306667-42.666666 73.813333V298.666667h42.666666a298.666667 298.666667 0 0 1 298.666667 298.666666h42.666667a42.666667 42.666667 0 0 1 42.666666 42.666667v128a42.666667 42.666667 0 0 1-42.666666 42.666667h-42.666667v42.666666a85.333333 85.333333 0 0 1-85.333333 85.333334H213.333333a85.333333 85.333333 0 0 1-85.333333-85.333334v-42.666666H85.333333a42.666667 42.666667 0 0 1-42.666666-42.666667v-128a42.666667 42.666667 0 0 1 42.666666-42.666667h42.666667a298.666667 298.666667 0 0 1 298.666667-298.666666h42.666666V244.48c-25.6-14.506667-42.666667-42.24-42.666666-73.813333a85.333333 85.333333 0 0 1 85.333333-85.333334M320 554.666667A106.666667 106.666667 0 0 0 213.333333 661.333333 106.666667 106.666667 0 0 0 320 768a106.666667 106.666667 0 0 0 106.666667-106.666667A106.666667 106.666667 0 0 0 320 554.666667m384 0a106.666667 106.666667 0 0 0-106.666667 106.666666 106.666667 106.666667 0 0 0 106.666667 106.666667 106.666667 106.666667 0 0 0 106.666667-106.666667 106.666667 106.666667 0 0 0-106.666667-106.666666z" fill="#8a8a8a" p-id="1845"></path></svg></el-icon>
                <span class="menu-text">AI 助手</span>
                <div class="menu-indicator"></div>
              </div>
            </template>
            <el-menu-item index="/admin/ai-hotQuestions" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon>
                  <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M44 8H4V38H19L24 43L29 38H44V8Z" fill="none" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M21 15L20 32" stroke="#333" stroke-width="4" stroke-linecap="round"/><path d="M28 15L27 32" stroke="#333" stroke-width="4" stroke-linecap="round"/><path d="M33 20L16 20" stroke="#333" stroke-width="4" stroke-linecap="round"/><path d="M32 27L15 27" stroke="#333" stroke-width="4" stroke-linecap="round"/></svg>
                </el-icon>-->
                <span>热门问题管理</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/ai-chatConfig" class="sub-menu-item">
              <div class="sub-menu-content">
<!--                <el-icon><Tickets /></el-icon>-->
                <span>AI问答配置</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/face-management" class="sub-menu-item">
              <div class="sub-menu-content">
                <span>人脸数据管理</span>
              </div>
            </el-menu-item>
          </el-sub-menu>

          <!-- 数据分析 -->
          <el-menu-item index="/admin/data-analytics" class="menu-item-enhanced">
            <div class="menu-item-content">
              <el-icon class="menu-icon">
                <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <rect x="6" y="6" width="36" height="36" rx="3" ry="3" fill="none" stroke="currentColor" stroke-width="4" stroke-linejoin="round"/>
                  <path d="M14 34L20 28L26 32L34 20" stroke="currentColor" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
                  <circle cx="14" cy="34" r="2" fill="currentColor"/>
                  <circle cx="20" cy="28" r="2" fill="currentColor"/>
                  <circle cx="26" cy="32" r="2" fill="currentColor"/>
                  <circle cx="34" cy="20" r="2" fill="currentColor"/>
                </svg>
              </el-icon>
              <span class="menu-text">数据分析中心</span>
              <div class="menu-indicator"></div>
            </div>
          </el-menu-item>

          <!-- 帮助中心 -->
          <el-menu-item index="/admin/help-center" class="menu-item-enhanced">
            <div class="menu-item-content">
              <el-icon class="menu-icon">
                <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M24 44C29.5228 44 34.5228 41.7614 38.1421 38.1421C41.7614 34.5228 44 29.5228 44 24C44 18.4772 41.7614 13.4772 38.1421 9.85786C34.5228 6.23858 29.5228 4 24 4C18.4772 4 13.4772 6.23858 9.85786 9.85786C6.23858 13.4772 4 18.4772 4 24C4 29.5228 6.23858 34.5228 9.85786 38.1421C13.4772 41.7614 18.4772 44 24 44Z" fill="none" stroke="#333" stroke-width="4" stroke-linejoin="round"/><path d="M24 28.6248V24.6248C27.3137 24.6248 30 21.9385 30 18.6248C30 15.3111 27.3137 12.6248 24 12.6248C20.6863 12.6248 18 15.3111 18 18.6248" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path fill-rule="evenodd" clip-rule="evenodd" d="M24 37.6248C25.3807 37.6248 26.5 36.5055 26.5 35.1248C26.5 33.7441 25.3807 32.6248 24 32.6248C22.6193 32.6248 21.5 33.7441 21.5 35.1248C21.5 36.5055 22.6193 37.6248 24 37.6248Z" fill="#333"/></svg>
              </el-icon>
              <span class="menu-text">帮助中心</span>
              <div class="menu-indicator"></div>
            </div>
          </el-menu-item>
        </el-menu>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content" :class="{'sidebar-collapsed': sidebarCollapsed}">
      <!-- 优化的顶部导航 (主页时隐藏) -->
      <div class="header" v-show="!isHomePage">
        <div class="header-left">
          <div class="sidebar-toggle-mobile" @click="toggleSidebar">
            <i class="fas fa-bars"></i>
          </div>

        </div>

        <!-- 优化的搜索栏 -->
        <div class="header-search">
          <div class="search-container">
            <i class="fas  search-icon">
              <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M21 38C30.3888 38 38 30.3888 38 21C38 11.6112 30.3888 4 21 4C11.6112 4 4 11.6112 4 21C4 30.3888 11.6112 38 21 38Z" fill="#2F88FF" stroke="#333" stroke-width="4" stroke-linejoin="round"/><path d="M26.657 14.3431C25.2093 12.8954 23.2093 12 21.0001 12C18.791 12 16.791 12.8954 15.3433 14.3431" stroke="#FFF" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M33.2216 33.2217L41.7069 41.707" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </i>
            <input
              type="text"
              placeholder="搜索功能、用户、文章..."
              v-model="searchQuery"
              @focus="showSearchResults = true"
              @blur="hideSearchResults"
              class="search-input"
            />
            <div v-show="showSearchResults && searchQuery" class="search-results">
              <div class="search-category">
                <h4>功能菜单</h4>
                <div class="search-item" v-for="item in filteredMenus" :key="item.path" @click="navigateTo(item.path)">
                  <i :class="item.icon"></i>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="header-right">
          <!-- 快捷操作 -->
          <div class="quick-actions">


            <el-tooltip content="系统设置" placement="bottom">
              <div class="header-action" @click="goToSettings">
               <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M24 4L18 10H10V18L4 24L10 30V38H18L24 44L30 38H38V30L44 24L38 18V10H30L24 4Z" fill="#2F88FF" stroke="#333" stroke-width="4" stroke-linejoin="round"/><path d="M24 30C27.3137 30 30 27.3137 30 24C30 20.6863 27.3137 18 24 18C20.6863 18 18 20.6863 18 24C18 27.3137 20.6863 30 24 30Z" fill="#43CCF8" stroke="#FFF" stroke-width="4" stroke-linejoin="round"/></svg>
              </div>
            </el-tooltip>

            <el-tooltip content="全屏显示" placement="bottom">
              <div class="header-action" @click="toggleFullscreen">
                <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><rect x="6" y="6" width="36" height="36" rx="3" fill="#2F88FF" stroke="#333" stroke-width="4"/><path d="M35 12H30.4142C29.5233 12 29.0771 13.0771 29.7071 13.7071L34.2929 18.2929C34.9229 18.9229 36 18.4767 36 17.5858V13C36 12.4477 35.5523 12 35 12Z" fill="#FFF"/><path d="M12 13V17.5858C12 18.4767 13.0771 18.9229 13.7071 18.2929L18.2929 13.7071C18.9229 13.0771 18.4767 12 17.5858 12H13C12.4477 12 12 12.4477 12 13Z" fill="#FFF"/><path d="M13 36H17.5858C18.4767 36 18.9229 34.9229 18.2929 34.2929L13.7071 29.7071C13.0771 29.0771 12 29.5233 12 30.4142V35C12 35.5523 12.4477 36 13 36Z" fill="#FFF"/><path d="M36 35V30.4142C36 29.5233 34.9229 29.0771 34.2929 29.7071L29.7071 34.2929C29.0771 34.9229 29.5233 36 30.4142 36H35C35.5523 36 36 35.5523 36 35Z" fill="#FFF"/></svg>
              </div>
            </el-tooltip>
          </div>


          <!-- 优化的用户信息 -->
          <div class="user-info" @click="toggleUserMenu">
            <div class="avatar">
              <img :src="adminInfo.avatar" :alt="adminInfo.nickname + '头像'" />
              <div class="status-dot"></div>
            </div>
            <div class="user-details">
              <div class="user-name">{{ adminInfo.nickname }}</div>
              <div class="user-role">{{ adminInfo.role }}</div>
            </div>
            <!-- 修改后 -->
            <i :class="{'rotated': showUserMenu}">
              <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M24 44C35.0457 44 44 35.0457 44 24C44 12.9543 35.0457 4 24 4C12.9543 4 4 12.9543 4 24C4 35.0457 12.9543 44 24 44Z" fill="#2F88FF" stroke="#333" stroke-width="4" stroke-linejoin="round"/><path d="M24 15V33" stroke="#FFF" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M33 24L24 33L15 24" stroke="#FFF" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
            </i>

            <transition name="dropdown">
              <div v-show="showUserMenu" class="user-dropdown">
                <div class="user-profile">
                  <div class="avatar-large" >
                    <img :src="adminInfo.avatar" :alt="adminInfo.nickname + '头像'" />
                    <div class="status-indicator">
                      <span class="status-text">在线</span>
                    </div>
                  </div>
                  <div class="user-info-dropdown">
                    <h3>{{ adminInfo.nickname }}</h3>
                    <p class="role">{{ adminInfo.role }}</p>
                    <p class="email">{{ adminInfo.email }}</p>
                    <p class="last-login">上次登录: {{ lastLoginTime }}</p>
                  </div>
                </div>

                <div class="dropdown-divider"></div>

                <div class="dropdown-section">
                  <h4>账户管理</h4>
                  <a href="#" class="dropdown-item" @click.prevent="accountManagement">
                    <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M24 20C28.4183 20 32 16.4183 32 12C32 7.58172 28.4183 4 24 4C19.5817 4 16 7.58172 16 12C16 16.4183 19.5817 20 24 20Z" fill="none" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M10 44C10 35.1634 16.268 28 24 28C31.732 28 38 35.1634 38 44" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M33 8L35 6L37 8" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M41 12L43 10L45 12" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M41 20L43 18L45 20" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                    <span>管理中心</span>
                    <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M24 44C35.0457 44 44 35.0457 44 24C44 12.9543 35.0457 4 24 4C12.9543 4 4 12.9543 4 24C4 35.0457 12.9543 44 24 44Z" fill="#2F88FF" stroke="#333" stroke-width="4" stroke-linejoin="round"/><path d="M14.4917 24.5H32.4917" stroke="#FFF" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M23.4917 15.5L32.4917 24.5L23.4917 33.5" stroke="#FFF" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                  </a>
                </div>

                <div class="dropdown-divider"></div>

<!--                <div class="dropdown-section">
                  <h4>系统</h4>
                  <a href="#" class="dropdown-item" @click.prevent="systemSettings">
                    <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M18.2838 43.1713C14.9327 42.1736 11.8637 40.4571 9.37258 38.1552C6.95467 35.9167 5.17563 33.1895 4.17024 30.1655C-0.0573434 17.8736 7.97078 4.8052 20.2627 0.57264C32.5546 -3.65992 45.6231 4.37314 49.8556 16.6651C54.0881 28.957 46.0571 42.0255 33.7651 46.258C27.6221 48.374 21.0358 47.6714 15.4724 44.7464L14.0661 47.2971C13.3934 48.8387 11.6001 49.5468 10.0585 48.8741C8.51689 48.2014 7.80882 46.4081 8.48149 44.8665L9.88779 42.3158C12.2926 43.9421 15.0128 45.1296 17.9297 45.7862L18.2838 43.1713Z" fill="#2F88FF" stroke="#333" stroke-width="4" stroke-linejoin="round"/><path d="M24 36C30.6274 36 36 30.6274 36 24C36 17.3726 30.6274 12 24 12C17.3726 12 12 17.3726 12 24C12 30.6274 17.3726 36 24 36Z" fill="#43CCF8" stroke="#FFF" stroke-width="4" stroke-linejoin="round"/></svg>
                    <span>系统设置</span>
                    <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M24 44C35.0457 44 44 35.0457 44 24C44 12.9543 35.0457 4 24 4C12.9543 4 4 12.9543 4 24C4 35.0457 12.9543 44 24 44Z" fill="none" stroke="#333" stroke-width="4" stroke-linejoin="round"/><path d="M14.4917 24.5H32.4917" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M23.4917 15.5L32.4917 24.5L23.4917 33.5" stroke="#333" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                  </a>
                </div>-->

                <div class="dropdown-divider"></div>
                <a href="#" class="dropdown-item logout" @click.prevent="logout">
                 <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M23.9917 6H6V42H24" stroke="#e91c1c" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M33 33L42 24L33 15" stroke="#e91c1c" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/><path d="M16 23.9917H42" stroke="#e91c1c" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/></svg>
                  <span>退出登录</span>
                </a>
              </div>
            </transition>
          </div>
        </div>
      </div>

      <!-- 路由视图 - 显示子页面内容 -->
      <div class="content" :class="{ 'loading': isPageLoading }">
        <!-- 页面加载指示器 -->
        <div v-if="isPageLoading" class="page-loading-overlay">
          <div class="loading-spinner">
            <div class="spinner-ring"></div>
            <div class="loading-text">页面加载中...</div>
          </div>
        </div>

        <router-view v-slot="{ Component }">
          <component :is="Component" v-if="!isPageLoading" />
        </router-view>
      </div>

      <!-- 页脚 -->
<!--      <div class="footer">
        <div class="footer-content">
          <div class="footer-left">
            © {{ currentYear }} 个性化健康管理平台 | 基于SpringBoot + Vue3开发
          </div>
          <div class="footer-right">
            <a href="#" @click.prevent="handleHelpClick">使用帮助</a>
            <a href="#" @click.prevent="handlePrivacyClick">隐私政策</a>
            <a href="#" @click.prevent="handleContactClick">联系我们</a>
          </div>
        </div>
      </div>-->
<footer-bottom></footer-bottom>
      <!-- 联系我们弹窗 -->
      <Teleport to="body">
        <div v-if="showContactDialog" class="modal-overlay contact-modal-overlay" @click="closeContactDialog">
          <div class="modal-content contact-modal" @click.stop>
            <div class="modal-header">
              <h3> 联系我们</h3>
              <button class="close-btn" @click="closeContactDialog">
                 <el-icon><Close /></el-icon>
              </button>
            </div>
            <div class="modal-body">
              <div class="contact-content">
                <div class="contact-info">
                  <div class="contact-item">
                   
                    <div class="contact-details">
                      <h4>邮箱地址</h4>
                      <p class="contact-email">rayson_sun@foxmail.com</p>
                    </div>
                  </div>
                </div>
                <div class="contact-tips">
                  <p> 如果您遇到问题、困难或发现系统bug，请通过以上邮箱联系我们，我们会尽快为您处理。</p>
                </div>
              </div>
            </div>
            <div class="modal-footer">
              <button class="btn btn-primary" @click="copyEmail">
               
                复制邮箱地址
              </button>
              <button class="btn btn-secondary" @click="closeContactDialog">关闭</button>
            </div>
          </div>
        </div>
      </Teleport>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { gsap } from 'gsap';
import { ElMessage, ElMessageBox } from 'element-plus';
import adminAxios, { adminApi } from '@/utils/adminAxios.js';

// 调试：组件创建时打印日志
const componentId = Math.random().toString(36).substr(2, 9);
console.log('🔄 AdminLayout 组件被创建！ID:', componentId, '时间:', new Date().toLocaleTimeString());

// 在组件卸载时也打印日志
onBeforeUnmount(() => {
  console.log('💀 AdminLayout 组件被卸载！ID:', componentId, '时间:', new Date().toLocaleTimeString());
});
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
  Clock
} from '@element-plus/icons-vue';
import FooterBottom from "@/components/FooterBottom.vue";

const router = useRouter();
const route = useRoute();
const sidebarRef = ref(null);

// 判断是否为主页
const isHomePage = computed(() => {
  return route.path === '/admin/home';
});
const sidebarCollapsed = ref(false);
const currentYear = new Date().getFullYear();
const showNotifications = ref(false);
const showUserMenu = ref(false);
const showSearchResults = ref(false);
const notificationCount = ref(5);
const searchQuery = ref('');
const isMobile = ref(window.innerWidth <= 768);
const lastLoginTime = ref('2024-01-22 09:30');

// 管理员信息
const adminInfo = ref({
  nickname: '管理员',
  phone: '',
  avatar: 'https://picsum.photos/id/237/200/200',
  role: '系统管理员',
  email: 'admin@healthsystem.com'
});

// 联系我们弹窗状态
const showContactDialog = ref(false);

// 模拟通知数据
const notifications = ref([
  { id: 1, message: '有5条新评论需要审核', time: '10分钟前', type: 'comment', read: false },
  { id: 2, message: '3个新用户注册', time: '1小时前', type: 'user', read: true },
  { id: 3, message: '系统生成2份健康报告', time: '3小时前', type: 'report', read: true },
  { id: 4, message: '系统安全扫描完成', time: '5小时前', type: 'security', read: true },
  { id: 5, message: '数据备份已完成', time: '1天前', type: 'system', read: true }
]);

// 搜索菜单数据
const menuItems = ref([
  { name: '系统首页', path: '/admin/home', icon: 'fas fa-home' },
  { name: '文章管理', path: '/admin/article', icon: 'fas fa-file-alt' },
  { name: '评论审核', path: '/admin/comment-audit', icon: 'fas fa-shield-alt' },
  { name: '审核历史', path: '/admin/audit-history', icon: 'fas fa-history' },
  { name: '健康管理', path: '/admin/health', icon: 'fas fa-heartbeat' },
  { name: '健康科普管理', path: '/admin/health-science', icon: 'fas fa-heartbeat' },
  { name: '用户管理', path: '/admin/user', icon: 'fas fa-users' },
  { name: '用户权限管理', path: '/admin/user-permission-management', icon: 'fas fa-shield-alt' },
  { name: '系统管理', path: '/admin/system', icon: 'fas fa-cogs' },
  { name: 'AI助手', path: '/admin/ai', icon: 'fas fa-robot' },
  { name: '数据分析', path: '/admin/analytics', icon: 'fas fa-chart-bar' },
  { name: '帮助中心', path: '/admin/help-center', icon: 'fas fa-hands-helping' }
]);

// 获取当前路由路径
const currentPath = computed(() => {
  return router.currentRoute.value.path;
});

// 过滤搜索结果
const filteredMenus = computed(() => {
  if (!searchQuery.value) return [];
  return menuItems.value.filter(item =>
    item.name.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

// 切换侧边栏展开/收起
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value;

  // 添加动画效果
  if (sidebarRef.value) {
    gsap.to(sidebarRef.value, {
      duration: 0.3,
      ease: "power2.out"
    });
  }
};

// Logo点击处理（收起状态下点击展开）
const handleLogoClick = () => {
  if (sidebarCollapsed.value) {
    sidebarCollapsed.value = false;
  }
};

// 添加页面加载状态
const isPageLoading = ref(false);

// 菜单选择处理
const handleMenuSelect = async (index) => {
  console.log('🎯 菜单点击:', index, '当前路径:', currentPath.value, '组件ID:', componentId);

  // 如果点击的是当前页面，不进行跳转
  if (index === currentPath.value) {
    console.log('⏭️ 跳过：点击的是当前页面');
    return;
  }

  // 显示加载状态
  isPageLoading.value = true;
  console.log('⏳ 开始路由跳转...');

  try {
    // 直接进行路由跳转
    await router.push(index);
    console.log('✅ 路由跳转成功');

  } catch (error) {
    console.error('❌ 路由跳转失败:', error);
    ElMessage.error('页面跳转失败，请重试');
  } finally {
    // 短暂延迟后移除加载状态
    setTimeout(() => {
      isPageLoading.value = false;
      console.log('🏁 加载状态已清除');
    }, 150);
  }

  // 在移动端自动收起侧边栏
  if (isMobile.value) {
    sidebarCollapsed.value = false;
  }
};

// 通知相关方法
const toggleNotifications = () => {
  showNotifications.value = !showNotifications.value;
  if (showUserMenu.value) showUserMenu.value = false;
};

const markAllAsRead = () => {
  notifications.value.forEach(notification => {
    notification.read = true;
  });
  notificationCount.value = 0;
};

const getNotificationIcon = (type) => {
  const icons = {
    comment: 'fas fa-comment',
    user: 'fas fa-user-plus',
    report: 'fas fa-file-medical',
    security: 'fas fa-shield-alt',
    system: 'fas fa-server'
  };
  return icons[type] || 'fas fa-bell';
};

const viewAllNotifications = () => {
  router.push('/admin/notifications');
  showNotifications.value = false;
};

// 用户菜单相关方法
const toggleUserMenu = () => {
  showUserMenu.value = !showUserMenu.value;
  if (showNotifications.value) showNotifications.value = false;
};

// 账户管理 - 跳转到管理员中心
const accountManagement = () => {
  router.push('/admin/admin-center');
  showUserMenu.value = false;
};

// 系统设置 - 合并原来的偏好设置和帮助中心
const systemSettings = () => {
  router.push('/admin/system-settings');
  showUserMenu.value = false;
};

// 搜索相关方法
const navigateTo = (path) => {
  router.push(path);
  searchQuery.value = '';
  showSearchResults.value = false;
};

const hideSearchResults = () => {
  setTimeout(() => {
    showSearchResults.value = false;
  }, 200);
};

// 快捷操作函数
const goToAnalytics = () => {
  router.push('/admin/analytics');
};

const goToSettings = () => {
  router.push('/admin/system-settings');
};

// 全屏切换
const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen();
  } else {
    document.exitFullscreen();
  }
};

// 退出登录
const logout = () => {
  ElMessageBox.confirm(
    '确定要退出登录吗？',
    '退出确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      center: true
    }
  ).then(async () => {
    console.log('🚪 开始执行退出登录流程');

    try {
      // 调用后端退出登录接口
      await adminApi.logout();
      console.log('✅ 后端退出登录接口调用成功');
    } catch (error) {
      console.warn('⚠️ 后端退出登录接口调用失败:', error);
      // 即使后端调用失败，也要继续前端退出流程
    }

    console.log('🧹 开始清除本地存储数据');

    // 清除所有管理员相关的存储数据
    sessionStorage.removeItem('adminToken');
    sessionStorage.removeItem('adminUsername');
    sessionStorage.removeItem('adminInfo');
    sessionStorage.removeItem('adminUser');

    // 清除可能的缓存数据
    localStorage.removeItem('adminToken');
    localStorage.removeItem('adminUsername');
    localStorage.removeItem('adminInfo');
    localStorage.removeItem('adminUser');

    console.log('✅ 本地存储数据清除完成');
    console.log('🔄 准备跳转到登录页');

    ElMessage.success('已安全退出登录');

    // 强制跳转到登录页，使用 replace 而不是 push
    router.replace('/admin/login').then(() => {
      console.log('✅ 成功跳转到登录页');
    }).catch((error) => {
      console.error('❌ 跳转到登录页失败:', error);
      // 如果路由跳转失败，强制刷新页面
      window.location.href = '/admin/login';
    });
  }).catch(() => {
    // 用户取消退出
    ElMessage.info('已取消退出');
  });
};

// 点击页面其他区域关闭下拉菜单
const closeDropdowns = (e) => {
  const isClickOnNotification = e.target.closest('.notification-action') || e.target.closest('.notification-dropdown');
  const isClickOnUserInfo = e.target.closest('.user-info') || e.target.closest('.user-dropdown');
  const isClickOnSearch = e.target.closest('.search-container');

  if (!isClickOnNotification && !isClickOnUserInfo && !isClickOnSearch) {
    showNotifications.value = false;
    showUserMenu.value = false;
    showSearchResults.value = false;
  }
};

// 响应式处理
const handleResize = () => {
  isMobile.value = window.innerWidth <= 768;
  if (isMobile.value && !sidebarCollapsed.value) {
    sidebarCollapsed.value = true;
  }
};

// 初始化动画
const initAnimations = () => {
  // 侧边栏入场动画
  gsap.fromTo('.sidebar',
    { x: -280, opacity: 0 },
    { x: 0, opacity: 1, duration: 0.6, ease: "power3.out" }
  );

  // 主内容区域入场动画
  gsap.fromTo('.main-content',
    { opacity: 0, y: 20 },
    { opacity: 1, y: 0, duration: 0.8, delay: 0.2, ease: "power3.out" }
  );

  // 菜单项依次入场
  gsap.fromTo('.menu-item-enhanced, .sub-menu-enhanced',
    { x: -20, opacity: 0 },
    {
      x: 0,
      opacity: 1,
      duration: 0.4,
      stagger: 0.1,
      delay: 0.4,
      ease: "power2.out"
    }
  );
};

// 初始化管理员信息
const initAdminInfo = async () => {
  const adminToken = sessionStorage.getItem('adminToken');
  const adminInfoStr = sessionStorage.getItem('adminInfo');

  console.log('🔍 初始化管理员信息');
  console.log('adminToken:', adminToken ? '存在' : '不存在');
  console.log('adminInfo:', adminInfoStr ? '存在' : '不存在');

  if (adminToken && adminInfoStr) {
    try {
      // 解析管理员信息
      const parsedAdminInfo = JSON.parse(adminInfoStr);
      console.log('📋 解析的管理员信息:', parsedAdminInfo);

      // 更新响应式数据
      adminInfo.value = {
        nickname: parsedAdminInfo.nickname || '管理员',
        phone: parsedAdminInfo.phone || '',
        avatar: parsedAdminInfo.avatar || 'https://picsum.photos/id/237/200/200',
        role: '系统管理员', // 固定角色
        email: parsedAdminInfo.email || (parsedAdminInfo.phone ? `${parsedAdminInfo.phone}@healthsystem.com` : 'admin@healthsystem.com')
      };

      console.log('✅ 管理员信息加载成功:', adminInfo.value);
    } catch (error) {
      console.error('❌ 解析管理员信息失败:', error);
      // 使用默认信息
      adminInfo.value = {
        nickname: '管理员',
        phone: '',
        avatar: 'https://picsum.photos/id/237/200/200',
        role: '系统管理员',
        email: 'admin@healthsystem.com'
      };
    }
  } else {
    console.log('❌ 管理员未登录，跳转到登录页');
    ElMessage.warning('请先登录');
    router.push('/admin/login');
  }
};

// 页脚链接处理
const handleHelpClick = () => {
  ElMessage.info('功能正在开发中');
};

const handlePrivacyClick = () => {
  ElMessage.info('功能正在开发中');
};

const handleContactClick = () => {
  showContactDialog.value = true;
};

const closeContactDialog = () => {
  showContactDialog.value = false;
};

const copyEmail = async () => {
  try {
    await navigator.clipboard.writeText('rayson_sun@foxmail.com');
    ElMessage.success('邮箱地址已复制到剪贴板');
  } catch (err) {
    ElMessage.error('复制失败，请手动复制');
  }
};

// 监听 sessionStorage 变化，同步更新管理员信息
const syncAdminInfo = () => {
  const adminInfoStr = sessionStorage.getItem('adminInfo');
  if (adminInfoStr) {
    try {
      const parsedAdminInfo = JSON.parse(adminInfoStr);
      adminInfo.value = {
        nickname: parsedAdminInfo.nickname || adminInfo.value.nickname,
        phone: parsedAdminInfo.phone || adminInfo.value.phone,
        avatar: parsedAdminInfo.avatar || adminInfo.value.avatar,
        role: adminInfo.value.role,
        email: parsedAdminInfo.email || (parsedAdminInfo.phone ? `${parsedAdminInfo.phone}@healthsystem.com` : adminInfo.value.email)
      };
      console.log('✅ 管理员信息已同步:', adminInfo.value);
    } catch (error) {
      console.error('同步管理员信息失败:', error);
    }
  }
};

// 添加点击事件监听
onMounted(() => {
  document.addEventListener('click', closeDropdowns);
  window.addEventListener('resize', handleResize);

  // 初始化管理员信息
  initAdminInfo();

  // 初始化动画
  nextTick(() => {
    initAnimations();
  });

  // 监听 storage 事件，实现跨组件同步
  window.addEventListener('storage', syncAdminInfo);
  
  // 使用自定义事件监听 sessionStorage 变化（同页面内）
  window.addEventListener('adminInfoUpdated', syncAdminInfo);
});

// 组件销毁时移除事件监听
onBeforeUnmount(() => {
  document.removeEventListener('click', closeDropdowns);
  window.removeEventListener('resize', handleResize);
  window.removeEventListener('storage', syncAdminInfo);
  window.removeEventListener('adminInfoUpdated', syncAdminInfo);
});
</script>

<style scoped lang="scss">
// 导入字体
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');

// 健康科普平台专用色彩系统 - 深化版
:root {
  // 主色调 - 深化的医疗绿色系
  --primary-color: #389e0d;
  --primary-light: #52c41a;
  --primary-dark: #237804;

  // 辅助色 - 深化的蓝色系
  --secondary-color: #096dd9;
  --secondary-light: #1890ff;
  --secondary-dark: #0050b3;

  // 强调色 - 深化的橙色
  --accent-color: #d48806;
  --accent-light: #fa8c16;

  // 功能色
  --success-color: #389e0d;
  --warning-color: #d48806;
  --error-color: #cf1322;
  --info-color: #096dd9;

  // 文字色彩 - 更深的层次
  --text-primary: #1f1f1f;
  --text-secondary: #434343;
  --text-light: #737373;
  --text-disabled: #a6a6a6;

  // 背景色彩
  --bg-primary: #b62929;
  --bg-secondary: #f8f9fa;
  --bg-tertiary: #f1f3f4;
  --bg-light: #e8f5e8;

  // 边框色彩
  --border-color: #d0d7de;
  --border-light: #e8eaed;

  // 阴影
  --shadow-sm: 0 2px 8px rgba(0, 0, 0, 0.06);
  --shadow-md: 0 4px 12px rgba(0, 0, 0, 0.08);
  --shadow-lg: 0 8px 24px rgba(0, 0, 0, 0.12);
  --shadow-xl: 0 12px 32px rgba(0, 0, 0, 0.16);

  // 圆角
  --radius-sm: 4px;
  --radius-md: 6px;
  --radius-lg: 8px;
  --radius-xl: 12px;
}

// 暗色主题
.dark-mode {
  --primary-color: #73d13d;
  --text-primary: #ffffff;
  --text-secondary: #d9d9d9;
  --text-light: #8c8c8c;
  --bg-primary: #141414;
  --bg-secondary: #1f1f1f;
  --bg-tertiary: #262626;
  --border-color: #434343;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Inter', 'Microsoft YaHei', sans-serif;
}

body {
  background: var(--bg-secondary);
  color: var(--text-primary);
  overflow-x: hidden;
  transition: all 0.3s ease;
}

#app {
  display: flex;
  min-height: 100vh;
  position: relative;
  background: linear-gradient(135deg, #f0fff4 0%, #e8f5e8 30%, #f6ffed 70%, #f0fff4 100%);
}

/* 深墨绿色主题侧边栏 */
.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  width: 220px;
  background: linear-gradient(180deg, #2d5a2d 0%, #1e4a2e 50%, #2a5f42 100%);
  border-right: 3px solid #3d6b26;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 1000;
  box-shadow: 6px 0 24px rgba(0, 0, 0, 0.25);
  
  /* 统一侧边栏内所有 SVG 图标颜色 */
  svg {
    path {
      fill: #d4f1d4;
      stroke: #d4f1d4;
    }
  }

  &-collapsed {
    width: 72px;

    .sidebar-menu {
      padding: 8px 4px;

      .el-menu-item,
      .el-sub-menu__title {
        justify-content: center;

        .menu-item-content {
          justify-content: center;

          .menu-icon {
            margin: 0;
            width: 32px;
            height: 32px;
          }

          .menu-text {
            display: none;
          }

          .menu-indicator {
            display: none;
          }
        }
      }

      .el-sub-menu .el-menu {
        display: none;
      }
    }
  }

  &-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100vh;
    background: rgba(0, 0, 0, 0.5);
    z-index: 999;
    opacity: 0;
    visibility: hidden;
    transition: all 0.3s ease;

    &.show {
      opacity: 1;
      visibility: visible;
    }
  }
}
.sidebar-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 0;
}
/* 深墨绿色主题侧边栏头部 */
.sidebar-header {
  padding: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 2px solid #3d6b26;
  background: linear-gradient(135deg, #2a5f42 0%, #1e4a2e 50%, #2d5a2d 100%);

  .logo-container {
    display: flex;
    align-items: center;
    gap: 12px;
    flex: 1;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      transform: translateX(2px);
    }
  }
  .logo-icon {
    position: relative;
    width: 48px;
    height: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease;
    .logo {
      width: 40px;
      height: 40px;
      object-fit: contain;
      transition: all 0.3s ease;
    }
  }
  .logo-text {
    font-size: 16px;
    font-weight: 600;
    letter-spacing: -0.3px;
    color: #d4f1d4;
  }

  .sidebar-toggle {
    width: 26px;
    height: 26px;
    border-radius: var(--radius-md);
    background: rgba(76, 175, 80, 0.25);
    border: 1px solid #3d6b26;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s ease;
    color: #d4f1d4;

    &:hover {
      background: rgba(76, 175, 80, 0.45);
      color: #b8e6b8;
      transform: scale(1.05);
      box-shadow: var(--shadow-md);
    }

    i {
      font-size: 14px;
      transition: transform 0.3s ease;
    }
  }
}



/* 健康科普平台菜单样式 */
.sidebar-menu {
  border-right: none !important;
  flex: 1;
  overflow-y: auto;
  padding: 8px 12px;
  background: transparent !important;

  /* 隐藏滚动条但保持功能 */
  &::-webkit-scrollbar {
    width: 3px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(76, 175, 80, 0.3);
    border-radius: 2px;
    
    &:hover {
      background: rgba(76, 175, 80, 0.5);
    }
  }

  .el-menu-item,
  .el-sub-menu__title {
    height: 48px !important;
    line-height: 48px !important;
    padding: 0 !important;
    margin: 2px 0;
    border-radius: var(--radius-md) !important;
    font-size: 14px;
    color: #d4f1d4 !important;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
    position: relative;
    overflow: hidden;

    &:hover:not(.is-active) {
      background: linear-gradient(135deg,
        rgba(76, 175, 80, 0.2) 0%,
        rgba(102, 187, 106, 0.2) 50%,
        rgba(129, 199, 132, 0.2) 100%
      ) !important;
      color: #a5d6a7 !important;
      transform: translateX(3px);
      border-radius: var(--radius-md);
      box-shadow: 0 2px 8px rgba(76, 175, 80, 0.3);

      .menu-indicator {
        width: 3px;
        opacity: 0.8;
        background: linear-gradient(135deg, #66bb6a 0%, #81c784 100%);
      }

      .menu-item-content {
        .menu-icon {
          transform: scale(1.05);
          color: #a5d6a7 !important;
          
          svg {
            fill: #a5d6a7 !important;
            stroke: #a5d6a7 !important;
            
            path {
              fill: #a5d6a7 !important;
              stroke: #a5d6a7 !important;
            }
          }
        }

        .menu-text {
          color: #a5d6a7 !important;
          font-weight: 600;
        }
      }

      .el-icon {
        color: #a5d6a7 !important;
      }
    }

    &.is-active {
      background: linear-gradient(135deg,
        rgba(76, 175, 80, 0.35) 0%,
        rgba(102, 187, 106, 0.35) 50%,
        rgba(129, 199, 132, 0.35) 100%
      ) !important;
      color: #e8f5e9 !important;
      font-weight: 700 !important;
      border-radius: var(--radius-md) !important;
      box-shadow: 0 6px 16px rgba(76, 175, 80, 0.4) !important;
      transform: translateX(6px) !important;
      border: 2px solid rgba(76, 175, 80, 0.6) !important;

      .menu-indicator {
        width: 5px;
        opacity: 1;
        background: linear-gradient(135deg, #66bb6a 0%, #81c784 100%);
        box-shadow: 0 0 12px rgba(102, 187, 106, 0.8);
      }

      .menu-item-content {
        .menu-icon {
          background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
          color: #ffffff !important;
          box-shadow: 0 6px 12px rgba(76, 175, 80, 0.5);
          transform: scale(1.15);
          
          svg {
            fill: #ffffff !important;
            stroke: #ffffff !important;
            
            path {
              fill: #ffffff !important;
              stroke: #ffffff !important;
            }
          }
        }

        .menu-text {
          color: #e8f5e9 !important;
          text-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
          font-weight: 800 !important;
        }
      }

      .el-icon {
        color: #e8f5e9 !important;
        font-weight: 900 !important;
      }
    }
  }

  .menu-item-content {
    display: flex;
    align-items: center;
    width: 100%;
    position: relative;

    .menu-icon {
      font-size: 18px;
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #d4f1d4;
      transition: all 0.3s ease;
      flex-shrink: 0;
      
      svg {
        fill: #d4f1d4;
        stroke: #d4f1d4;
        
        path {
          fill: #d4f1d4;
          stroke: #d4f1d4;
        }
      }
    }

    .menu-text {
      flex: 1;
      font-weight: 500;
      transition: all 0.3s ease;
      margin-left: 8px;
      color: #d4f1d4;
    }

    .menu-indicator {
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 0;
      height: 20px;
      background: var(--primary-color);
      border-radius: 0 2px 2px 0;
      opacity: 0;
      transition: all 0.3s ease;
    }
  }

  /* 子菜单样式 */
  .el-sub-menu {
    .el-sub-menu__title {
      .menu-item-content {
        .menu-text::after {
          content: '';
          position: absolute;
          right: 20px;
          top: 50%;
          transform: translateY(-50%) rotate(0deg);
          width: 0;
          height: 0;
          border-left: 6px solid #d4f1d4;
          border-top: 4px solid transparent;
          border-bottom: 4px solid transparent;
          transition: transform 0.3s ease;
        }
      }
      
      &.is-opened {
        .menu-item-content .menu-text::after {
          border-left-color: #b8e6b8;
        }
      }

      &.is-opened {
        .menu-item-content .menu-text::after {
          transform: translateY(-50%) rotate(90deg);
        }
      }
    }
  }

  .el-menu {
    background: transparent !important;
  }
  
  /* 二级菜单背景色 */
  .el-sub-menu .el-menu {
    background: rgba(30, 74, 46, 0.5) !important;
    border-left: 2px solid rgba(76, 175, 80, 0.35);
    
    svg path {
      fill: #b8e6b8;
      stroke: #b8e6b8;
    }
  }

  .sub-menu-item {
    margin-left: 20px;
    height: 44px !important;
    line-height: 44px !important;
    color: #b8e6b8 !important;

    .sub-menu-content {
      display: flex;
      align-items: center;
      padding: 0 20px;

      .el-icon {
        font-size: 16px;
        margin-right: 12px;
        color: #b8e6b8;
        
        svg {
          fill: #b8e6b8;
          stroke: #b8e6b8;
          
          path {
            fill: #b8e6b8;
            stroke: #b8e6b8;
          }
        }
      }

      span {
        font-size: 13px;
        color: #b8e6b8;
      }
    }

    &:hover {
      background: rgba(76, 175, 80, 0.18) !important;
      .sub-menu-content {
        .el-icon, span {
          color: #d4f1d4;
        }
        
        .el-icon svg {
          fill: #d4f1d4 !important;
          stroke: #d4f1d4 !important;
          
          path {
            fill: #d4f1d4 !important;
            stroke: #d4f1d4 !important;
          }
        }
      }
    }

    &.is-active {
      background: rgba(76, 175, 80, 0.25) !important;
      .sub-menu-content {
        .el-icon, span {
          color: #e8f5e9 !important;
          font-weight: 600;
        }
        
        .el-icon svg {
          fill: #e8f5e9 !important;
          stroke: #e8f5e9 !important;
          
          path {
            fill: #e8f5e9 !important;
            stroke: #e8f5e9 !important;
          }
        }
      }
    }
  }
}

/* 精确适配的主内容区域 */
.main-content {
  flex: 1;
  margin-left: 220px;
  width: calc(100vw - 260px);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;

  &.sidebar-collapsed {
    margin-left: 72px;
    width: calc(100vw - 72px);
  }
}

/* 舒适绿色主题顶部导航 */
.header {
  height: 68px;
  background: linear-gradient(135deg, #f9fffe 0%, #f0fff4 100%);
  border-bottom: 2px solid #c8e6c9;
  display: flex;
  align-items: center;
  padding: 0 32px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.12);

  .header-left {
    display: flex;
    align-items: center;
    gap: 32px;
    flex: 1;

    .sidebar-toggle-mobile {
      width: 44px;
      height: 44px;
      border-radius: var(--radius-md);
      background: rgba(102, 126, 234, 0.1);
      display: none;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      color: var(--primary-color);
      transition: all 0.3s ease;

      &:hover {
        background: rgba(102, 126, 234, 0.2);
        transform: scale(1.05);
      }

      i {
        font-size: 18px;
      }
    }

    .header-title {
      h1 {
        font-size: 24px;
        font-weight: 700;
        color: var(--text-primary);
        margin: 0;
        letter-spacing: -0.5px;
      }

      .subtitle {
        font-size: 14px;
        color: var(--text-secondary);
        font-weight: 400;
        margin-top: 2px;
      }
    }
  }

  /* 优化的搜索栏样式 */
  .header-search {
    flex: 1;
    max-width: 420px;
    margin: 0 24px;

    .search-container {
      position: relative;

      .search-icon {
        position: absolute;
        left: 16px;
        top: 50%;
        transform: translateY(-50%);
        color: var(--text-secondary);
        font-size: 16px;
        z-index: 2;
      }

      .search-input {
        width: 100%;
        height: 44px;
        padding: 0 16px 0 48px;
        border: 2px solid var(--border-color);
        border-radius: var(--radius-lg);
        background: var(--bg-primary);
        color: var(--text-primary);
        font-size: 14px;
        font-weight: 500;
        transition: all 0.3s ease;
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);

        &::placeholder {
          color: var(--text-light);
          font-weight: 400;
        }

        &:focus {
          outline: none;
          border-color: var(--primary-color);
          background: var(--bg-primary);
          box-shadow: 0 0 0 3px rgba(56, 158, 13, 0.1), 0 4px 12px rgba(0, 0, 0, 0.1);
        }

        &:hover {
          border-color: var(--primary-light);
          box-shadow: 0 4px 8px rgba(0, 0, 0, 0.08);
        }
      }

      .search-results {
        position: absolute;
        top: 100%;
        left: 0;
        right: 0;
        background: var(--bg-primary);
        border-radius: var(--radius-lg);
        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
        border: 1px solid var(--border-light);
        margin-top: 8px;
        max-height: 320px;
        overflow-y: auto;
        z-index: 1000;

        .search-category {
          padding: 20px;

          h4 {
            font-size: 12px;
            font-weight: 700;
            color: var(--text-secondary);
            text-transform: uppercase;
            letter-spacing: 0.8px;
            margin-bottom: 16px;
            padding-bottom: 8px;
            border-bottom: 1px solid var(--border-light);
          }

          .search-item {
            display: flex;
            align-items: center;
            gap: 16px;
            padding: 14px 16px;
            border-radius: var(--radius-md);
            cursor: pointer;
            transition: all 0.3s ease;
            margin-bottom: 4px;

            &:hover {
              background: linear-gradient(135deg,
                rgba(56, 158, 13, 0.08) 0%,
                rgba(9, 109, 217, 0.08) 100%
              );
              transform: translateX(4px);
            }

            i {
              color: var(--primary-color);
              width: 20px;
              font-size: 16px;
            }

            span {
              color: var(--text-primary);
              font-size: 14px;
              font-weight: 500;
            }
          }
        }
      }
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;

    .quick-actions {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-right: 20px;
    }

    .header-action {
      position: relative;
      cursor: pointer;
      color: var(--text-secondary);
      font-size: 16px;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      width: 44px;
      height: 44px;
      border-radius: var(--radius-lg);
      display: flex;
      align-items: center;
      justify-content: center;
      background: var(--bg-primary);
      border: 2px solid var(--border-light);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

      &:hover {
        background: linear-gradient(135deg, var(--primary-color), var(--primary-light));
        color: white;
        transform: translateY(-2px) scale(1.05);
        box-shadow: 0 8px 20px rgba(56, 158, 13, 0.3);
        border-color: var(--primary-color);
      }

      &:active {
        transform: translateY(-1px) scale(1.02);
      }

      .badge {
        position: absolute;
        top: -6px;
        right: -6px;
        background: linear-gradient(135deg, var(--error-color), #ff8a80);
        color: white;
        font-size: 10px;
        min-width: 20px;
        height: 20px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: 600;
        padding: 0 6px;
        box-shadow: 0 2px 8px rgba(255, 107, 107, 0.3);
        animation: pulse 2s infinite;
      }
    }

    .notification-action {
      &.has-notifications {
        .badge {
          animation: bounce 1s infinite;
        }
      }
    }

    /* 更紧凑的通知下拉菜单 */
    .notification-dropdown {
      position: absolute;
      top: calc(100% + 18px);
      right: 0;
      width: 340px;
      background: #ffffff;
      border-radius: 14px;
      box-shadow:
        0 25px 50px rgba(76, 175, 80, 0.15),
        0 10px 30px rgba(0, 0, 0, 0.1),
        0 0 0 1px rgba(76, 175, 80, 0.1);
      z-index: 1000;
      overflow: hidden;
      border: 3px solid #c8e6c9;

      &::before {
        content: '';
        position: absolute;
        top: -10px;
        right: 18px;
        width: 20px;
        height: 20px;
        background: #ffffff;
        border: 3px solid #c8e6c9;
        border-bottom: none;
        border-right: none;
        transform: rotate(45deg);
        z-index: -1;
      }

      .dropdown-header {
        padding: 18px 20px 14px;
        border-bottom: 2px solid #e0f2e1;
        display: flex;
        align-items: center;
        justify-content: space-between;
        background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e8 100%);
        position: relative;

        h3 {
          font-size: 18px;
          font-weight: 800;
          color: #1f2937;
          margin: 0;
          display: flex;
          align-items: center;
          gap: 10px;

          &::before {
            content: '🔔';
            font-size: 20px;
            filter: drop-shadow(0 2px 4px rgba(56, 158, 13, 0.3));
          }
        }

        span {
          font-size: 13px;
          color: #ffffff;
          cursor: pointer;
          font-weight: 700;
          padding: 8px 16px;
          border-radius: 10px;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
          border: none;
          box-shadow: 0 4px 12px rgba(56, 158, 13, 0.3);

          &:hover {
            background: linear-gradient(135deg, #237804 0%, #389e0d 100%);
            transform: translateY(-2px);
            box-shadow: 0 8px 20px rgba(56, 158, 13, 0.4);
          }

          &:active {
            transform: translateY(-1px);
          }
        }
      }

      .dropdown-content {
        max-height: 400px;
        overflow-y: auto;

        /* 自定义滚动条 */
        &::-webkit-scrollbar {
          width: 6px;
        }

        &::-webkit-scrollbar-track {
          background: var(--bg-secondary);
        }

        &::-webkit-scrollbar-thumb {
          background: var(--border-color);
          border-radius: 3px;
        }

        .notification-item {
          padding: 14px 18px;
          display: flex;
          gap: 14px;
          border-bottom: 1px solid #f1f8e9;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          cursor: pointer;
          position: relative;
          background: #ffffff;

          &:hover {
            background: linear-gradient(135deg, #f6ffed 0%, #f0f9f4 100%);
            transform: translateX(8px);
            box-shadow: 0 4px 12px rgba(56, 158, 13, 0.1);

            .item-icon {
              transform: scale(1.15) rotate(5deg);
              box-shadow: 0 8px 20px rgba(56, 158, 13, 0.25);
            }
          }

          &.unread {
            background: linear-gradient(135deg, #f6ffed 0%, #e8f5e8 100%);
            border-left: 5px solid #389e0d;

            &::before {
              content: '';
              position: absolute;
              top: 50%;
              right: 24px;
              transform: translateY(-50%);
              width: 12px;
              height: 12px;
              background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
              border-radius: 50%;
              box-shadow:
                0 0 0 4px rgba(56, 158, 13, 0.2),
                0 2px 8px rgba(56, 158, 13, 0.3);
              animation: pulse 2s infinite;
            }

            .item-content p {
              font-weight: 700;
              color: #1f2937;
            }
          }

          &:last-child {
            border-bottom: none;
          }

          .item-icon {
            width: 40px;
            height: 40px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
            font-size: 18px;
            position: relative;
            transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);

            &.comment {
              background: linear-gradient(135deg, #1890ff 0%, #40a9ff 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(24, 144, 255, 0.3);
            }

            &.user {
              background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(82, 196, 26, 0.3);
            }

            &.report {
              background: linear-gradient(135deg, #fa8c16 0%, #ffa940 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(250, 140, 22, 0.3);
            }

            &.security {
              background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(255, 77, 79, 0.3);
            }

            &.system {
              background: linear-gradient(135deg, #722ed1 0%, #9254de 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(114, 46, 209, 0.3);
            }
          }

          .item-content {
            flex: 1;
            min-width: 0;

            p {
              font-size: 14px;
              color: #374151;
              margin-bottom: 8px;
              line-height: 1.5;
              overflow: hidden;
              text-overflow: ellipsis;
              display: -webkit-box;
              -webkit-line-clamp: 2;
              -webkit-box-orient: vertical;
              font-weight: 500;
            }

            .time {
              font-size: 12px;
              color: #6b7280;
              font-weight: 600;
              background: #f3f4f6;
              padding: 3px 10px;
              border-radius: 6px;
              display: inline-block;
            }
          }
        }
      }

      .dropdown-footer {
        padding: 14px 18px;
        border-top: 2px solid #e0f2e1;
        text-align: center;
        background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e8 100%);

        a {
          color: #ffffff;
          text-decoration: none;
          font-size: 14px;
          font-weight: 700;
          padding: 10px 24px;
          border-radius: 10px;
          display: inline-block;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
          box-shadow: 0 4px 12px rgba(56, 158, 13, 0.3);

          &:hover {
            background: linear-gradient(135deg, #237804 0%, #389e0d 100%);
            transform: translateY(-3px);
            box-shadow: 0 8px 20px rgba(56, 158, 13, 0.4);
          }

          &:active {
            transform: translateY(-1px);
          }
        }
      }
    }

    /* 用户信息样式 */
    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;
      cursor: pointer;
      position: relative;
      padding: 8px 16px;
      border-radius: var(--radius-lg);
      background: var(--bg-primary);
      border: 1px solid var(--border-color);
      transition: all 0.3s ease;

      &:hover {
        background: var(--bg-secondary);
        transform: translateY(-1px);
        box-shadow: var(--shadow-md);
        border-color: var(--primary-color);
      }

      .avatar {
        position: relative;
        width: 36px;
        height: 36px;
        border-radius: 50%;
        overflow: hidden;
        border: 2px solid var(--border-color);
        background: linear-gradient(135deg, var(--primary-color), var(--primary-light));

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        .status-dot {
          position: absolute;
          bottom: 0;
          right: 0;
          width: 10px;
          height: 10px;
          background: var(--success-color);
          border-radius: 50%;
          border: 2px solid white;
          box-shadow: 0 0 0 1px rgba(82, 196, 26, 0.3);
        }
      }

      .user-details {
        display: flex;
        flex-direction: column;
        min-width: 0;

        .user-name {
          font-weight: 600;
          color: var(--text-primary);
          font-size: 15px;
          margin-bottom: 2px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .user-role {
          font-size: 12px;
          color: var(--text-secondary);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
      }

      .dropdown-arrow {
        color: var(--text-secondary);
        font-size: 12px;
        transition: transform 0.3s ease;

        &.rotated {
          transform: rotate(180deg);
        }
      }

      /* 舒适绿色主题用户下拉菜单 */
      .user-dropdown {
        position: absolute;
        top: calc(100% + 18px);
        right: 0;
        width: 320px;
        background: #ffffff;
        border-radius: 16px;
        box-shadow:
          0 25px 50px rgba(76, 175, 80, 0.15),
          0 10px 30px rgba(0, 0, 0, 0.1),
          0 0 0 1px rgba(76, 175, 80, 0.1);
        z-index: 1000;
        overflow: hidden;
        border: 3px solid #c8e6c9;

        &::before {
          content: '';
          position: absolute;
          top: -10px;
          right: 20px;
          width: 20px;
          height: 20px;
          background: #ffffff;
          border: 3px solid #c8e6c9;
          border-bottom: none;
          border-right: none;
          transform: rotate(45deg);
          z-index: -1;
        }

        .user-profile {
          padding: 5px;
          display: flex;
          gap: 5px;
          border-bottom: 2px solid #e0f2e1;
          background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e8 100%);
          position: relative;

          &::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 4px;
            background: linear-gradient(90deg, #389e0d 0%, #52c41a 50%, #73d13d 100%);
          }

          .avatar-large {
            position: relative;
            width: 64px;
            height: 64px;
            border-radius: 50%;
            overflow: hidden;
            border: 3px solid #d4edda;
            background: linear-gradient(135deg, #389e0d, #52c41a);
            box-shadow: 0 8px 20px rgba(56, 158, 13, 0.3);

            img {
              width: 100%;
              height: 100%;
              object-fit: cover;
            }

            .status-indicator {
              position: absolute;
              bottom: 4px;
              right: 4px;
              background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
              color: white;
              font-size: 10px;
              padding: 3px 8px;
              border-radius: 10px;
              font-weight: 700;
              box-shadow: 0 2px 8px rgba(82, 196, 26, 0.4);
              border: 2px solid white;

              .status-text {
                font-size: 10px;
              }
            }
          }

          .user-info-dropdown {
            flex: 1;
            display: flex;
            flex-direction: column;
            justify-content: center;
            gap: 6px;

            h3 {
              font-size: 18px;
              font-weight: 800;
              color: #1f2937;
              margin: 0;
              background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
              -webkit-background-clip: text;
              -webkit-text-fill-color: transparent;
              background-clip: text;
            }

            .role {
              font-size: 13px;
              color: #ffffff;
              font-weight: 700;
              background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
              padding: 4px 12px;
              border-radius: 10px;
              display: inline-block;
              width: fit-content;
              box-shadow: 0 2px 8px rgba(56, 158, 13, 0.3);
            }

            .email {
              font-size: 12px;
              color: #6b7280;
              font-weight: 600;
              background: #f3f4f6;
              padding: 3px 10px;
              border-radius: 6px;
              display: inline-block;
              width: fit-content;
            }

            .last-login {
              font-size: 11px;
              color: #9ca3af;
              margin-top: 4px;
              font-weight: 500;
            }
          }
        }

        .dropdown-divider {
          height: 1px;
          background: var(--border-color);
          margin: 0;
        }

        .dropdown-section {
          padding: 16px 0;

          h4 {
            font-size: 12px;
            font-weight: 800;
            color: #6b7280;
            text-transform: uppercase;
            letter-spacing: 1px;
            margin: 0 20px 12px;
            position: relative;

            &::after {
              content: '';
              position: absolute;
              bottom: -6px;
              left: 0;
              width: 30px;
              height: 2px;
              background: linear-gradient(90deg, #389e0d 0%, #52c41a 100%);
              border-radius: 1px;
            }
          }
        }

        .dropdown-item {
          padding: 12px 20px;
          display: flex;
          align-items: center;
          gap: 16px;
          color: #374151;
          text-decoration: none;
          font-size: 14px;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          position: relative;
          margin: 0 6px;
          border-radius: 10px;

          &:hover {
            background: linear-gradient(135deg, #f6ffed 0%, #e8f5e8 100%);
            transform: translateX(8px);
            box-shadow: 0 4px 12px rgba(56, 158, 13, 0.15);

            i:first-child {
              color: #389e0d;
              transform: scale(1.2) rotate(10deg);
            }
          }

          i:first-child {
            width: 20px;
            height: 20px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #6b7280;
            font-size: 16px;
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
            background: #f3f4f6;
            border-radius: 6px;
          }

          span {
            flex: 1;
            font-weight: 600;
          }

          i:last-child {
            color: #9ca3af;
            font-size: 14px;
            opacity: 0;
            transform: translateX(-12px);
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          }

          &:hover i:last-child {
            opacity: 1;
            transform: translateX(0);
            color: #389e0d;
          }
        }

        .logout {
          color: #dc2626 !important;
          border-top: 2px solid #fee2e2;
          margin: 16px 8px 8px;
          background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);

          &:hover {
            background: linear-gradient(135deg, #fecaca 0%, #fca5a5 100%) !important;
            transform: translateX(8px);
            box-shadow: 0 4px 12px rgba(220, 38, 38, 0.2);

            i:first-child {
              color: #dc2626 !important;
              background: #fee2e2 !important;
              transform: scale(1.2) rotate(-10deg) !important;
            }
          }

          i:first-child {
            background: #fee2e2 !important;
            color: #dc2626 !important;
          }

          span {
            font-weight: 700 !important;
          }
        }
      }
    }
  }
}

/* 精美动画定义 */
@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 0 4px rgba(56, 158, 13, 0.2);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 0 0 8px rgba(56, 158, 13, 0.1);
  }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-4px);
  }
  60% {
    transform: translateY(-2px);
  }
}

@keyframes slideInRight {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@keyframes slideInLeft {
  from {
    transform: translateX(-100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@keyframes fadeInUp {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

/* Vue过渡动画 */
.logo-text-enter-active,
.logo-text-leave-active {
  transition: all 0.3s ease;
}

.logo-text-enter-from,
.logo-text-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.dropdown-enter-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.dropdown-leave-active {
  transition: all 0.2s ease-in;
}

.dropdown-enter-from {
  opacity: 0;
  transform: translateY(-10px) scale(0.95);
}

.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-5px) scale(0.98);
}

.page-enter-active {
  transition: opacity 0.2s ease-out;
}

.page-leave-active {
  transition: opacity 0.1s ease-in;
}

.page-enter-from {
  opacity: 0;
}

.page-leave-to {
  opacity: 0;
}

/* 舒适绿色主题内容区域 */
.content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  overflow-x: hidden;
  background: linear-gradient(135deg, #fafffe 0%, #f0fff4 100%);
  position: relative;
  width: 100%;
  box-sizing: border-box;

  &.loading {
    pointer-events: none;
  }

  /* 自定义滚动条 */
  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(82, 196, 26, 0.2);
    border-radius: 3px;

    &:hover {
      background: rgba(82, 196, 26, 0.3);
    }
  }
}

/* 页面加载指示器 */
.page-loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(2px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeIn 0.2s ease-out;
}

.loading-spinner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.spinner-ring {
  width: 40px;
  height: 40px;
  border: 3px solid #f3f3f3;
  border-top: 3px solid #16a34a;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.loading-text {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

/* 页脚样式 */
.footer {
  padding: 24px 32px;
  background: linear-gradient(135deg, #f9fffe 0%, #f0fff4 100%);
  border-top: 2px solid #c8e6c9;
  color: var(--text-secondary);
  font-size: 14px;
  box-shadow: 0 -4px 16px rgba(76, 175, 80, 0.12);

  .footer-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    max-width: 1200px;
    margin: 0 auto;

    .footer-left {
      flex: 1;
      text-align: left;
      font-weight: 500;
    }

    .footer-right {
      display: flex;
      gap: 32px;

      a {
        color: var(--text-secondary);
        text-decoration: none;
        font-weight: 500;
        padding: 8px 16px;
        border-radius: var(--radius-md);
        transition: all 0.3s ease;

        &:hover {
          color: var(--primary-color);
          background: rgba(102, 126, 234, 0.1);
          transform: translateY(-2px);
        }
      }
    }
  }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .header-search {
    max-width: 360px;
  }

  .notification-dropdown,
  .user-dropdown {
    width: 340px;
  }
}

@media (max-width: 1024px) {
  .sidebar {
    transform: translateX(-280px);
    box-shadow: 0 0 50px rgba(0, 0, 0, 0.3);

    &-collapsed {
      transform: translateX(0);
    }
  }

  .sidebar-overlay {
    opacity: 1;
    visibility: visible;
  }

  .main-content {
    margin-left: 0;
  }

  .header {
    .sidebar-toggle-mobile {
      display: flex;
    }

    .header-title h1 {
      font-size: 20px;
    }

    .header-search {
      max-width: 280px;
      margin: 0 16px;
    }
  }

  .notification-dropdown,
  .user-dropdown {
    right: -40px;
    width: 320px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 0 20px;
    height: 70px;

    .header-left {
      gap: 16px;

      .header-title {
        .subtitle {
          display: none;
        }
      }
    }

    .header-search {
      display: none;
    }

    .header-right {
      gap: 12px;

      .quick-actions {
        display: none;
      }
    }
  }

  .content {
    padding: 20px;
  }

  .footer {
    padding: 20px;

    .footer-content {
      flex-direction: column;
      gap: 16px;
      text-align: center;

      .footer-left,
      .footer-right {
        text-align: center;
      }

      .footer-right {
        gap: 20px;
      }
    }
  }

  .notification-dropdown,
  .user-dropdown {
    width: calc(100vw - 40px);
    right: -20px;
    left: 20px;
  }

  .user-card {
    margin: 16px;
    padding: 16px;
  }

  .sidebar-menu {
    padding: 0 12px;
  }
}

@media (max-width: 480px) {
  .header {
    padding: 0 16px;

    .header-title h1 {
      font-size: 18px;
    }
  }

  .content {
    padding: 16px;
  }

  .sidebar {
    width: 100%;
    transform: translateX(-100%);

    &-collapsed {
      transform: translateX(0);
    }
  }

  .notification-dropdown,
  .user-dropdown {
    width: calc(100vw - 32px);
    right: -16px;
    left: 16px;
  }
}

/* 弹窗基础样式 */
.modal-overlay {
  position: fixed !important;
  top: 0 !important;
  left: 0 !important;
  right: 0 !important;
  bottom: 0 !important;
  width: 100vw !important;
  height: 100vh !important;
  background: rgba(0, 0, 0, 0.6) !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  z-index: 2147483647 !important;
  backdrop-filter: blur(6px) !important;
  -webkit-backdrop-filter: blur(6px) !important;
  overflow: auto !important;
  padding: 20px !important;
  margin: 0 !important;
  isolation: isolate !important;
  contain: layout style paint !important;
  pointer-events: auto !important;
}

.modal-content {
  background: white !important;
  border-radius: 20px !important;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3) !important;
  max-width: 500px !important;
  width: 90% !important;
  max-height: 80vh !important;
  overflow: hidden !important;
  animation: modal-appear 0.3s ease !important;
  position: relative !important;
  z-index: 2147483647 !important;
  margin: auto !important;
  display: flex !important;
  flex-direction: column !important;
  isolation: isolate !important;
  contain: layout style paint !important;
  transform: translateZ(0) !important;
  pointer-events: auto !important;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 28px;
  border-bottom: 1px solid #e5e7eb;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
}

.modal-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.modal-header h3 i {
  color: #16a34a;
}

.close-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #f3f4f6;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: #ef4444;
  color: white;
  transform: scale(1.1);
}

.modal-body {
  padding: 28px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  flex: 1;
  overflow-y: auto;
}

.modal-footer {
  padding: 20px 28px 28px 28px;
  display: flex;
  gap: 16px;
  justify-content: flex-end;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-top: 1px solid #e2e8f0;
}

.btn {
  padding: 12px 24px;
  border: 2px solid transparent;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  min-width: 120px;
  justify-content: center;
}

.btn.btn-primary {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  color: white;
  border-color: #16a34a;
}

.btn.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.4);
}

.btn.btn-secondary {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #374151;
  border-color: #d1d5db;
}

.btn.btn-secondary:hover {
  background: linear-gradient(135deg, #e5e7eb 0%, #d1d5db 100%);
  transform: translateY(-2px) scale(1.02);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none !important;
}

@keyframes modal-appear {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

/* 联系我们弹窗样式 */
.contact-modal-overlay {
  z-index: 2147483647 !important;
}

.contact-modal {
  z-index: 2147483647 !important;
  max-width: 500px;
}

.contact-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.contact-info {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.contact-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-radius: 12px;
  border: 1px solid #bbf7d0;
}

.contact-item i {
  font-size: 24px;
  color: #16a34a;
  margin-top: 4px;
}

.contact-details h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.contact-email {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #16a34a;
  word-break: break-all;
}

.contact-tips {
  padding: 16px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-radius: 12px;
  border-left: 4px solid #f59e0b;
}

.contact-tips p {
  margin: 0;
  color: #92400e;
  font-size: 14px;
  line-height: 1.6;
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.contact-tips i {
  color: #f59e0b;
  font-size: 16px;
  margin-top: 2px;
}

/* 暗色主题响应式调整 */
.dark-mode {
  .sidebar {
    background: linear-gradient(180deg,
      rgba(26, 32, 44, 0.95) 0%,
      rgba(45, 55, 72, 0.9) 100%
    );
  }

  .header {
    background: rgba(26, 32, 44, 0.95);
  }

  .footer {
    background: rgba(26, 32, 44, 0.95);
  }
}


</style>