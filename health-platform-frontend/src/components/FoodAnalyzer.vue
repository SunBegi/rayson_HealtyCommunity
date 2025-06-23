<template>
  <div class="food-analyzer" :style="{ backgroundImage: `url(${bgImageUrl})` }">
    <header class="gradient-bg fade-in">
      <div class="container">
        <h1 class="logo slide-up">
          <i class="fas fa-utensils"></i> 食物营养分析
          <span class="subtext"> powered by <strong>百度云AI</strong> & <strong>Edamam</strong></span>
        </h1>
        <p class="tagline slide-up-delay">
          上传食物图片，获取Edamam权威营养数据（覆盖200,000+食物）
        </p>
      </div>
    </header>

    <div class="main-container">
      <!-- 上传区域及示例选择（占53%） -->
      <div class="upload-section" style="flex: 53%; margin-right: 2%;">
        <div class="upload-left">
          <div class="upload-card fade-in">
            <div class="upload-illustration">
              <img src="https://picsum.photos/id/431/300/200" alt="上传图片" style="width: 250px;height: 150px">
            </div>
            <h3>快速分析食物营养(默认100g)</h3>
            <p class="subtext">支持PNG/JPG/JPEG格式，建议图片清晰展示食物全貌</p>
            <div class="upload-actions">
              <input
                  type="file"
                  id="fileInput"
                  accept="image/png, image/jpeg, image/jpg"
                  @change="handleFileSelect"
                  class="hidden"
              >
              <label for="fileInput" class="custom-file-btn">
                <i class="fas fa-cloud-upload-alt"></i> 上传食物图片
              </label>
            </div>
          </div>
          <!-- 加载状态 -->
          <div class="loading-overlay" v-if="isProcessing">
            <div class="spinner"></div>
            <p class="loading-text">
              正在分析营养成分（Edamam数据库查询中...）
            </p>
          </div>
          <!-- 错误提示 -->
          <div class="error-card fade-in" v-if="error">
            <div class="error-icon">
              <i class="fas fa-exclamation-triangle"></i>
            </div>
            <div class="error-content">
              <h4>操作失败</h4>
              <p>{{ error }}</p>
              <p class="subtext">请检查图片格式或重试</p>
            </div>
          </div>
        </div>

        <!-- 示例选择区域 -->
        <div class="example-grid fade-in" style="margin-top: 2rem;">
          <div
              class="example-card"
              v-for="(example, index) in fixedExamples"
              :key="index"
              @click="selectExample(example)"
          >
            <div class="example-image">
              <img :src="example.image" alt="示例图片">
              <div class="example-hover">
                <i class="fas fa-eye"></i>
              </div>
            </div>
            <h4>{{ example.name }}</h4>
          </div>
        </div>
      </div>

      <!-- 结果展示区域（占45%） -->
      <div class="result-container" style="flex: 45%; border-radius: 1rem; box-shadow: 0 4px 16px rgba(0,0,0,0.1); padding: 2rem;">
        <div class="upload-right fade-in" v-show="result || placeholderVisible">
          <!-- 初始占位内容 -->
          <div v-if="!result" class="placeholder-content">
            <div class="food-image placeholder">
              <p>请上传图片或选择示例</p>
            </div>
            <div class="food-info placeholder">
              <h2>营养分析结果</h2>
              <p class="subtext">点击左侧示例或上传图片开始分析</p>
            </div>
          </div>

          <!-- 结果内容 -->
          <div v-else class="result-card">
            <div class="result-header">
              <div class="food-image">
                <img :src="result.imageUrl || placeholderImage" alt="食物图片">
              </div>
              <div class="food-info">
                <h2>{{ result.data.foodName }}</h2>
                <div class="source-badge">
                  <i class="fas fa-database"></i> Edamam营养数据库
                </div>
              </div>
            </div>
            <div class="nutrition-chart">
              <div
                  class="nutrient"
                  v-for="nutrient in nutrients"
                  :key="nutrient.key"
              >
                <div class="circle-icon" :style="{ background: nutrient.color }">
                  <i :class="nutrient.icon"></i>
                </div>
                <div class="nutrient-info">
                  <h5>{{ nutrient.name }}</h5>
                  <p class="value">{{ result.data.nutrition[nutrient.key] || '0.00' }}</p>
                  <p class="unit">{{ nutrient.unit }}</p>
                </div>
              </div>
            </div>
            <div class="health-tip">
              <i class="fas fa-heart"></i>
              <p>{{ result.data.health.advice }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

<!--    <footer class="gradient-bg fade-in">
      <div class="container">
        <p>数据来源：<a href="https://www.edamam.com/" target="_blank">Edamam</a> & 百度云AI</p>
        <p>© 2025 食物营养分析平台 | 支持200,000+食物查询</p>
      </div>
    </footer>-->
  </div>
</template>

<script setup>
import { ref, onUnmounted } from 'vue';
import food1 from "@/assets/picture/food/food1.png"
import food2 from "@/assets/picture/food/food2.png"
import food3 from "@/assets/picture/food/food3.png"
import food4 from "@/assets/picture/food/food4.png"
import food5 from "@/assets/picture/food/food5.png"
import food6 from "@/assets/picture/food/foodPiEge.png"
import axios from "@/utils/axios.js";
// 新增：占位内容可见状态
const placeholderVisible = ref(true);

const isProcessing = ref(false);
const error = ref(null);
const result = ref(null);
const placeholderImage = 'https://via.placeholder.com/300x200/EEE/999?text=Food+Placeholder';
let uploadedImageUrl = null;
const bgImageUrl = ref('https://picsum.photos/id/292/1920/1080'); // 使用picsum示例背景

// 示例数据
const fixedExamples = ref([
  {
    name: "番茄炒蛋",
    image: food1,
    nutrition: {
      calories: 240,
      protein: 12,
      fat: 15,
      saturatedFat: 2.1,
      fapU: 8.5,
      carbs: 18,
      fiber: 2,
      sugar: 5
    },
    health: {
      healthy: true,
      advice: "营养均衡，适合日常饮食"
    }
  },
  {
    name: "牛排意面",
    image: food2,
    nutrition: {
      calories: 580,
      protein: 30,
      fat: 22,
      saturatedFat: 7.5,
      fapU: 12.0,
      carbs: 60,
      fiber: 4,
      sugar: 3
    },
    health: {
      healthy: false,
      advice: "高热量，建议适量食用"
    }
  },
  {
    name: "蔬菜沙拉",
    image: food3,
    nutrition: {
      calories: 150,
      protein: 5,
      fat: 8,
      saturatedFat: 1.0,
      fapU: 5.0,
      carbs: 18,
      fiber: 6,
      sugar: 4
    },
    health: {
      healthy: true,
      advice: "低卡高纤维，推荐减脂期食用"
    }
  },
  {
    name: "水果酸奶",
    image: food4,
    nutrition: {
      calories: 280,
      protein: 10,
      fat: 5,
      saturatedFat: 3.0,
      fapU: 1.0,
      carbs: 50,
      fiber: 3,
      sugar: 35
    },
    health: {
      healthy: true,
      advice: "富含蛋白质，但糖分较高，建议搭配坚果"
    }
  },
  {
    name: "皮蛋瘦肉粥",
    image: food6,
    nutrition: {
      calories: 320,
      protein: 15,
      fat: 8,
      saturatedFat: 2.5,
      fapU: 4.0,
      carbs: 45,
      fiber: 2,
      sugar: 2
    },
    health: {
      healthy: true,
      advice: "易消化，适合早餐食用"
    }
  },
  {
    name: "芝士汉堡",
    image: food5,
    nutrition: {
      calories: 750,
      protein: 25,
      fat: 40,
      saturatedFat: 15.0,
      fapU: 20.0,
      carbs: 55,
      fiber: 3,
      sugar: 8
    },
    health: {
      healthy: false,
      advice: "高热量高脂肪，建议偶尔食用"
    }
  }
]);

// 营养成分配置
const nutrients = ref([
  { key: 'calories', name: '热量', unit: '千卡', icon: 'fas fa-fire', color: '#FF5252' },
  { key: 'protein', name: '蛋白质', unit: '克', icon: 'fas fa-drumstick-bite', color: '#4CAF50' },
  { key: 'fat', name: '脂肪', unit: '克', icon: 'fas fa-bacon', color: '#FF9800' },
  { key: 'carbohydrates', name: '碳水化合物', unit: '克', icon: 'fas fa-bread-slice', color: '#2196F3' },
  { key: 'fiber', name: '膳食纤维', unit: '克', icon: 'fas fa-leaf', color: '#8BC34A' },
  { name: "糖分", key: "sugar", unit: "g", icon: "fas fa-candy-cane", color: "#FFCC33" }
]);

const handleFileSelect = (e) => {
  const file = e.target.files[0];
  if (file) {
    placeholderVisible.value = false; // 开始处理时隐藏占位
    handleFile(file);
    uploadedImageUrl = URL.createObjectURL(file);
    onUnmounted(() => URL.revokeObjectURL(uploadedImageUrl));
  }
};

const handleFile = async (file) => {
  // 重置状态
  isProcessing.value = true;
  error.value = null;
  result.value = null;
  placeholderVisible.value = false; // 隐藏占位内容

  try {
    // 创建FormData并添加文件
    const formData = new FormData();
    formData.append('file', file);

    // 发送真实API请求
    const response = await axios.post("/api/food/recognize",formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
      },
      timeout: 10000, // 10秒超时
    });

    // 解析后端Result结构
    if (!response.success) {
      throw new Error(response.message || '食物分析失败');
    }

    // 提取关键数据
    const { foodName, nutrition, health } = response.data;
    result.value = {
      data: {
        foodName,
        nutrition: {
          // 注意：需与后端返回字段匹配（如后端返回的是字符串需转换为数字）
          calories: nutrition.calories || 0,
          protein: nutrition.protein || 0,
          fat: nutrition.fat || 0,
          carbs: nutrition.carbs || 0, // 假设后端字段为carbs（对应碳水化合物）
          fiber: nutrition.fiber || 0,
          sugar: nutrition.sugar || 0,
        },
        health: {
          healthy: health.healthy,
          advice: health.advice,
        },
      },
      imageUrl: URL.createObjectURL(file), // 显示上传的图片
    };

  } catch (err) {
    console.error('食物分析API调用失败:', err);
    error.value = err.message || '无法连接到食物分析服务';
    placeholderVisible.value = true; // 错误时恢复占位
  } finally {
    isProcessing.value = false;
  }
};

const selectExample = (example) => {
  placeholderVisible.value = false; // 选择示例时隐藏占位
  result.value = {
    data: {
      foodName: example.name,
      nutrition: example.nutrition,
      health: example.health
    },
    imageUrl: example.image
  };
};


</script>

<style scoped>
/* 全局样式 */
.food-analyzer {
  min-height: 100vh;
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  padding-bottom: 3rem;
  width: 1600px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;

}

.hidden {
  display: none;
}

.gradient-bg {
  background: linear-gradient(135deg, rgba(189, 85, 85, 0.5) 0%, rgba(83, 189, 96, 0.8) 50%);
  color: white;
}

.fade-in {
  animation: fadeIn 0.5s ease-in-out;
}

.slide-up {
  animation: slideUp 0.5s ease-out;
}

.slide-up-delay {
  animation: slideUp 0.7s ease-out 0.1s;
  animation-fill-mode: backwards;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { transform: translateY(20px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

/* 头部样式 */
header {
  padding: 3rem 0;
  margin-bottom: 2rem;
  text-align: center;
}

.logo {
  font-size: 2.5rem;
  margin-bottom: 1rem;
}

.logo i {
  margin-right: 0.5rem;
}

.subtext {
  font-size: 0.9rem;
  opacity: 0.8;
}

.tagline {
  font-size: 1.2rem;
  max-width: 600px;
  margin: 0 auto;
}

/* 主要内容布局 */
.main-container {
  display: flex;
  max-width: 1200px;
  margin: 0 auto;

  min-height: calc(100vh - 260px);
  margin-bottom: 3rem;
}

/* 上传区域样式 */
.upload-section {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.upload-card {
  background: linear-gradient(135deg, rgba(250, 204, 204, 0.5) 0%, rgba(228, 255, 231, 0.8) 50%);
  border-radius: 1rem;
  padding: 2rem;
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  text-align: center;
  transition: transform 0.3s ease;
}

.upload-card:hover {
  transform: translateY(-5px);
}

.upload-illustration {
  margin-bottom: 1.5rem;
}

.upload-illustration img {
  width: 100px;
  height: 100px;
  object-fit: contain;
}

.upload-actions {
  margin-top: 1.5rem;
}

.custom-file-btn {

  background: linear-gradient(135deg, rgb(167, 238, 168,0.5) 0%, rgb(94, 210, 169) 50%);
  color: white;
  padding: 0.75rem 1.5rem;
  border-radius: 0.5rem;
  cursor: pointer;
  display: inline-block;
  transition: all 0.3s ease;
}

.custom-file-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(106, 17, 203, 0.3);
}

.custom-file-btn i {
  margin-right: 0.5rem;
}

/* 示例网格样式 */
.example-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 1.5rem;
}

.example-card {
  background: white;
  border-radius: 0.75rem;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
}

.example-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 16px rgba(0,0,0,0.12);
}

.example-image {
  height: 150px;
  position: relative;
  overflow: hidden;
}

.example-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.example-card:hover .example-image img {
  transform: scale(1.05);
}

.example-hover {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.example-card:hover .example-hover {
  opacity: 1;
}

.example-hover i {
  color: white;
  font-size: 1.5rem;
}

.example-card h4 {
  padding: 1rem;
  text-align: center;
  margin: 0;
  font-size: 1rem;
}

/* 加载状态样式 */
.loading-overlay {
  position: fixed;
  inset: 0;
  background: rgba(255, 255, 255, 0.85);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 10;
}

.spinner {
  width: 50px;
  height: 50px;
  border: 3px solid rgba(106, 17, 203, 0.3);
  border-radius: 50%;
  border-top-color: #6a11cb;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  color: #6a11cb;
  font-size: 1.1rem;
}

/* 错误提示样式 */
.error-card {
  background: #fff5f5;
  border-radius: 0.75rem;
  padding: 1.5rem;
  display: flex;
  align-items: center;
  border-left: 4px solid #ff4d4f;
}

.error-icon {
  font-size: 2rem;
  color: #ff4d4f;
  margin-right: 1rem;
}

.error-content h4 {
  margin: 0 0 0.5rem 0;
  color: #ff4d4f;
}

.error-content p {
  margin: 0;
}

/* 结果展示区域样式 */
.result-container {
  background: linear-gradient(135deg, rgba(250, 204, 204, 0.5) 0%, rgba(228, 255, 231, 0.8) 50%);
  display: flex;
  flex-direction: column;
  gap: 1.5rem;

}

.placeholder-content {
  text-align: center;
  padding: 2rem;
  min-height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.placeholder-content .food-image {
  width: 100%;
  max-width: 300px;
  height: 200px;
  border-radius: 0.75rem;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 1.5rem;
}

.placeholder-content .food-info {
  text-align: center;
}

.result-card {
  background: linear-gradient(135deg, rgba(38, 164, 29, 0.5) 0%, rgba(255,255,255,0.5) 50%);
  border-radius: 1rem;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
  flex: 1;
  display: flex;
  flex-direction: column;
}

.result-header {
  display: flex;
  gap: 1.5rem;
  padding: 2rem;
  border-bottom: 1px solid #f0f0f0;
}

.food-image {
  width: 120px;
  height: 120px;
  border-radius: 0.75rem;
  overflow: hidden;
  flex-shrink: 0;
}

.food-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.food-info {
  flex: 1;
}

.food-info h2 {
  margin: 0 0 0.5rem 0;
  font-size: 1.5rem;
}

.source-badge {
  background: #f0f2f5;
  color: #666;
  display: inline-flex;
  align-items: center;
  padding: 0.3rem 0.75rem;
  border-radius: 999px;
  font-size: 0.85rem;
}

.source-badge i {
  margin-right: 0.5rem;
}

.nutrition-chart {

  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 1.5rem;
}

.nutrient {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem;
  border-radius: 0.75rem;
  transition: all 0.3s ease;
}

.nutrient:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}

.circle-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.nutrient-info {
  flex: 1;
}

.nutrient-info h5 {
  margin: 0 0 0.25rem 0;
  font-size: 1rem;
  color: #333;
}

.nutrient-info .value {
  font-size: 1.2rem;
  font-weight: bold;
  margin: 0;
}

.nutrient-info .unit {
  font-size: 0.9rem;
  color: #666;
  margin: 0;
}

.health-tip {
  background: #e8f5e9;
  color: #2e7d32;
  padding: 1.5rem;
  margin: 0 2rem 2rem 2rem;
  border-radius: 0.75rem;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.health-tip i {
  font-size: 1.5rem;
  flex-shrink: 0;
}

.health-tip p {
  margin: 0;
}

/* 页脚样式 */
footer {
  padding: 2rem 0;
  text-align: center;
}

footer p {
  margin: 0.5rem 0;
}

footer a {
  color: white;
  text-decoration: underline;
}
</style>