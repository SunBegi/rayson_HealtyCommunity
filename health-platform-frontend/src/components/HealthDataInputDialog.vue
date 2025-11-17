<template>
  <el-dialog
    v-model="dialogVisible"
    title="记录健康数据"
    width="800px"
    :before-close="handleClose"
    destroy-on-close
  >
    <div class="data-input-content">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        label-position="left"
      >
        <!-- 日期选择 -->
        <el-form-item label="记录日期" prop="date">
          <el-date-picker
            v-model="formData.date"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            :disabled-date="disabledDate"
          />
        </el-form-item>

        <!-- 基础健康数据 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><Monitor /></el-icon>
            基础数据
          </h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="体重(kg) *" prop="weight" required>
                <el-input-number
                  v-model="formData.weight"
                  :min="20"
                  :max="200"
                  :precision="1"
                  placeholder="正常范围: 50-80kg"
                  style="width: 100%"
                />
                <div class="field-hint">建议范围: 50-80kg</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="身高(cm) *" prop="height" required>
                <el-input-number
                  v-model="formData.height"
                  :min="100"
                  :max="250"
                  :precision="1"
                  placeholder="正常范围: 150-180cm"
                  style="width: 100%"
                />
                <div class="field-hint">建议范围: 150-180cm</div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="步数" prop="steps">
                <el-input-number
                  v-model="formData.steps"
                  :min="0"
                  :max="100000"
                  placeholder="建议: 8000-12000步"
                  style="width: 100%"
                />
                <div class="field-hint">建议: 8000-12000步/天</div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="睡眠时间(小时) *" prop="sleepTime" required>
                <el-input-number
                  v-model="formData.sleepTime"
                  :min="0"
                  :max="24"
                  :precision="1"
                  :step="0.5"
                  placeholder="建议: 7-9小时"
                  style="width: 100%"
                />
                <div class="field-hint">建议: 7-9小时/天</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="饮水量(ml)" prop="waterIntake">
                <el-input-number
                  v-model="formData.waterIntake"
                  :min="0"
                  :max="10000"
                  :step="100"
                  placeholder="建议: 2000-2500ml"
                  style="width: 100%"
                />
                <div class="field-hint">建议: 2000-2500ml/天</div>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 扩展健康数据 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><DataAnalysis /></el-icon>
            详细数据
          </h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="睡眠质量(1-10) *" prop="sleepQuality" required>
                <el-rate
                  v-model="formData.sleepQuality"
                  :max="10"
                  show-score
                  score-template="{value}分"
                />
                <div class="field-hint">1分=很差，10分=很好</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="心情评分(1-10) *" prop="moodScore" required>
                <el-rate
                  v-model="formData.moodScore"
                  :max="10"
                  show-score
                  score-template="{value}分"
                />
                <div class="field-hint">1分=很差，10分=很好</div>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="压力评分(1-10) *" prop="stressScore" required>
                <el-rate
                  v-model="formData.stressScore"
                  :max="10"
                  show-score
                  score-template="{value}分"
                />
                <div class="field-hint">1分=很低，10分=很高</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="心率(次/分钟) *" prop="heartRate" required>
                <el-input-number
                  v-model="formData.heartRate"
                  :min="40"
                  :max="200"
                  placeholder="正常范围: 60-100"
                  style="width: 100%"
                />
                <div class="field-hint">正常范围: 60-100次/分钟</div>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 运动数据 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><Basketball /></el-icon>
            运动数据
          </h3>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="运动时长(分钟)" prop="exerciseDuration">
                <el-input-number
                  v-model="formData.exerciseDuration"
                  :min="0"
                  :max="480"
                  placeholder="请输入运动时长"
                  style="width: 100%"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="运动类型" prop="exerciseType">
                <el-select v-model="formData.exerciseType" placeholder="请选择运动类型" style="width: 100%">
                  <el-option label="跑步" value="跑步" />
                  <el-option label="游泳" value="游泳" />
                  <el-option label="骑行" value="骑行" />
                  <el-option label="健身" value="健身" />
                  <el-option label="瑜伽" value="瑜伽" />
                  <el-option label="篮球" value="篮球" />
                  <el-option label="足球" value="足球" />
                  <el-option label="羽毛球" value="羽毛球" />
                  <el-option label="乒乓球" value="乒乓球" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 生理指标 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><FirstAidKit /></el-icon>
            生理指标
          </h3>
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="收缩压" prop="bloodPressureSystolic">
                <el-input-number
                  v-model="formData.bloodPressureSystolic"
                  :min="70"
                  :max="250"
                  placeholder="收缩压"
                  style="width: 100%"
                />
                <div class="field-hint">正常范围: 90-140mmHg</div>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="舒张压" prop="bloodPressureDiastolic">
                <el-input-number
                  v-model="formData.bloodPressureDiastolic"
                  :min="40"
                  :max="150"
                  placeholder="舒张压"
                  style="width: 100%"
                />
                <div class="field-hint">正常范围: 60-90mmHg</div>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="血糖值" prop="bloodSugar">
                <el-input-number
                  v-model="formData.bloodSugar"
                  :min="1"
                  :max="30"
                  :precision="1"
                  placeholder="血糖值"
                  style="width: 100%"
                />
                <div class="field-hint">正常范围: 3.9-6.1mmol/L</div>
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <!-- 备注 -->
        <el-form-item label="备注" prop="notes">
          <el-input
            v-model="formData.notes"
            type="textarea"
            :rows="3"
            placeholder="记录其他相关信息...（Ctrl+Enter保存）"
            @keyup.ctrl.enter="handleSave"
          />
        </el-form-item>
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
import { ref, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Monitor, DataAnalysis, Basketball, FirstAidKit } from '@element-plus/icons-vue'
import { healthManagementApi } from '@/api/healthManagement'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  userProfile: {
    type: Object,
    default: null
  },
  currentHealthData: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue', 'data-saved'])

// 响应式数据
const dialogVisible = ref(false)
const formRef = ref(null)
const saving = ref(false)
const formData = ref({
  date: new Date(),
  weight: null,
  height: null,
  steps: null,
  sleepTime: null,
  waterIntake: null,
  sleepQuality: null,
  moodScore: null,
  stressScore: null,
  heartRate: null,
  exerciseDuration: null,
  exerciseType: '',
  bloodPressureSystolic: null,
  bloodPressureDiastolic: null,
  bloodSugar: null,
  notes: ''
})

// 表单验证规则
const formRules = {
  date: [
    { required: true, message: '请选择记录日期', trigger: 'change' }
  ]
}

// 监听器
watch(() => props.modelValue, (newVal) => {
  dialogVisible.value = newVal
  if (newVal) {
    resetForm()
  }
})

watch(dialogVisible, (newVal) => {
  emit('update:modelValue', newVal)
})

// 方法
const resetForm = () => {
  formData.value = {
    date: new Date(),
    weight: props.currentHealthData?.weight || props.userProfile?.weight || null,
    height: props.currentHealthData?.height || props.userProfile?.height || null,
    steps: props.currentHealthData?.steps || null,
    sleepTime: props.currentHealthData?.sleepTime || null,
    waterIntake: props.currentHealthData?.waterIntake || null,
    sleepQuality: props.currentHealthData?.sleepQuality || null,
    moodScore: props.currentHealthData?.moodScore || null,
    stressScore: props.currentHealthData?.stressScore || null,
    heartRate: props.currentHealthData?.heartRate || null,
    exerciseDuration: props.currentHealthData?.exerciseDuration || null,
    exerciseType: props.currentHealthData?.exerciseType || '',
    bloodPressureSystolic: props.currentHealthData?.bloodPressureSystolic || null,
    bloodPressureDiastolic: props.currentHealthData?.bloodPressureDiastolic || null,
    bloodSugar: props.currentHealthData?.bloodSugar || null,
    notes: props.currentHealthData?.notes || ''
  }
}

const disabledDate = (time) => {
  // 禁用未来日期
  return time.getTime() > Date.now()
}

const handleClose = () => {
  dialogVisible.value = false
}

const handleSave = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    saving.value = true
    
    // 格式化日期
    const formattedData = {
      ...formData.value,
      date: formData.value.date.toISOString().split('T')[0]
    }
    
    const response = await healthManagementApi.saveExtendedHealthData(formattedData)
    
    if (response.success) {
      ElMessage.success('健康数据保存成功')
      emit('data-saved')
      handleClose()
    } else {
      ElMessage.error(response.message || '保存健康数据失败')
    }
  } catch (error) {
    console.error('保存健康数据失败:', error)
    ElMessage.error('保存健康数据失败')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.data-input-content {
  max-height: 70vh;
  overflow-y: auto;
}

.form-section {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #EBEEF5;
}

.form-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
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

:deep(.el-rate) {
  display: flex;
  align-items: center;
}

:deep(.el-rate__text) {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
}

.field-hint {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  padding-left: 4px;
  font-style: italic;
}

.form-section .el-form-item[required] .el-form-item__label::before {
  content: '*';
  color: #f56c6c;
  margin-right: 4px;
}
</style>
