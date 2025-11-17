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
            <button class="home-btn-primary" @click="goToLogin">立即体验</button>
            <button class="home-btn-secondary" @click="scrollToFeatures">了解更多</button>
          </div>
        </div>
      </div>

      <!-- 向下滚动指示器 -->
      <div class="home-scroll-indicator" @click="scrollToFeatures">
        <i class="el-icon-arrow-down"></i>
      </div>
    </section>

    <!-- 功能板块 -->
    <section class="home-features-section" ref="featuresSection">
      <div class="home-section-wrapper">
        <div class="home-section-header">
          <h2 class="home-section-title">我们的服务</h2>
          <p class="home-section-subtitle">探索全方位的健康管理服务</p>
        </div>

        <div class="home-features-grid">
          <!-- 健康科普 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="1">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <img src="@/assets/picture/icon/健康科普.png" style="width: 70px" />
              </div>
              <h3 class="home-feature-title">健康科普</h3>
              <p class="home-feature-description">获取专业健康知识，守护您的健康生活</p>
              <button class="home-btn-feature" @click="goToHealthKnowledge">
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
              <button class="home-btn-feature" @click="goToCommunity">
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
              <button class="home-btn-feature" @click="goToHealthChat">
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
              <button class="home-btn-feature" @click="goToMealPlanner">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 营养分析 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="6">
            <div class="home-card-inner">
              <div class="home-feature-icon">
               
                <svg style="width: 70px" t="1761736704534" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="10033" width="256" height="256"><path d="M0 0h1024v1024H0z" fill="#FFFFFF" fill-opacity="0" p-id="10034"></path><path d="M512 512m-455.111111 0a455.111111 455.111111 0 1 0 910.222222 0 455.111111 455.111111 0 1 0-910.222222 0Z" fill="#0AC9AA" p-id="10035"></path><path d="M369.777778 483.555556m28.444444 0l227.555556 0q28.444444 0 28.444444 28.444444l0 0q0 28.444444-28.444444 28.444444l-227.555556 0q-28.444444 0-28.444444-28.444444l0 0q0-28.444444 28.444444-28.444444Z" fill="#FFFFFF" p-id="10036"></path><path d="M540.444444 369.777778m0 28.444444l0 227.555556q0 28.444444-28.444444 28.444444l0 0q-28.444444 0-28.444444-28.444444l0-227.555556q0-28.444444 28.444444-28.444444l0 0q28.444444 0 28.444444 28.444444Z" fill="#FFFFFF" p-id="10037"></path><path d="M227.555556 256m28.444444 0l56.888889 0q28.444444 0 28.444444 28.444444l0 0q0 28.444444-28.444444 28.444445l-56.888889 0q-28.444444 0-28.444444-28.444445l0 0q0-28.444444 28.444444-28.444444Z" fill="#FFFFFF" p-id="10038"></path><path d="M682.666667 711.111111m28.444444 0l56.888889 0q28.444444 0 28.444444 28.444445l0 0q0 28.444444-28.444444 28.444444l-56.888889 0q-28.444444 0-28.444444-28.444444l0 0q0-28.444444 28.444444-28.444445Z" fill="#FFFFFF" p-id="10039"></path><path d="M227.555556 256m28.444444 0l0 0q28.444444 0 28.444444 28.444444l0 56.888889q0 28.444444-28.444444 28.444445l0 0q-28.444444 0-28.444444-28.444445l0-56.888889q0-28.444444 28.444444-28.444444Z" fill="#FFFFFF" p-id="10040"></path><path d="M739.555556 654.222222m28.444444 0l0 0q28.444444 0 28.444444 28.444445l0 56.888889q0 28.444444-28.444444 28.444444l0 0q-28.444444 0-28.444444-28.444444l0-56.888889q0-28.444444 28.444444-28.444445Z" fill="#FFFFFF" p-id="10041"></path></svg>
              </div>
              <h3 class="home-feature-title">健康数据管理</h3>
              <p class="home-feature-description">全方位记录和管理您的健康数据</p>
              <button class="home-btn-feature" @click="goFoodAnalyzer">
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
              <button class="home-btn-feature" @click="goFoodAnalyzer">
                查看更多 <i class="el-icon-arrow-right"></i>
              </button>
            </div>
          </div>

          <!-- 健康运动 -->
          <div class="home-feature-card" v-show="showFeatures" data-index="5">
            <div class="home-card-inner">
              <div class="home-feature-icon">
                <img src="@/assets/picture/icon/运动模式.png" style="width: 70px" />
              </div>
              <h3 class="home-feature-title">健康运动</h3>
              <p class="home-feature-description">专业运动指导，科学规划健身路径</p>
              <button class="home-btn-feature" @click="goToHealthExercise">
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
              <button class="home-btn-feature" @click="goToHealthTest">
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
                <span class="home-footer-title-icon">📋</span>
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
                <span class="home-footer-title-icon">💡</span>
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
                <span class="home-footer-title-icon">❓</span>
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
                <span class="home-footer-title-icon">📞</span>
                联系我们
              </h4>
              <div class="home-footer-contact-info">
                <div class="home-contact-item">
                  <i class="el-icon-message"></i>
                  <span>邮箱：healthycommunity@163.com</span>
                </div>
                <div class="home-contact-item">
                  <i class="el-icon-location"></i>
                  <span>地址：广东省广州市天河区天河路123号健康大厦18层</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 底部版权 -->
        <div class="home-footer-bottom">
          <div class="home-footer-bottom-content">
            <p class="home-copyright">© 2025 健康生活智慧社区 版权所有 | 专注于您的健康生活</p>
            <div class="home-footer-nav">
              <router-link to="/about">关于我们</router-link>
              <span class="home-footer-divider">|</span>
              <a href="javascript:void(0)" @click.prevent="ElMessage.info('隐私政策功能即将上线')">隐私政策</a>
              <span class="home-footer-divider">|</span>
              <a href="javascript:void(0)" @click.prevent="ElMessage.info('用户协议功能即将上线')">用户协议</a>
            </div>
          </div>
        </div>
      </div>
    </footer>

    <!-- 登录注册对话框 -->
    <LoginRegisterDialog v-model:visible="showLoginDialog" :initial-tab="'login'" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { debounce } from 'lodash-es';
import Header from "@/components/Header.vue";
import LoginRegisterDialog from "@/components/LoginRegisterDialog.vue";

// 获取路由实例
const router = useRouter();
const particleContainer = ref(null);
const heroText = ref(null);
const featuresSection = ref(null);

// 显示状态
const showFeatures = ref(false);
const showLoginDialog = ref(false);

// 导航方法
const goToHealthKnowledge = () => router.push('/healthKnowledge');
const goToCommunity = () => router.push('/community');
const goToHealthChat = () => router.push('/healthChat');
const goToMealPlanner = () => router.push('/mealPlanner');
const goToHealthExercise = () => {
  ElMessage.info('健康运动功能即将上线，敬请期待！');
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
    showLoginDialog.value = true;
  }
};

// 滚动到功能区
const scrollToFeatures = () => {
  featuresSection.value.scrollIntoView({ behavior: 'smooth' });
};

// 监听滚动事件
const handleScroll = debounce(() => {
  const scrollY = window.scrollY;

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

  // 初始触发一次滚动事件
  handleScroll();
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);

  // 清除粒子动画
  const particles = document.querySelectorAll('.particle');
  particles.forEach(particle => particle.remove());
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
/* 基础容器 */
.home-container {
  position: relative;
  overflow: hidden;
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

/* 英雄区域样式 */
.home-hero-section {
  position: relative;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  z-index: 20; /* 避免被头部遮挡 */
}

.home-hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: -1;
}

.home-bg-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: brightness(0.5) contrast(1.2);
  animation: bgZoom 20s infinite alternate ease-in-out;
}

.home-bg-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;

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
  z-index: 2;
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
  font-weight: 600;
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
  transition: all 0.3s ease;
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
  transition: all 0.3s ease;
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
  z-index: 2;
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
  transition: all 0.3s ease;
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

/* 底部版权 */
.home-footer-bottom {
  border-top: 2px solid rgba(16, 185, 129, 0.2);
  padding-top: 2rem;
  margin-top: 2rem;
}

.home-footer-bottom-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 1.5rem;
}

.home-copyright {
  color: #64748b;
  font-size: 0.9rem;
  margin: 0;
}

.home-footer-nav {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex-wrap: wrap;
}

.home-footer-nav a {
  color: #64748b;
  text-decoration: none;
  transition: all 0.3s ease;
  font-size: 0.9rem;
}

.home-footer-nav a:hover {
  color: #10b981;
  transform: translateY(-2px);
}

.home-footer-divider {
  color: rgba(100, 116, 139, 0.5);
  font-size: 0.9rem;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .home-hero-title {
    font-size: clamp(2rem, 6vw, 4rem);
  }

  .home-hero-subtitle {
    font-size: clamp(1rem, 3vw, 1.5rem);
  }

  .home-features-grid {
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  }
}

@media (max-width: 768px) {
  .home-container {
    min-height: auto;
  }

  .home-hero-section {
    min-height: 70vh;
    padding: 2rem 0;
  }

  .home-hero-content {
    padding: 0 16px;
  }

  .home-hero-title {
    font-size: 2.2rem;
    margin-bottom: 1.5rem;
    line-height: 1.3;
  }

  .home-hero-subtitle {
    font-size: 1.1rem;
    margin-bottom: 2rem;
    line-height: 1.6;
  }

  .home-hero-cta {
    flex-direction: column;
    gap: 12px;
    align-items: center;
  }

  .home-btn-primary,
  .home-btn-secondary {
    width: 100%;
    max-width: 280px;
    padding: 14px 28px;
    font-size: 16px;
  }

  .home-scroll-indicator {
    bottom: 30px;
    font-size: 1.5rem;
  }

  .home-features-section {
    padding: 3rem 0;
  }

  .home-section-wrapper {
    padding: 0 16px;
  }

  .section-header {
    margin-bottom: 2.5rem;
  }

  .section-title {
    font-size: 2rem;
    margin-bottom: 0.75rem;
  }

  .section-subtitle {
    font-size: 1rem;
  }

  .home-features-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
    padding: 0;
  }

  .home-feature-card {
    margin: 0;
  }

  .home-card-inner {
    padding: 2rem 1.5rem;
  }

  .home-feature-icon {
    width: 70px;
    height: 70px;
    margin-bottom: 1.5rem;
  }

  .home-feature-icon img {
    width: 50px !important;
    height: auto !important;
  }

  .home-feature-title {
    font-size: 1.3rem;
    margin-bottom: 0.75rem;
  }

  .home-feature-description {
    font-size: 0.95rem;
    margin-bottom: 1.5rem;
    line-height: 1.6;
  }

  .home-btn-feature {
    padding: 10px 20px;
    font-size: 15px;
  }

  .home-footer {
    margin-top: 3rem;
  }

  .home-footer-container {
    padding: 3rem 1.5rem 1.5rem;
  }

  .home-footer-content {
    grid-template-columns: 1fr;
    gap: 2.5rem;
  }

  .home-footer-brand {
    text-align: center;
    align-items: center;
  }

  .home-footer-logo-wrapper {
    width: 70px;
    height: 70px;
    margin: 0 auto;
  }

  .home-footer-brand-title {
    font-size: 1.5rem;
  }

  .home-footer-slogan {
    font-size: 0.9rem;
  }

  .home-footer-links {
    grid-template-columns: 1fr;
    gap: 2rem;
  }

  .home-footer-title {
    font-size: 1rem;
    margin-bottom: 1rem;
  }

  .home-footer-links a {
    font-size: 0.9rem;
    padding: 6px 0;
  }

  .home-contact-item {
    font-size: 0.85rem;
    padding: 10px 12px;
  }

  .home-footer-bottom-content {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }

  .home-copyright {
    font-size: 0.85rem;
  }
}

@media (max-width: 480px) {
  .home-hero-section {
    min-height: 60vh;
    padding: 1.5rem 0;
  }
  
  .home-hero-content {
    padding: 0 12px;
  }
  
  .home-hero-title {
    font-size: 1.8rem;
    line-height: 1.2;
    margin-bottom: 1rem;
  }

  .home-hero-subtitle {
    font-size: 0.95rem;
    margin-top: 0.75rem;
    margin-bottom: 1.5rem;
    line-height: 1.5;
  }
  
  .home-hero-cta {
    flex-direction: column;
    gap: 10px;
    margin-top: 1.5rem;
  }
  
  .home-btn-primary,
  .home-btn-secondary {
    width: 100%;
    padding: 12px 20px;
    font-size: 15px;
  }

  .home-scroll-indicator {
    bottom: 20px;
    font-size: 1.3rem;
  }

  .home-features-section {
    padding: 2.5rem 0;
  }
  
  .home-section-wrapper {
    padding: 0 12px;
  }
  
  .section-header {
    margin-bottom: 2rem;
  }
  
  .section-title {
    font-size: 1.6rem;
    margin-bottom: 0.5rem;
  }
  
  .section-subtitle {
    font-size: 0.9rem;
  }
  
  .home-features-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  
  .home-card-inner {
    padding: 1.5rem 1.25rem;
  }

  .home-feature-icon {
    width: 60px;
    height: 60px;
    margin-bottom: 1.25rem;
  }

  .home-feature-icon img {
    width: 45px !important;
  }
  
  .home-feature-title {
    font-size: 1.15rem;
    margin-bottom: 0.625rem;
  }
  
  .home-feature-description {
    font-size: 0.875rem;
    margin-bottom: 1.25rem;
    line-height: 1.6;
  }

  .home-btn-feature {
    padding: 8px 16px;
    font-size: 14px;
  }
  
  .home-footer-container {
    padding: 2rem 1rem 1rem;
  }

  .home-footer-content {
    gap: 2rem;
  }

  .home-footer-logo-wrapper {
    width: 60px;
    height: 60px;
  }

  .home-footer-brand-title {
    font-size: 1.3rem;
  }

  .home-footer-slogan {
    font-size: 0.85rem;
  }
  
  .home-footer-links {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }

  .home-footer-title {
    font-size: 0.95rem;
    margin-bottom: 0.875rem;
  }

  .home-footer-links a {
    font-size: 0.85rem;
  }

  .home-contact-item {
    font-size: 0.8rem;
    padding: 8px 10px;
  }

  .home-copyright {
    font-size: 0.8rem;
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