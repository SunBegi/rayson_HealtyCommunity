<template>

  <div class="meal-planner-container" :style="{ backgroundImage: `url(${bgImageUrl})` }">
    <!-- 步骤导航 -->
    <div class="page-introduction">
      <div class="intro-content">
        <h1 class="intro-title">个性化膳食计划生成器</h1>
        <p class="intro-description" style="color: #bd3535">
          只需四个步骤，基于您的身体数据和饮食偏好生成科学膳食方案，
          支持营养过滤、餐段配置和多格式导出，助力健康饮食管理。
        </p>
        <div class="intro-features">
          <div class="feature-item">
            <div class="feature-icon">
              <img src="@/assets/picture/icon/user.png" alt="个人信息" class="feature-image">
            </div>
            <div class="feature-text">
              <h3 class="feature-title">精准身体数据录入</h3>
              <p class="feature-desc">输入身高、体重、年龄等信息，系统自动计算基础代谢与热量需求</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <img src="@/assets/picture/icon/calendar.png" alt="膳食计划" class="feature-image">
            </div>
            <div class="feature-text">
              <h3 class="feature-title">灵活天数与餐段设置</h3>
              <p class="feature-desc">自定义1-7天计划周期，自由选择早/中/晚餐组合，适配个人作息</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <img src="@/assets/picture/icon/filter.png" alt="饮食筛选" class="feature-image">
            </div>
            <div class="feature-text">
              <h3 class="feature-title">智能饮食偏好筛选</h3>
              <p class="feature-desc">支持过敏食材、饮食模式（如素食）和健康目标（如减重）筛选</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">
              <img src="@/assets/picture/icon/food.png" alt="餐段配置" class="feature-image">
            </div>
            <div class="feature-text">
              <h3 class="feature-title">个性化餐段菜品配置</h3>
              <p class="feature-desc">为每个餐段单独设置菜品类型偏好，生成更符合口味的膳食方案</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 步骤内容 -->
    <div class="step-content">
      <!-- 步骤0: 个人基础信息 -->
      <div v-if="currentStep === 0" class="form-section animate-fade-in">
        <div class="section-header">
          <h3 class="section-title">个人基础信息</h3>
          <div class="section-subtitle">填写您的基本信息，帮助我们为您定制更适合的膳食计划</div>
        </div>
        <div class="form-card">
          <el-form :model="form.profile" label-width="120px" class="custom-form">
            <el-form-item label="性别" :label-width="formWidth">
              <el-select v-model="form.profile.gender" class="custom-select">
                <el-option label="男" value="male"></el-option>
                <el-option label="女" value="female"></el-option>
              </el-select>
            </el-form-item>
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="身高(cm)" :label-width="formWidth">
                  <el-input v-model.number="form.profile.height" placeholder="请输入身高" class="custom-input"></el-input>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="体重(kg)" :label-width="formWidth">
                  <el-input v-model.number="form.profile.weight" placeholder="请输入体重" class="custom-input"></el-input>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="年龄" :label-width="formWidth">
                  <el-input v-model.number="form.profile.age" placeholder="请输入年龄" class="custom-input"></el-input>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="活动水平" :label-width="formWidth">
                  <el-select v-model="form.profile['activity-level']" class="custom-select">
                    <el-option
                        v-for="item in edamamLabels.activityLevels"
                        :key="item.value"
                        :label="item.label"
                        :value="item.value"
                    ></el-option>
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
        <div class="step-buttons">
          <el-button @click="currentStep = 1" class="btn-next">
            下一步 <span class="btn-icon">→</span>
          </el-button>
        </div>
      </div>

      <!-- 步骤1: 每日膳食规划 -->
      <div v-else-if="currentStep === 1" class="form-section animate-fade-in">
        <div class="section-header">
          <h3 class="section-title">每日膳食规划</h3>
          <div class="section-subtitle">设置您的膳食规划天数和每日需要的餐段</div>
        </div>
        <div class="form-card">
          <el-form label-width="120px" class="custom-form">
            <el-form-item label="规划天数" :label-width="formWidth">
              <el-select v-model="form.days" class="custom-select">
                <el-option v-for="n in 7" :key="n" :label="`${n}天`" :value="n"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="每日餐段" :label-width="formWidth">
              <el-checkbox-group v-model="form.meals" class="checkbox-group">
                <el-checkbox label="breakfast" class="custom-checkbox">
                  <div class="checkbox-content">
                    <img src="@/assets/picture/icon/breakfast.png" alt="早餐" class="checkbox-icon">
                    <span>早餐</span>
                  </div>
                </el-checkbox>
                <el-checkbox label="lunch" class="custom-checkbox">
                  <div class="checkbox-content">
                    <img src="@/assets/picture/icon/lunch.png" alt="午餐" class="checkbox-icon">
                    <span>午餐</span>
                  </div>
                </el-checkbox>
                <el-checkbox label="dinner" class="custom-checkbox">
                  <div class="checkbox-content">
                    <img src="@/assets/picture/icon/dinner.png" alt="晚餐" class="checkbox-icon">
                    <span>晚餐</span>
                  </div>
                </el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-form>
        </div>
        <div class="step-buttons">
          <el-button @click="currentStep = 0" class="btn-prev">上一步</el-button>
          <el-button @click="currentStep = 2" class="btn-next">
            下一步 <span class="btn-icon">→</span>
          </el-button>
        </div>
      </div>

      <!-- 步骤2: 全局筛选条件 -->
      <div v-else-if="currentStep === 2" class="form-section animate-fade-in">
        <div class="section-header">
          <h3 class="section-title">全局筛选条件</h3>
          <div class="section-subtitle">设置您的饮食偏好、过敏信息和营养需求</div>
        </div>
        <div class="form-card">
          <el-tabs v-model="activeTab" type="card" class="custom-tabs">
            <el-tab-pane label="过敏症" name="caution">
              <div class="tab-content">
                <div class="tab-header">
                  <h4 class="tab-title">食物过敏与禁忌</h4>
                  <p class="tab-description">选择您过敏或不食用的食物类型</p>
                </div>
                <div class="checkbox-grid">
                  <el-checkbox-group v-model="form.global.caution" class="checkbox-group">
                    <el-checkbox
                        v-for="item in edamamLabels.cautions"
                        :key="item.value"
                        :label="item.value"
                        class="custom-checkbox grid-item"
                    >

                        <div class="checkbox-card">
                          <span class="checkbox-card-label">{{ item.label }}</span>
                        </div>


                    </el-checkbox>
                  </el-checkbox-group>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="饮食" name="diet">
              <div class="tab-content">
                <div class="tab-header">
                  <h4 class="tab-title">饮食偏好</h4>
                  <p class="tab-description">选择您遵循的饮食模式或偏好</p>
                </div>
                <div class="checkbox-grid">
                  <el-checkbox-group v-model="form.global.diet" class="checkbox-group">
                    <el-checkbox
                        v-for="item in edamamLabels.diets"
                        :key="item.value"
                        :label="item.value"
                        class="custom-checkbox grid-item"
                    >
                        <div class="checkbox-card">
                          <span class="checkbox-card-label">{{ item.label }}</span>
                        </div>
                    </el-checkbox>
                  </el-checkbox-group>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="健康标签" name="health">
              <div class="tab-content">
                <div class="tab-header">
                  <h4 class="tab-title">健康目标</h4>
                  <p class="tab-description">选择您希望关注的健康目标或需求</p>
                </div>
                <div class="checkbox-grid">
                  <el-checkbox-group v-model="form.global.health" class="checkbox-group">
                    <el-checkbox
                        v-for="item in edamamLabels.healthLabels"
                        :key="item.value"
                        :label="item.value"
                        class="custom-checkbox grid-item"
                    >
                      <div class="checkbox-card">
                        <span class="checkbox-card-label">{{ item.label }}</span>
                      </div>
                    </el-checkbox>
                  </el-checkbox-group>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="卡路里" name="calorie">
              <div class="tab-content">
                <div class="tab-header">
                  <h4 class="tab-title">卡路里摄入范围</h4>
                  <p class="tab-description">设置您每日希望摄入的卡路里范围</p>
                </div>
                <div class="calorie-range-container">
                  <div class="calorie-input-group">
                    <el-input-number
                        v-model="form.global.calorie.min"
                        :min="0"
                        placeholder="最小卡路里"
                        class="custom-input-number"
                    ></el-input-number>
                    <span class="range-separator">~</span>
                    <el-input-number
                        v-model="form.global.calorie.max"
                        :min="0"
                        placeholder="最大卡路里"
                        class="custom-input-number"
                    ></el-input-number>
                  </div>
                  <div class="calorie-tip">
                    <i class="el-icon-info"></i>
                    <span>根据您的基础信息，推荐每日摄入约 {{ calculateRecommendedCalories() }} 卡路里</span>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
        <div class="step-buttons">
          <el-button @click="currentStep = 1" class="btn-prev">上一步</el-button>
          <el-button @click="currentStep = 3" class="btn-next">
            下一步 <span class="btn-icon">→</span>
          </el-button>
        </div>
      </div>

      <!-- 步骤3: 餐段允许的菜品类型 -->
      <div v-else-if="currentStep === 3" class="form-section animate-fade-in">
        <div class="section-header">
          <h3 class="section-title">餐段允许的菜品类型</h3>
          <div class="section-subtitle">为每个餐段选择您喜欢的菜品类型</div>
        </div>
        <div class="form-card">
          <el-tabs v-model="activeMealTab" type="card" class="custom-tabs">
            <el-tab-pane
                v-for="meal in form.meals"
                :key="meal"
                :label="formatSectionName(meal)"
                :name="meal"
            >
              <div class="tab-content">
                <div class="tab-header">
                  <h4 class="tab-title">{{ formatSectionName(meal) }}菜品偏好</h4>
                  <p class="tab-description">选择您希望在{{ formatSectionName(meal) }}中包含的菜品类型</p>
                </div>
                <div class="checkbox-grid">
                  <el-checkbox-group v-model="form.mealDishes[meal]" class="checkbox-group">
                    <el-checkbox
                        v-for="item in edamamLabels.mealDishes[meal]"
                        :key="item.value"
                        :label="item.value"
                        class="custom-checkbox grid-item"
                    >
                      <div class="checkbox-card">
                        <span class="checkbox-card-label">{{ item.label }}</span>
                      </div>
                    </el-checkbox>
                  </el-checkbox-group>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
        <div class="step-buttons">
          <el-button @click="currentStep = 2" class="btn-prev">上一步</el-button>
          <el-button type="primary" @click="submitPlan" class="btn-generate">
            <span class="btn-icon">✦</span> 生成膳食计划
          </el-button>
        </div>
      </div>
    </div>

    <!-- 结果展示 -->
    <div v-if="showResult" class="result-section animate-fade-in" ref="resultSectionRef" >
      <div class="result-header">
        <h2 class="result-title">生成的{{ form.days }}日膳食计划</h2>
        <div class="result-subtitle">根据您的偏好和需求，我们为您定制了以下膳食计划</div>
      </div>

      <!-- 加载状态 -->
      <div v-if="isLoading" class="loading-container">
        <div class="loading-spinner"></div>
        <p>正在生成膳食计划，请稍候...</p>
      </div>

      <!-- 错误状态 -->
      <div v-else-if="errorMessage" class="error-container">
        <div class="error-icon">
          <i class="el-icon-error-circle"></i>
        </div>
        <p class="error-message">{{ errorMessage }}</p>
        <el-button @click="tryAgain" class="retry-button">
          重试
        </el-button>
      </div>

      <!-- 结果内容 -->
      <div v-else-if="result && result.days" class="result-inner">
        <div class="result-actions">
          <div class="format-selector">
            <el-select v-model="downloadFormat" placeholder="选择下载格式">
              <el-option label="JSON" value="json"></el-option>
              <el-option label="CSV" value="csv"></el-option>
              <el-option label="PDF" value="pdf"></el-option>
            </el-select>
          </div>
          <el-button type="primary" @click="downloadMealPlan" class="download-button">
            <i class="el-icon-download"></i> 下载膳食计划
          </el-button>
        </div>

        <!-- 优化后的日期卡片布局 -->
        <div
            v-for="(dayData, dayKey) in getSortedDays()"
            :key="dayKey"
            class="day-card animate-slide-in"
            @mouseenter="handleDayEnter(dayKey)"
            @mouseleave="handleDayLeave(dayKey)"
        >
          <div class="day-header" @click="toggleDay(dayKey)">
            <h3 class="day-title">
              第{{ getDayNumber(dayKey) }}天
            </h3>
            <div class="day-badge">{{ expandedDays.includes(dayKey) ? "收起" : "展开" }}</div>
          </div>

          <div class="day-content" v-show="expandedDays.includes(dayKey)" :class="{ 'expanded': expandedDays.includes(dayKey) }">
            <!-- 按天展示，早午晚餐并排布局 -->
            <div v-if="hasMealData(dayData.meals)" class="meal-sections">
              <div class="days-title">
                <h3 class="day-meals-title">每日膳食详情</h3>
              </div>
              <div class="meals-row">
                <!-- 早餐/午餐/晚餐并排显示 -->
                <div
                    v-for="meal in form.meals"
                    :key="meal"
                    class="meal-column"
                >
                  <div class="meal-section-header">
                    <h4 class="meal-title">
                      <img :src="mealIconMap[meal]" alt="{{ formatSectionName(meal) }}图标" style="width: 50px;height: 50px" />
                      {{ formatSectionName(meal) }}
                    </h4>
                  </div>

                  <div class="meal-items">
                    <!-- 紧凑卡片布局 -->
                    <template v-if="dayData.meals[meal] && dayData.meals[meal].length">
                      <div
                          v-for="(item, index) in dayData.meals[meal]"
                          :key="index"
                          class="meal-card"
                          @mouseenter="handleItemEnter(index)"
                          @mouseleave="handleItemLeave(index)"
                      >
                        <div class="card-container" style="height: 306px;">
                          <div class="card-image">
                            <img
                                :src="getValidImageUrl(item.imageUrl, index)"
                                alt="餐品图片"
                                class="meal-image"
                                @error="handleImageError"
                                style="width: 320px;height: 150px;border-radius: 20px;"
                            />
                            <div class="calorie-badge">{{ item.calories.toFixed(0) }} kcal</div>
                          </div>

                          <div class="card-info">

                            <h5 class="item-label">{{ item.label || '无菜品名称' }}</h5>
                            <div class="diet-labels">
                              <span
                                  v-for="label in (item.dietLabels || [])"
                                  :key="label"
                                  class="diet-tag"
                              >{{ label }}</span>
                            </div>
                            <div class="nutrients">
                              <div class="nutrient-group">
                                <div class="nutrient-item">
                                  <span class="nutrient-value">{{ formatNutrient(item.nutrients?.protein) || '0' }}</span>
                                  <span class="nutrient-unit">g</span>
                                </div>
                                <span class="nutrient-name">蛋白</span>
                              </div>
                              <div class="nutrient-group">
                                <div class="nutrient-item">
                                  <span class="nutrient-value">{{ formatNutrient(item.nutrients?.fat) || '0' }}</span>
                                  <span class="nutrient-unit">g</span>
                                </div>
                                <span class="nutrient-name">脂肪</span>
                              </div>
                              <div class="nutrient-group">
                                <div class="nutrient-item">
                                  <span class="nutrient-value">{{ formatNutrient(item.nutrients?.carbs) || '0' }}</span>
                                  <span class="nutrient-unit">g</span>
                                </div>
                                <span class="nutrient-name">碳水</span>
                              </div>
                            </div>
                            <div class="ingredients">
                              <div class="ingredients-title">食材</div>
                              <div class="ingredients-list">
                                <span
                                    v-for="(ing, ingIndex) in (item.ingredients || [])"
                                    :key="ingIndex"
                                    class="ingredient-tag"
                                >{{ ing }}</span>
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </template>

                    <!-- 空餐段提示 -->
                    <template v-else>
                      <div class="empty-meal-item">
                        <p>暂无此餐段的菜品信息</p>
                      </div>
                    </template>
                  </div>
                </div>
              </div>
            </div>

            <!-- 空日期状态 -->
            <div v-else class="empty-day-meals">
              <p>当日所有餐段均无数据</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 空结果状态 -->
      <div v-else class="empty-state">
        <div class="empty-icon">
          <i class="el-icon-s-empty"></i>
        </div>
        <p class="empty-message">暂无膳食计划数据</p>
        <el-button @click="resetForm" class="reset-button">
          <span>返回重新设置</span>
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, watch, onMounted, onUnmounted, toRefs, computed } from 'vue';
import { edamamLabels } from '@/js/constants/edamamLabels.js';
import axios from '@/utils/axios.js';
import jsPDF from 'jspdf';
import 'jspdf-autotable';
import breakfastIcon from '@/assets/picture/icon/breakfast.png';
import lunchIcon from '@/assets/picture/icon/lunch.png';
import dinnerIcon from '@/assets/picture/icon/dinner.png';
import Header from "@/components/Header.vue";
// 表单数据
const form = reactive({
  profile: {
    gender: 'male',
    height: 175,
    weight: 70,
    age: 30,
    'activity-level': 'moderate'
  },
  days: 2,
  meals: ['breakfast', 'lunch', 'dinner'],
  global: {
    caution: [],
    diet: [],
    health: [],
    calorie: { min: 1500, max: 2000 },
    nutrients: {}
  },
  mealDishes: {
    breakfast: [],
    lunch: [],
    dinner: []
  }
});

const currentStep = ref(0);
const activeTab = ref('caution');
const activeMealTab = ref('breakfast');
const showResult = ref(false);
const result = ref(null);
const formWidth = ref('100px');
const expandedDays = ref([]);
const isLoading = ref(false);
const errorMessage = ref('');
const downloadFormat = ref('json');
const showDebug = ref(true); // 调试标志，显示数据结构
const bgImageUrl = ref('https://picsum.photos/id/292/1920/1080'); // 使用picsum示例背景
const resultSectionRef = ref(null); // 结果区域引用
// 图标名称映射
const mealIconMap = {
  breakfast: breakfastIcon,
  lunch: lunchIcon,
  dinner: dinnerIcon
};

// 计算推荐卡路里摄入量
const calculateRecommendedCalories = computed(() => {
  const { gender, height, weight, age, 'activity-level': activityLevel } = form.profile;

  // Harris-Benedict 公式计算基础代谢率
  let bmr = 0;
  if (gender === 'male') {
    bmr = 88.362 + (13.397 * weight) + (4.799 * height) - (5.677 * age);
  } else {
    bmr = 447.593 + (9.247 * weight) + (3.098 * height) - (4.330 * age);
  }

  // 根据活动水平调整
  const activityMultipliers = {
    sedentary: 1.2,
    light: 1.375,
    moderate: 1.55,
    active: 1.725,
    veryActive: 1.9
  };

  const maintenanceCalories = Math.round(bmr * activityMultipliers[activityLevel]);

  // 健康减重/增重目标（这里假设维持体重）
  return maintenanceCalories;
});

// 生成默认图片URL
const defaultImage = (index) => {
  return `https://picsum.photos/300/200?random=${Date.now() + index}`;
};

// 获取有效图片URL
const getValidImageUrl = (url, index) => {
  return url || defaultImage(index);
};

// 处理图片加载错误
const handleImageError = (e) => {
  e.target.src = defaultImage(Math.floor(Math.random() * 100));
};

// 初始化营养参数
watch(() => edamamLabels.nutrientFilters, () => {
  edamamLabels.nutrientFilters.forEach(nut => {
    if (!form.global.nutrients[nut.value]) {
      form.global.nutrients[nut.value] = { min: 0, max: 0 };
    }
  });
}, { immediate: true });

// 响应式调整表单标签宽度
const adjustFormWidth = () => {
  if (window.innerWidth < 768) {
    formWidth.value = '80px';
  } else {
    formWidth.value = '100px';
  }
};

// 提交生成膳食计划
const submitPlan = async () => {
  try {
    isLoading.value = true;
    showResult.value = true;
    errorMessage.value = '';

    const requestBody = {
      size: form.days,
      profile: form.profile,
      plan: {
        accept: {
          all: [
            {
              diet: form.global.diet,
              health: form.global.health
            }
          ]
        },
        fit: {
          ENERC_KCAL: form.global.calorie
        },
        sections: form.meals.reduce((acc, meal) => {
          acc[meal] = {
            accept: {
              all: [
                { meal: [meal] },
                ...(form.mealDishes[meal].length > 0 ? [{ dish: form.mealDishes[meal] }] : [])
              ]
            }
          };
          return acc;
        }, {})
      }
    };




const response = await axios.post('/api/food/generate-meal-plan', requestBody);
    console.log('模拟响应数据:', response); // 调试日志
    if (response.data && response.success) {
      result.value = response.data;
      if (result.value && result.value.days) {
        const dayKeys = Object.keys(result.value.days);
        // 滚动到结果区域
        nextTick(() => {
          scrollToResultSection();
        });
        if (dayKeys.length > 0) {
          expandedDays.value = dayKeys; // 展开所有日期
          console.log('展开的日期:', expandedDays.value); // 调试日志
        }
      }
    } else {
      errorMessage.value = response.message || '生成膳食计划失败，请重试';
    }
  } catch (error) {
    console.error('生成失败:', error);
    errorMessage.value = '网络请求错误，请检查网络连接或稍后重试';
  } finally {
    isLoading.value = false;
  }
};
// 滚动到结果展示区域
const scrollToResultSection = () => {
  if (resultSectionRef.value) {
    resultSectionRef.value.scrollIntoView({
      behavior: 'smooth',
      block: 'start'
    });
  }
};
// 获取排序后的天数
const getSortedDays = () => {
  if (!result.value || !result.value.days) {
    console.log('result或days为空'); // 调试日志
    return {};
  }
  const dayKeys = Object.keys(result.value.days);
  dayKeys.sort((a, b) => parseInt(a.replace('day', '')) - parseInt(b.replace('day', '')));
  console.log('排序后的日期键:', dayKeys); // 调试日志
  return dayKeys.reduce((acc, key) => {
    acc[key] = result.value.days[key];
    return acc;
  }, {});
};

// 检查是否有餐段数据（优化条件）
const hasMealData = (meals) => {
  if (!meals) {
    console.log('meals为空'); // 调试日志
    return false;
  }
  const hasData = form.meals.some(meal => {
    const mealData = meals[meal];
    const isArray = Array.isArray(mealData);
    const hasItems = isArray && mealData.length > 0;
    console.log(`餐段 ${meal} - 是数组: ${isArray}, 有数据: ${hasItems}`); // 调试日志
    return hasItems;
  });
  console.log('是否有餐段数据:', hasData); // 调试日志
  return hasData;
};

// 格式化营养数据
const formatNutrient = (value) => {
  if (value === null || value === undefined) {
    return "0";
  }
  return value.toFixed(1);
};

// 格式化餐段名称
const formatSectionName = (name) => ({
  breakfast: '早餐',
  lunch: '午餐',
  dinner: '晚餐'
})[name] || name;

// 处理鼠标事件
const handleDayEnter = (dayKey) => {
  const card = document.querySelector(`.day-card[key="${dayKey}"]`);
  if (card) card.style.transform = 'translateY(-5px)';
};

// 准备下载数据
const prepareDownloadData = () => {
  return {
    userProfile: form.profile,
    generateTime: new Date().toLocaleString(),
    mealPlan: result.value?.days || {}
  };
};

// 下载膳食计划
const downloadMealPlan = () => {
  if (!result.value || !result.value.days) return;

  const data = prepareDownloadData();

  switch (downloadFormat.value) {
    case 'json':
      downloadJson(data);
      break;
    case 'csv':
      downloadCsv(data);
      break;
    case 'pdf':
      downloadPdf(data);
      break;
    default:
      downloadJson(data);
  }
};

// 下载JSON格式
const downloadJson = (data) => {
  const dataStr = JSON.stringify(data, null, 2);
  const dataUri = `data:application/json;charset=utf-8,${encodeURIComponent(dataStr)}`;
  createDownloadLink(dataUri, `膳食计划_${getDateString()}.json`);
};

// 下载CSV格式
const downloadCsv = (data) => {
  let csvContent = "用户信息, , , , , \n";
  csvContent += `性别,${data.userProfile.gender},身高,${data.userProfile.height}cm,体重,${data.userProfile.weight}kg\n`;
  csvContent += `年龄,${data.userProfile.age},活动水平,${data.userProfile['activity-level']},生成时间,${data.generateTime}\n\n`;

  csvContent += "日期,餐段,菜品,热量(kcal),蛋白质(g),脂肪(g),碳水(g),饮食标签,食材\n";

  for (const [dayKey, dayData] of Object.entries(data.mealPlan)) {
    const dayNum = getDayNumber(dayKey);
    for (const meal of form.meals) {
      const sectionData = dayData.meals[meal] || [];
      const sectionName = formatSectionName(meal);

      for (const item of sectionData) {
        if (!item) continue;

        const dietLabels = item.dietLabels ? item.dietLabels.join(',') : '无特殊标签';
        const ingredients = item.ingredients ? item.ingredients.join(';') : '暂无食材信息';

        csvContent += `${dayNum}天,${sectionName},${item.label},${item.calories.toFixed(0)},`;
        csvContent += `${formatNutrient(item.nutrients?.protein)},//${formatNutrient(item.nutrients?.fat)},`;
        csvContent += `${formatNutrient(item.nutrients?.carbs)},${dietLabels},${ingredients}\n`;
      }
    }
  }

  const dataUri = `data:text/csv;charset=utf-8,${encodeURIComponent(csvContent)}`;
  createDownloadLink(dataUri, `膳食计划_${getDateString()}.csv`);
};

// 下载PDF格式
const downloadPdf = (data) => {
  const doc = new jsPDF('p', 'mm', 'a4');

  doc.setFontSize(18);
  doc.setTextColor(0, 0, 0);
  doc.text('膳食计划', 10, 10);

  doc.setFontSize(12);
  doc.setTextColor(51, 51, 51);
  doc.text(`用户信息 - ${data.generateTime}`, 10, 25);
  doc.text(`性别: ${data.userProfile.gender}`, 10, 35);
  doc.text(`年龄: ${data.userProfile.age}岁`, 10, 45);
  doc.text(`身高: ${data.userProfile.height}cm | 体重: ${data.userProfile.weight}kg`, 10, 55);
  doc.text(`活动水平: ${data.userProfile['activity-level']}`, 10, 65);

  doc.line(10, 70, 200, 70);

  let yPos = 80;

  for (const [dayKey, dayData] of Object.entries(data.mealPlan)) {
    const dayNum = getDayNumber(dayKey);
    doc.setFontSize(14);
    doc.setTextColor(0, 0, 0);
    doc.text(`第${dayNum}天`, 10, yPos);
    yPos += 15;

    for (const meal of form.meals) {
      const sectionData = dayData.meals[meal] || [];
      const sectionName = formatSectionName(meal);

      if (sectionData.length > 0) {
        doc.setFontSize(12);
        doc.setTextColor(51, 51, 51);
        doc.text(`- ${sectionName}`, 20, yPos);
        yPos += 10;

        for (const item of sectionData) {
          if (!item) continue;

          doc.setFontSize(11);
          doc.text(`  · ${item.label} (${item.calories.toFixed(0)} kcal)`, 30, yPos);

          doc.setFontSize(10);
          doc.text(`    蛋白质: ${formatNutrient(item.nutrients?.protein)}g | 脂肪: ${formatNutrient(item.nutrients?.fat)}g | 碳水: ${formatNutrient(item.nutrients?.carbs)}g`, 40, yPos + 10);

          if (item.dietLabels && item.dietLabels.length > 0) {
            doc.text(`    标签: ${item.dietLabels.join(' | ')}`, 40, yPos + 20);
          } else {
            doc.text(`    标签: 无特殊标签`, 40, yPos + 20);
          }
          const ingredients = item.ingredients ? item.ingredients.join(' | ') : '暂无食材信息';
          doc.text(`    食材: ${ingredients}`, 40, yPos + 30);
          yPos += 40;
          if (yPos > 250) {
            doc.addPage();
            yPos = 10;
          }
        }
        yPos += 10;
      }
    }
    yPos += 20;
  }

  doc.save(`膳食计划_${getDateString()}.pdf`);
};

// 创建下载链接
const createDownloadLink = (dataUri, fileName) => {
  const downloadLink = document.createElement('a');
  downloadLink.href = dataUri;
  downloadLink.download = fileName;

  document.body.appendChild(downloadLink);
  downloadLink.click();

  document.body.removeChild(downloadLink);
};

const handleDayLeave = (dayKey) => {
  const card = document.querySelector(`.day-card[key="${dayKey}"]`);
  if (card) card.style.transform = 'translateY(0)';
};

const handleItemEnter = (index) => {
  const item = document.querySelectorAll('.meal-card')[index];
  if (item) item.style.transform = 'translateY(-3px)';
};

const handleItemLeave = (index) => {
  const item = document.querySelectorAll('.meal-card')[index];
  if (item) item.style.transform = 'translateY(0)';
};

const toggleDay = (dayKey) => {
  if (expandedDays.value.includes(dayKey)) {
    expandedDays.value = expandedDays.value.filter(d => d !== dayKey);
  } else {
    expandedDays.value.push(dayKey);
  }
};

// 获取日期序号
const getDayNumber = (dayKey) => {
  const match = dayKey.match(/\d+/);
  return match ? parseInt(match[0]) : "N/A";
};

// 获取当前日期字符串
const getDateString = () => {
  const date = new Date();
  return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`;
};

// 重试生成
const tryAgain = () => {
  errorMessage.value = '';
  isLoading.value = true;
  submitPlan();
};

// 重置表单
const resetForm = () => {
  showResult.value = false;
  currentStep.value = 0;
  errorMessage.value = '';
};

onMounted(() => {
  adjustFormWidth();
  window.addEventListener('resize', adjustFormWidth);
});

onUnmounted(() => {
  window.removeEventListener('resize', adjustFormWidth);
});
</script>

<style scoped>
@import "@/assets/css/mealPlanner.css";
</style>