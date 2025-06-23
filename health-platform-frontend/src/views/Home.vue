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
            健康生活<br>
            <span class="home-accent-text">智慧</span>社区
          </h1>
          <p class="home-hero-subtitle">
            探索专业健康知识，<br>
            开启个性化健康生活方式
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
        </div>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="home-footer">
      <div class="home-footer-container">
        <div class="home-footer-content">
          <div class="home-footer-logo">
            <img src="@/assets/picture/logo/logo.png" alt="健康生活智慧社区">
            <p class="home-footer-slogan">探索健康知识，开启美好生活</p>
          </div>

          <div class="home-footer-links">
            <div class="home-footer-col">
              <h4 class="home-footer-title">关于我们</h4>
              <ul>
                <li><a href="#">公司介绍</a></li>
                <li><a href="#">团队成员</a></li>
                <li><a href="#">加入我们</a></li>
                <li><a href="#">联系方式</a></li>
              </ul>
            </div>

            <div class="home-footer-col">
              <h4 class="home-footer-title">服务项目</h4>
              <ul>
                <li><a href="#">健康科普</a></li>
                <li><a href="#">社区动态</a></li>
                <li><a href="#">在线问答</a></li>
                <li><a href="#">膳食计划</a></li>
              </ul>
            </div>

            <div class="home-footer-col">
              <h4 class="home-footer-title">帮助中心</h4>
              <ul>
                <li><a href="#">常见问题</a></li>
                <li><a href="#">使用指南</a></li>
                <li><a href="#">隐私政策</a></li>
                <li><a href="#">用户协议</a></li>
              </ul>
            </div>

            <div class="home-footer-col">
              <h4 class="home-footer-title">关注我们</h4>
              <div class="home-social-links">
                <a href="#" class="home-social-icon">
                  <i class="el-icon-weibo"></i>
                </a>
                <a href="#" class="home-social-icon">
                  <i class="el-icon-wechat"></i>
                </a>
                <a href="#" class="home-social-icon">
                  <i class="el-icon-qq"></i>
                </a>
                <a href="#" class="home-social-icon">
                  <i class="el-icon-instagram"></i>
                </a>
              </div>
              <p class="home-footer-contact">客服热线：400-123-4567</p>
            </div>
          </div>
        </div>

        <div class="home-footer-bottom">
          <p class="home-copyright">© 2025 健康生活智慧社区 版权所有</p>
          <div class="home-footer-nav">
            <a href="#">隐私政策</a>
            <a href="#">用户协议</a>
            <a href="#">网站地图</a>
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

// 获取路由实例
const router = useRouter();
const particleContainer = ref(null);
const heroText = ref(null);
const featuresSection = ref(null);

// 显示状态
const showFeatures = ref(false);


watch(() => router.path, () => {
  // 重置组件状态
  showFeatures.value = false;
  nextTick(() => {
    handleScroll(); // 重新触发滚动事件，更新动画状态
  });
});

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
    // 用户已登录，提示或跳转到其他页面
    ElMessage.info('您已登录，正在前往首页...');
  } else {
    // 用户未登录，跳转到登录页
    router.push({ name: 'Login' })
        .catch(err => {
          console.error('路由导航错误:', err);
          alert('导航失败: ' + err.message);
        });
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
  background: linear-gradient(to bottom, rgba(0,0,0,0.4), rgba(0,0,0,0.7));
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
  font-size: clamp(2.5rem, 8vw, 5rem);
  font-weight: 900;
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
  background: #333;
  color: white;
  padding: 6rem 0 3rem;
  margin-top: 3rem;
}

.home-footer-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 1rem;
}

.home-footer-content {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  margin-bottom: 4rem;
}

.home-footer-logo {
  max-width: 300px;
}

.home-footer-logo img {
  height: 50px;
  margin-bottom: 1.5rem;
}

.home-footer-slogan {
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.6;
}

.home-footer-links {
  display: flex;
  flex-wrap: wrap;
  gap: 2rem;
}

.home-footer-col {
  min-width: 200px;
}

.home-footer-title {
  font-size: 1.2rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
}

.home-footer-links ul {
  list-style: none;
  padding: 0;
}

.home-footer-links li {
  margin-bottom: 1rem;
}

.home-footer-links a {
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  transition: all 0.3s ease;
}

.home-footer-links a:hover {
  color: white;
  text-decoration: underline;
}

.home-social-links {
  display: flex;
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.home-social-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  transition: all 0.3s ease;
}

.home-social-icon:hover {
  background: #4CAF50;
}

.home-footer-contact {
  color: rgba(255, 255, 255, 0.7);
}

.home-footer-bottom {
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 2rem;
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
}

.home-copyright {
  color: rgba(255, 255, 255, 0.5);
}

.home-footer-nav {
  display: flex;
  gap: 1.5rem;
}

.home-footer-nav a {
  color: rgba(255, 255, 255, 0.5);
  text-decoration: none;
  transition: all 0.3s ease;
}

.home-footer-nav a:hover {
  color: white;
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
  .section-title {
    font-size: 2rem;
  }

  .home-hero-cta {
    flex-direction: column;
    gap: 1rem;
    align-items: center;
  }

  .home-btn-primary,
  .home-btn-secondary {
    width: 80%;
  }

  .home-footer-content {
    flex-direction: column;
    gap: 3rem;
  }

  .home-footer-bottom {
    flex-direction: column;
    gap: 1rem;
    text-align: center;
  }
}

@media (max-width: 576px) {
  .home-hero-title {
    font-size: 2.5rem;
  }

  .home-hero-subtitle {
    font-size: 1.2rem;
  }


  .home-features-section {
    padding: 5rem 0;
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