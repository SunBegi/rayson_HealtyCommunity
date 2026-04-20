<template>
  <div class="health-knowledge-container" :style="{ backgroundImage: `url(${bgImageUrl})` }">
    <!-- 标题区域 -->
<!--    <header class="gradient-bg fade-in">
      <div class="container">
        <h1 class="logo slide-up">
          健康科普知识库
          <span class="subtext"> 涵盖 <strong>营养保健</strong> & <strong>健康生活</strong></span>
        </h1>
        <p class="tagline slide-up-delay">
          探索丰富的健康知识，获取专业权威的健康科普内容（涵盖疾病预防、养生保健、健康饮食等）
        </p>
      </div>
    </header>-->
    
    <!-- 顶部功能区 -->
    <div class="top-functions">
      <!-- 内容类型切换和搜索功能 -->
      <div class="content-type-switch">
        <button
            :class="['type-btn', 'btn-tap', { active: contentType === 'cards' }]"
            @click="switchContentType('cards')"
        >
          <el-icon><Document /></el-icon>
          健康卡片
        </button>
        <button
            :class="['type-btn', 'btn-tap', { active: contentType === 'videos' }]"
            @click="switchContentType('videos')"
        >
          <el-icon><VideoCamera /></el-icon>
          健康视频
        </button>
        
        <!-- 搜索功能 -->
        <div class="search-container">
          <el-input
              v-model="searchKeyword"
              placeholder="搜索标题..."
              class="search-input"
              @keyup.enter="handleSearch"
              clearable
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button
              type="primary"
              class="search-btn btn-tap"
              @click="handleSearch"
          >
            搜索
          </el-button>
        </div>
      </div>

      <!-- 分类导航和食物识别功能 -->
      <div class="nav-analyzer-row">
        <!-- 分类导航 -->
        <nav class="category-nav">
          <button
              v-for="category in categories"
              :key="category.id"
              class="category-tab btn-tap"
              :class="{ active: activeCategory === category.id }"
              @click="handleCategoryChangeWithPagination(category.id)"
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
                :src="state.uploadedImage || defaultFoodImg"
                alt="食物图片"
                class="preview-img"
            />
            <div class="upload-overlay">
              <div class="upload-btn" @click="handleUploadDisabled">
                <el-icon><Upload /></el-icon>
                <span>{{ isProcessing ? '分析中...' : '上传食物图片' }}</span>
              </div>
              <input
                  type="file"
                  id="food-upload"
                  style="display: none"
                  disabled
                  @change="handleFileSelect"
              />
            </div>
          </div>
          <div class="analysis-result">
            <p class="result-title">营养分析(返回英文名称)</p>
            <p class="result-title">调用 Gemini+USDA 分析热量、蛋白质等营养</p>

            <div v-if="isProcessing" class="loading-container">
              <div class="spinner"></div>
              <p class="loading-text">{{ loadingPhrases[currentLoadingPhrase] }}</p>
            </div>

            <div v-else-if="error" class="error-message">
              <p>{{ error }}</p>
            </div>

            <div v-else-if="analysisResult" class="calorie-display">
              <div v-if="analysisResult.foodName" class="food-name">
                <h3>识别结果：{{ analysisResult.foodName }}</h3>
              </div>
              <div v-if="analysisResult.calories !== undefined && analysisResult.calories !== null" class="nutrient-item">
                <h2>{{ analysisResult.calories }} kcal</h2>
                <p class="data-source">热量 | 数据来源：USDA</p>
              </div>
              <div v-if="analysisResult.protein !== undefined && analysisResult.protein !== null" class="nutrient-item">
                <h3>{{ analysisResult.protein.toFixed(1) }} g</h3>
                <p class="data-source">蛋白质 | 数据来源：USDA</p>
              </div>
              <div v-if="!analysisResult.calories && !analysisResult.protein" class="no-nutrition">
                <p>已识别食物，但暂无营养数据</p>
              </div>
              <p class="login-tip">完整功能请登录，获取更多营养成分和健康建议</p>
            </div>
            <el-button
                :class="{'authority-btn': true, 'btn-tap': true}"
                @click="checkLoginStatus"
            >
              <span v-if="isLoggedIn">详细分析(食物来源权威)</span>
              <span v-else>详细分析</span>
            </el-button>
          </div>
        </div>
      </div>

    </div>

    <!-- 内容主区域 -->
    <div class="main-content">
      <!-- 健康卡片区域 -->
      <div v-if="contentType === 'cards'" class="content-section">
        <div class="cards-grid">
          <!-- 加载状态 -->
          <div v-if="cardsLoading" class="loading-placeholder">
            <p>加载中...</p>
          </div>

          <!-- 错误状态 -->
          <div v-else-if="cardsError" class="error-message">
            <p>{{ cardsError }}</p>
          </div>

          <!-- 卡片列表 -->
          <div
              v-else
              v-for="(card, index) in paginatedCards"
              :key="card.id"
              class="card"
              @mouseenter="hoverCard(index)"
              @mouseleave="leaveCard(index)"
          >
            <div class="card-image">
              <span class="card-tag" :style="{ color: card.categoryColor }">{{ getCategoryName(card.category?.id) }}</span>
              <img :src="card.image ? getFileUrl(card.image) : ''" alt="card.title" class="card-img" />
            </div>
            <div class="card-content">
              <h3 class="card-title">{{ card.title }}</h3>
              <p class="card-meta">{{ (card.views / 1000).toFixed(1) }}k 阅读</p>
              <p class="card-desc">{{ card.description }}</p>
              <button class="read-more-btn btn-tap" @click="openDialog(card)">
                阅读更多
                <el-icon><ArrowRight /></el-icon>
              </button>
            </div>
          </div>
        </div>

        <!-- 卡片分页器 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="cardsPageNum"
            v-model:page-size="cardsPageSize"
            :page-sizes="[6, 9, 12, 18]"
            :small="false"
            :disabled="cardsLoading"
            :background="true"
            layout="total, sizes, prev, pager, next, jumper"
            :total="cardsTotal"
            @size-change="handleCardsPageSizeChange"
            @current-change="handleCardsPageChange"
            class="custom-pagination"
          />
        </div>
      </div>

      <!-- 健康视频区域 -->
      <div v-else-if="contentType === 'videos'" class="content-section">
        <div class="videos-grid">
          <!-- 加载状态 -->
          <div v-if="videosLoading" class="loading-placeholder">
            <p>视频加载中...</p>
          </div>

          <!-- 错误状态 -->
          <div v-else-if="videosError" class="error-message">
            <p>{{ videosError }}</p>
          </div>

          <!-- 视频列表 -->
          <div
              v-else
              v-for="video in paginatedVideos"
              :key="video.id"
              class="video-card"
              @click="openVideoDialog(video)"
          >
            <div class="video-thumbnail">
              <img
                  :src="video.thumbnail ? getFileUrl(video.thumbnail) : ''"
                  alt="video.title"
                  class="video-thumb"
              />
              <div class="video-play-overlay">
                <div class="play-button">
                  <el-icon class="play-icon"><VideoPlay /></el-icon>
                </div>
              </div>
            </div>
            <div class="video-content">
              <h3 class="video-title">{{ video.title }}</h3>
              <p class="video-duration">{{ video.duration }}</p>
              <p class="video-desc">{{ video.description || '精彩的健康科普视频内容' }}</p>
            </div>
          </div>
        </div>

        <!-- 视频分页器 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="videosPageNum"
            v-model:page-size="videosPageSize"
            :page-sizes="[6, 9, 12, 18]"
            :small="false"
            :disabled="videosLoading"
            :background="true"
            layout="total, sizes, prev, pager, next, jumper"
            :total="videosTotal"
            @size-change="handleVideosPageSizeChange"
            @current-change="handleVideosPageChange"
            class="custom-pagination"
          />
        </div>
      </div>
    </div>

    <!-- 视频播放弹窗 -->
    <Teleport to="body">
      <div
          v-if="videoDialogVisible"
          class="video-dialog-overlay"
          @click.self="closeVideoDialog"
      >
        <div
            class="video-dialog-content"
            @click.stop
        >
          <div class="video-dialog-header">
            <h3 class="video-dialog-title">{{ currentVideo.title || '视频播放' }}</h3>
            <button 
              class="close-video-btn" 
              @click="handleCloseVideo"
              type="button"
              aria-label="关闭视频"
            >
              <el-icon><Close /></el-icon>
            </button>
          </div>

        <div class="video-player-container">
          <div v-if="currentVideo.url && currentVideo.url.trim()" class="video-player">
            <video
                ref="videoPlayer"
                :src="currentVideo.url ? getFileUrl(currentVideo.url) : ''"
                controls
                width="100%"
                height="auto"
                autoplay
                class="video-element"
                @error="handleVideoError"
                @loadstart="handleVideoLoadStart"
                @loadedmetadata="handleVideoMetadataLoaded"
                @durationchange="handleVideoDurationChange"
            >
              您的浏览器不支持视频播放
            </video>
          </div>
          <div v-else class="video-placeholder">
            <div class="placeholder-content">
              <el-icon class="placeholder-icon"><VideoCamera /></el-icon>
              <p class="placeholder-text">视频暂未上传</p>
              <p class="placeholder-subtitle">{{ currentVideo.title || '未知视频' }}</p>
              <p v-if="!currentVideo.url" class="placeholder-hint">该视频文件尚未上传到服务器</p>
            </div>
          </div>
        </div>

        <div class="video-dialog-footer">
          <div class="video-meta">
            <span class="video-duration">
              <el-icon><Clock /></el-icon>
              时长: {{ formatVideoDuration(currentVideo.actualDuration || currentVideo.duration) }}
            </span>
            <span class="video-category">
              <el-icon><PriceTag /></el-icon>
              分类: {{ getCategoryDisplayName(currentVideo.category) }}
            </span>
          </div>
        </div>
        </div>
      </div>
    </Teleport>

    <!-- 知识详情弹窗 -->
    <div class="dialog-overlay" v-show="dialogVisible" @click="closeDialog"></div>
    <div class="dialog-content" v-show="dialogVisible">
      <div class="dialog-body">
        <!-- 将关闭按钮移动到图片容器内 -->
        <div class="dialog-image" v-if="currentCard.image">
          <img :src="currentCard.image ? getFileUrl(currentCard.image) : ''" alt="知识详情图片" />
          <!-- 关闭按钮直接作为dialog-image的子元素 -->
          <div class="close-btn" @click="closeDialog" @mouseenter="handleCloseHover" @mouseleave="handleCloseLeave"></div>
        </div>
        <h2 class="dialog-title">{{ currentCard.title }}</h2>
        <p class="dialog-tag" :style="{ color: currentCard.categoryColor }">{{ getCategoryName(currentCard.category?.id) }}</p>
        <p class="dialog-text">{{ currentCard.content }}</p>
        <div class="related-recommend" v-if="getRelatedCards(currentCard).length > 0">
          <h4>相关推荐</h4>
          <div class="related-items">
            <div class="related-item" v-for="item in getRelatedCards(currentCard)" :key="item.id" @click="openRelatedCard(item)">
              <img :src="item.image ? getFileUrl(item.image) : ''" alt="相关推荐" class="related-img" />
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
import { Upload, ArrowRight, Close, VideoCamera, Share, VideoPlay, Document, Search, Clock, PriceTag, WarningFilled } from '@element-plus/icons-vue';
import {ElDialog, ElMessage} from 'element-plus';
import gsap from 'gsap';
import { useHealthData, CATEGORY_COLORS } from '@/js/HealthKnowledge.js';
import uploadAxios from "@/utils/uploadAxios";
import router from "@/router/index.js";
import { updateVideoDuration } from '@/api/healthKnowledge.js';
import healthKnowledge from '@/assets/picture/food/feedback.png';
import { getFileUrl } from '@/utils/filePath.js';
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

// Gemini 食物识别处理
const handleFileSelect = async (e) => {
  const file = e.target.files[0];
  if (!file) return;

  // 验证文件类型
  if (!file.type.match(/^image\/(jpeg|jpg|png)$/)) {
    ElMessage.error('仅支持 JPEG、PNG 格式的图片');
    e.target.value = '';
    return;
  }

  // 验证文件大小（限制为 5MB）
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB');
    e.target.value = '';
    return;
  }

  // 重置状态
  isProcessing.value = true;
  error.value = null;
  analysisResult.value = null;
  currentLoadingPhrase.value = 0;

  // 显示预览图片
  const reader = new FileReader();
  reader.onload = (event) => {
    state.uploadedImage = event.target.result;
  };
  reader.readAsDataURL(file);

  // 开始加载动画
  const loadingInterval = setInterval(() => {
    currentLoadingPhrase.value = (currentLoadingPhrase.value + 1) % loadingPhrases.value.length;
  }, 1500);

  try {
    // 创建 FormData
    const formData = new FormData();
    formData.append('file', file);

    // 调用后端 Gemini API
    const response = await uploadAxios.post('/api/food/geminiAnalyze', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      },
      timeout: 30000 // 30秒超时
    });

    clearInterval(loadingInterval);

    // 处理响应（uploadAxios 拦截器已返回 response.data）
    if (response && response.success && response.code === '200') {
      const data = response.data;
      
      // 解析分析结果
      analysisResult.value = {
        foodName: data.foodName || '未知食物',
        calories: data.nutrition?.calories || null,
        protein: data.nutrition?.protein || null,
        fat: data.nutrition?.fat || null,
        carbs: data.nutrition?.carbs || null,
        fiber: data.nutrition?.fiber || null
      };

      if (data.foodName && data.foodName !== '未知食物') {
        ElMessage.success('食物识别成功');
      } else {
        ElMessage.warning('未能识别出食物，请尝试上传更清晰的食物图片');
      }
    } else {
      throw new Error(response?.message || '食物识别失败');
    }
  } catch (err) {
    clearInterval(loadingInterval);
    console.error('Gemini 识别失败:', err);
    
    // 解析错误信息
    let errorMessage = '食物识别失败，请稍后重试';
    
    if (err.response?.data?.message) {
      errorMessage = err.response.data.message;
    } else if (err.message) {
      errorMessage = err.message;
    }
    
    // 检查是否是余额不足错误
    if (errorMessage.includes('余额不足') || errorMessage.includes('insufficient credit')) {
      errorMessage = 'Clarifai 账户余额不足，请联系管理员充值后继续使用';
      ElMessage.warning({
        message: errorMessage,
        duration: 5000,
        showClose: true
      });
    } else {
      ElMessage.error(errorMessage);
    }
    
    error.value = errorMessage;
  } finally {
    isProcessing.value = false;
    // 清空文件选择，以便下次可以再次触发change事件
    e.target.value = '';
  }
};

const handleFile = async (file) => {
  // 兼容旧接口调用
  if (!file) return;
  
  // 创建模拟事件对象
  const mockEvent = {
    target: {
      files: [file],
      value: ''
    }
  };
  
  await handleFileSelect(mockEvent);
};
// 使用组合式函数获取数据
const {
  categories,
  categoriesLoading,
  categoriesError,
  cards,
  cardsLoading,
  cardsError,
  cardsTotal,
  cardsPageNum,
  cardsPageSize,
  videos,
  videosLoading,
  videosError,
  videosTotal,
  videosPageNum,
  videosPageSize,
  activeCategory,
  filteredCards,
  state,
  defaultFoodImg,
  handleCategoryChange,
  handleUpload,
  fetchKnowledgeCards,
  fetchRecommendedVideos
} = useHealthData();

// 弹窗状态
const dialogVisible = ref(false);
const currentCard = ref({});
const dialogIsAnimating = ref(false); // 动画状态标识

// 卡片悬停状态
const hoveredIndex = ref(-1);

// 内容类型切换
const contentType = ref('cards'); // 'cards' 或 'videos'

// 搜索功能
const searchKeyword = ref('');
const isSearching = ref(false);

// 分页后的数据 - 直接使用API返回的数据，不需要前端分页
const paginatedCards = computed(() => {
  return cards.value;  // 直接使用API返回的当前页数据
});

const paginatedVideos = computed(() => {
  return videos.value;  // 直接使用API返回的当前页数据
});

// 辅助函数：获取分类名称
const getCategoryName = (categoryId) => {
  return categories.value.find(c => c.id === categoryId)?.name || '';
};

// 获取相关推荐卡片（同分类的其他卡片，最多3个）
const getRelatedCards = (currentCard) => {
  if (!currentCard || !currentCard.category) return [];
  
  // 从所有卡片中筛选同分类的卡片，排除当前卡片
  const relatedCards = cards.value.filter(card => 
    card.category && 
    card.category.id === currentCard.category.id && 
    card.id !== currentCard.id
  );
  
  // 按浏览量排序，取前3个
  return relatedCards
    .sort((a, b) => (b.views || 0) - (a.views || 0))
    .slice(0, 3);
};

// 点击相关推荐卡片 - 优化版
const openRelatedCard = (card) => {
  if (dialogIsAnimating.value) return; // 防止重复点击
  
  closeDialog(); // 先关闭当前弹窗
  
  // 等待关闭动画完成后再打开新弹窗，提供流畅过渡
  setTimeout(() => {
    openDialog(card); // 打开新卡片弹窗
  }, 300); // 确保关闭动画完成
};

// 自定义分类切换处理，确保重置分页
const handleCategoryChangeWithPagination = (categoryId) => {
  handleCategoryChange(categoryId);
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
const videoPlayer = ref(null);

// 打开视频弹窗
const openVideoDialog = (video) => {
  console.log('打开视频弹窗，视频数据:', video);
  console.log('视频URL:', video.url);
  
  currentVideo.value = {
    ...video,
    url: video.url || '',
    actualDuration: null // 实际视频时长，从视频元素获取
  };
  
  videoDialogVisible.value = true;
  
  // 调试信息
  console.log('当前视频对象:', currentVideo.value);
  console.log('弹窗是否显示:', videoDialogVisible.value);
  
  // 如果视频URL为空，显示提示
  if (!video.url) {
    ElMessage.warning('该视频暂未上传视频文件');
  }
};

// 关闭视频弹窗
const closeVideoDialog = () => {
  console.log('关闭视频弹窗，当前状态:', videoDialogVisible.value);
  videoDialogVisible.value = false;
  currentVideo.value = {};
  
  // 强制更新DOM，确保v-show生效
  setTimeout(() => {
    console.log('关闭后状态:', videoDialogVisible.value);
    // 如果还是显示，强制移除
    const overlay = document.querySelector('.video-dialog-overlay');
    if (overlay && overlay.style) {
      overlay.style.display = 'none';
    }
  }, 0);
};

// 处理关闭按钮点击（确保事件正确触发）
const handleCloseVideo = (event) => {
  console.log('点击关闭按钮', event);
  if (event) {
    event.preventDefault();
    event.stopPropagation();
    event.stopImmediatePropagation();
  }
  
  // 直接设置状态
  videoDialogVisible.value = false;
  currentVideo.value = {};
  
  // 强制移除DOM元素
  setTimeout(() => {
    const overlay = document.querySelector('.video-dialog-overlay');
    if (overlay) {
      overlay.remove();
    }
  }, 100);
};

// 内容类型切换
const switchContentType = (type) => {
  contentType.value = type;
  // 切换内容类型时重新获取数据
  if (type === 'cards') {
    fetchKnowledgeCards(activeCategory.value, 1, cardsPageSize.value);
  } else if (type === 'videos') {
    fetchRecommendedVideos(activeCategory.value, 1, videosPageSize.value);
  }
  // 滚动到页面顶部
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

// 卡片分页事件处理
const handleCardsPageSizeChange = (newSize) => {
  // 重新获取数据，使用当前选中的分类ID
  fetchKnowledgeCards(activeCategory.value, 1, newSize);
};

const handleCardsPageChange = (newPage) => {
  // 重新获取数据，使用当前选中的分类ID
  fetchKnowledgeCards(activeCategory.value, newPage, cardsPageSize.value);
  // 滚动到页面顶部
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

// 视频分页事件处理
const handleVideosPageSizeChange = (newSize) => {
  // 重新获取数据，使用当前选中的分类ID
  fetchRecommendedVideos(activeCategory.value, 1, newSize);
};

const handleVideosPageChange = (newPage) => {
  // 重新获取数据，使用当前选中的分类ID
  fetchRecommendedVideos(activeCategory.value, newPage, videosPageSize.value);
  // 滚动到页面顶部
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

const bgImageUrl = ref(healthKnowledge) // 使用 feedback.png 背景

const isLoggedIn = ref(false) // 用户登录状态
// 检查登录状态
const checkLoginStatus = () => {
  const token = sessionStorage.getItem('token')
  isLoggedIn.value = token ? true : false

    // 已登录用户跳转到详细分析页面
    router.push('/foodAnalyzer');

}

// 搜索处理
const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词');
    return;
  }
  
  isSearching.value = true;
  
  // 根据当前内容类型进行搜索
  if (contentType.value === 'cards') {
    // 搜索健康卡片
    fetchKnowledgeCards(activeCategory.value, 1, cardsPageSize.value, searchKeyword.value);
  } else if (contentType.value === 'videos') {
    // 搜索健康视频
    fetchRecommendedVideos(activeCategory.value, 1, videosPageSize.value, searchKeyword.value);
  }
  
  // 滚动到内容区域
  setTimeout(() => {
    const contentSection = document.querySelector('.main-content');
    if (contentSection) {
      contentSection.scrollIntoView({ behavior: 'smooth' });
    }
    isSearching.value = false;
  }, 500);
};

// 视频加载错误处理
const handleVideoError = (event) => {
  console.error('视频加载失败:', event);
  ElMessage.error('视频加载失败，请检查视频文件是否存在');
};

// 视频开始加载
const handleVideoLoadStart = () => {
  console.log('视频开始加载:', currentVideo.value.url);
};

// 视频元数据加载完成（可以获取时长）
const handleVideoMetadataLoaded = async (event) => {
  const video = event.target;
  if (video && !isNaN(video.duration) && isFinite(video.duration)) {
    const duration = video.duration; // 秒数
    currentVideo.value.actualDuration = duration;
    console.log('视频实际时长:', duration, '秒');
    
    // 格式化时长并更新到数据库
    const formattedDuration = formatVideoDuration(duration);
    await updateVideoDurationToDatabase(currentVideo.value.id, formattedDuration);
  }
};

// 视频时长变化
const handleVideoDurationChange = async (event) => {
  const video = event.target;
  if (video && !isNaN(video.duration) && isFinite(video.duration)) {
    const duration = video.duration; // 秒数
    if (!currentVideo.value.actualDuration || currentVideo.value.actualDuration !== duration) {
      currentVideo.value.actualDuration = duration;
      console.log('视频时长更新:', duration, '秒');
      
      // 格式化时长并更新到数据库
      const formattedDuration = formatVideoDuration(duration);
      await updateVideoDurationToDatabase(currentVideo.value.id, formattedDuration);
    }
  }
};

// 更新视频时长到数据库
const updateVideoDurationToDatabase = async (videoId, duration) => {
  if (!videoId || !duration || duration === '未知') {
    console.warn('无法更新视频时长：缺少必要参数', { videoId, duration });
    return;
  }
  
  // 检查是否已经是最新的（避免重复更新）
  if (currentVideo.value.duration === duration) {
    console.log('视频时长已是最新，跳过更新');
    return;
  }
  
  try {
    console.log('开始更新视频时长到数据库，ID:', videoId, '时长:', duration);
    
    // 调用后端API更新数据库
    const updatedVideo = await updateVideoDuration(videoId, duration);
    
    // 更新当前视频对象的duration字段
    if (updatedVideo && updatedVideo.duration) {
      currentVideo.value.duration = updatedVideo.duration;
      // 同时更新actualDuration，确保显示一致
      currentVideo.value.actualDuration = null; // 清空，使用duration字段
      console.log('视频时长已更新到数据库:', updatedVideo.duration);
      
      // 更新列表中的视频数据（如果存在）
      const videoIndex = videos.value.findIndex(v => v.id === videoId);
      if (videoIndex !== -1) {
        videos.value[videoIndex].duration = updatedVideo.duration;
        console.log('已更新列表中的视频时长');
      }
    }
  } catch (error) {
    console.error('更新视频时长到数据库失败:', error);
    // 不显示错误提示，避免影响用户体验
  }
};

// 格式化视频时长
const formatVideoDuration = (duration) => {
  if (!duration) return '未知';
  
  // 如果已经是格式化后的字符串（如 "21:30"），直接返回
  if (typeof duration === 'string' && duration.includes(':')) {
    return duration;
  }
  
  // 如果是数字（秒数），转换为 MM:SS 或 HH:MM:SS 格式
  let seconds = 0;
  if (typeof duration === 'number') {
    seconds = Math.floor(duration);
  } else if (typeof duration === 'string') {
    seconds = parseInt(duration) || 0;
  }
  
  if (seconds <= 0) return '未知';
  
  const hours = Math.floor(seconds / 3600);
  const minutes = Math.floor((seconds % 3600) / 60);
  const secs = seconds % 60;
  
  if (hours > 0) {
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
  } else {
    return `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
  }
};

// 获取分类显示名称
const getCategoryDisplayName = (category) => {
  if (!category) return '健康科普';
  
  // 如果是对象，提取name字段
  if (typeof category === 'object') {
    return category.name || category.categoryName || '健康科普';
  }
  
  // 如果是字符串，直接返回
  if (typeof category === 'string') {
    return category;
  }
  
  return '健康科普';
};

// 处理上传功能禁用
const handleUploadDisabled = () => {
  ElMessage.warning('该功能维护中');
};

</script>

<style  scoped>
@import "@/assets/scss/healthKnowledge.css";
</style>