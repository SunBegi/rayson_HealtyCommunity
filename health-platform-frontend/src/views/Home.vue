<template>
  <div class="home-container" >
    <!-- 动态粒子背景 -->
    <div class="home-particle-bg" ref="particleContainer"></div>
    <!-- 英雄区域 -->
    <section class="home-hero-section" >

      <div class="home-hero-bg">

        <img src="@/assets/picture/home/background.png" alt="健康生活背景图" class="home-bg-image">
        <div class="home-bg-overlay"></div>
        <!-- 背景动态效果元素 -->
        <div class="home-bg-shapes"></div>

      </div>

      <div class="home-hero-content container">
        <div class="home-hero-text" ref="heroText">
          <h1 class="home-hero-title">
            智慧健康社区<br>
            <span class="home-accent-text">Smart Health Community</span>
          </h1>
          <p class="home-hero-subtitle">
            探索专业健康知识，开启个性化健康生活方式<br>
            <span class="home-subtitle-en">Explore Professional Health Knowledge, Start Your Personalized Health Journey</span>
          </p>
          <div class="home-hero-cta">
            <button class="home-btn-primary btn-tap ripple-wrap" @click="goToLogin">立即体验</button>
            <button class="home-btn-secondary btn-tap ripple-wrap" @click="scrollToFeatures">了解更多</button>
          </div>
        </div>
      </div>

      <!-- 向下滚动指示器 -->
      <div class="home-scroll-indicator btn-tap" @click="scrollToFeatures" role="button" tabindex="0">
        <i class="el-icon-arrow-down"></i>
      </div>
    </section>

    <!-- 功能板块 -->
    <section class="home-features-section" ref="featuresSection">
      <div class="home-section-wrapper">
        <div class="home-section-header">
          <h2 class="home-section-title mobile-title-lg">我们的服务</h2>
          <p class="home-section-subtitle mobile-body">探索全方位的健康管理服务</p>
        </div>

        <div class="home-features-grid home-features-bento">
          <!-- 健康科普 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="1">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <img src="@/assets/picture/icon/健康科普.png" style="width: 70px" />
              </div>
              <h3 class="home-feature-title">健康科普</h3>
              <p class="home-feature-description">获取专业健康知识，守护您的健康生活</p>
              <button class="home-btn-feature btn-tap ripple-wrap" @click="goToHealthKnowledge">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 社区动态 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="2">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <img src="@/assets/picture/icon/社区动态-copy.png" style="width: 70px" />
              </div>
              <h3 class="home-feature-title">社区动态</h3>
              <p class="home-feature-description">参与健康话题讨论，分享健康生活点滴</p>
              <button class="home-btn-feature btn-tap ripple-wrap" @click="goToCommunity">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 在线问答 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="3">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <img src="@/assets/picture/icon/在线问答.png" style="width: 70px" />
              </div>
              <h3 class="home-feature-title">在线问答</h3>
              <p class="home-feature-description">专家在线答疑，解决您的健康疑惑</p>
              <button class="home-btn-feature btn-tap ripple-wrap" @click="goToHealthChat">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 膳食计划 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="4">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <img src="@/assets/picture/icon/膳食.png" style="width: 70px" />
              </div>
              <h3 class="home-feature-title">膳食计划</h3>
              <p class="home-feature-description">定制专属膳食计划，享受健康饮食</p>
              <button class="home-btn-feature btn-tap ripple-wrap" @click="goToMealPlanner">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 健康数据管理 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="6">
            <div class="home-card-inner">
              <div class="home-feature-icon">
               
                <svg style="width: 70px" t="1761736704534" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="10033" width="256" height="256"><path d="M0 0h1024v1024H0z" fill="#FFFFFF" fill-opacity="0" p-id="10034"></path><path d="M512 512m-455.111111 0a455.111111 455.111111 0 1 0 910.222222 0 455.111111 455.111111 0 1 0-910.222222 0Z" fill="#0AC9AA" p-id="10035"></path><path d="M369.777778 483.555556m28.444444 0l227.555556 0q28.444444 0 28.444444 28.444444l0 0q0 28.444444-28.444444 28.444444l-227.555556 0q-28.444444 0-28.444444-28.444444l0 0q0-28.444444 28.444444-28.444444Z" fill="#FFFFFF" p-id="10036"></path><path d="M540.444444 369.777778m0 28.444444l0 227.555556q0 28.444444-28.444444 28.444444l0 0q-28.444444 0-28.444444-28.444444l0-227.555556q0-28.444444 28.444444-28.444444l0 0q28.444444 0 28.444444 28.444444Z" fill="#FFFFFF" p-id="10037"></path><path d="M227.555556 256m28.444444 0l56.888889 0q28.444444 0 28.444444 28.444444l0 0q0 28.444444-28.444444 28.444445l-56.888889 0q-28.444444 0-28.444444-28.444445l0 0q0-28.444444 28.444444-28.444444Z" fill="#FFFFFF" p-id="10038"></path><path d="M682.666667 711.111111m28.444444 0l56.888889 0q28.444444 0 28.444444 28.444445l0 0q0 28.444444-28.444444 28.444444l-56.888889 0q-28.444444 0-28.444444-28.444444l0 0q0-28.444444 28.444444-28.444445Z" fill="#FFFFFF" p-id="10039"></path><path d="M227.555556 256m28.444444 0l0 0q28.444444 0 28.444444 28.444444l0 56.888889q0 28.444444-28.444444 28.444445l0 0q-28.444444 0-28.444444-28.444445l0-56.888889q0-28.444444 28.444444-28.444444Z" fill="#FFFFFF" p-id="10040"></path><path d="M739.555556 654.222222m28.444444 0l0 0q28.444444 0 28.444444 28.444445l0 56.888889q0 28.444444-28.444444 28.444444l0 0q-28.444444 0-28.444444-28.444444l0-56.888889q0-28.444444 28.444444-28.444445Z" fill="#FFFFFF" p-id="10041"></path></svg>
              </div>
              <h3 class="home-feature-title">健康数据管理</h3>
              <p class="home-feature-description">全方位记录和管理您的健康数据</p>
              <button class="home-btn-feature btn-tap ripple-wrap" @click="ToHealthManagement" >
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 营养分析 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="6">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <img src="@/assets/picture/icon/营养早餐.png" style="width: 70px" />
              </div>
              <h3 class="home-feature-title">营养分析</h3>
              <p class="home-feature-description">多维健康评估，精准掌握身体状态</p>
              <button class="home-btn-feature btn-tap ripple-wrap" @click="goFoodAnalyzer">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 健康地图 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="5">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <svg style="width: 70px" t="1768550000000" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="1234" width="256" height="256">
                  <path d="M512 85.333333c-164.949333 0-298.666667 133.717333-298.666667 298.666667 0 224 298.666667 554.666667 298.666667 554.666667s298.666667-330.666667 298.666667-554.666667c0-164.949333-133.717333-298.666667-298.666667-298.666667z m0 448a149.333333 149.333333 0 1 1 0-298.666666 149.333333 149.333333 0 0 1 0 298.666666z" fill="#00a876" p-id="1235"></path>
                  <path d="M512 277.333333m-85.333333 0a85.333333 85.333333 0 1 0 170.666666 0 85.333333 85.333333 0 1 0-170.666666 0Z" fill="#FFFFFF" p-id="1236"></path>
                </svg>
              </div>
              <h3 class="home-feature-title">健康地图</h3>
              <p class="home-feature-description">智能定位周边医疗资源，规划健康出行路线</p>
              <button class="home-btn-feature btn-tap ripple-wrap" @click="goToMap">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 健康测试 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="6">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <img src="@/assets/picture/icon/健康测试.png" style="width: 70px" />
              </div>
              <h3 class="home-feature-title">健康测试</h3>
              <p class="home-feature-description">多维健康评估，精准掌握身体状态</p>
              <button class="home-btn-feature btn-tap ripple-wrap" @click="goToHealthTest">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>



        </div>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="home-footer">
      <div class="home-footer-wave"></div>
      <div class="home-footer-container">
        <div class="home-footer-content">
          <!-- Logo和品牌信息 -->
          <div class="home-footer-brand">
            <div class="home-footer-logo-wrapper">
              <img src="@/assets/picture/logo/logo.png" alt="健康生活智慧社区" class="home-footer-logo-img">
            </div>
            <h3 class="home-footer-brand-title">智慧健康社区 <span class="footer-title-en">Smart Health Community</span></h3>
            <p class="home-footer-slogan">探索专业健康知识，开启个性化健康生活方式<br><span class="footer-slogan-en">Explore Professional Health Knowledge, Start Your Personalized Health Journey</span></p>
          </div>

          <!-- 快速链接 -->
          <div class="home-footer-links">
            <div class="home-footer-col">
              <h4 class="home-footer-title">
                <span class="home-footer-title-icon"><svg t="1768383720364" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="13277" width="28" height="28"><path d="M925.15 132.6l-345.87 780a25.9 25.9 0 0 1-23.69 15.4c-1.25 0-2.34-0.16-3.58-0.16a25.8 25.8 0 0 1-22.13-22.13l-50.51-361L119 494.06a25.8 25.8 0 0 1-22.13-22.13A26.26 26.26 0 0 1 112 444.5L890.85 98.16a26.1 26.1 0 0 1 34.29 34.45z" fill="#0099DD" p-id="13278"></path></svg></span>
                快速导航
              </h4>
              <ul>
                <li><router-link to="/healthKnowledge">健康科普</router-link></li>
                <li><router-link to="/community">社区动态</router-link></li>
                <li><router-link to="/mealPlanner">膳食计划</router-link></li>
                <li><router-link to="/foodAnalyzer">营养分析</router-link></li>
              </ul>
            </div>

            <div class="home-footer-col">
              <h4 class="home-footer-title">
                <span class="home-footer-title-icon"><svg t="1768383785078" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="16111" width="28" height="28"><path d="M0 0m327.68 0l0 0q327.68 0 327.68 327.68l0 0q0 327.68-327.68 327.68l0 0q-327.68 0-327.68-327.68l0 0q0-327.68 327.68-327.68Z" fill="#01e652" p-id="16112"></path><path d="M122.88 573.44C122.88 324.608 324.608 122.88 573.44 122.88s450.56 201.728 450.56 450.56-201.728 450.56-450.56 450.56S122.88 822.272 122.88 573.44z" fill="#0461ee" fill-opacity=".25" p-id="16113"></path><path d="M677.31456 721.63328c-87.20384 71.2704-60.8256-53.82144-56.81152-71.31136 3.97312-17.53088 60.70272-125.1328 19.16928-143.19616-41.65632-18.14528-169.82016 71.31136-169.82016 71.31136s-21.0944 14.37696-19.16928 18.14528c13.9264 23.1424 75.32544-18.14528 75.32544-18.14528s21.0944-16.22016 19.16928 0a1307.8528 1307.8528 0 0 0-37.6832 214.46656c9.25696 47.55456 88.55552 27.56608 150.65088-35.6352 62.09536-63.0784 19.16928-35.6352 19.16928-35.6352zM626.688 452.68992a67.21536 67.21536 0 0 0 58.90048-28.2624c12.86144-18.71872 14.336-42.47552 3.60448-62.464a66.3552 66.3552 0 0 0-55.37792-34.2016 67.21536 67.21536 0 0 0-58.85952 28.2624 59.76064 59.76064 0 0 0-3.60448 62.50496c10.69056 19.90656 31.82592 32.9728 55.37792 34.16064z" fill="#FFFFFF" p-id="16114"></path></svg></span>
                关于我们
              </h4>
              <ul>
                <li><router-link to="/about">团队介绍</router-link></li>
                <li><router-link to="/feedback">用户反馈</router-link></li>
                <li><a href="javascript:void(0)" @click.prevent="ElMessage.info('加入我们功能即将上线')">加入我们</a></li>
                <li><a href="javascript:void(0)" @click.prevent="ElMessage.info('联系方式：400-123-4567')">联系方式</a></li>
              </ul>
            </div>

            <div class="home-footer-col">
              <h4 class="home-footer-title">
                <span class="home-footer-title-icon"><svg t="1768383922975" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="21625" width="28" height="28"><path d="M853.64224 76.7488H155.25888c-49.03424 0-88.75008 40.14592-88.75008 89.18528l-0.41472 766.18752c-0.00512 13.45024 16.256 20.18816 25.76384 10.68032l148.16256-148.16256a15.09376 15.09376 0 0 1 10.6752-4.41856h602.94656c57.34912 0 104.26368-46.9248 104.26368-104.2688V181.02784c0-57.35424-46.91456-104.27904-104.26368-104.27904z m-299.33056 544.1792a15.09376 15.09376 0 0 1-15.08864 15.08864H472.73472a15.09376 15.09376 0 0 1-15.09376-15.08864v-60.5696a15.09376 15.09376 0 0 1 15.09376-15.08864h66.4832a15.09376 15.09376 0 0 1 15.08864 15.08864v60.5696h0.00512z m39.45984-199.94112c-35.16928 24.76032-51.65056 48.84992-49.39776 72.30464 0.05632 0.4608 0.08704 0.9216 0.08704 1.3824a15.08864 15.08864 0 0 1-15.09376 15.08864h-48.73216a15.08352 15.08352 0 0 1-15.08864-15.08864v-6.60992c-1.32608-40.61184 15.6672-72.77056 50.92352-96.41984 0.24064-0.16384 0.49152-0.33792 0.72704-0.51712 32.6144-24.86784 48.2816-48.45056 46.99136-70.74816-2.62144-27.33056-18.0992-42.40896-46.4384-45.29152a16.45568 16.45568 0 0 0-1.81248-0.08192c-31.42144 0.3584-52.42368 19.4816-62.98112 57.3696a15.13472 15.13472 0 0 1-17.4592 10.85952L374.1696 331.23328a15.11424 15.11424 0 0 1-11.70944-18.61632c20.54144-80.15872 76.60032-118.99392 168.17152-116.5312 81.30048 5.25312 126.0032 41.89696 134.08256 109.88544 0.0512 0.38912 0.08192 0.78848 0.10752 1.1776 2.3808 44.47744-21.2992 82.41152-71.05024 113.83808z" fill="#31bb6d" p-id="21626"></path></svg></span>
                帮助中心
              </h4>
              <ul>
                <li><a href="javascript:void(0)" @click.prevent="ElMessage.info('常见问题功能即将上线')">常见问题</a></li>
                <li><a href="javascript:void(0)" @click.prevent="ElMessage.info('使用指南功能即将上线')">使用指南</a></li>
                <li><a href="javascript:void(0)" @click.prevent="ElMessage.info('隐私政策功能即将上线')">隐私政策</a></li>
                <li><a href="javascript:void(0)" @click.prevent="ElMessage.info('用户协议功能即将上线')">用户协议</a></li>
              </ul>
            </div>

            <div class="home-footer-col">
              <h4 class="home-footer-title">
                <span class="home-footer-title-icon"><svg t="1768383965382" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="25348" width="28" height="28"><path d="M512 0C230.4 0 0 230.4 0 512c0 102.4 30.72 194.56 81.92 276.48 0 0 76.8 102.4 40.96 168.96C97.28 998.4 25.6 1024 25.6 1024H512c281.6 0 512-230.4 512-512S793.6 0 512 0z m266.24 824.32c-51.2 51.2-230.4 5.12-404.48-174.08-179.2-179.2-225.28-358.4-174.08-404.48 40.96-40.96 92.16-112.64 163.84-20.48 76.8 92.16 40.96 117.76-5.12 163.84-30.72 30.72 35.84 107.52 102.4 174.08 66.56 66.56 143.36 128 174.08 97.28 40.96-40.96 66.56-81.92 163.84-5.12 92.16 76.8 25.6 128-20.48 168.96z" fill="#17e225" p-id="25349"></path></svg></span>
                联系我们
              </h4>
              <div class="home-footer-contact-info">
                <div class="home-contact-item">
                  <i class="el-icon-message"></i>
                  <span>邮箱：rayson_sun@foxmail.com</span>
                </div>
                <div class="home-contact-item">
                  <i class="el-icon-location"></i>
                  <span>地址：广东省广州市天河区天河路123号健康大厦18层</span>
                </div>
                <div class="home-contact-item">
                  <i class="el-icon-location"></i>
                  <span>工信备案号查询链接：<a
                      href="https://beian.miit.gov.cn"
                      target="_blank"
                      rel="noopener noreferrer"
                      class="home-icp-link"
                  >
                https://beian.miit.gov.cn
              </a></span>

                </div>

              </div>
            </div>
          </div>
        </div>

      </div>
    </footer>

  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { debounce } from 'lodash-es';
import Header from "@/components/Header.vue";
import FooterBottom from "@/components/FooterBottom.vue";
import { openLoginDialog } from '@/utils/authDialog';

// 获取路由实例
const router = useRouter();
const particleContainer = ref(null);
const heroText = ref(null);
const featuresSection = ref(null);

// 显示状态
const showFeatures = ref(false);

// 导航方法
const goToHealthKnowledge = () => router.push('/healthKnowledge');
const goToCommunity = () => router.push('/community');
const goToHealthChat = () => router.push('/healthChat');
const goToMealPlanner = () => router.push('/mealPlanner');
const goToMap = () => {
  const isAuthenticated = !!sessionStorage.getItem('token');
  if (!isAuthenticated) {
    ElMessage.warning('请先登录后再使用此功能');
  } else {
    router.push('/map');
  }
};
const goToHealthTest = () => {
  ElMessage.info('健康测试功能即将上线，敬请期待！');
};
const goFoodAnalyzer = () => router.push('/foodAnalyzer');
const goToLogin = () => {
  const isAuthenticated = !!sessionStorage.getItem('token');

  if (isAuthenticated) {
    // 用户已登录，直接跳转到健康科普页面
    router.push('/healthKnowledge');
  } else {
    // 用户未登录，打开登录注册对话框
    openLoginDialog({ tab: 'login' });
  }
};
// 滚动到功能区
const scrollToFeatures = () => {
  featuresSection.value.scrollIntoView({ behavior: 'smooth' });
};

const ToHealthManagement = () =>{
  const isAuthenticated = !!sessionStorage.getItem('token');
  if (!isAuthenticated) {
    ElMessage.warning('请先登录后再使用此功能');

  }else {
    router.push('/health-management');
  }

}
// 控制Header显示状态
const controlHeaderVisibility = (scrollY) => {
  const header = document.querySelector('.app-header');
  if (header) {
    // 当滚动超过100px时显示Header，否则完全隐藏
    if (scrollY > 100) {
      header.classList.remove('home-header-hidden');
      header.style.display = '';
      header.style.visibility = '';
    } else {
      header.classList.add('home-header-hidden');
      header.style.display = 'none';
      header.style.visibility = 'hidden';
    }
  }
};

// 监听滚动事件
const handleScroll = debounce(() => {
  const scrollY = window.scrollY;

  // 控制Header显示
  controlHeaderVisibility(scrollY);

  // 英雄区文字动画
  if (heroText.value && scrollY < 300) {
    const opacity = 1 - (scrollY / 300);
    heroText.value.style.opacity = opacity;
    heroText.value.style.transform = `translateY(${scrollY * 0.3}px)`;
  }

  // 功能区动画
  if (featuresSection.value) {
    const rect = featuresSection.value.getBoundingClientRect();
    if (rect.top < window.innerHeight - 100) {
      showFeatures.value = true;
      animateFeatures();
    }
  }
}, 10);

// 功能卡片动画 - 减慢加载速度
const animateFeatures = () => {
  const cards = document.querySelectorAll('.home-feature-card');
  cards.forEach((card, index) => {
    const delay = index * 300; // 增加延迟时间，减慢加载速度
    setTimeout(() => {
      card.classList.add('animate-in');
    }, delay);
  });
};

// 动态粒子背景
onMounted(() => {
  window.addEventListener('scroll', handleScroll);

  if (particleContainer.value) {
    createParticles(particleContainer.value, 100);
  }

  // 初始完全隐藏Header，确保不占位
  const header = document.querySelector('.app-header');
  if (header) {
    header.classList.add('home-header-hidden');
    header.style.display = 'none';
    header.style.visibility = 'hidden';
    header.style.position = 'absolute';
    header.style.top = '-9999px'; // 移出视口
    header.style.height = '0';
    header.style.overflow = 'hidden';
  }

  // 确保main-content没有padding-top和margin
  const mainContent = document.querySelector('.main-content');
  if (mainContent && mainContent.classList.contains('home-page')) {
    mainContent.style.paddingTop = '0';
    mainContent.style.marginTop = '0';
    mainContent.style.padding = '0';
  }

  // 确保body和html没有额外的margin/padding影响
  document.body.style.marginTop = '0';
  document.documentElement.style.marginTop = '0';

  // 初始触发一次滚动事件
  handleScroll();
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);

  // 清除粒子动画
  const particles = document.querySelectorAll('.particle');
  particles.forEach(particle => particle.remove());

  // 恢复Header显示
  const header = document.querySelector('.app-header');
  if (header) {
    header.classList.remove('home-header-hidden');
    header.style.display = '';
    header.style.visibility = '';
    header.style.position = '';
    header.style.top = '';
    header.style.height = '';
    header.style.overflow = '';
  }

  // 恢复main-content样式
  const mainContent = document.querySelector('.main-content');
  if (mainContent) {
    mainContent.style.paddingTop = '';
    mainContent.style.marginTop = '';
    mainContent.style.padding = '';
  }
});

// 使用JavaScript动态创建粒子并设置随机属性
const createParticles = (container, count) => {
  for (let i = 0; i < count; i++) {
    const particle = document.createElement('div');

    // 随机大小
    const size = Math.random() * 8 + 2;

    // 随机透明度
    const opacity = Math.random() * 0.5 + 0.1;

    // 随机持续时间
    const duration = Math.random() * 30 + 20;

    // 随机延迟
    const delay = Math.random() * 10;

    // 随机位置
    const top = Math.random() * 100;
    const left = Math.random() * 100;

    // 随机位移和旋转
    const x = Math.random() > 0.5 ? Math.random() * 30 + 10 : -(Math.random() * 30 + 10);
    const y = Math.random() > 0.5 ? Math.random() * 30 + 10 : -(Math.random() * 30 + 10);
    const rotate = Math.random() > 0.5 ? Math.random() * 10 + 5 : -(Math.random() * 10 + 5);

    particle.classList.add('particle');
    particle.style.width = `${size}px`;
    particle.style.height = `${size}px`;
    particle.style.backgroundColor = `rgba(255, 255, 255, ${opacity})`;
    particle.style.borderRadius = '50%';
    particle.style.position = 'absolute';
    particle.style.top = `${top}%`;
    particle.style.left = `${left}%`;
    // 使用JavaScript设置transform
    particle.style.transform = `translate(0, 0) rotate(0deg)`;
    // 使用JavaScript设置动画
    particle.style.animation = `home-float ${duration}s ease-in-out ${delay}s infinite`;
    particle.style.zIndex = '1';
    // 设置自定义属性，用于动画
    particle.dataset.x = x;
    particle.dataset.y = y;
    particle.dataset.rotate = rotate;
    container.appendChild(particle);
  }
};

</script>

<style lang="css" scoped>
/* 基础容器 - 填满左右上边框 */
.home-container {
  position: relative;
  overflow-x: hidden;
  width: 100vw;
  max-width: 100vw;
  margin: 0;
  padding: 0;
  /* 突破父容器限制，从页面最顶部和左右边缘开始 */
  left: 50%;
  right: 50%;
  margin-left: -50vw;
  margin-right: -50vw;
  /* 从页面最顶部开始，完全抵消所有可能的间距 */
  margin-top: 0;
  top: 0;
  /* 确保没有额外的间距 */
  border: 0;
  outline: 0;
}

/* 动态粒子背景 */
.home-particle-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

.particle {
  --random-x: 0px;
  --random-y: 0px;
  --random-rotate: 0deg;
  position: absolute;
  border-radius: 50%;
  animation: home-float 10s infinite alternate ease-in-out;
}

@keyframes home-float {
  0% {
    transform: translate(0, 0) rotate(0deg);
  }
  100% {
    transform: translate(calc(var(--random-x) + 5px), calc(var(--random-y) - 3px)) rotate(calc(var(--random-rotate) + 5deg));
  }
}

/* 英雄区域样式 - 紧贴最外层容器 */
.home-hero-section {
  position: relative;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  z-index: 101; /* 高于导航栏，覆盖导航栏 */
  margin: 0;
  padding: 0;
  width: 100%;
  /* 紧贴最外层容器，完全填满，从容器最顶部开始 */
  top: 0;
}

.home-hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100vh;
  z-index: 1; /* 背景层级 */
  overflow: hidden;
  /* 紧贴容器，填满左右上边框 */
  margin: 0;
  padding: 0;
}

.home-bg-image {
  width: 100%;
  height: 100vh;
  min-width: 100%;
  max-width: 100%;
  object-fit: cover;
  object-position: center;
  filter: brightness(0.5) contrast(1.2);
  animation: bgZoom 20s infinite alternate ease-in-out;
  /* 紧贴容器，填满整个容器，包括左右上边框，从最顶部开始 */
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  margin: 0;
  padding: 0;
  /* 边缘虚化效果 - 左右上三边虚化 */
  mask-image: 
    radial-gradient(ellipse 120% 120% at 50% 50%, 
      rgba(0,0,0,1) 0%, 
      rgba(0,0,0,1) 75%, 
      rgba(0,0,0,0.95) 80%,
      rgba(0,0,0,0.85) 85%,
      rgba(0,0,0,0.7) 90%,
      rgba(0,0,0,0.5) 95%,
      rgba(0,0,0,0.3) 100%
    );

}

.home-bg-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
  /* 边缘虚化遮罩 - 左右上三边虚化效果 */
  background: 
    radial-gradient(ellipse 130% 130% at 50% 50%, 
      rgba(0,0,0,0) 0%, 
      rgba(0,0,0,0) 70%, 
      rgba(0,0,0,0.05) 75%,
      rgba(0,0,0,0.1) 80%,
      rgba(0,0,0,0.15) 85%,
      rgba(0,0,0,0.2) 90%,
      rgba(0,0,0,0.25) 95%,
      rgba(0,0,0,0.3) 100%
    );
  z-index: 1;
  pointer-events: none;
  margin: 0;
  padding: 0;
}

.home-bg-shapes {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.home-bg-shapes::before {
  content: '';
  position: absolute;
  bottom: -100px;
  left: -50px;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: rgba(76, 175, 80, 0.1);
  animation: floatShape 20s infinite alternate ease-in-out;
}

.home-bg-shapes::after {
  content: '';
  position: absolute;
  top: 100px;
  right: -100px;
  width: 300px;
  height: 300px;
  border-radius: 50%;
  background: rgba(139, 195, 74, 0.1);
  animation: floatShape 25s infinite alternate ease-in-out;
}

.home-hero-content {
  position: relative;
  z-index: 102; /* 确保内容在背景之上 */
  text-align: center;
  max-width: 800px;
  padding: 0 20px;
}

.home-hero-text {
  opacity: 0;
  transform: translateY(50px);
  transition: opacity 1s ease-out, transform 1s ease-out;
}

.home-hero-text.show {
  opacity: 1;
  transform: translateY(0);
}

.home-hero-title {
  font-size: clamp(1.5rem, 4vw, 5rem);
  font-weight: 700;
  margin-bottom: 2rem;
  color: white;
  line-height: 1.2;
}

.home-accent-text {
  color: #4CAF50;
}

.home-hero-subtitle {
  font-size: clamp(1.2rem, 3vw, 1.8rem);
  margin-bottom: 3rem;
  color: rgba(255, 255, 255, 0.9);
  line-height: 1.6;

  .home-subtitle-en {
    display: block;
    font-size: clamp(0.9rem, 2vw, 1.2rem);
    margin-top: 0.5rem;
    opacity: 0.85;
    font-weight: 400;
  }
}

.home-hero-cta {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.home-btn-primary {
  background: linear-gradient(90deg, #4CAF50, #8BC34A);
  color: white;
  font-size: 1.2rem;
  padding: 1rem 2.5rem;
  border-radius: 50px;
  border: none;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(76, 175, 80, 0.4);
  transition: all 0.3s ease, transform 0.15s ease;
}

.home-btn-primary:active {
  transform: scale(0.95);
}

.home-btn-primary:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 30px rgba(76, 175, 80, 0.6);
}

.home-btn-secondary {
  background: rgba(255, 255, 255, 0.1);
  color: white;
  font-size: 1.2rem;
  padding: 1rem 2.5rem;
  border-radius: 50px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  cursor: pointer;
  backdrop-filter: blur(5px);
  transition: all 0.3s ease, transform 0.15s ease;
}

.home-btn-secondary:active {
  transform: scale(0.95);
}

.home-btn-secondary:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-3px);
}

.home-scroll-indicator {
  position: absolute;
  bottom: 50px;
  left: 50%;
  transform: translateX(-50%);
  color: white;
  font-size: 2rem;
  animation: bounce 2s infinite;
  cursor: pointer;
  z-index: 102; /* 确保在背景之上 */
}

@keyframes bgZoom {
  0% { transform: scale(1); }
  100% { transform: scale(1.1); }
}

@keyframes floatShape {
  0% { transform: translate(0, 0); }
  100% { transform: translate(20px, -30px); }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% { transform: translateY(0) translateX(-50%); }
  40% { transform: translateY(-20px) translateX(-50%); }
  60% { transform: translateY(-10px) translateX(-50%); }
}

/* 通用部分样式 */
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-header {
  text-align: center;
  margin-bottom: 4rem;
}

.section-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #333;
  margin-bottom: 1rem;
}

.section-title::after {
  content: '';
  display: block;
  width: 80px;
  height: 4px;
  background: #4CAF50;
  margin: 0.5rem auto 0;
  border-radius: 2px;
}

.section-subtitle {
  font-size: 1.2rem;
  color: #666;
  max-width: 800px;
  margin: 0 auto;
}

/* 功能板块 */
.home-features-section {
  padding: 2rem 0;
  position: relative;
  background: linear-gradient(to bottom, #f9f9f9 0%, #e9f5e9 100%);
  z-index: 15; /* 避免与其他组件层级冲突 */
}

.home-features-section::before {
  content: '';
  position: absolute;
  top: -60px;
  left: 0;
  width: 100%;
  height: 60px;
  background: linear-gradient(to bottom, rgba(0,0,0,0) 0%, rgba(249,249,249,1) 100%);
  z-index: 2;
}

.home-section-wrapper {
  position: relative;
  z-index: 3;
}

.home-features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 2.5rem;
  padding: 0 20px;
}

/* Bento 便当盒风格：移动端不规则网格 */
@media (max-width: 768px) {
  .home-features-bento {
    grid-template-columns: 1fr 1fr;
    grid-auto-rows: minmax(120px, auto);
    gap: 12px;
    padding: 0 12px;
  }
  .home-features-bento .home-feature-card:nth-child(1) {
    grid-column: span 2;
    border-radius: 16px;
  }
  .home-features-bento .home-feature-card:nth-child(2),
  .home-features-bento .home-feature-card:nth-child(3) {
    border-radius: 16px;
  }
  .home-features-bento .home-feature-card:nth-child(4) {
    grid-column: span 2;
    border-radius: 16px;
  }
  .home-features-bento .home-feature-card:nth-child(5),
  .home-features-bento .home-feature-card:nth-child(6),
  .home-features-bento .home-feature-card:nth-child(7),
  .home-features-bento .home-feature-card:nth-child(8),
  .home-features-bento .home-feature-card:nth-child(9) {
    border-radius: 14px;
  }
}

@media (max-width: 480px) {
  .home-features-bento {
    gap: 10px;
    padding: 0 10px;
    grid-auto-rows: minmax(100px, auto);
  }
}

.home-feature-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 1.5rem;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transform: translateY(50px);
  opacity: 0;
  transition: all 0.8s cubic-bezier(0.175, 0.885, 0.32, 1.275);
}

.home-feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 35px rgba(76, 175, 80, 0.1);
}

.home-feature-card.animate-in {
  transform: translateY(0);
  opacity: 1;
}

.home-card-inner {
  padding: 3rem 2rem;
  text-align: center;
  position: relative;
}

.home-card-inner::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #4CAF50, #8BC34A);
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.home-card-inner:hover::before {
  transform: scaleX(1);
}

.home-feature-icon {
  width: 80px;
  height: 80px;
  background: rgba(76, 175, 80, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 2rem auto;
  color: #4CAF50;
  transition: all 0.3s ease;
}

.home-feature-icon:hover {
  background: rgba(76, 175, 80, 0.2);
  transform: scale(1.05);
}

.home-feature-title {
  font-size: 1.5rem;
  font-weight: 600;
  color: #333;
  margin-bottom: 1rem;
}

.home-feature-description {
  font-size: 1rem;
  color: #666;
  line-height: 1.6;
  margin-bottom: 2rem;
}

.home-btn-feature {
  background: transparent;
  color: #4CAF50;
  font-size: 1rem;
  padding: 0.5rem 1rem;
  border-radius: 25px;
  border: 1px solid #4CAF50;
  cursor: pointer;
  transition: all 0.3s ease, transform 0.15s ease;
}

.home-btn-feature:active {
  transform: scale(0.95);
}

.home-btn-feature:hover {
  background: linear-gradient(90deg, #4CAF50, #8BC34A);
  color: white;
  box-shadow: 0 4px 15px rgba(76, 175, 80, 0.3);
  transform: translateY(-2px);
}

/* 页脚 */
.home-footer {
  position: relative;
  background: linear-gradient(135deg, rgba(220, 252, 231, 0.95) 0%, rgba(187, 247, 208, 0.95) 100%);
  color: #1e293b;
  padding: 0;
  margin-top: 5rem;
  overflow: hidden;
  border-top: 2px solid rgba(16, 185, 129, 0.3);
  box-shadow: 0 -4px 20px rgba(16, 185, 129, 0.15);
}

.home-footer-wave {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 80px;
  background: linear-gradient(to bottom, rgba(249,249,249,1) 0%, rgba(249,249,249,0) 100%);
  clip-path: polygon(0 0, 100% 0, 100% 80%, 0 100%);
}

.home-footer-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 5rem 2rem 2rem;
  position: relative;
  z-index: 1;
}

.home-footer-content {
  display: grid;
  grid-template-columns: 1.2fr 2.8fr;
  gap: 4rem;
  margin-bottom: 3rem;
}

/* 品牌区域 */
.home-footer-brand {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.home-footer-logo-wrapper {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.15) 0%, rgba(139, 195, 74, 0.15) 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 12px;
  box-shadow: 0 4px 16px rgba(16, 185, 129, 0.2);
  transition: transform 0.3s ease;
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.home-footer-logo-wrapper:hover {
  transform: translateY(-5px) scale(1.05);
  box-shadow: 0 8px 24px rgba(16, 185, 129, 0.3);
}

.home-footer-logo-img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.home-footer-brand-title {
  font-size: 1.8rem;
  font-weight: 700;
  margin: 0;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;

  .footer-title-en {
    display: block;
    font-size: 0.9rem;
    font-weight: 400;
    margin-top: 0.3rem;
    opacity: 0.7;
    -webkit-text-fill-color: #64748b;
  }
}

.home-footer-slogan {
  color: #64748b;
  line-height: 1.8;
  font-size: 0.95rem;
  margin: 0;

  .footer-slogan-en {
    display: block;
    font-size: 0.8rem;
    margin-top: 0.4rem;
    opacity: 0.7;
  }
}

/* 链接区域 */
.home-footer-links {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 2.5rem;
}

.home-footer-col {
  display: flex;
  flex-direction: column;
}

.home-footer-title {
  font-size: 1.1rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #10b981;
}

.home-footer-title-icon {
  font-size: 1.2rem;
}

.home-footer-links ul {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
}

.home-footer-links li {
  margin: 0;
}

.home-footer-links a {
  color: #475569;
  text-decoration: none;
  transition: all 0.3s ease;
  font-size: 0.95rem;
  display: inline-block;
  position: relative;
  padding-left: 0;
}

.home-footer-links a::before {
  content: '';
  position: absolute;
  left: -12px;
  top: 50%;
  transform: translateY(-50%);
  width: 6px;
  height: 6px;
  background: #10b981;
  border-radius: 50%;
  opacity: 0;
  transition: all 0.3s ease;
}

.home-footer-links a:hover {
  color: #10b981;
  padding-left: 16px;
  transform: translateX(4px);
}

.home-footer-links a:hover::before {
  opacity: 1;
  left: 0;
}

/* 联系信息 */
.home-footer-contact-info {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.home-contact-item {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #475569;
  font-size: 0.9rem;
  transition: all 0.3s ease;
  padding: 8px 12px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.6);
}

.home-contact-item i {
  font-size: 18px;
  color: #10b981;
  width: 20px;
  text-align: center;
}

.home-contact-item:hover {
  color: #1e293b;
  background: rgba(255, 255, 255, 0.9);
  transform: translateX(5px);
}

.home-contact-item:hover i {
  transform: scale(1.2);
}


/* 响应式设计 - 平板 */
@media (max-width: 1024px) {
  .home-hero-title {
    font-size: clamp(2rem, 6vw, 4rem);
  }

  .home-hero-subtitle {
    font-size: clamp(1rem, 3vw, 1.5rem);
  }

  .home-features-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 2rem;
  }

  .home-card-inner {
    padding: 2.5rem 2rem;
  }

  .home-footer-links {
    grid-template-columns: repeat(2, 1fr);
    gap: 2rem;
  }
}

/* 响应式设计 - 移动端（768px以下） */
@media (max-width: 768px) {
  .home-container {
    min-height: auto;
    overflow-x: hidden;
  }

  /* 英雄区域移动端优化 - 完全填满屏幕 */
  .home-hero-section {
    min-height: 100vh;
    height: 100vh;
    padding: 1rem 0;
  }

  .home-hero-bg {
    height: 100vh;
  }

  .home-bg-image {
    height: 100vh;
  }

  .home-hero-content {
    padding: 0 16px;
    width: 100%;
  }

  .home-hero-title {
    font-size: 2rem;
    margin-bottom: 0.75rem;
    line-height: 1.3;
    font-weight: 700;
  }

  .home-accent-text {
    font-size: 1.1rem;
    display: block;
    margin-top: 0.4rem;
    font-weight: 500;
  }

  .home-hero-subtitle {
    font-size: 0.9rem;
    margin-bottom: 1.5rem;
    line-height: 1.6;
  }

  .home-subtitle-en {
    font-size: 0.8rem !important;
    margin-top: 0.4rem;
    line-height: 1.5;
  }

  .home-hero-cta {
    flex-direction: column;
    gap: 12px;
    align-items: center;
    width: 100%;
    max-width: 280px;
    margin: 0 auto;
  }

  .home-btn-primary,
  .home-btn-secondary {
    width: 100%;
    max-width: 100%;
    padding: 12px 28px;
    font-size: 15px;
    border-radius: 30px;
    font-weight: 500;
  }

  .home-scroll-indicator {
    bottom: 20px;
    font-size: 1.5rem;
  }

  /* 功能区域移动端优化 */
  .home-features-section {
    padding: 1.5rem 0;
  }

  .home-section-wrapper {
    padding: 0 12px;
  }

  .home-section-header {
    margin-bottom: 1.25rem;
  }

  .home-section-title {
    font-size: 1.5rem;
    margin-bottom: 0.4rem;
  }

  .home-section-subtitle {
    font-size: 0.85rem;
    padding: 0 8px;
  }

  .home-features-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 0.625rem;
    padding: 0;
  }

  .home-feature-card {
    margin: 0;
    border-radius: 0.625rem;
    box-shadow: 0 3px 8px rgba(0, 0, 0, 0.08);
  }

  .home-card-inner {
    padding: 0.875rem 0.625rem;
  }

  .home-feature-icon {
    width: 40px;
    height: 40px;
    margin-bottom: 0.5rem;
  }

  .home-feature-icon img,
  .home-feature-icon svg {
    width: 28px !important;
    height: auto !important;
  }

  .home-feature-title {
    font-size: 0.85rem;
    margin-bottom: 0.375rem;
    font-weight: 600;
    line-height: 1.3;
  }

  .home-feature-description {
    font-size: 0.7rem;
    margin-bottom: 0.625rem;
    line-height: 1.4;
    color: #666;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .home-btn-feature {
    padding: 6px 12px;
    font-size: 11px;
    width: 100%;
    max-width: 100%;
    margin: 0 auto;
  }

  /* 页脚移动端优化 */
  .home-footer {
    margin-top: 2rem;
    border-top: 1px solid rgba(16, 185, 129, 0.2);
    box-shadow: 0 -2px 10px rgba(16, 185, 129, 0.1);
  }

  .home-footer-wave {
    height: 40px;
  }

  .home-footer-container {
    padding: 1.5rem 1rem 1rem;
  }

  .home-footer-content {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }

  .home-footer-brand {
    text-align: center;
    align-items: center;
    padding-bottom: 1rem;
    border-bottom: 1px solid rgba(16, 185, 129, 0.15);
    margin-bottom: 0.5rem;
  }

  .home-footer-logo-wrapper {
    width: 50px;
    height: 50px;
    margin: 0 auto 0.75rem;
    border-radius: 12px;
    padding: 8px;
  }

  .home-footer-brand-title {
    font-size: 1.1rem;
    margin-bottom: 0.5rem;
  }

  .footer-title-en {
    font-size: 0.7rem;
    display: block;
    margin-top: 0.25rem;
  }

  .home-footer-slogan {
    font-size: 0.75rem;
    text-align: center;
    line-height: 1.5;
    color: #666;
  }

  .footer-slogan-en {
    font-size: 0.65rem;
    display: block;
    margin-top: 0.25rem;
    opacity: 0.8;
  }

  .home-footer-links {
    grid-template-columns: repeat(2, 1fr);
    gap: 1rem;
  }

  .home-footer-col {
    text-align: left;
    padding: 0.75rem 0.5rem;
    background: rgba(255, 255, 255, 0.5);
    border-radius: 8px;
  }

  .home-footer-title {
    font-size: 0.85rem;
    margin-bottom: 0.625rem;
    justify-content: flex-start;
    font-weight: 600;
    color: #333;
  }

  .home-footer-title-icon {
    font-size: 0.9rem;
    margin-right: 0.375rem;
  }

  .home-footer-links ul {
    align-items: flex-start;
    gap: 0.5rem;
    flex-direction: column;
  }

  .home-footer-links a {
    font-size: 0.75rem;
    padding: 4px 0;
    color: #666;
    transition: color 0.2s ease;
  }

  .home-footer-links a:hover {
    color: #4CAF50;
  }

  .home-contact-item {
    font-size: 0.7rem;
    padding: 6px 8px;
    justify-content: flex-start;
    color: #666;
  }

  .home-contact-item i {
    font-size: 14px;
    margin-right: 0.5rem;
  }

}

/* 响应式设计 - 小屏移动端（480px以下） */
@media (max-width: 480px) {
  .home-hero-section {
    min-height: 100vh;
    height: 100vh;
    padding: 0.75rem 0;
  }

  .home-hero-bg {
    height: 100vh;
  }

  .home-bg-image {
    height: 100vh;
  }
  
  .home-hero-content {
    padding: 0 12px;
  }
  
  .home-hero-title {
    font-size: 1.75rem;
    line-height: 1.3;
    margin-bottom: 0.6rem;
    font-weight: 700;
  }

  .home-accent-text {
    font-size: 1rem;
    font-weight: 500;
  }

  .home-hero-subtitle {
    font-size: 0.85rem;
    margin-top: 0.4rem;
    margin-bottom: 1.25rem;
    line-height: 1.5;
  }

  .home-subtitle-en {
    font-size: 0.75rem !important;
    line-height: 1.4;
  }
  
  .home-hero-cta {
    gap: 10px;
    margin-top: 1rem;
    max-width: 260px;
  }
  
  .home-btn-primary,
  .home-btn-secondary {
    padding: 11px 24px;
    font-size: 14px;
    font-weight: 500;
  }

  .home-scroll-indicator {
    bottom: 15px;
    font-size: 1.2rem;
  }

  .home-features-section {
    padding: 1.25rem 0;
  }
  
  .home-section-wrapper {
    padding: 0 10px;
  }
  
  .home-section-header {
    margin-bottom: 1rem;
  }
  
  .home-section-title {
    font-size: 1.3rem;
    margin-bottom: 0.4rem;
  }
  
  .home-section-subtitle {
    font-size: 0.8rem;
    padding: 0 6px;
  }
  
  .home-features-grid {
    gap: 0.5rem;
  }
  
  .home-card-inner {
    padding: 0.75rem 0.5rem;
  }

  .home-feature-icon {
    width: 36px;
    height: 36px;
    margin-bottom: 0.4rem;
  }

  .home-feature-icon img,
  .home-feature-icon svg {
    width: 24px !important;
  }
  
  .home-feature-title {
    font-size: 0.8rem;
    margin-bottom: 0.3rem;
    font-weight: 600;
    line-height: 1.3;
  }
  
  .home-feature-description {
    font-size: 0.65rem;
    margin-bottom: 0.5rem;
    line-height: 1.3;
    color: #666;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .home-btn-feature {
    padding: 5px 10px;
    font-size: 10px;
    width: 100%;
    max-width: 100%;
  }
  
  .home-footer-container {
    padding: 1.25rem 0.875rem 0.875rem;
  }

  .home-footer-content {
    gap: 1.25rem;
  }

  .home-footer-brand {
    padding-bottom: 0.875rem;
    margin-bottom: 0.5rem;
  }

  .home-footer-logo-wrapper {
    width: 45px;
    height: 45px;
    margin-bottom: 0.625rem;
    padding: 6px;
  }

  .home-footer-brand-title {
    font-size: 1rem;
    margin-bottom: 0.4rem;
  }

  .footer-title-en {
    font-size: 0.65rem;
    margin-top: 0.2rem;
  }

  .home-footer-slogan {
    font-size: 0.7rem;
  }

  .footer-slogan-en {
    font-size: 0.6rem;
    margin-top: 0.2rem;
  }
  
  .home-footer-links {
    gap: 0.875rem;
  }

  .home-footer-col {
    padding: 0.625rem 0.4rem;
  }

  .home-footer-title {
    font-size: 0.8rem;
    margin-bottom: 0.5rem;
  }

  .home-footer-title-icon {
    font-size: 0.85rem;
    margin-right: 0.3rem;
  }

  .home-footer-links a {
    font-size: 0.7rem;
    padding: 3px 0;
  }

  .home-contact-item {
    font-size: 0.65rem;
    padding: 5px 6px;
  }

  .home-contact-item i {
    font-size: 12px;
    margin-right: 0.4rem;
  }

}
.section-header .home-section-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #333;
  margin-bottom: 1rem;
}

.home-section-title::after {
  content: '';
  display: block;
  width: 80px;
  height: 4px;
  background: #4CAF50;
  margin: 0.5rem auto 0;
  border-radius: 2px;
}
.home-section-title{
  font-size: 1.2rem;
  color: #666;
  max-width: 800px;
  margin: 0 auto;
}
/* 通用部分样式 */
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.home-section-header {
  text-align: center;
  margin-bottom: 4rem;
}

.home-section-header {
  font-size: 2.5rem;
  font-weight: 700;
  color: #333;
  margin-bottom: 1rem;
}

.home-section-header::after {
  content: '';
  display: block;
  width: 80px;
  height: 4px;

  margin: 0.5rem auto 0;
  border-radius: 2px;
}

.home-section-header {
  font-size: 1.2rem;
  color: #666;
  max-width: 800px;
  margin: 0 auto;
}
</style>