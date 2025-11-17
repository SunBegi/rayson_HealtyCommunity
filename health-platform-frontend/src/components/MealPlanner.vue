<template>
  <div class="meal-planner-container" :style="{ backgroundImage: `url(${bgImageUrl})` }">
    <!-- 标题区域 -->
    <header class="gradient-bg fade-in">
      <div class="container">
        <h1 class="logo slide-up">
          个性化膳食计划生成器
        </h1>
        <p class="tagline slide-up-delay">
          只需四个步骤，基于您的身体数据和饮食偏好生成科学膳食方案，支持营养过滤、餐段配置和多格式导出
        </p>
      </div>
    </header>
    
    <!-- 步骤导航 -->
    <div class="page-introduction">
      <div class="intro-content">
        <div class="intro-features-title">核心功能特性</div>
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
            <el-form-item label="每日餐段" :label-width="formWidth" :rules="[{ required: true, message: '请至少选择一个餐段', trigger: 'change' }]">
              <el-checkbox-group v-model="form.meals" class="checkbox-group" @change="validateMeals">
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
              <div v-if="mealsError" class="error-text" style="color: #f56c6c; font-size: 12px; margin-top: 5px;">{{ mealsError }}</div>
            </el-form-item>
          </el-form>
        </div>
        <div class="step-buttons">
          <el-button @click="currentStep = 0" class="btn-prev">上一步</el-button>
          <el-button @click="goToNextStep(2)" class="btn-next">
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
                        label="all"
                        class="custom-checkbox grid-item"
                        @change="handleCautionAllChange"
                    >
                      <div class="checkbox-card" style="background: #f0f9ff; border: 2px solid #409eff;">
                        <span class="checkbox-card-label" style="font-weight: bold; color: #409eff;">全部</span>
                      </div>
                    </el-checkbox>
                    <el-checkbox
                        v-for="item in edamamLabels.cautions"
                        :key="item.value"
                        :label="item.value"
                        class="custom-checkbox grid-item"
                        @change="handleCautionChange"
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
                        label="all"
                        class="custom-checkbox grid-item"
                        @change="handleDietAllChange"
                    >
                      <div class="checkbox-card" style="background: #f0f9ff; border: 2px solid #409eff;">
                        <span class="checkbox-card-label" style="font-weight: bold; color: #409eff;">全部</span>
                      </div>
                    </el-checkbox>
                    <el-checkbox
                        v-for="item in edamamLabels.diets"
                        :key="item.value"
                        :label="item.value"
                        class="custom-checkbox grid-item"
                        @change="handleDietChange"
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
                        label="all"
                        class="custom-checkbox grid-item"
                        @change="handleHealthAllChange"
                    >
                      <div class="checkbox-card" style="background: #f0f9ff; border: 2px solid #409eff;">
                        <span class="checkbox-card-label" style="font-weight: bold; color: #409eff;">全部</span>
                      </div>
                    </el-checkbox>
                    <el-checkbox
                        v-for="item in edamamLabels.healthLabels"
                        :key="item.value"
                        :label="item.value"
                        class="custom-checkbox grid-item"
                        @change="handleHealthChange"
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
                  <el-checkbox-group v-model="form.mealDishes[meal]" class="checkbox-group" @change="() => validateMealDishes(meal)">
                    <el-checkbox
                        label="all"
                        class="custom-checkbox grid-item"
                        @change="(checked) => handleMealDishAllChange(meal, checked)"
                    >
                      <div class="checkbox-card" style="background: #f0f9ff; border: 2px solid #409eff;">
                        <span class="checkbox-card-label" style="font-weight: bold; color: #409eff;">全部</span>
                      </div>
                    </el-checkbox>
                    <el-checkbox
                        v-for="item in edamamLabels.mealDishes[meal]"
                        :key="item.value"
                        :label="item.value"
                        class="custom-checkbox grid-item"
                        @change="() => handleMealDishChange(meal)"
                    >
                      <div class="checkbox-card">
                        <span class="checkbox-card-label">{{ item.label }}</span>
                      </div>
                    </el-checkbox>
                  </el-checkbox-group>
                  <div v-if="mealDishesErrors[meal]" class="error-text" style="color: #f56c6c; font-size: 12px; margin-top: 10px;">{{ mealDishesErrors[meal] }}</div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
        <div class="step-buttons">
          <el-button @click="currentStep = 2" class="btn-prev">上一步</el-button>
          <el-button type="primary" @click="validateAndSubmit" class="btn-generate">
            <span class="btn-icon">✦</span> {{ isLoggedIn ? '生成膳食计划' : '生成预览效果' }}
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
        <!-- 预览提示 -->
        <div v-if="!isLoggedIn" class="preview-notice">
          <el-alert
            title="预览效果"
            type="info"
            :closable="false"
            show-icon
          >
            <template #default>
              <p style="margin: 0; line-height: 1.6;">
                当前显示的是预览效果，仅包含一天的示例数据。<br>
                登录后可生成完整的个性化膳食计划，支持多天规划和更多功能。
              </p>
            </template>
          </el-alert>
        </div>
        
        <div class="result-actions" v-if="isLoggedIn">
          <div class="format-selector">
            <el-select v-model="downloadFormat" placeholder="选择保存格式">
              <el-option label="HTML网页" value="html" description="格式美观，可在浏览器中查看"></el-option>
              <el-option label="CSV表格" value="csv" description="适合Excel打开"></el-option>
            </el-select>
          </div>
          <el-button type="primary" @click="downloadMealPlan" class="download-button">
            <i class="el-icon-download"></i> 保存膳食计划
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
import { reactive, ref, watch, onMounted, onUnmounted, toRefs, computed, nextTick } from 'vue';
import { edamamLabels } from '@/js/constants/edamamLabels.js';
import axios from '@/utils/axios.js';
import { ElMessage } from 'element-plus';
import breakfastIcon from '@/assets/picture/icon/breakfast.png';
import lunchIcon from '@/assets/picture/icon/lunch.png';
import dinnerIcon from '@/assets/picture/icon/dinner.png';
import mealPlan from '@/assets/picture/food/mealPlan.jpg';
import Header from "@/components/Header.vue";
import {User} from "@element-plus/icons-vue";
import breakfastPreviewImg from '@/assets/picture/food/Breakfast.png';
import lunchPreviewImg from '@/assets/picture/food/lunch.png';
import dinnerPreviewImg from '@/assets/picture/food/dinner.png';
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
const downloadFormat = ref('html'); // 默认使用HTML格式
const showDebug = ref(true); // 调试标志，显示数据结构
const bgImageUrl = ref(mealPlan);
const resultSectionRef = ref(null); // 结果区域引用""
const mealsError = ref(''); // 餐段验证错误
const mealDishesErrors = ref({}); // 餐段菜品类型验证错误
// 图标名称映射
const mealIconMap = {
  breakfast: breakfastIcon,
  lunch: lunchIcon,
  dinner: dinnerIcon
};

// 检查用户登录状态
const isLoggedIn = computed(() => {
  return !!sessionStorage.getItem('token');
});


// 验证每日餐段
const validateMeals = () => {
  if (!form.meals || form.meals.length === 0) {
    mealsError.value = '请至少选择一个餐段';
    return false;
  }
  mealsError.value = '';
  return true;
};

// 验证餐段菜品类型
const validateMealDishes = (meal) => {
  const dishes = form.mealDishes[meal];
  if (!dishes || dishes.length === 0 || (dishes.length === 1 && dishes[0] === 'all')) {
    mealDishesErrors.value[meal] = '请至少选择一个菜品类型（不包括"全部"）';
    return false;
  }
  // 如果选择了"全部"，移除错误
  if (dishes.includes('all')) {
    mealDishesErrors.value[meal] = '';
    return true;
  }
  mealDishesErrors.value[meal] = '';
  return true;
};

// 验证所有餐段的菜品类型
const validateAllMealDishes = () => {
  let isValid = true;
  for (const meal of form.meals) {
    if (!validateMealDishes(meal)) {
      isValid = false;
    }
  }
  return isValid;
};

// 跳转到下一步（带验证）
const goToNextStep = (step) => {
  // 从步骤1（每日膳食规划）跳转到步骤2时，需要验证餐段
  if (currentStep.value === 1 && step === 2) {
    if (!validateMeals()) {
      return;
    }
  }
  currentStep.value = step;
};

// 验证并提交
const validateAndSubmit = () => {
  if (!validateAllMealDishes()) {
    // 切换到第一个有错误的餐段标签
    for (const meal of form.meals) {
      if (mealDishesErrors.value[meal]) {
        activeMealTab.value = meal;
        break;
      }
    }
    return;
  }
  submitPlan();
};

// 处理"全部"选项 - 过敏症
const handleCautionAllChange = (checked) => {
  if (checked) {
    // 选择全部：自动选择所有选项
    form.global.caution = ['all', ...edamamLabels.cautions.map(item => item.value)];
  } else {
    // 取消全部：清空所有选择
    form.global.caution = [];
  }
};

// 处理单个选项变化 - 过敏症
const handleCautionChange = () => {
  // 如果所有选项都被取消，移除"all"
  const allSelected = edamamLabels.cautions.every(item => form.global.caution.includes(item.value));
  if (!allSelected && form.global.caution.includes('all')) {
    form.global.caution = form.global.caution.filter(item => item !== 'all');
  } else if (allSelected && !form.global.caution.includes('all')) {
    form.global.caution = ['all', ...form.global.caution];
  }
};

// 处理"全部"选项 - 饮食
const handleDietAllChange = (checked) => {
  if (checked) {
    form.global.diet = ['all', ...edamamLabels.diets.map(item => item.value)];
  } else {
    // 取消全部：清空所有选择
    form.global.diet = [];
  }
};

// 处理单个选项变化 - 饮食
const handleDietChange = () => {
  const allSelected = edamamLabels.diets.every(item => form.global.diet.includes(item.value));
  if (!allSelected && form.global.diet.includes('all')) {
    form.global.diet = form.global.diet.filter(item => item !== 'all');
  } else if (allSelected && !form.global.diet.includes('all')) {
    form.global.diet = ['all', ...form.global.diet];
  }
};

// 处理"全部"选项 - 健康标签
const handleHealthAllChange = (checked) => {
  if (checked) {
    form.global.health = ['all', ...edamamLabels.healthLabels.map(item => item.value)];
  } else {
    // 取消全部：清空所有选择
    form.global.health = [];
  }
};

// 处理单个选项变化 - 健康标签
const handleHealthChange = () => {
  const allSelected = edamamLabels.healthLabels.every(item => form.global.health.includes(item.value));
  if (!allSelected && form.global.health.includes('all')) {
    form.global.health = form.global.health.filter(item => item !== 'all');
  } else if (allSelected && !form.global.health.includes('all')) {
    form.global.health = ['all', ...form.global.health];
  }
};

// 处理"全部"选项 - 餐段菜品类型
const handleMealDishAllChange = (meal, checked) => {
  if (checked) {
    // 选择全部：自动选择所有选项
    form.mealDishes[meal] = ['all', ...edamamLabels.mealDishes[meal].map(item => item.value)];
  } else {
    // 取消全部：清空所有选择
    form.mealDishes[meal] = [];
  }
  validateMealDishes(meal);
};

// 处理单个选项变化 - 餐段菜品类型
const handleMealDishChange = (meal) => {
  const dishes = form.mealDishes[meal];
  const allDishes = edamamLabels.mealDishes[meal].map(item => item.value);
  const allSelected = allDishes.every(item => dishes.includes(item));
  
  if (!allSelected && dishes.includes('all')) {
    form.mealDishes[meal] = dishes.filter(item => item !== 'all');
  } else if (allSelected && !dishes.includes('all')) {
    form.mealDishes[meal] = ['all', ...dishes];
  }
  validateMealDishes(meal);
};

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

// 生成预览数据（未登录用户）
const generatePreview = () => {
  // 模拟一天的早中晚三餐数据
  const previewData = {
    days: {
      day1: {
        meals: {
          breakfast: [{
            label: '营养早餐',
            calories: 420,
            imageUrl: breakfastPreviewImg,
            nutrients: {
              protein: 25,
              fat: 12,
              carbs: 58
            },
            ingredients: ['全麦面包 2 片', '水煮蛋 1 个', '纯牛奶 200ml', '小番茄 5 颗', '蓝莓 50g'],
            dietLabels: ['均衡', '高蛋白']
          }],
          lunch: [{
            label: '能量充足款',
            calories: 680,
            imageUrl: lunchPreviewImg,
            nutrients: {
              protein: 38,
              fat: 22,
              carbs: 85
            },
            ingredients: ['糙米饭 150g', '清炒鸡胸肉 100g', '蒜蓉油麦菜 200g', '红烧豆腐 100g', '紫菜蛋花汤 1 碗'],
            dietLabels: ['均衡', '高蛋白']
          }],
          dinner: [{
            label: '清淡易消化款',
            calories: 450,
            imageUrl: dinnerPreviewImg,
            nutrients: {
              protein: 30,
              fat: 15,
              carbs: 55
            },
            ingredients: ['杂粮粥 1 碗（约 100g）', '清蒸鲈鱼 100g', '清炒西兰花 150g', '凉拌木耳 50g'],
            dietLabels: ['均衡', '低脂']
          }]
        }
      }
    }
  };
  
  result.value = previewData;
  showResult.value = true;
  expandedDays.value = ['day1'];
  
  // 滚动到结果区域
  nextTick(() => {
    scrollToResultSection();
  });
};

// 提交生成膳食计划
const submitPlan = async () => {
  // 如果未登录，生成预览数据
  if (!isLoggedIn.value) {
    isLoading.value = true;
    showResult.value = true;
    errorMessage.value = '';
    
    // 模拟加载延迟
    setTimeout(() => {
      generatePreview();
      isLoading.value = false;
    }, 1000);
    return;
  }
  
  try {
    isLoading.value = true;
    showResult.value = true;
    errorMessage.value = '';

    // 构建请求体，确保所有字段都正确对应Edamam API格式
    // 过滤掉"all"选项，只发送实际的选择
    const dietList = form.global.diet.filter(item => item !== 'all');
    const healthList = form.global.health.filter(item => item !== 'all');
    const cautionList = form.global.caution.filter(item => item !== 'all');

    const requestBody = {
      size: form.days,
      profile: form.profile,
      plan: {
        accept: {
          all: [
            {
              // 只传递非空数组
              ...(dietList.length > 0 ? { diet: dietList } : {}),
              ...(healthList.length > 0 ? { health: healthList } : {}),
              ...(cautionList.length > 0 ? { caution: cautionList } : {})
            }
          ]
        },
        fit: {},
        sections: form.meals.reduce((acc, meal) => {
          const mealAcceptItems = [
            { meal: [meal] } // meal字段必须是数组
          ];
          
          // 添加dish类型（如果选择了，过滤掉"all"选项）
          const dishList = form.mealDishes[meal] ? form.mealDishes[meal].filter(item => item !== 'all') : [];
          if (dishList.length > 0) {
            mealAcceptItems.push({ dish: dishList });
          }
          
          acc[meal] = {
            accept: {
              all: mealAcceptItems
            }
          };
          return acc;
        }, {})
      }
    };

    // 清理空的accept条件
    if (requestBody.plan.accept.all[0] && Object.keys(requestBody.plan.accept.all[0]).length === 0) {
      delete requestBody.plan.accept;
    }
    
    // 如果fit为空，删除它
    if (requestBody.plan.fit && Object.keys(requestBody.plan.fit).length === 0) {
      delete requestBody.plan.fit;
    }




    const response = await axios.post('/api/food/generate-meal-plan', requestBody);
    console.log('响应数据:', response); // 调试日志
    
    // 注意：axios拦截器已经返回了 response.data，所以 response 就是 Result 对象
    // Result 结构：{ success, code, message, data: { days: {...} } }
    if (response && response.success) {
        // 实际数据在 response.data 中（MealPlan对象，包含days）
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
          } else {
            // API返回了成功，但没有数据（可能是INCOMPLETE状态）
            console.warn('API返回成功但无数据，可能是条件过于严格导致无法生成餐单');
            errorMessage.value = '无法生成膳食计划。系统已自动尝试放宽条件，但仍无法生成。请尝试减少一些限制条件（如减少健康标签、饮食偏好等）后重试。';
            showResult.value = true; // 显示结果区域，以便显示错误消息
        }
        } else {
          console.warn('响应数据格式异常:', result.value);
          errorMessage.value = '响应数据格式异常，请重试。如果问题持续，可能是筛选条件过于严格，请尝试减少一些限制条件。';
          showResult.value = true; // 显示结果区域，以便显示错误消息
      }
    } else {
        errorMessage.value = response?.message || '生成膳食计划失败，请重试';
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
    case 'html':
      downloadHtml(data);
      break;
    case 'csv':
      downloadCsv(data);
      break;
    default:
      downloadHtml(data); // 默认使用HTML
  }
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

// 获取活动水平中文名称
const getActivityLevelName = (level) => {
  const map = {
    'sedentary': '久坐',
    'light': '轻度活动',
    'moderate': '中度活动',
    'active': '高度活动',
    'veryActive': '极高活动'
  };
  return map[level] || level;
};

// 下载HTML格式（美观的网页格式）
const downloadHtml = (data) => {
  let htmlContent = `<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>个性化膳食计划 - ${getDateString()}</title>
  <style>
    * { margin: 0; padding: 0; box-sizing: border-box; }
    body {
      font-family: 'Microsoft YaHei', 'PingFang SC', Arial, sans-serif;
      line-height: 1.6;
      color: #333;
      background: #f5f5f5;
      padding: 20px;
    }
    .container {
      max-width: 1200px;
      margin: 0 auto;
      background: white;
      padding: 40px;
      border-radius: 12px;
      box-shadow: 0 2px 20px rgba(0,0,0,0.1);
    }
    .header {
      text-align: center;
      border-bottom: 3px solid #00a876;
      padding-bottom: 20px;
      margin-bottom: 30px;
    }
    .header h1 {
      color: #00a876;
      font-size: 32px;
      margin-bottom: 10px;
    }
    .header .time {
      color: #666;
      font-size: 14px;
    }
    .user-info {
      background: #f8f9fa;
      padding: 20px;
      border-radius: 8px;
      margin-bottom: 30px;
    }
    .user-info h2 {
      color: #00a876;
      font-size: 18px;
      margin-bottom: 15px;
      border-left: 4px solid #00a876;
      padding-left: 10px;
    }
    .user-info-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 15px;
    }
    .user-info-item {
      display: flex;
      justify-content: space-between;
      padding: 10px;
      background: white;
      border-radius: 6px;
    }
    .user-info-label {
      font-weight: bold;
      color: #666;
    }
    .user-info-value {
      color: #333;
    }
    .day-section {
      margin-bottom: 40px;
      page-break-inside: avoid;
    }
    .day-header {
      background: linear-gradient(135deg, #00a876 0%, #00c987 100%);
      color: white;
      padding: 15px 20px;
      border-radius: 8px 8px 0 0;
      font-size: 20px;
      font-weight: bold;
    }
    .nutrition-summary {
      background: #f0f9ff;
      padding: 15px;
      border-left: 4px solid #00a876;
      margin: 15px 0;
    }
    .nutrition-summary h3 {
      color: #00a876;
      font-size: 16px;
      margin-bottom: 10px;
    }
    .nutrition-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 15px;
    }
    .nutrition-item {
      text-align: center;
      padding: 10px;
      background: white;
      border-radius: 6px;
    }
    .nutrition-value {
      font-size: 20px;
      font-weight: bold;
      color: #00a876;
    }
    .nutrition-label {
      font-size: 12px;
      color: #666;
      margin-top: 5px;
    }
    .meal-section {
      margin: 20px 0;
    }
    .meal-title {
      background: #e6f7ff;
      padding: 12px 20px;
      font-size: 16px;
      font-weight: bold;
      color: #00a876;
      border-left: 4px solid #00a876;
      margin-bottom: 15px;
    }
    .meal-item {
      background: #fafafa;
      padding: 15px;
      margin-bottom: 15px;
      border-radius: 8px;
      border-left: 3px solid #00a876;
    }
    .meal-item-name {
      font-size: 18px;
      font-weight: bold;
      color: #333;
      margin-bottom: 10px;
    }
    .meal-item-info {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
      gap: 10px;
      margin: 10px 0;
      font-size: 14px;
    }
    .info-item {
      display: flex;
      justify-content: space-between;
    }
    .info-label {
      color: #666;
    }
    .info-value {
      font-weight: bold;
      color: #00a876;
    }
    .tags {
      margin: 10px 0;
    }
    .tag {
      display: inline-block;
      background: #e6f7ff;
      color: #00a876;
      padding: 4px 10px;
      border-radius: 12px;
      font-size: 12px;
      margin-right: 8px;
      margin-bottom: 5px;
    }
    .ingredients {
      margin-top: 10px;
      font-size: 14px;
      color: #666;
    }
    .ingredients-label {
      font-weight: bold;
      color: #333;
    }
    @media print {
      body { background: white; padding: 0; }
      .container { box-shadow: none; }
      .day-section { page-break-inside: avoid; }
    }
  </style>
</head>
<body>
  <div class="container">
    <div class="header">
      <h1>🍽️ 个性化膳食计划</h1>
      <div class="time">生成时间: ${data.generateTime}</div>
    </div>

    <div class="user-info">
      <h2>用户信息</h2>
      <div class="user-info-grid">
        <div class="user-info-item">
          <span class="user-info-label">性别:</span>
          <span class="user-info-value">${data.userProfile.gender === 'male' ? '男' : '女'}</span>
        </div>
        <div class="user-info-item">
          <span class="user-info-label">年龄:</span>
          <span class="user-info-value">${data.userProfile.age}岁</span>
        </div>
        <div class="user-info-item">
          <span class="user-info-label">身高:</span>
          <span class="user-info-value">${data.userProfile.height}cm</span>
        </div>
        <div class="user-info-item">
          <span class="user-info-label">体重:</span>
          <span class="user-info-value">${data.userProfile.weight}kg</span>
        </div>
        <div class="user-info-item">
          <span class="user-info-label">活动水平:</span>
          <span class="user-info-value">${getActivityLevelName(data.userProfile['activity-level'])}</span>
        </div>
      </div>
    </div>`;

  // 对dayKeys进行排序
  const sortedDayKeys = Object.keys(data.mealPlan).sort((a, b) => {
    const numA = parseInt(a.replace('day', '')) || 0;
    const numB = parseInt(b.replace('day', '')) || 0;
    return numA - numB;
  });

  // 添加每日膳食计划
  for (const dayKey of sortedDayKeys) {
    const dayData = data.mealPlan[dayKey];
    const dayNum = getDayNumber(dayKey);
    
    // 计算每日营养汇总
    let dailyCalories = 0;
    let dailyProtein = 0;
    let dailyFat = 0;
    let dailyCarbs = 0;

    for (const meal of form.meals) {
      const sectionData = dayData.meals[meal] || [];
      for (const item of sectionData) {
        if (item) {
          dailyCalories += item.calories || 0;
          dailyProtein += item.nutrients?.protein || 0;
          dailyFat += item.nutrients?.fat || 0;
          dailyCarbs += item.nutrients?.carbs || 0;
        }
      }
    }

    htmlContent += `
    <div class="day-section">
      <div class="day-header">第${dayNum}天膳食安排</div>
      
      <div class="nutrition-summary">
        <h3>📊 每日营养汇总</h3>
        <div class="nutrition-grid">
          <div class="nutrition-item">
            <div class="nutrition-value">${dailyCalories.toFixed(0)}</div>
            <div class="nutrition-label">总热量 (kcal)</div>
          </div>
          <div class="nutrition-item">
            <div class="nutrition-value">${dailyProtein.toFixed(1)}</div>
            <div class="nutrition-label">蛋白质 (g)</div>
          </div>
          <div class="nutrition-item">
            <div class="nutrition-value">${dailyFat.toFixed(1)}</div>
            <div class="nutrition-label">脂肪 (g)</div>
          </div>
          <div class="nutrition-item">
            <div class="nutrition-value">${dailyCarbs.toFixed(1)}</div>
            <div class="nutrition-label">碳水 (g)</div>
          </div>
        </div>
      </div>`;

    // 各餐段详情
    for (const meal of form.meals) {
      const sectionData = dayData.meals[meal] || [];
      const sectionName = formatSectionName(meal);

      if (sectionData.length > 0) {
        htmlContent += `
      <div class="meal-section">
        <div class="meal-title">${sectionName}</div>`;

        for (const item of sectionData) {
          if (!item) continue;

          const dietLabels = item.dietLabels && item.dietLabels.length > 0 
            ? item.dietLabels 
            : [];
          const ingredients = item.ingredients && item.ingredients.length > 0
            ? item.ingredients
            : ['暂无食材信息'];

          htmlContent += `
        <div class="meal-item">
          <div class="meal-item-name">${item.label || '未知菜品'}</div>
          <div class="meal-item-info">
            <div class="info-item">
              <span class="info-label">热量:</span>
              <span class="info-value">${item.calories?.toFixed(0) || 0} kcal</span>
            </div>
            <div class="info-item">
              <span class="info-label">蛋白质:</span>
              <span class="info-value">${formatNutrient(item.nutrients?.protein)} g</span>
            </div>
            <div class="info-item">
              <span class="info-label">脂肪:</span>
              <span class="info-value">${formatNutrient(item.nutrients?.fat)} g</span>
            </div>
            <div class="info-item">
              <span class="info-label">碳水:</span>
              <span class="info-value">${formatNutrient(item.nutrients?.carbs)} g</span>
            </div>
          </div>`;

          if (dietLabels.length > 0) {
            htmlContent += `
          <div class="tags">`;
            for (const label of dietLabels) {
              htmlContent += `<span class="tag">${label}</span>`;
            }
            htmlContent += `
          </div>`;
          }

          htmlContent += `
          <div class="ingredients">
            <span class="ingredients-label">主要食材:</span> ${ingredients.join(', ')}
          </div>
        </div>`;
        }

        htmlContent += `
      </div>`;
      }
    }

    htmlContent += `
    </div>`;
  }

  htmlContent += `
  </div>
</body>
</html>`;

  const blob = new Blob([htmlContent], { type: 'text/html;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `膳食计划_${getDateString()}.html`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
  URL.revokeObjectURL(url);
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