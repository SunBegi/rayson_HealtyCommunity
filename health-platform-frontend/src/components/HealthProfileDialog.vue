<template>
  <el-dialog
    v-model="dialogVisible"
    title="健康档案"
    width="800px"
    :before-close="handleClose"
    destroy-on-close
  >
    <div class="profile-dialog-content">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        label-position="left"
      >
        <!-- 基础信息 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><User /></el-icon>
            基础信息
          </h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="年龄" prop="age">
                <el-input-number
                  v-model="formData.age"
                  :min="1"
                  :max="120"
                  placeholder="请输入年龄"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="性别" prop="gender">
                <el-select v-model="formData.gender" placeholder="请选择性别" style="width: 100%">
                  <el-option label="男" value="MALE" />
                  <el-option label="女" value="FEMALE" />
                  <el-option label="保密" value="SECRET" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="身高(cm)" prop="height">
                <el-input-number
                  v-model="formData.height"
                  :min="100"
                  :max="250"
                  :precision="1"
                  placeholder="请输入身高"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="体重(kg)" prop="weight">
                <el-input-number
                  v-model="formData.weight"
                  :min="20"
                  :max="200"
                  :precision="1"
                  placeholder="请输入体重"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row v-if="formData.height && formData.weight">
            <el-col :span="24">
              <el-form-item label="BMI">
                <el-tag :type="getBMITagType(calculatedBMI)" size="large">
                  {{ calculatedBMI.toFixed(1) }} - {{ getBMIStatus(calculatedBMI) }}
                </el-tag>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 健康目标 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><Flag /></el-icon>
            健康目标
          </h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="健康目标" prop="healthGoal">
                <el-select v-model="formData.healthGoal" placeholder="请选择健康目标" style="width: 100%">
                  <el-option label="减重" value="WEIGHT_LOSS" />
                  <el-option label="增重" value="WEIGHT_GAIN" />
                  <el-option label="增肌" value="MUSCLE_GAIN" />
                  <el-option label="保持健康" value="HEALTH_MAINTENANCE" />
                  <el-option label="提升体能" value="FITNESS_IMPROVEMENT" />
                  <el-option label="营养优化" value="NUTRITION_OPTIMIZATION" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="活动水平" prop="activityLevel">
                <el-select v-model="formData.activityLevel" placeholder="请选择活动水平" style="width: 100%">
                  <el-option label="久坐不动" value="SEDENTARY" />
                  <el-option label="轻度活动" value="LIGHTLY_ACTIVE" />
                  <el-option label="中度活动" value="MODERATELY_ACTIVE" />
                  <el-option label="高度活动" value="VERY_ACTIVE" />
                  <el-option label="极度活动" value="EXTRA_ACTIVE" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="目标体重(kg)" prop="targetWeight">
                <el-input-number
                  v-model="formData.targetWeight"
                  :min="20"
                  :max="200"
                  :precision="1"
                  placeholder="请输入目标体重"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="目标BMI" prop="targetBmi">
                <el-input-number
                  v-model="formData.targetBmi"
                  :min="15"
                  :max="40"
                  :precision="1"
                  placeholder="请输入目标BMI"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 日常目标 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><Calendar /></el-icon>
            日常目标
          </h3>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="每日步数" prop="dailyStepGoal">
                <el-input-number
                  v-model="formData.dailyStepGoal"
                  :min="1000"
                  :max="50000"
                  :step="500"
                  placeholder="请输入每日步数目标"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="每日睡眠(小时)" prop="dailySleepGoal">
                <el-input-number
                  v-model="formData.dailySleepGoal"
                  :min="4"
                  :max="12"
                  :precision="1"
                  :step="0.5"
                  placeholder="请输入每日睡眠目标"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="每日饮水量(ml)" prop="dailyWaterGoal">
                <el-input-number
                  v-model="formData.dailyWaterGoal"
                  :min="500"
                  :max="5000"
                  :step="100"
                  placeholder="请输入每日饮水量目标"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 健康信息 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><Document /></el-icon>
            健康信息
          </h3>
          <el-form-item label="饮食偏好" prop="dietaryPreference">
            <el-input
              v-model="formData.dietaryPreference"
              type="textarea"
              :rows="3"
              placeholder="请描述您的饮食偏好，如：素食、低盐、无糖等"
            />
          </el-form-item>
          <el-form-item label="病史" prop="medicalHistory">
            <el-input
              v-model="formData.medicalHistory"
              type="textarea"
              :rows="3"
              placeholder="请描述您的病史，如：高血压、糖尿病等"
            />
          </el-form-item>
          <el-form-item label="过敏信息" prop="allergies">
            <el-input
              v-model="formData.allergies"
              type="textarea"
              :rows="3"
              placeholder="请描述您的过敏信息，如：花粉过敏、食物过敏等"
            />
          </el-form-item>
        </div>
      </el-form>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          保存
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Flag, Calendar, Document } from '@element-plus/icons-vue'
import { healthManagementApi } from '@/api/healthManagement'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  profile: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'profile-updated'])

// 响应式数据
const dialogVisible = ref(false)
const formRef = ref(null)
const saving = ref(false)
const formData = ref({
  age: null,
  gender: '',
  height: null,
  weight: null,
  healthGoal: '',
  activityLevel: '',
  targetWeight: null,
  targetBmi: null,
  dailyStepGoal: null,
  dailySleepGoal: null,
  dailyWaterGoal: null,
  dietaryPreference: '',
  medicalHistory: '',
  allergies: ''
})

// 表单验证规则
const formRules = {
  age: [
    { required: true, message: '请输入年龄', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  height: [
    { required: true, message: '请输入身高', trigger: 'blur' }
  ],
  weight: [
    { required: true, message: '请输入体重', trigger: 'blur' }
  ],
  healthGoal: [
    { required: true, message: '请选择健康目标', trigger: 'change' }
  ],
  activityLevel: [
    { required: true, message: '请选择活动水平', trigger: 'change' }
  ]
}

// 计算属性
const calculatedBMI = computed(() => {
  if (formData.value.height && formData.value.weight) {
    const heightInMeters = formData.value.height / 100
    return formData.value.weight / (heightInMeters * heightInMeters)
  }
  return 0
})

// 监听器
watch(() => props.modelValue, (newVal) => {
  dialogVisible.value = newVal
  if (newVal && props.profile) {
    loadProfileData()
  }
})

watch(dialogVisible, (newVal) => {
  emit('update:modelValue', newVal)
})

// 方法
const loadProfileData = () => {
  if (props.profile) {
    formData.value = {
      age: props.profile.age || null,
      gender: props.profile.gender || '',
      height: props.profile.height || null,
      weight: props.profile.weight || null,
      healthGoal: props.profile.healthGoal || '',
      activityLevel: props.profile.activityLevel || '',
      targetWeight: props.profile.targetWeight || null,
      targetBmi: props.profile.targetBmi || null,
      dailyStepGoal: props.profile.dailyStepGoal || null,
      dailySleepGoal: props.profile.dailySleepGoal || null,
      dailyWaterGoal: props.profile.dailyWaterGoal || null,
      dietaryPreference: props.profile.dietaryPreference || '',
      medicalHistory: props.profile.medicalHistory || '',
      allergies: props.profile.allergies || ''
    }
  }
}

const handleClose = () => {
  dialogVisible.value = false
}

const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    saving.value = true
    
    const response = await healthManagementApi.updateHealthProfile(formData.value)
    
    if (response.success) {
      ElMessage.success('健康档案保存成功')
      emit('profile-updated')
      handleClose()
    } else {
      ElMessage.error(response.message || '保存健康档案失败')
    }
  } catch (error) {
    console.error('保存健康档案失败:', error)
    ElMessage.error('保存健康档案失败')
  } finally {
    saving.value = false
  }
}

const getBMITagType = (bmi) => {
  if (bmi < 18.5) return 'warning'
  if (bmi <= 24.9) return 'success'
  if (bmi <= 29.9) return 'warning'
  return 'danger'
}

const getBMIStatus = (bmi) => {
  if (bmi < 18.5) return '偏瘦'
  if (bmi <= 24.9) return '正常'
  if (bmi <= 29.9) return '偏胖'
  return '肥胖'
}
</script>

<style scoped>
.profile-dialog-content {
  max-height: 70vh;
  overflow-y: auto;
}

.form-section {
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #EBEEF5;
}

.form-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title .el-icon {
  color: #409EFF;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
  color: #606266;
}

:deep(.el-input-number) {
  width: 100%;
}

:deep(.el-textarea__inner) {
  resize: vertical;
}
</style>
