<template>
  <div class="about-us-container" :style="{ backgroundImage: `url(${bgImageUrl})` }">
    <!-- 页面标题区 -->
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title mobile-title-lg">关于我们 <span class="page-title-en">About Us</span></h1>
        <p class="page-subtitle">智慧健康社区 - 您的健康管理伙伴<br><span class="page-subtitle-en">Smart Health Community - Your Health Management Partner</span></p>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 公司介绍卡片 -->
      <div class="info-card fade-in">
        <div class="card-header">
          <el-icon class="header-icon"><InfoFilled /></el-icon>
          <h2>公司简介</h2>
        </div>
        <div class="card-content">
          <p class="intro-text">
            智慧健康社区（Smart Health Community）是一家专注于健康管理服务的互联网平台。我们致力于通过先进的AI技术和专业
            的健康知识，为用户提供个性化的健康管理解决方案。平台汇聚了丰富的健康科普内容、专业的营养
            分析工具、智能膳食计划和全方位的健康数据管理功能，帮助用户建立科学健康的生活方式。
          </p>
          <p class="intro-text">
            我们坚信，每个人都应该拥有便捷获取专业健康知识的权利，通过科技的力量，让健康管理变得简单、
            高效、精准。平台整合了来自全球的营养数据库和健康科学研究成果，结合智能推荐算法，为用户
            量身定制健康方案，实现真正的个性化健康服务。
          </p>
        </div>
      </div>



      <!-- 核心功能特色 -->
      <div class="features-section fade-in">
        <div class="section-header">
          <h2>核心功能</h2>
          <p>为您提供全方位的健康服务</p>
        </div>
        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><Reading /></el-icon>
            </div>
            <h3>健康科普</h3>
            <p>专业的健康知识库，涵盖营养学、疾病预防、运动健康等多个领域</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><Food /></el-icon>
            </div>
            <h3>营养分析</h3>
            <p>基于Edamam数据库，智能分析食物营养成分，帮助您科学选择食物</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><Calendar /></el-icon>
            </div>
            <h3>膳食计划</h3>
            <p>个性化膳食规划，根据您的健康目标定制专属营养方案</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><DataAnalysis /></el-icon>
            </div>
            <h3>健康数据管理</h3>
            <p>全方位记录和管理您的健康数据，生成可视化的健康报告</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><Service /></el-icon>
            </div>
            <h3>AI健康咨询</h3>
            <p>智能健康顾问，24小时在线解答您的健康疑问</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><ChatDotRound /></el-icon>
            </div>
            <h3>即时私信</h3>
            <p>支持文字、图片、语音消息，图片预览与撤回；未读同步、实时送达</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><EditPen /></el-icon>
            </div>
            <h3>社区互动</h3>
            <p>发布健康动态、分享经验心得，点赞评论收藏，关注优质博主，构建健康社交圈</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><Sunny /></el-icon>
            </div>
            <h3>天气与地图</h3>
            <p>实时天气预报、空气质量监测，智能推荐附近医院、健身场所等健康设施</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon size="40"><User /></el-icon>
            </div>
            <h3>人脸识别登录</h3>
            <p>支持人脸识别快速登录，安全便捷，保护您的账户安全与隐私</p>
          </div>
        </div>
      </div>

      <!-- 团队介绍 -->
      <div class="team-section fade-in">
        <div class="section-header">
          <h2>我们的团队</h2>
          <p>一群热爱技术与健康的践行者</p>
        </div>
        <div class="team-grid">
          <div class="team-card">
            <div class="avatar" :style="{ backgroundImage: `url(${principal1})` }"></div>
            <h3>产品负责人 · 李晨</h3>
            <p>负责产品规划与体验设计，聚焦健康管理的真实价值</p>
            <ul>
              <li>产品路线与需求把控</li>
              <li>端到端体验与可用性评审</li>
            </ul>
          </div>
          <div class="team-card">
            <div class="avatar" :style="{ backgroundImage: `url(${principal2})` }"></div>
            <h3>后端架构 · 王楠</h3>
            <p>主导服务端架构与数据模型，保障消息与健康数据的稳定与安全</p>
            <ul>
              <li>消息系统（WebSocket + REST）、文件上传</li>
              <li>私信撤回、未读同步、拉黑与权限机制</li>
            </ul>
          </div>
          <div class="team-card">
            <div class="avatar" :style="{ backgroundImage: `url(${principal3})` }"></div>
            <h3>前端工程 · 周一</h3>
            <p>负责用户端 UI 与交互实现，打造轻快、易用的多端体验</p>
            <ul>
              <li>消息界面（图片预览、语音录制、撤回交互）</li>
              <li>营养分析、膳食计划、健康图表可视化</li>
            </ul>
          </div>
          <div class="team-card">
            <div class="avatar" :style="{ backgroundImage: `url(${principal4})` }"></div>
            <h3>算法与数据 · 陈晓</h3>
            <p>整合营养与健康数据，提供智能分析与推荐</p>
            <ul>
              <li>Edamam 数据对接与营养标签解析</li>
              <li>健康目标与膳食计划的智能匹配</li>
            </ul>
          </div>
        </div>
      </div>
      <!-- 联系方式卡片 -->
      <div class="info-card fade-in">
        <div class="card-header">
          <el-icon class="header-icon"><Message /></el-icon>
          <h2>联系我们</h2>
        </div>
        <div class="contact-info">
          <div class="contact-item">
            <el-icon class="contact-icon"><Message /></el-icon>
            <div class="contact-details">
              <span class="contact-label">邮箱</span>
              <span class="contact-value">healthycommunity@163.com</span>
            </div>
          </div>
          <div class="contact-item">
            <el-icon class="contact-icon"><Location /></el-icon>
            <div class="contact-details">
              <span class="contact-label">地址</span>
              <span class="contact-value">广东省广州市天河区天河路123号健康大厦18层</span>
            </div>
          </div>
        </div>
      </div>
      <!-- 我们的使命 -->
      <div class="mission-card fade-in">
        <div class="mission-header">
          <el-icon class="mission-icon"><Flag /></el-icon>
          <h2>我们的使命</h2>
        </div>
        <p class="mission-text">
          让每个人都能享受到专业、便捷、个性化的健康管理服务，通过科技的力量改善人们的健康生活品质，
          构建一个健康、智慧、和谐的美好社区。
        </p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { InfoFilled, Message, Location, Reading, Food, Calendar, DataAnalysis, Service, ChatDotRound, Flag, EditPen, Sunny, User } from '@element-plus/icons-vue';
import feedbackBackground from '@/assets/picture/food/feedback.png';
import principal1 from '@/assets/picture/principal/priincipal1.png';
import principal2 from '@/assets/picture/principal/priincipal2.png';
import principal3 from '@/assets/picture/principal/priincipal 3.png';
import principal4 from '@/assets/picture/principal/priincipal4.png';
import FooterBottom from "@/components/FooterBottom.vue";

const bgImageUrl = ref(feedbackBackground);
</script>

<style scoped>
.about-us-container {
  position: relative;
  overflow-x: hidden;
  width: 100vw;
  max-width: 100vw;
  margin: 0;
  padding: 0;
  /* 突破父容器限制，从页面最顶部和左右边缘开始 */
  left: 50%;
  right: 50%;
  margin-left: -50vw;
  margin-right: -50vw;
  /* 从页面最顶部开始，完全抵消所有可能的间距 */
  margin-top: 0;
  top: 0;
  min-height: 100vh;
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  padding-top: 24px;
  padding-bottom: 24px;
  /* 确保没有额外的间距 */
  border: 0;
  outline: 0;
}

/* 页面标题区 */
.page-header {
  margin-bottom: 32px;
  text-align: center;
  padding: 48px 32px;
  background: linear-gradient(135deg, rgba(253, 245, 245, 0.8) 0%, rgba(240, 253, 244, 0.95) 100%);
  border-radius: 1rem;
  border: 2px solid rgba(16, 185, 129, 0.2);
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  transition: all 0.3s ease;
  max-width: 1140px;
  margin: 0 auto 32px;
}

.page-header:hover {
  transform: translateY(-5px);
  border-color: rgba(16, 185, 129, 0.4);
  box-shadow: 0 8px 24px rgba(16, 185, 129, 0.2);
}

.page-title {
  font-size: 48px;
  font-weight: 700;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 16px 0;

  .page-title-en {
    display: block;
    font-size: 20px;
    font-weight: 400;
    margin-top: 8px;
    opacity: 0.7;
    -webkit-text-fill-color: #64748b;
  }
}

.page-subtitle {
  font-size: 20px;
  color: #64748b;
  margin: 0;

  .page-subtitle-en {
    display: block;
    font-size: 14px;
    margin-top: 6px;
    opacity: 0.7;
  }
}

/* 内容区域 */
.main-content {
  max-width: 1140px;
  margin: 0 auto;
}

/* 信息卡片 */
.info-card {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
  border-radius: 1rem;
  border: 2px solid rgba(16, 185, 129, 0.2);
  padding: 32px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  transition: all 0.3s ease;
}

.info-card:hover {
  transform: translateY(-5px);
  border-color: rgba(16, 185, 129, 0.4);
  box-shadow: 0 8px 24px rgba(16, 185, 129, 0.2);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f1f5f9;
}

.header-icon {
  font-size: 32px;
  color: #10b981;
}

.card-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.card-content {
  font-size: 16px;
  line-height: 1.8;
  color: #475569;
}

.intro-text {
  margin-bottom: 20px;
  text-align: justify;
}

.intro-text:last-child {
  margin-bottom: 0;
}

/* 联系信息 */
.contact-info {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  transition: all 0.3s ease;
}

.contact-item:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translateX(8px);
}

.contact-icon {
  font-size: 28px;
  color: #10b981;
}

.contact-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.contact-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
}

.contact-value {
  font-size: 16px;
  color: #1e293b;
  font-weight: 500;
}

/* 功能特色区域 */
.features-section {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
  border-radius: 1rem;
  border: 2px solid rgba(16, 185, 129, 0.2);
  padding: 32px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
}

.section-header {
  text-align: center;
  margin-bottom: 32px;
}

.section-header h2 {
  font-size: 28px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.section-header p {
  font-size: 16px;
  color: #64748b;
  margin: 0;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
}

/* 团队 */
.team-section {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(236, 253, 245, 0.95) 100%);
  border-radius: 1rem;
  border: 2px solid rgba(16, 185, 129, 0.2);
  padding: 32px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}

.team-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
}

.team-card {
  background: rgba(255,255,255,0.7);
  border: 1px solid rgba(16,185,129,0.18);
  border-radius: 12px;
  padding: 20px;
  transition: all .25s ease;
}

.team-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 10px 22px rgba(16, 185, 129, 0.18);
  border-color: rgba(16, 185, 129, 0.35);
}

.team-card .avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  box-shadow: 0 4px 10px rgba(0,0,0,0.08);
  margin-bottom: 12px;
}

.team-card h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #1e293b;
}

.team-card p {
  margin: 0 0 10px 0;
  color: #475569;
  font-size: 14px;
}

.team-card ul {
  margin: 0;
  padding-left: 18px;
  color: #64748b;
  font-size: 13px;
  line-height: 1.6;
}

.feature-card {
  background: rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  padding: 24px;
  text-align: center;
  transition: all 0.3s ease;
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 24px rgba(16, 185, 129, 0.15);
  border-color: rgba(16, 185, 129, 0.4);
  background: rgba(255, 255, 255, 0.95);
}

.feature-icon {
  margin-bottom: 16px;
  color: #10b981;
}

.feature-card h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 12px 0;
}

.feature-card p {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  margin: 0;
}

/* 使命卡片 */
.mission-card {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
  border-radius: 1rem;
  border: 2px solid rgba(16, 185, 129, 0.2);
  padding: 32px;
  text-align: center;
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  transition: all 0.3s ease;
  margin-bottom: 24px;
}

.mission-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(16, 185, 129, 0.2);
  border-color: rgba(16, 185, 129, 0.4);
}

.mission-header {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 24px;
}

.mission-icon {
  font-size: 32px;
  color: #10b981;
}

.mission-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.mission-text {
  font-size: 16px;
  line-height: 1.8;
  color: #475569;
  text-align: justify;
  max-width: 900px;
  margin: 0 auto;
}

/* 动画效果 */
.fade-in {
  animation: fadeIn 0.6s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .about-us-container {
    padding: 16px 0;
    min-height: auto;
  }

  .page-header {
    padding: 20px 16px;
    margin-bottom: 24px;
    margin-left: 16px;
    margin-right: 16px;
  }

  .page-title {
    font-size: 26px;
    margin-bottom: 12px;
  }

  .page-subtitle {
    font-size: 15px;
  }

  .main-content {
    gap: 24px;
  }

  .info-card {
    padding: 20px 16px;
  }

  .card-header {
    margin-bottom: 16px;
  }

  .card-header h2 {
    font-size: 20px;
  }

  .intro-text {
    font-size: 14px;
    line-height: 1.7;
    margin-bottom: 14px;
  }

  .section-header {
    margin-bottom: 20px;
  }

  .section-header h2 {
    font-size: 22px;
    margin-bottom: 8px;
  }

  .section-header p {
    font-size: 14px;
  }

  .features-grid {
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }
  .features-grid .feature-card:nth-child(1) {
    grid-column: span 2;
    border-radius: 16px;
  }
  .features-grid .feature-card {
    padding: 16px;
    border-radius: 14px;
  }
  .feature-card h3 {
    font-size: 1rem;
    font-weight: 700;
  }
  .feature-card p {
    font-size: 0.875rem;
    line-height: 1.5;
  }

  .feature-card {
    padding: 20px 16px;
  }

  .feature-card h3 {
    font-size: 17px;
    margin-bottom: 10px;
  }

  .feature-card p {
    font-size: 14px;
  }

  .team-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .team-card {
    padding: 20px 16px;
  }

  .team-card h3 {
    font-size: 17px;
  }

  .team-card p {
    font-size: 14px;
  }

  .team-card ul {
    font-size: 13px;
  }

  .mission-card {
    padding: 24px 16px;
  }

  .mission-header h2 {
    font-size: 20px;
  }

  .mission-text {
    font-size: 14px;
  }

  .contact-item {
    flex-direction: column;
    text-align: center;
    padding: 16px;
  }
}

@media (max-width: 480px) {
  .about-us-container {
    padding: 12px 8px;
  }

  .page-header {
    padding: 16px 12px;
  }

  .page-title {
    font-size: 22px;
  }

  .page-subtitle {
    font-size: 14px;
  }

  .info-card {
    padding: 16px 12px;
  }

  .card-header h2 {
    font-size: 18px;
  }

  .intro-text {
    font-size: 13px;
  }

  .section-header h2 {
    font-size: 20px;
  }

  .feature-card {
    padding: 16px 12px;
  }

  .feature-card h3 {
    font-size: 16px;
  }

  .feature-card p {
    font-size: 13px;
  }

  .team-card {
    padding: 16px 12px;
  }

  .mission-card {
    padding: 20px 12px;
  }

  .mission-header h2 {
    font-size: 18px;
  }

  .mission-text {
    font-size: 13px;
  }
}
</style>

