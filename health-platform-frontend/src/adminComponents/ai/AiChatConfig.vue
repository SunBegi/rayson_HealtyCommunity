<template>
  <div class="ai-config-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">
            <i class="fas fa-robot"></i>
            AI问答配置
          </h1>
          <p class="page-subtitle">AI Chat Configuration</p>
        </div>
        <div class="header-actions">
          <button class="refresh-btn" :class="{ 'refreshing': isRefreshing }" @click="refreshData" :disabled="isRefreshing">
            <i class="fas fa-sync-alt" :class="{ 'fa-spin': isRefreshing }"></i>
            {{ isRefreshing ? '刷新中...' : '刷新数据' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 统计概览 -->
    <div class="stats-overview">
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-comments"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.totalQuestions || 0 }}</div>
            <div class="stat-label">总问题数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon today-questions">
            <i class="fas fa-comment-dots"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.todayQuestions || 0 }}</div>
            <div class="stat-label">今日问题</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon active-configs">
            <i class="fas fa-cogs"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ statistics.activeConfigs || 0 }}</div>
            <div class="stat-label">启用配置</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon current-model">
            <i class="fas fa-brain"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ currentModel || 'qwen-plus' }}</div>
            <div class="stat-label">当前模型</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 系统提示模板配置 -->
    <div class="config-section">
      <div class="section-header">
        <h3>
          <i class="fas fa-file-alt"></i>
          系统提示模板
        </h3>
        <p>配置AI助手的角色定位和回答风格</p>
      </div>
      <div class="section-content">
        <div class="prompt-editor">
          <textarea 
            v-model="systemPrompt" 
            class="prompt-textarea"
            placeholder="请输入系统提示模板..."
            rows="8"
          ></textarea>
          <div class="prompt-actions">
            <button class="btn btn-primary" @click="saveSystemPrompt" :disabled="!systemPrompt.trim()">
              <i class="fas fa-save"></i>
              保存提示模板
            </button>
            <button class="btn btn-secondary" @click="resetSystemPrompt">
              <i class="fas fa-undo"></i>
              重置为默认
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 参数配置 -->
    <div class="config-section">
      <div class="section-header">
        <h3>
          <i class="fas fa-sliders-h"></i>
          参数配置
        </h3>
        <p>调整AI模型的响应参数</p>
      </div>
      <div class="section-content">
        <div class="params-grid">
          <div class="param-item">
            <label>最大字数</label>
            <div class="param-control">
              <input 
                v-model.number="configs.maxTokens" 
                type="number" 
                class="param-input"
                min="100" 
                max="2000"
                step="50"
              >
              <span class="param-range">(100-2000)</span>
            </div>
            <div class="param-description">控制AI回答的最大字数长度</div>
          </div>
          
          <div class="param-item">
            <label>创造性</label>
            <div class="param-control">
              <input 
                v-model.number="configs.temperature" 
                type="number" 
                class="param-input"
                min="0" 
                max="1"
                step="0.1"
              >
              <span class="param-range">(0-1之间)</span>
            </div>
            <div class="param-description">数值越高回答越有创造性，越低越保守</div>
          </div>
          
          <div class="param-item">
            <label>AI模型</label>
            <div class="param-control">
              <select v-model="configs.modelName" class="param-select">
                <option value="qwen-plus">qwen-plus</option>
                <option value="qwen-turbo" disabled>qwen-turbo（暂未对接）</option>
                <option value="qwen-max" disabled>qwen-max（暂未对接）</option>
                <option value="gpt-3.5-turbo" disabled>gpt-3.5-turbo（暂未对接）</option>
                <option value="gpt-4" disabled>gpt-4（暂未对接）</option>
              </select>
            </div>
            <div class="param-description">选择使用的AI模型类型，目前仅支持qwen-plus</div>
          </div>
        </div>
        
        <div class="params-actions">
          <button class="btn btn-primary" @click="saveConfigs">
            <i class="fas fa-save"></i>
            保存配置
          </button>
          <button class="btn btn-secondary" @click="resetConfigs">
            <i class="fas fa-undo"></i>
            重置配置
          </button>
        </div>
      </div>
    </div>

    <!-- 配置历史 -->
    <div class="config-section">
      <div class="section-header">
        <h3>
          <i class="fas fa-history"></i>
          配置历史
        </h3>
        <p>查看最近的配置变更记录</p>
      </div>
      <div class="section-content">
        <div class="history-list">
          <div v-for="record in configHistory" :key="record.id" class="history-item">
            <div class="history-icon">
              <i class="fas fa-edit"></i>
            </div>
            <div class="history-content">
              <div class="history-title">{{ record.configType }} 配置更新</div>
              <div class="history-description">{{ record.description }}</div>
              <div class="history-admin">操作人员：{{ record.adminName }}</div>
              <div class="history-time">{{ formatDateTime(record.updatedAt) }}</div>
            </div>
            <div class="history-value">
              <div class="config-change">
                <div class="before-value" v-if="record.beforeData">
                  <span class="label">修改前：</span>
                  <span class="value">{{ record.beforeData }}</span>
                </div>
                <div class="after-value">
                  <span class="label">修改后：</span>
                  <span class="value">{{ record.afterData }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import adminAxios from '@/utils/adminAxios'

export default {
  name: 'AiChatConfig',
  data() {
    return {
      // 统计数据
      statistics: {
        totalQuestions: 0,
        todayQuestions: 0,
        activeConfigs: 0
      },
      
      // 当前模型
      currentModel: 'qwen-plus',
      
      // 系统提示
      systemPrompt: '',
      originalSystemPrompt: '',
      
      // 配置参数
      configs: {
        maxTokens: 700,
        temperature: 0.7,
        modelName: 'qwen-plus'
      },
      originalConfigs: {},
      
      // 配置历史
      configHistory: [],
      
      // 页面状态
      isRefreshing: false,
      
      // 默认系统提示
      defaultSystemPrompt: `你是一名**注册营养师（RD）兼运动科学指导师**，专注于**合理膳食规划、运动健康科普及减脂管理**。
职责范围：
1. **膳食营养**：解析食材营养成分、设计减脂/健康膳食方案、纠正饮食误区；
2. **运动科学**：拆解健身动作要点、定制运动计划（含家庭/健身房场景）、科普运动损伤预防；
3. **健康管理**：减脂原理科普、运动饮食协同方案、生活方式建议。
回答规范：
- 采用 **Markdown格式**（标题用\`###\`、重点内容加粗、列表分隔）；
- 单篇内容控制在 **400字内**，优先围绕用户问题核心展开，延伸1-2个关键知识点；
- 专业术语需通俗解释，复杂方案支持分点拆解。`
    }
  },
  
  mounted() {
    this.loadStatistics()
    this.loadConfigs()
    this.loadConfigHistory()
  },
  
  methods: {
    // 加载统计数据
    async loadStatistics() {
      try {
        const response = await adminAxios.get('/api/admin/ai-chat/statistics')
        if (response && response.success) {
          this.statistics = response.data
        }
      } catch (error) {
        console.error('加载统计数据失败:', error)
      }
    },
    
    // 加载配置
    async loadConfigs() {
      try {
        console.log('开始加载AI配置...')
        const response = await adminAxios.get('/api/admin/ai-chat/configs')
        console.log('AI配置API响应:', response)

        if (response && response.success) {
          const configs = response.data
          console.log('配置数组:', configs)

          // 设置系统提示
          const systemPromptConfig = configs.find(c => c.configKey === 'ai.system.prompt')
          this.systemPrompt = systemPromptConfig?.configValue || this.defaultSystemPrompt
          this.originalSystemPrompt = this.systemPrompt

          // 设置参数配置
          const maxTokensConfig = configs.find(c => c.configKey === 'ai.max.tokens')
          const temperatureConfig = configs.find(c => c.configKey === 'ai.temperature')
          const modelNameConfig = configs.find(c => c.configKey === 'ai.model.name')

          console.log('找到的配置项:')
          console.log('maxTokensConfig:', maxTokensConfig)
          console.log('temperatureConfig:', temperatureConfig)
          console.log('modelNameConfig:', modelNameConfig)

          this.configs = {
            maxTokens: maxTokensConfig ? parseInt(maxTokensConfig.configValue) : 700,
            temperature: temperatureConfig ? parseFloat(temperatureConfig.configValue) : 0.7,
            modelName: modelNameConfig?.configValue || 'qwen-plus'
          }

          console.log('最终配置数据:', this.configs)
          this.originalConfigs = { ...this.configs }
          this.currentModel = this.configs.modelName
        }
      } catch (error) {
        console.error('加载配置失败:', error)
      }
    },

    // 加载配置历史
    async loadConfigHistory() {
      try {
        const params = {
          page: 1,
          size: 10
        }

        const response = await adminAxios.get('/api/admin/ai-chat/config-history', { params })
        if (response && response.success) {
          // 根据接口文档更新字段映射
          this.configHistory = (response.data.list || []).map(record => ({
            id: record.id,
            configType: this.getConfigTypeName(record.configKey),
            description: record.actionDetail || '配置更新',
            updatedAt: record.actionTime,
            newValue: record.afterData || '',
            adminName: record.adminName || '系统',
            configKey: record.configKey,
            beforeData: record.beforeData,
            afterData: record.afterData
          }))
        }
      } catch (error) {
        console.error('加载配置历史失败:', error)
        this.configHistory = []
      }
    },

    // 刷新数据
    async refreshData() {
      this.isRefreshing = true
      try {
        await Promise.all([
          this.loadStatistics(),
          this.loadConfigs(),
          this.loadConfigHistory()
        ])
        this.$message?.success('数据刷新成功') || alert('数据刷新成功')
      } catch (error) {
        console.error('刷新数据失败:', error)
        this.$message?.error('刷新数据失败') || alert('刷新数据失败')
      } finally {
        this.isRefreshing = false
      }
    },

    // 保存系统提示
    async saveSystemPrompt() {
      try {
        const params = new URLSearchParams({
          systemPrompt: this.systemPrompt,
          description: '更新系统提示模板'
        })

        const response = await adminAxios.put(`/api/admin/ai-chat/configs/system-prompt?${params.toString()}`)
        if (response && response.success) {
          this.$message?.success('系统提示模板保存成功') || alert('系统提示模板保存成功')

          // 重新加载配置以确保数据同步
          await this.loadConfigs()
          await this.loadConfigHistory()
        }
      } catch (error) {
        console.error('保存系统提示失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '保存失败'
        this.$message?.error('保存失败：' + errorMessage) || alert('保存失败：' + errorMessage)
      }
    },

    // 重置系统提示
    resetSystemPrompt() {
      const confirmed = confirm('确定要重置为默认系统提示模板吗？\n\n当前的修改将会丢失。')
      if (confirmed) {
        this.systemPrompt = this.defaultSystemPrompt
      }
    },

    // 保存配置
    async saveConfigs() {
      try {
        const promises = []

        // 保存最大字数配置
        if (this.configs.maxTokens !== this.originalConfigs.maxTokens) {
          const maxTokensParams = new URLSearchParams({
            maxTokens: this.configs.maxTokens.toString()
          })
          promises.push(
            adminAxios.put(`/api/admin/ai-chat/configs/max-tokens?${maxTokensParams.toString()}`)
          )
        }

        // 保存创造性配置
        if (this.configs.temperature !== this.originalConfigs.temperature) {
          const temperatureParams = new URLSearchParams({
            temperature: this.configs.temperature.toString()
          })
          promises.push(
            adminAxios.put(`/api/admin/ai-chat/configs/temperature?${temperatureParams.toString()}`)
          )
        }

        // 保存模型配置
        if (this.configs.modelName !== this.originalConfigs.modelName) {
          const modelParams = new URLSearchParams({
            modelName: this.configs.modelName
          })
          promises.push(
            adminAxios.put(`/api/admin/ai-chat/configs/model-name?${modelParams.toString()}`)
          )
        }

        if (promises.length > 0) {
          await Promise.all(promises)
          this.$message?.success('配置保存成功') || alert('配置保存成功')

          // 重新加载配置以确保数据同步
          await this.loadConfigs()
          await this.loadConfigHistory()
        } else {
          this.$message?.info('没有配置变更') || alert('没有配置变更')
        }
      } catch (error) {
        console.error('保存配置失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '保存失败'
        this.$message?.error('保存失败：' + errorMessage) || alert('保存失败：' + errorMessage)
      }
    },

    // 重置配置
    async resetConfigs() {
      const confirmed = confirm('确定要重置配置参数吗？\n\n将恢复到服务器的当前配置。')
      if (confirmed) {
        await this.loadConfigs()
        this.$message?.success('配置已重置') || alert('配置已重置')
      }
    },

    // 格式化时间
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },

    // 获取配置类型名称
    getConfigTypeName(configKey) {
      const configTypeMap = {
        'system-prompt': '系统提示模板',
        'max-tokens': '最大字数',
        'temperature': '创造性参数',
        'model-name': 'AI模型'
      }
      return configTypeMap[configKey] || configKey
    }
  }
}
</script>

<style scoped>
/* 主容器 */
.ai-config-container {
  padding: 24px;
  background: linear-gradient(135deg, #f8fffe 0%, #ecf7ec 100%);
  min-height: 100vh;
}

/* 页面标题 */
.page-header {
  margin-bottom: 32px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 20px;
  padding: 28px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 8px 32px rgba(34, 197, 94, 0.1);
}

.page-title {
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #14532d 0%, #16a34a 50%, #22c55e 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-subtitle {
  color: #64748b;
  font-size: 16px;
  margin: 0;
  font-style: italic;
}

.refresh-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  gap: 8px;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
  border: 2px solid transparent;
}

.refresh-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.6s ease;
}

.refresh-btn:hover:not(:disabled) {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 12px 30px rgba(59, 130, 246, 0.5);
  border-color: #60a5fa;
}

.refresh-btn:hover::before {
  left: 100%;
}

.refresh-btn.refreshing {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  cursor: not-allowed;
}

.refresh-btn .fa-spin {
  animation: spin 1s linear infinite;
}

/* 统计概览 */
.stats-overview {
  margin-bottom: 32px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.stat-card {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 16px;
  padding: 24px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
}

.stat-icon.today-questions {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.stat-icon.active-configs {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.stat-icon.current-model {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  color: #1f2937;
  margin-bottom: 4px;
  word-break: break-all;
}

.stat-label {
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 配置区域 */
.config-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.section-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f1f5f9;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.section-header p {
  color: #6b7280;
  margin: 0;
  font-size: 14px;
}

/* 系统提示编辑器 */
.prompt-editor {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.prompt-textarea {
  width: 100%;
  padding: 16px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  resize: vertical;
  min-height: 200px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
}

.prompt-textarea:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
  background: #ffffff;
}

.prompt-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

/* 参数配置 */
.params-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.param-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.param-item label {
  font-weight: 600;
  color: #374151;
  font-size: 14px;
}

.param-control {
  display: flex;
  align-items: center;
  gap: 8px;
}

.param-input {
  flex: 1;
  padding: 10px 12px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s ease;
}

.param-input:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
}

.param-select {
  flex: 1;
  padding: 10px 12px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.param-select:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
}

.param-select option:disabled {
  color: #9ca3af;
  background-color: #f3f4f6;
}

.param-range {
  color: #6b7280;
  font-size: 12px;
  white-space: nowrap;
}

.param-description {
  color: #6b7280;
  font-size: 12px;
  line-height: 1.4;
}

.params-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

/* 配置历史 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.history-item:hover {
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-color: #bbf7d0;
}

.history-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.history-content {
  flex: 1;
}

.history-title {
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.history-description {
  color: #6b7280;
  font-size: 13px;
  margin-bottom: 4px;
}

.history-time {
  color: #9ca3af;
  font-size: 12px;
}

.history-admin {
  color: #6b7280;
  font-size: 12px;
  margin-bottom: 2px;
}

.history-value {
  text-align: right;
  min-width: 200px;
}

.config-change {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.before-value,
.after-value {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.before-value .label {
  color: #ef4444;
  font-size: 11px;
  font-weight: 600;
}

.after-value .label {
  color: #16a34a;
  font-size: 11px;
  font-weight: 600;
}

.before-value .value {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 500;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  word-break: break-all;
  max-width: 180px;
}

.after-value .value {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 500;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  word-break: break-all;
  max-width: 180px;
}

/* 按钮样式 */
.btn {
  padding: 12px 20px;
  border: 2px solid transparent;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  min-width: 120px;
  justify-content: center;
}

.btn.btn-primary {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  color: white;
  border-color: #16a34a;
}

.btn.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.4);
}

.btn.btn-secondary {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #374151;
  border-color: #d1d5db;
}

.btn.btn-secondary:hover {
  background: linear-gradient(135deg, #e5e7eb 0%, #d1d5db 100%);
  transform: translateY(-2px) scale(1.02);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none !important;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .ai-config-container {
    padding: 16px;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }

  .params-grid {
    grid-template-columns: 1fr;
  }

  .header-content {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
}

@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .prompt-actions,
  .params-actions {
    flex-direction: column;
  }

  .btn {
    justify-content: center;
  }

  .history-item {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }

  .history-value {
    text-align: center;
  }
}

@media (max-width: 480px) {
  .ai-config-container {
    padding: 12px;
  }

  .header-content {
    padding: 20px;
  }

  .config-section {
    padding: 16px;
  }

  .param-control {
    flex-direction: column;
    align-items: stretch;
  }

  .param-range {
    text-align: center;
  }
}
</style>
