<template>
  <div class="health-knowledge-container">
    <!-- 顶部功能区 -->
    <div class="top-functions">
      <!-- 分类导航 -->
      <nav class="category-nav">
        <button
            v-for="category in categories"
            :key="category.id"
            class="category-tab"
            :class="{ active: activeCategory === category.id }"
            @click="handleCategoryChange(category.id)"
            :disabled="categoriesLoading"
        >
          <span class="category-icon" :style="{ backgroundColor: category.color }"></span>
          <span class="category-text">{{ category.name }}</span>
          <span class="nav-underline" :style="{ backgroundColor: category.color }"></span>
        </button>
      </nav>

      <!-- 食物识别功能 -->
      <div class="food-analyzer">

        <div class="upload-preview">
          <img
              :src="state.uploadedImage || state.defaultFoodImg"
              alt="食物图片"
              class="preview-img"
          />
          <div class="upload-overlay">
            <label for="food-upload" class="upload-btn">
              <el-icon><Upload /></el-icon>
              <span>{{ isProcessing ? '分析中...' : '上传食物图片' }}</span>
            </label>
            <input
                type="file"
                id="food-upload"
                style="display: none"
                @change="handleFileSelect"
            />
          </div>

        </div>
        <div class="analysis-result">
          <p class="result-title">营养分析(返回英文名称)</p>
          <p class="result-title">调用 Clarifai+USDA 分析热量、蛋白质等营养</p>

          <div v-if="isProcessing" class="loading-container">
            <div class="spinner"></div>
            <p class="loading-text">{{ loadingPhrases[currentLoadingPhrase] }}</p>
          </div>

          <div v-else-if="error" class="error-message">
            <p>{{ error }}</p>
          </div>

          <div v-else-if="analysisResult" class="calorie-display">
            <div class="nutrient-item">
              <h2>{{ analysisResult.calories }} kcal</h2>
              <p class="data-source">热量 | 数据来源：USDA</p>
            </div>
            <div class="nutrient-item">
              <h3>{{ analysisResult.protein.toFixed(1) }} g</h3>
              <p class="data-source">蛋白质 | 数据来源：USDA</p>
            </div>
            <p class="login-tip">完整功能请登录，获取更多营养成分和健康建议</p>
          </div>
          <el-button
              :class="{'authority-btn': true,}"
              @click="checkLoginStatus"
          >
            <span v-if="isLoggedIn">详细分析(食物来源权威)</span>
            <span v-else>详细分析</span>
          </el-button>
        </div>

      </div>

    </div>

    <!-- 内容主区域 -->
    <div class="main-content">
      <!-- 分类卡片区 -->
      <div class="category-cards">
        <!-- 加载状态 -->
        <div v-if="cardsLoading" class="loading-placeholder">
          <p>加载中...</p>
        </div>

        <!-- 错误状态 -->
        <div v-else-if="cardsError" class="error-message">
          <p>{{ cardsError }}</p>
        </div>

        <!-- 数据列表 -->
        <div
            v-else
            v-for="(card, index) in filteredCards"
            :key="card.id"
            class="card"
            @mouseenter="hoverCard(index)"
            @mouseleave="leaveCard(index)"
        >
          <div class="card-image">
            <span class="card-tag" :style="{ color: card.categoryColor }">{{ getCategoryName(card.category?.id) }}</span>
            <img :src="card.image" alt="card.title" class="card-img" />
          </div>
          <div class="card-content">
            <h3 class="card-title">{{ card.title }}</h3>
            <p class="card-meta">{{ (card.views / 1000).toFixed(1) }}k 阅读</p>
            <p class="card-desc">{{ card.description }}</p>
            <button class="read-more-btn" @click="openDialog(card)">
              阅读更多
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
        </div>
      </div>

      <!-- 视频推荐区 -->
      <div class="video-recommend">
        <h2 class="section-title">
          <el-icon><VideoCamera /></el-icon>
          <span>科学健身视频</span>
        </h2>

        <!-- 加载状态 -->
        <div v-if="videosLoading" class="loading-placeholder">
          <p>加载中...</p>
        </div>

        <!-- 错误状态 -->
        <div v-else-if="videosError" class="error-message">
          <p>{{ videosError }}</p>
        </div>

        <!-- 视频推荐区 -->
          <div v-else class="video-carousel">
            <div
                class="video-item"
                v-for="video in videos"
                :key="video.id"
                @click="openVideoDialog(video)"
            >
              <img
                  :src="video.thumbnail"
                  alt="video.title"
                  class="video-thumb"
                  :style="{ cursor: 'pointer' }"
              />
              <div class="video-info">
                <h3>{{ video.title }}</h3>
                <p>{{ video.duration }}</p>
              </div>
            </div>
          </div>

        <!-- 视频播放弹窗 -->
        <div
            class="video-dialog-overlay"
            v-show="videoDialogVisible"
            @click="closeVideoDialog"
        >
          <div
              class="video-dialog-content"
              @click.stop
          >
            <div class="video-player">
              <video
                  :src="currentVideo.url"
                  controls
                  width="100%"
                  height="auto"
                  class="video-player"
              >
                您的浏览器不支持视频播放
              </video>
              <div
                  class="close-video-btn"
                  @click="closeVideoDialog"
              >
                <Close style="font-size: 24px; color: white;" />
              </div>
            </div>
          </div>
        </div>


      </div>
    </div>

    <!-- 知识详情弹窗 -->
    <div class="dialog-overlay" v-show="dialogVisible" @click="closeDialog"></div>
    <div class="dialog-content" v-show="dialogVisible">
      <div class="dialog-body">
        <!-- 将关闭按钮移动到图片容器内 -->
        <div class="dialog-image" v-if="currentCard.image">
          <img :src="currentCard.image" alt="知识详情图片" />
          <!-- 关闭按钮直接作为dialog-image的子元素 -->
          <div class="close-btn" @click="closeDialog" @mouseenter="handleCloseHover" @mouseleave="handleCloseLeave"></div>
        </div>
        <h2 class="dialog-title">{{ currentCard.title }}</h2>
        <p class="dialog-tag" :style="{ color: currentCard.categoryColor }">{{ getCategoryName(currentCard.category?.id) }}</p>
        <p class="dialog-text">{{ currentCard.content }}</p>
        <div class="related-recommend" v-if="currentCard.relatedCards && currentCard.relatedCards.length > 0">
          <h4>相关推荐</h4>
          <div class="related-items">
            <div class="related-item" v-for="item in currentCard.relatedCards" :key="item.id">
              <img :src="item.image" alt="相关推荐" class="related-img" />
              <p>{{ item.title }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue';
import { Upload, ArrowRight, Close, VideoCamera, Share } from '@element-plus/icons-vue';
import {ElDialog, ElMessage} from 'element-plus';
import gsap from 'gsap';
import { useHealthData, CATEGORY_COLORS } from '@/js/HealthKnowledge.js';
import uploadAxios from "@/utils/uploadAxios";
import router from "@/router/index.js";

// 新增食物分析相关状态
const isProcessing = ref(false);
const currentLoadingPhrase = ref(0);
const loadingPhrases = ref([
  "正在识别食物...",
  "分析营养成分...",
  "生成分析结果..."
]);
const error = ref(null);
const analysisResult = ref(null);

// 从原有food.vue复制的文件处理逻辑
const handleFileSelect = (e) => {
  if (e.target.files.length) {
    handleFile(e.target.files[0]);
  }
};

const handleFile = (file) => {
  const validFormats = ['image/png', 'image/jpeg', 'image/jpg'];
  state.uploadedImage = URL.createObjectURL(file);
  if (!validFormats.includes(file.type)) {
    error.value = '请上传PNG、JPG或JPEG格式的图片';
    return;
  }

  error.value = null;
  analysisResult.value = null;
  isProcessing.value = true;

  const interval = setInterval(() => {
    currentLoadingPhrase.value = (currentLoadingPhrase.value + 1) % loadingPhrases.value.length;
  }, 1500);

  const formData = new FormData();
  formData.append('file', file);
  const apiEndpoint = '/api/food/clarifaiAnalyze'; // 原有识别引擎API

  uploadAxios.post(apiEndpoint, formData, {
    headers: { 'Content-Type': false },
    timeout: 30000
  })
      .then(response => {
        if (!response.success) {
          error.value = response.message || "识别失败，请重试";
          return;
        }

        // 提取需要的营养数据（热量和蛋白质）
        analysisResult.value = {
          calories: response.data.nutrition.calories,
          protein: response.data.nutrition.protein
        };
      })
      .catch(err => {
        error.value = err.message || "网络请求失败，请检查网络连接";
        console.error("请求异常:", err);
      })
      .finally(() => {
        isProcessing.value = false;
        clearInterval(interval);
      });
};
// 使用组合式函数获取数据
const {
  categories,
  categoriesLoading,
  categoriesError,
  cards,
  cardsLoading,
  cardsError,
  videos,
  videosLoading,
  videosError,
  activeCategory,
  filteredCards,
  state,
  handleCategoryChange,
  handleUpload
} = useHealthData();

// 弹窗状态
const dialogVisible = ref(false);
const currentCard = ref({});
const dialogIsAnimating = ref(false); // 动画状态标识

// 卡片悬停状态
const hoveredIndex = ref(-1);

// 辅助函数：获取分类名称
const getCategoryName = (categoryId) => {
  return categories.value.find(c => c.id === categoryId)?.name || '';
};

// 卡片悬停动画
const hoverCard = (index) => {
  hoveredIndex.value = index;
  gsap.to(`.card:nth-child(${index + 1})`, { scale: 1.03, duration: 0.3, ease: 'power2.out' });
};

const leaveCard = (index) => {
  hoveredIndex.value = -1;
  gsap.to(`.card:nth-child(${index + 1})`, { scale: 1, duration: 0.3, ease: 'power2.in' });
};

// 弹窗控制 - 优化版
const openDialog = (card) => {
  if (dialogIsAnimating.value) return;

  dialogIsAnimating.value = true;
  currentCard.value = { ...card };

  dialogVisible.value = true;

  // 等待DOM更新后执行动画
  setTimeout(() => {
    gsap.to('.dialog-content', {
      opacity: 1,
      scale: 1,
      duration: 0.3,
      ease: 'power2.out',
      onComplete: () => {
        dialogIsAnimating.value = false;
      }
    });
  }, 0);
};

const closeDialog = () => {
  if (dialogIsAnimating.value) return;

  dialogIsAnimating.value = true;

  gsap.to('.dialog-content', {
    opacity: 0,
    scale: 0.9,
    duration: 0.2,
    ease: 'power2.in',
    onComplete: () => {
      dialogVisible.value = false;
      currentCard.value = {};
      dialogIsAnimating.value = false;
    }
  });
};

// 关闭按钮动态效果
const handleCloseHover = () => {
  gsap.to('.close-btn', { scale: 1.2, rotate: 90, duration: 0.3, ease: 'power2.out' });
};

const handleCloseLeave = () => {
  gsap.to('.close-btn', { scale: 1, rotate: 0, duration: 0.3, ease: 'power2.in' });
};

// 新增视频弹窗状态
const videoDialogVisible = ref(false);
const currentVideo = ref({});

// 打开视频弹窗
const openVideoDialog = (video) => {
  currentVideo.value = video;
  videoDialogVisible.value = true;
};

// 关闭视频弹窗
const closeVideoDialog = () => {
  videoDialogVisible.value = false;
  currentVideo.value = {};
};

const isLoggedIn = ref(false) // 用户登录状态
// 检查登录状态
const checkLoginStatus = () => {
  const token = sessionStorage.getItem('token')
  isLoggedIn.value = token ? true : false
  if (isLoggedIn.value) {
    // 已登录用户跳转到详细分析页面
    router.push('/foodAnalyzer');
  } else {
    // 未登录用户提示登录
    ElMessage.info('请先登录以使用完整功能');
  }
}

</script>

<style  scoped>
@import "@/assets/scss/healthKnowledge.css";
</style>