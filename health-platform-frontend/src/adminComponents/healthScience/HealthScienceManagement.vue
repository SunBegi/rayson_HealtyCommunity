<template>
  <div class="health-science-container">
    <!-- 页面标题区域 -->
    <div class="health-science-header">
      <div class="header-content">
        <div class="title-section">
          <h1 class="health-science-title">
            <i class="fas fa-heartbeat"></i>
            健康科普管理
          </h1>
          <p class="health-science-subtitle">科普内容 · 知识传播 · 健康教育</p>
        </div>
        <div class="header-actions">
          <button class="refresh-btn" :class="{ 'refreshing': isRefreshing }" @click="refreshData" :disabled="isRefreshing">
            <i class="fas fa-sync-alt" :class="{ 'fa-spin': isRefreshing }"></i>
            {{ isRefreshing ? '刷新中...' : '刷新数据' }}
          </button>
          <button class="export-btn" @click="exportData">
            <i class="fas fa-download"></i>
            导出数据
          </button>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <transition-group name="stats-card" tag="div" class="stats-grid">
      <div key="total-cards" class="stat-card total-cards">
        <div class="stat-main">
          <div class="stat-icon">
            <i class="fas fa-file-alt"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(statistics.totalCards) }}</div>
            <div class="stat-trend positive">
              <i class="fas fa-arrow-up"></i>
              <span>+12%</span>
            </div>
          </div>
        </div>
        <div class="stat-label">科普卡片</div>
      </div>
      <div key="total-videos" class="stat-card total-videos">
        <div class="stat-main">
          <div class="stat-icon">
            <i class="fas fa-video"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(statistics.totalVideos) }}</div>
            <div class="stat-trend positive">
              <i class="fas fa-arrow-up"></i>
              <span>+8%</span>
            </div>
          </div>
        </div>
        <div class="stat-label">科普视频</div>
      </div>
      <div key="total-views" class="stat-card total-views">
        <div class="stat-main">
          <div class="stat-icon">
            <i class="fas fa-eye"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(statistics.totalViews) }}</div>
            <div class="stat-trend positive">
              <i class="fas fa-arrow-up"></i>
              <span>+15%</span>
            </div>
          </div>
        </div>
        <div class="stat-label">总浏览量</div>
      </div>
      <div key="total-categories" class="stat-card total-categories">
        <div class="stat-main">
          <div class="stat-icon">
            <i class="fas fa-tags"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(statistics.totalCategories) }}</div>
            <div class="stat-trend positive">
              <i class="fas fa-arrow-up"></i>
              <span>+5%</span>
            </div>
          </div>
        </div>
        <div class="stat-label">内容分类</div>
      </div>
      <div key="avg-views" class="stat-card avg-views">
        <div class="stat-main">
          <div class="stat-icon">
            <i class="fas fa-chart-line"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ formatNumber(statistics.avgViews) }}</div>
            <div class="stat-trend positive">
              <i class="fas fa-arrow-up"></i>
              <span>+10%</span>
            </div>
          </div>
        </div>
        <div class="stat-label">平均浏览量</div>
      </div>
    </transition-group>

    <!-- 内容管理标签页 -->
    <div class="content-tabs">
      <div class="tab-header">
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'cards' }" 
          @click="switchTab('cards')"
        >
          <i class="fas fa-file-alt"></i>
          科普卡片管理
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'videos' }" 
          @click="switchTab('videos')"
        >
          <i class="fas fa-video"></i>
          科普视频管理
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: activeTab === 'categories' }" 
          @click="switchTab('categories')"
        >
          <i class="fas fa-tags"></i>
          分类管理
        </button>
      </div>

      <!-- 科普卡片管理 -->
      <div v-if="activeTab === 'cards'" class="tab-content">
        <div class="section-header">
          <div class="header-left">
            <h2 class="section-title">
              <i class="fas fa-file-alt"></i>
              科普卡片列表
            </h2>
            <button 
              v-if="selectedCardIds.length > 0" 
              @click="openBatchDeleteModal('batch-card')" 
              class="batch-delete-btn-inline"
              :disabled="isDeleting"
            >
              <i class="fas fa-trash"></i>
              批量删除 ({{ selectedCardIds.length }})
            </button>
          </div>
          <div class="filter-controls">
            <button class="add-btn" @click="showCreateCardModal">
              <i class="fas fa-plus"></i>
              添加卡片
            </button>
            <select v-model="cardFilters.categoryId" @change="debouncedFilter('cards')" class="category-filter">
              <option value="1">全部分类</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>
          </div>
        </div>

        <div class="table-container">
          <transition name="fade" mode="out-in">
            <div v-if="isLoadingCards" key="loading" class="loading-state">
              <div class="loading-spinner"></div>
              <p>正在加载科普卡片...</p>
            </div>

            <div v-else-if="cards.length === 0" key="empty" class="empty-state">
              <div class="empty-icon">
                <i class="fas fa-file-alt"></i>
              </div>
              <h4>暂无科普卡片</h4>
              <p>还没有创建任何科普卡片</p>
            </div>

            <div v-else key="content" class="cards-table">
              <table class="content-table">
                <thead>
                  <tr>
                    <th style="width: 50px;">
                      <input 
                        type="checkbox" 
                        :checked="allCardsSelected" 
                        @change="toggleSelectAllCards"
                        class="select-all-checkbox"
                      />
                    </th>
                    <th class="id-col">ID</th>
                    <th class="title-col">标题</th>
                    <th class="category-col">分类</th>
                    <th class="views-col">浏览量</th>
                    <th class="description-col">描述</th>
                    <th class="action-col">操作</th>
                  </tr>
                </thead>
                <transition-group name="table-row" tag="tbody">
                  <tr v-for="(card, index) in cards" :key="card.knowledgeCard.id"
                      class="content-row"
                      :style="{ 'animation-delay': `${index * 50}ms` }">
                    <td style="width: 50px; text-align: center;">
                      <input 
                        type="checkbox" 
                        :value="card.knowledgeCard.id"
                        v-model="selectedCardIds"
                        class="row-checkbox"
                      />
                    </td>
                    <td class="id-cell">{{ card.knowledgeCard.id }}</td>
                    <td class="title-cell">
                      <div class="title-content">
                        <div class="title-text" :title="card.knowledgeCard.title">
                          {{ card.knowledgeCard.title }}
                        </div>
                      </div>
                    </td>
                    <td class="category-cell">
                      <span class="category-tag">{{ card.category?.name || '未分类' }}</span>
                    </td>
                    <td class="views-cell">
                      <div class="views-content">
                        <i class="fas fa-eye"></i>
                        <span>{{ formatNumber(card.knowledgeCard.views || 0) }}</span>
                      </div>
                    </td>
                    <td class="description-cell">
                      <div class="description-text" :title="card.knowledgeCard.description">
                        {{ truncateText(card.knowledgeCard.description, 50) }}
                      </div>
                    </td>
                    <td class="action-cell">
                      <div class="action-buttons">
                        <button class="action-btn view" @click="showViewCardModal(card)" title="查看">
                          <i class="fas fa-eye"></i>
                        </button>
                        <button class="action-btn edit" @click="showEditCardModal(card)" title="编辑">
                          <i class="fas fa-edit"></i>
                        </button>
                        <button class="action-btn delete" @click="openDeleteModal('card', card.knowledgeCard.id, card.knowledgeCard.title)" title="删除">
                          <i class="fas fa-trash"></i>
                        </button>
                      </div>
                    </td>
                  </tr>
                </transition-group>
              </table>
            </div>
          </transition>

          <!-- 分页组件 -->
          <transition name="slide-up">
            <div class="pagination-container" v-if="!isLoadingCards && cards.length > 0">
              <div class="pagination-info">
                共 {{ cardPagination.total }} 条记录，第 {{ cardPagination.current }} / {{ cardPagination.pages }} 页
                <span class="page-size-wrapper">
                  每页
                  <select
                    class="page-size-select"
                    :value="cardPagination.size"
                    @change="handleCardPageSizeChange($event)"
                  >
                    <option :value="5">5</option>
                    <option :value="10">10</option>
                    <option :value="20">20</option>
                    <option :value="50">50</option>
                  </select>
                  条
                </span>
              </div>
              <div class="pagination-controls">
                <button
                  class="page-btn"
                  :disabled="cardPagination.current <= 1"
                  @click="changeCardPage(cardPagination.current - 1)"
                >
                  <i class="fas fa-chevron-left"></i>
                  上一页
                </button>

                <div class="page-numbers">
                  <transition-group name="page-number" tag="div" class="page-numbers-group">
                    <template v-for="(page, index) in getCardPageNumbers()" :key="`page-${index}-${page}`">
                      <button
                        v-if="page !== '...'"
                        class="page-number"
                        :class="{ active: page === cardPagination.current }"
                        @click="changeCardPage(page)"
                      >
                        {{ page }}
                      </button>
                      <span v-else class="page-ellipsis">...</span>
                    </template>
                  </transition-group>
                </div>

                <button
                  class="page-btn"
                  :disabled="cardPagination.current >= cardPagination.pages"
                  @click="changeCardPage(cardPagination.current + 1)"
                >
                  下一页
                  <i class="fas fa-chevron-right"></i>
                </button>
              </div>
            </div>
          </transition>
        </div>
      </div>

      <!-- 科普视频管理 -->
      <div v-if="activeTab === 'videos'" class="tab-content">
        <div class="section-header">
          <div class="header-left">
            <h2 class="section-title">
              <i class="fas fa-video"></i>
              科普视频列表
            </h2>
            <button 
              v-if="selectedVideoIds.length > 0" 
              @click="openBatchDeleteModal('batch-video')" 
              class="batch-delete-btn-inline"
              :disabled="isDeleting"
            >
              <i class="fas fa-trash"></i>
              批量删除 ({{ selectedVideoIds.length }})
            </button>
          </div>
          <div class="filter-controls">
            <button class="add-btn" @click="showCreateVideoModal">
              <i class="fas fa-plus"></i>
              添加视频
            </button>
            <select v-model="videoFilters.categoryId" @change="debouncedFilter('videos')" class="category-filter">
              <option value="1">全部分类</option>
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>
          </div>
        </div>

        <div class="table-container">
          <transition name="fade" mode="out-in">
            <div v-if="isLoadingVideos" key="loading" class="loading-state">
              <div class="loading-spinner"></div>
              <p>正在加载科普视频...</p>
            </div>

            <div v-else-if="videos.length === 0" key="empty" class="empty-state">
              <div class="empty-icon">
                <i class="fas fa-video"></i>
              </div>
              <h4>暂无科普视频</h4>
              <p>还没有创建任何科普视频</p>
            </div>

            <div v-else key="content" class="videos-table">
              <table class="content-table">
                <thead>
                  <tr>
                    <th style="width: 50px;">
                      <input 
                        type="checkbox" 
                        :checked="allVideosSelected" 
                        @change="toggleSelectAllVideos"
                        class="select-all-checkbox"
                      />
                    </th>
                    <th class="id-col">ID</th>
                    <th class="title-col">标题</th>
                    <th class="category-col">分类</th>
                    <th class="duration-col">时长</th>
                    <th class="thumbnail-col">封面</th>
                    <th class="action-col">操作</th>
                  </tr>
                </thead>
                <transition-group name="table-row" tag="tbody">
                  <tr v-for="(video, index) in videos" :key="video.id"
                      class="content-row"
                      :style="{ 'animation-delay': `${index * 50}ms` }">
                    <td style="width: 50px; text-align: center;">
                      <input 
                        type="checkbox" 
                        :value="video.id"
                        v-model="selectedVideoIds"
                        class="row-checkbox"
                      />
                    </td>
                    <td class="id-cell">{{ video.id }}</td>
                    <td class="title-cell">
                      <div class="title-content">
                        <div class="title-text" :title="video.title">
                          {{ video.title }}
                        </div>
                      </div>
                    </td>
                    <td class="category-cell">
                      <span class="category-tag">{{ video.categories?.name || '未分类' }}</span>
                    </td>
                    <td class="duration-cell">
                      <div class="duration-content">
                        <i class="fas fa-clock"></i>
                        <span>{{ video.duration }}</span>
                      </div>
                    </td>
                    <td class="thumbnail-cell">
                      <div class="thumbnail-preview" v-if="video.thumbnail">
                        <img :src="video.thumbnail" :alt="video.title" />
                      </div>
                      <div v-else class="no-thumbnail">
                        <i class="fas fa-image"></i>
                      </div>
                    </td>
                    <td class="action-cell">
                      <div class="action-buttons">
                        <button class="action-btn view" @click="showViewVideoModal(video)" title="查看">
                          <i class="fas fa-eye"></i>
                        </button>
                        <button class="action-btn edit" @click="showEditVideoModal(video)" title="编辑">
                          <i class="fas fa-edit"></i>
                        </button>
                        <button class="action-btn delete" @click="openDeleteModal('video', video.id, video.title)" title="删除">
                          <i class="fas fa-trash"></i>
                        </button>
                      </div>
                    </td>
                  </tr>
                </transition-group>
              </table>
            </div>
          </transition>

          <!-- 分页组件 -->
          <transition name="slide-up">
            <div class="pagination-container" v-if="!isLoadingVideos && videos.length > 0">
              <div class="pagination-info">
                共 {{ videoPagination.total }} 条记录，第 {{ videoPagination.current }} / {{ videoPagination.pages }} 页
                <span class="page-size-wrapper">
                  每页
                  <select
                    class="page-size-select"
                    :value="videoFilters.size"
                    @change="handleVideoPageSizeChange($event)"
                  >
                    <option :value="5">5</option>
                    <option :value="10">10</option>
                    <option :value="20">20</option>
                    <option :value="50">50</option>
                  </select>
                  条
                </span>
              </div>
              <div class="pagination-controls">
                <button
                  class="page-btn"
                  :disabled="videoPagination.current <= 1"
                  @click="changeVideoPage(videoPagination.current - 1)"
                >
                  <i class="fas fa-chevron-left"></i>
                  上一页
                </button>

                <div class="page-numbers">
                  <transition-group name="page-number" tag="div" class="page-numbers-group">
                    <template v-for="(page, index) in getVideoPageNumbers()" :key="`video-page-${index}-${page}`">
                      <button
                        v-if="page !== '...'"
                        class="page-number"
                        :class="{ active: page === videoPagination.current }"
                        @click="changeVideoPage(page)"
                      >
                        {{ page }}
                      </button>
                      <span v-else class="page-ellipsis">...</span>
                    </template>
                  </transition-group>
                </div>

                <button
                  class="page-btn"
                  :disabled="videoPagination.current >= videoPagination.pages"
                  @click="changeVideoPage(videoPagination.current + 1)"
                >
                  下一页
                  <i class="fas fa-chevron-right"></i>
                </button>
              </div>
            </div>
          </transition>
        </div>
      </div>

      <!-- 分类管理 -->
      <div v-if="activeTab === 'categories'" class="tab-content">
        <div class="section-header">
          <div class="header-left">
            <h2 class="section-title">
              <i class="fas fa-tags"></i>
              分类列表
            </h2>
            <button 
              v-if="selectedCategoryIds.length > 0" 
              @click="openBatchDeleteModal('batch-category')" 
              class="batch-delete-btn-inline"
              :disabled="isDeleting"
            >
              <i class="fas fa-trash"></i>
              批量删除 ({{ selectedCategoryIds.length }})
            </button>
          </div>
          <div class="filter-controls">
            <button class="add-btn" @click="showCreateCategoryModal">
              <i class="fas fa-plus"></i>
              添加分类
            </button>
          </div>
        </div>

        <div class="table-container">
          <transition name="fade" mode="out-in">
            <div v-if="isLoadingCategories" key="loading" class="loading-state">
              <div class="loading-spinner"></div>
              <p>正在加载分类数据...</p>
            </div>

            <div v-else-if="categories.length === 0" key="empty" class="empty-state">
              <div class="empty-icon">
                <i class="fas fa-tags"></i>
              </div>
              <h4>暂无分类</h4>
              <p>还没有创建任何分类</p>
            </div>

            <div v-else key="content" class="categories-table">
              <table class="content-table">
                <thead>
                  <tr>
                    <th style="width: 50px;">
                      <input 
                        type="checkbox" 
                        :checked="allCategoriesSelected" 
                        @change="toggleSelectAllCategories"
                        class="select-all-checkbox"
                      />
                    </th>
                    <th class="id-col">ID</th>
                    <th class="name-col">分类名称</th>
                    <th class="cards-col">卡片数量</th>
                    <th class="videos-col">视频数量</th>
                    <th class="action-col">操作</th>
                  </tr>
                </thead>
                <transition-group name="table-row" tag="tbody">
                  <tr v-for="(category, index) in categories" :key="category.id"
                      class="content-row"
                      :style="{ 'animation-delay': `${index * 50}ms` }">
                    <td style="width: 50px; text-align: center;">
                      <input 
                        type="checkbox" 
                        :value="category.id"
                        v-model="selectedCategoryIds"
                        class="row-checkbox"
                      />
                    </td>
                    <td class="id-cell">{{ category.id }}</td>
                    <td class="name-cell">
                      <div class="name-content">
                        <div class="name-text" :title="category.name">
                          {{ category.name }}
                        </div>
                      </div>
                    </td>
                    <td class="cards-cell">
                      <div class="count-content">
                        <i class="fas fa-file-alt"></i>
                        <span>{{ category.cardCount || 0 }}</span>
                      </div>
                    </td>
                    <td class="videos-cell">
                      <div class="count-content">
                        <i class="fas fa-video"></i>
                        <span>{{ category.videoCount || 0 }}</span>
                      </div>
                    </td>
                    <td class="action-cell">
                      <div class="action-buttons">
                        <button class="action-btn edit" @click="showEditCategoryModal(category)" title="编辑">
                          <i class="fas fa-edit"></i>
                        </button>
                        <button class="action-btn delete" @click="openDeleteModal('category', category.id, category.name)" title="删除">
                          <i class="fas fa-trash"></i>
                        </button>
                      </div>
                    </td>
                  </tr>
                </transition-group>
              </table>
            </div>
          </transition>

          <!-- 分页组件 -->
          <transition name="slide-up">
            <div class="pagination-container" v-if="!isLoadingCategories && categoryPagination.total > 0" 
                 :key="`pagination-${categoryPagination.total}-${categoryPagination.pages}`">
              <div class="pagination-info">
                共 {{ categoryPagination.total }} 条记录，第 {{ categoryPagination.current }} / {{ categoryPagination.pages }} 页
                <span class="page-size-wrapper">
                  每页
                  <select
                    class="page-size-select"
                    :value="categoryPagination.size"
                    @change="handleCategoryPageSizeChange($event)"
                  >
                    <option :value="5">5</option>
                    <option :value="10">10</option>
                    <option :value="20">20</option>
                    <option :value="50">50</option>
                  </select>
                  条
                </span>
              </div>
              <div class="pagination-controls">
                <button
                  class="page-btn"
                  :disabled="categoryPagination.current <= 1 || categoryPagination.pages <= 1"
                  @click="changeCategoryPage(categoryPagination.current - 1)"
                >
                  <i class="fas fa-chevron-left"></i>
                  上一页
                </button>

                <div class="page-numbers">
                  <transition-group name="page-number" tag="div" class="page-numbers-group">
                    <template v-for="(page, index) in getCategoryPageNumbers()" :key="`category-page-${index}-${page}`">
                      <button
                        v-if="page !== '...'"
                        class="page-number"
                        :class="{ active: page === categoryPagination.current }"
                        @click="changeCategoryPage(page)"
                      >
                        {{ page }}
                      </button>
                      <span v-else class="page-ellipsis">...</span>
                    </template>
                  </transition-group>
                </div>

                <button
                  class="page-btn"
                  :disabled="categoryPagination.current >= categoryPagination.pages || categoryPagination.pages <= 1"
                  @click="changeCategoryPage(categoryPagination.current + 1)"
                >
                  下一页
                  <i class="fas fa-chevron-right"></i>
                </button>
              </div>
            </div>
          </transition>
        </div>
      </div>
    </div>

    <!-- 卡片详情弹窗 -->
    <div v-if="showCardDetailModal" class="modal-overlay" @click="closeCardDetailModal">
      <div class="modal-content view-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-file-alt"></i> 科普卡片详情</h3>
          <button class="close-btn" @click="closeCardDetailModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body" v-if="selectedCard">
          <div class="card-preview">
            <h4>{{ selectedCard.knowledgeCard.title }}</h4>
            <div class="card-meta">
              <span><i class="fas fa-tag"></i> {{ selectedCard.category?.name || '未分类' }}</span>
              <span><i class="fas fa-eye"></i> {{ formatNumber(selectedCard.knowledgeCard.views || 0) }} 次浏览</span>
            </div>
            <div class="card-description" v-if="selectedCard.knowledgeCard.description">
              <h5>描述</h5>
              <p>{{ selectedCard.knowledgeCard.description }}</p>
            </div>
            <div class="card-content">
              <h5>内容</h5>
              <div class="content-preview" v-html="selectedCard.knowledgeCard.content"></div>
            </div>
            <div class="card-image" v-if="selectedCard.knowledgeCard.image">
              <h5>封面图片</h5>
              <img :src="selectedCard.knowledgeCard.image" alt="封面" class="preview-image" />
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeCardDetailModal">关闭</button>
        </div>
      </div>
    </div>

    <!-- 视频详情弹窗 -->
    <div v-if="showVideoDetailModal" class="modal-overlay" @click="closeVideoDetailModal">
      <div class="modal-content view-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-video"></i> 科普视频详情</h3>
          <button class="close-btn" @click="closeVideoDetailModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body" v-if="selectedVideo">
          <div class="video-preview">
            <h4>{{ selectedVideo.title }}</h4>
            <div class="video-meta">
              <span><i class="fas fa-tag"></i> {{ selectedVideo.categories?.name || '未分类' }}</span>
              <span><i class="fas fa-clock"></i> {{ selectedVideo.duration }}</span>
            </div>
            <div class="video-url">
              <h5>视频链接</h5>
              <p class="url-text">{{ selectedVideo.url }}</p>
            </div>
            <div class="video-thumbnail" v-if="selectedVideo.thumbnail">
              <h5>封面图片</h5>
              <img :src="selectedVideo.thumbnail" alt="封面" class="preview-image" />
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-primary" @click="openVideoUrl" v-if="selectedVideo?.url">观看视频</button>
          <button class="btn btn-secondary" @click="closeVideoDetailModal">关闭</button>
        </div>
      </div>
    </div>

    <!-- 编辑/添加卡片弹窗 -->
    <div v-if="showCardFormModal" class="modal-overlay" @click="closeCardFormModal">
      <div class="modal-content edit-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-plus" v-if="!isEditingCard"></i><i class="fas fa-edit" v-else></i> {{ isEditingCard ? '编辑科普卡片' : '添加科普卡片' }}</h3>
          <button class="close-btn" @click="closeCardFormModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <!-- 错误提示区域 -->
          <div v-if="cardFormErrors.length > 0" class="error-alert">
            <div class="error-header">
              <i class="fas fa-exclamation-triangle"></i>
              <span>请完善以下信息：</span>
            </div>
            <ul class="error-list">
              <li v-for="error in cardFormErrors" :key="error">{{ error }}</li>
            </ul>
          </div>

          <form @submit.prevent="submitCardForm" id="cardForm">
            <div class="form-group">
              <label>标题 <span class="required">*</span></label>
              <input
                v-model="cardForm.title"
                type="text"
                class="form-control"
                placeholder="请输入卡片标题"
                required
                maxlength="100"
                @input="clearCardFormErrors"
              />
            </div>
            <div class="form-group">
              <label>分类 <span class="required">*</span></label>
              <select v-model="cardForm.categoryId" class="form-control" required @change="clearCardFormErrors">
                <option value="">请选择分类</option>
                <option v-for="category in categories" :key="category.id" :value="category.id">
                  {{ category.name }}
                </option>
              </select>
            </div>
            <div class="form-group">
              <label>描述</label>
              <textarea
                v-model="cardForm.description"
                class="form-control"
                placeholder="请输入卡片描述"
                maxlength="500"
                rows="3"
                @input="clearCardFormErrors"
              ></textarea>
              <small class="form-hint">简短描述，最多500字符</small>
            </div>
            <div class="form-group">
              <label>内容 <span class="required">*</span></label>
              <textarea
                v-model="cardForm.content"
                class="form-control"
                placeholder="请输入卡片内容"
                required
                rows="6"
                @input="clearCardFormErrors"
              ></textarea>
            </div>
            <div class="form-group">
              <label>封面图片</label>
              <div class="image-upload-container">


                <!-- 文件选择区域 -->
                <div
                  class="file-upload-area"
                  :class="{ 'error': showImageError }"
                  @click="triggerImageFileInput"
                  @dragover.prevent
                  @drop.prevent="handleImageDrop"
                >
                  <input
                    ref="imageFileInput"
                    type="file"
                    accept="image/*"
                    @change="handleImageFileSelect"
                    style="display: none;"
                  />
                  <div v-if="!cardForm.image && !isUploadingImage" class="upload-placeholder">
                    <i class="fas fa-image"></i>
                    <p>点击选择图片文件或拖拽到此处</p>
                    <small>支持 JPG, PNG, GIF, WebP 等格式</small>
                  </div>
                  <div v-else-if="isUploadingImage" class="upload-progress">
                    <i class="fas fa-spinner fa-spin"></i>
                    <p>正在上传图片...</p>
                    <div class="progress-bar">
                      <div class="progress-fill" :style="{ width: imageUploadProgress + '%' }"></div>
                    </div>
                    <small>{{ imageUploadProgress }}%</small>
                  </div>
                  <div v-else-if="cardForm.image && !isUploadingImage" class="upload-success">
                    <div class="success-content">
                      <i class="fas fa-check-circle"></i>
                      <div class="success-info">
                        <p>图片上传成功</p>
                        <small>{{ selectedImageFileName }}</small>
                      </div>
                      <button type="button" class="btn-change-small" @click.stop="triggerImageFileInput" title="更换图片">
                        <i class="fas fa-edit"></i>
                      </button>
                    </div>
                    <!-- 图片预览 -->
                    <div class="image-preview">
                      <img :src="cardForm.image" alt="封面预览" />
                    </div>
                  </div>
                </div>
                <!-- 手动输入URL选项 -->
                <div class="manual-url-option">
                  <label class="checkbox-label">
                    <input type="checkbox" v-model="useManualImageUrl" @change="toggleImageUrlInput">
                    <span>手动输入图片URL</span>
                  </label>
                  <div v-if="useManualImageUrl" class="manual-url-input">
                    <input
                      v-model="cardForm.image"
                      type="url"
                      class="form-control"
                      placeholder="请输入图片URL"
                      @input="clearCardFormErrors"
                    />
                    <!-- 手动输入时的图片预览 -->
                    <div class="image-preview" v-if="cardForm.image">
                      <img :src="cardForm.image" alt="图片预览" @error="handleImageError" />
                    </div>
                  </div>
                </div>
              </div>
            </div>

          </form>
        </div>

        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-primary"
            @click="submitCardForm"
            :disabled="isSubmittingCard"
          >
            <i class="fas fa-save"></i>
            {{ isSubmittingCard ? '提交中...' : (isEditingCard ? '保存修改' : '创建卡片') }}
          </button>
          <button type="button" class="btn btn-secondary" @click="closeCardFormModal">取消</button>
        </div>
      </div>
    </div>

    <!-- 编辑/添加视频弹窗 -->
    <div v-if="showVideoFormModal" class="modal-overlay" @click="closeVideoFormModal">
      <div class="modal-content edit-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-plus" v-if="!isEditingVideo"></i><i class="fas fa-edit" v-else></i> {{ isEditingVideo ? '编辑科普视频' : '添加科普视频' }}</h3>
          <button class="close-btn" @click="closeVideoFormModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <!-- 错误提示区域 -->
          <div v-if="videoFormErrors.length > 0" class="error-alert">
            <div class="error-header">
              <i class="fas fa-exclamation-triangle"></i>
              <span>请完善以下信息：</span>
            </div>
            <ul class="error-list">
              <li v-for="error in videoFormErrors" :key="error">{{ error }}</li>
            </ul>
          </div>

          <form @submit.prevent="submitVideoForm" id="videoForm">
            <div class="form-group">
              <label>标题 <span class="required">*</span></label>
              <input
                v-model="videoForm.title"
                type="text"
                class="form-control"
                placeholder="请输入视频标题"
                required
                maxlength="100"
                @input="clearVideoFormErrors"
              />
            </div>
            <div class="form-group">
              <label>分类 <span class="required">*</span></label>
              <select v-model="videoForm.categoryId" class="form-control" required @change="clearVideoFormErrors">
                <option value="">请选择分类</option>
                <option v-for="category in categories" :key="category.id" :value="category.id">
                  {{ category.name }}
                </option>
              </select>
            </div>
            <div class="form-group">
              <label>时长 <span class="required">*</span></label>
              <input
                v-model="videoForm.duration"
                type="text"
                class="form-control"
                placeholder="例如：10:30"
                required
                @input="clearVideoFormErrors"
              />
              <small class="form-hint">格式：分钟:秒，例如 10:30</small>
            </div>
            <div class="form-group">
              <label>视频文件 <span class="required">*</span></label>
              <div class="video-upload-container">
                <!-- 文件选择区域 -->
                <div
                  class="file-upload-area"
                  :class="{ 'error': showVideoError }"
                  @click="triggerVideoFileInput"
                  @dragover.prevent
                  @drop.prevent="handleVideoDrop"
                >
                  <input
                    ref="videoFileInput"
                    type="file"
                    accept="video/*"
                    @change="handleVideoFileSelect"
                    style="display: none;"
                  />
                  <div v-if="!videoForm.url && !isUploadingVideo" class="upload-placeholder">
                    <i class="fas fa-cloud-upload-alt"></i>
                    <p>点击选择视频文件或拖拽到此处</p>
                    <small>支持 MP4, AVI, MOV, WMV 等格式</small>
                  </div>
                  <div v-else-if="isUploadingVideo" class="upload-progress">
                    <i class="fas fa-spinner fa-spin"></i>
                    <p>正在上传视频...</p>
                    <div class="progress-bar">
                      <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
                    </div>
                    <small>{{ uploadProgress }}%</small>
                  </div>
                  <div v-else class="upload-success">
                    <div class="success-content">
                      <i class="fas fa-check-circle"></i>
                      <div class="success-info">
                        <p>视频上传成功</p>
                        <small>{{ selectedVideoFileName }}</small>
                      </div>
                      <button type="button" class="btn-change-small" @click.stop="triggerVideoFileInput" title="更换视频">
                        <i class="fas fa-edit"></i>
                      </button>
                    </div>
                  </div>
                </div>
                <!-- 手动输入URL选项 -->
                <div class="manual-url-option">
                  <label class="checkbox-label">
                    <input type="checkbox" v-model="useManualVideoUrl" @change="toggleVideoUrlInput">
                    <span>手动输入视频URL</span>
                  </label>
                  <div v-if="useManualVideoUrl" class="manual-url-input">
                    <input
                      v-model="videoForm.url"
                      type="url"
                      class="form-control"
                      placeholder="请输入视频URL"
                      @input="clearVideoFormErrors"
                    />
                  </div>
                </div>
              </div>
            </div>
            <div class="form-group">
              <label>封面图片URL</label>
              <input
                v-model="videoForm.thumbnail"
                type="url"
                class="form-control"
                placeholder="请输入封面图片URL"
              />
            </div>

          </form>
        </div>

        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-primary"
            @click="submitVideoForm"
            :disabled="isSubmittingVideo"
          >
            <i class="fas fa-save"></i>
            {{ isSubmittingVideo ? '提交中...' : (isEditingVideo ? '保存修改' : '创建视频') }}
          </button>
          <button type="button" class="btn btn-secondary" @click="closeVideoFormModal">取消</button>
        </div>
      </div>
    </div>

    <!-- 编辑/添加分类弹窗 -->
    <div v-if="showCategoryFormModal" class="modal-overlay" @click="closeCategoryFormModal">
      <div class="modal-content edit-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-plus" v-if="!isEditingCategory"></i><i class="fas fa-edit" v-else></i> {{ isEditingCategory ? '编辑分类' : '添加分类' }}</h3>
          <button class="close-btn" @click="closeCategoryFormModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <!-- 错误提示区域 -->
          <div v-if="categoryFormErrors.length > 0" class="error-alert">
            <div class="error-header">
              <i class="fas fa-exclamation-triangle"></i>
              <span>请完善以下信息：</span>
            </div>
            <ul class="error-list">
              <li v-for="error in categoryFormErrors" :key="error">{{ error }}</li>
            </ul>
          </div>

          <form @submit.prevent="submitCategoryForm" id="categoryForm">
            <div class="form-group">
              <label>分类名称 <span class="required">*</span></label>
              <input
                v-model="categoryForm.name"
                type="text"
                class="form-control"
                placeholder="请输入分类名称"
                required
                maxlength="50"
                @input="clearCategoryFormErrors"
              />
              <small class="form-hint">分类名称，最多50个字符</small>
            </div>
          </form>
        </div>

        <div class="modal-footer">
          <button
            type="button"
            class="btn btn-primary"
            @click="submitCategoryForm"
            :disabled="isSubmittingCategory"
          >
            <i class="fas fa-save"></i>
            {{ isSubmittingCategory ? '提交中...' : (isEditingCategory ? '保存修改' : '创建分类') }}
          </button>
          <button type="button" class="btn btn-secondary" @click="closeCategoryFormModal">取消</button>
        </div>
      </div>
    </div>

    <!-- 统一删除确认弹窗 -->
    <div v-if="showDeleteModal" class="modal-overlay" @click="closeDeleteModal">
      <div class="delete-modal" @click.stop>
        <div class="modal-header danger">
          <h3>
            <i class="fas fa-exclamation-triangle"></i>
            {{ deleteModalTitle }}
          </h3>
          <button class="close-btn" @click="closeDeleteModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-content">
          <div class="delete-warning">
            <p class="warning-text">
              <i class="fas fa-exclamation-circle"></i>
              {{ deleteModalContent }}
            </p>
            <p class="warning-detail">⚠️ 警告：删除后无法恢复！</p>
            <div class="selected-records-list" v-if="deleteTargetIds.length > 0 && (deleteModalType.startsWith('batch-'))">
              <p class="list-title">将要删除的项目：</p>
              <ul>
                <li v-for="(item, index) in getSelectedItemsForDisplay()" :key="index">
                  <span class="record-info">{{ item }}</span>
                </li>
              </ul>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-danger" @click="confirmDelete" :disabled="isDeleting">
            <i class="fas fa-trash"></i>
            {{ isDeleting ? '删除中...' : '确认删除' }}
          </button>
          <button class="btn btn-secondary" @click="closeDeleteModal" :disabled="isDeleting">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import adminAxios from '@/utils/adminAxios.js';
import * as adminHealthScienceAPI from '@/api/adminHealthScience.js';
import { adminCategoriesAPI } from '@/api/adminCategories.js';

export default {
  name: 'HealthScienceManagement',
  data() {
    return {
      // 统计数据
      statistics: {
        totalCards: 0,
        totalVideos: 0,
        totalViews: 0,
        totalCategories: 0,
        avgViews: 0,
        popularCategory: null
      },
      
      // 标签页状态
      activeTab: 'cards',
      
      // 分类数据
      categories: [],
      
      // 卡片数据
      cards: [],
      isLoadingCards: false,
      cardFilters: {
        categoryId: 1,
        page: 1,
        size: 5,
        sortField: 'id',
        sortDirection: 'desc'
      },
      cardPagination: {
        current: 1,
        size: 5,
        total: 0,
        pages: 0
      },
      
      // 视频数据
      videos: [],
      isLoadingVideos: false,
      videoFilters: {
        categoryId: 1,
        page: 1,
        size: 5,
        sortField: 'id',
        sortDirection: 'desc'
      },
      videoPagination: {
        current: 1,
        size: 5,
        total: 0,
        pages: 0
      },
      
      // 通用状态
      isRefreshing: false,

      // 模态框状态
      showCardDetailModal: false,
      showVideoDetailModal: false,
      showCardFormModal: false,
      showVideoFormModal: false,
      selectedCard: null,
      selectedVideo: null,

      // 表单状态
      isEditingCard: false,
      isEditingVideo: false,
      isSubmittingCard: false,
      isSubmittingVideo: false,
      editingCardId: null,
      editingVideoId: null,

      // 表单数据
      cardForm: {
        title: '',
        description: '',
        content: '',
        categoryId: '',
        image: ''
      },
      videoForm: {
        title: '',
        duration: '',
        thumbnail: '',
        url: '',
        categoryId: ''
      },

      // 防抖定时器
      filterDebounceTimer: null,

      // 文件上传相关
      isUploadingVideo: false,
      uploadProgress: 0,
      selectedVideoFileName: '',
      useManualVideoUrl: false,
      showVideoError: false,

      // 图片上传相关
      isUploadingImage: false,
      imageUploadProgress: 0,
      selectedImageFileName: '',
      useManualImageUrl: false,
      showImageError: false,

      // 表单错误提示
      cardFormErrors: [],
      videoFormErrors: [],

      // 分类管理相关
      isLoadingCategories: false,
      showCategoryFormModal: false,
      isEditingCategory: false,
      isSubmittingCategory: false,
      editingCategoryId: null,
      categoryForm: {
        name: ''
      },
      categoryFormErrors: [],
      categoryPagination: {
        current: 1,
        size: 5,
        total: 0,
        pages: 0
      },

      // 批量删除相关
      selectedCardIds: [],
      selectedVideoIds: [],
      selectedCategoryIds: [],
      showDeleteModal: false,
      deleteModalType: '', // 'card', 'video', 'category', 'batch-card', 'batch-video', 'batch-category'
      deleteModalTitle: '',
      deleteModalContent: '',
      deleteTargetId: null,
      deleteTargetIds: [],
      isDeleting: false
    };
  },
  computed: {
    // 卡片表单验证
    isCardFormValid() {
      return this.cardForm.title &&
             this.cardForm.title.trim() !== '' &&
             this.cardForm.content &&
             this.cardForm.content.trim() !== '' &&
             this.cardForm.categoryId &&
             this.cardForm.categoryId !== '';
    },

    // 视频表单验证
    isVideoFormValid() {
      return this.videoForm.title &&
             this.videoForm.title.trim() !== '' &&
             this.videoForm.url &&
             this.videoForm.url.trim() !== '' &&
             this.videoForm.duration &&
             this.videoForm.duration.trim() !== '' &&
             this.videoForm.categoryId &&
             this.videoForm.categoryId !== '';
    },

    // 分类表单验证
    isCategoryFormValid() {
      return this.categoryForm.name &&
             this.categoryForm.name.trim() !== '';
    },

    // 卡片全选
    allCardsSelected() {
      return this.cards.length > 0 && this.selectedCardIds.length === this.cards.length
    },

    // 视频全选
    allVideosSelected() {
      return this.videos.length > 0 && this.selectedVideoIds.length === this.videos.length
    },

    // 分类全选
    allCategoriesSelected() {
      return this.categories.length > 0 && this.selectedCategoryIds.length === this.categories.length
          && this.categories.every(categories => this.selectedCategoryIds.includes(categories.id))
    }
  },
  mounted() {
    this.loadInitialData();
  },
  methods: {
    // 获取卡片表单验证错误信息
    getCardFormValidationErrors() {
      const errors = [];
      if (!this.cardForm.title || this.cardForm.title.trim() === '') {
        errors.push('请输入卡片标题');
      }
      if (!this.cardForm.categoryId || this.cardForm.categoryId === '') {
        errors.push('请选择卡片分类');
      }
      if (!this.cardForm.content || this.cardForm.content.trim() === '') {
        errors.push('请输入卡片内容');
      }
      return errors;
    },

    // 获取视频表单验证错误信息
    getVideoFormValidationErrors() {
      const errors = [];
      if (!this.videoForm.title || this.videoForm.title.trim() === '') {
        errors.push('请输入视频标题');
      }
      if (!this.videoForm.categoryId || this.videoForm.categoryId === '') {
        errors.push('请选择视频分类');
      }
      if (!this.videoForm.duration || this.videoForm.duration.trim() === '') {
        errors.push('请输入视频时长');
      }
      if (!this.videoForm.url || this.videoForm.url.trim() === '') {
        errors.push('请上传视频文件或输入视频URL');
      }
      return errors;
    },

    // 清除表单错误提示
    clearCardFormErrors() {
      this.cardFormErrors = [];
    },

    clearVideoFormErrors() {
      this.videoFormErrors = [];
      this.showVideoError = false;
    },

    // 图片上传相关方法
    triggerImageFileInput() {
      this.$refs.imageFileInput.click();
    },

    handleImageFileSelect(event) {
      const file = event.target.files[0];
      if (file) {
        this.uploadImageFile(file);
      }
    },

    handleImageDrop(event) {
      const files = event.dataTransfer.files;
      if (files.length > 0) {
        const file = files[0];
        if (file.type.startsWith('image/')) {
          this.uploadImageFile(file);
        } else {
          alert('请选择图片文件');
        }
      }
    },

    async uploadImageFile(file) {
      // 验证文件类型
      const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/bmp', 'image/webp'];
      if (!allowedTypes.includes(file.type)) {
        alert('不支持的图片格式，请选择 JPG, PNG, GIF, BMP 或 WebP 格式的图片');
        return;
      }

      // 验证文件大小（限制为10MB）
      const maxSize = 10 * 1024 * 1024; // 10MB
      if (file.size > maxSize) {
        alert('图片文件过大，请选择小于10MB的图片文件');
        return;
      }

      // 检查token
      const token = localStorage.getItem('adminToken');
      if (!token) {
        alert('请先登录管理员账户');
        return;
      }

      this.isUploadingImage = true;
      this.imageUploadProgress = 0;
      this.selectedImageFileName = file.name;

      try {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('type', 'image');

        console.log('开始上传图片:', {
          fileName: file.name,
          fileSize: file.size,
          fileType: file.type,
          token: token ? '已设置' : '未设置'
        });

        // 使用XMLHttpRequest来跟踪上传进度
        const xhr = new XMLHttpRequest();

        xhr.upload.addEventListener('progress', (event) => {
          if (event.lengthComputable) {
            this.imageUploadProgress = Math.round((event.loaded / event.total) * 100);
          }
        });

        xhr.addEventListener('load', () => {
          console.log('图片上传响应状态:', xhr.status);
          console.log('图片上传响应文本:', xhr.responseText);

          if (xhr.status === 200) {
            const response = JSON.parse(xhr.responseText);
            console.log('图片上传响应:', response);
            if (response.success) {
              this.cardForm.image = response.data.url;
              this.useManualImageUrl = false;
              this.showImageError = false; // 重置错误状态
              this.clearCardFormErrors(); // 清除表单错误
              console.log('图片上传成功，URL:', this.cardForm.image);
              console.log('上传状态:', {
                isUploadingImage: this.isUploadingImage,
                cardFormImage: this.cardForm.image,
                selectedImageFileName: this.selectedImageFileName
              });
              this.$message?.success('图片上传成功') || alert('图片上传成功');
            } else {
              this.handleImageUploadError(response.message || '上传失败');
              return;
            }
          } else if (xhr.status === 403) {
            this.handleImageUploadError('权限不足，请重新登录管理员账户');
            return;
          } else {
            this.handleImageUploadError(`上传失败 (状态码: ${xhr.status})`);
            return;
          }
          this.isUploadingImage = false;
          console.log('图片上传完成，最终状态:', {
            isUploadingImage: this.isUploadingImage,
            cardFormImage: this.cardForm.image
          });
        });

        xhr.addEventListener('error', () => {
          console.error('网络错误，上传失败');
          this.handleImageUploadError('网络错误，上传失败');
        });

        xhr.open('POST', '/api/admin/upload');
        xhr.setRequestHeader('Authorization', `Bearer ${token}`);
        console.log('发送上传请求到:', '/api/admin/upload');
        xhr.send(formData);

      } catch (error) {
        console.error('图片上传失败:', error);
        this.handleImageUploadError(error.message);
      }
    },

    // 处理图片上传错误
    handleImageUploadError(errorMessage) {
      console.error('处理图片上传错误:', errorMessage);
      this.$message?.error('图片上传失败: ' + errorMessage) || alert('图片上传失败: ' + errorMessage);
      this.isUploadingImage = false;
      this.imageUploadProgress = 0;
      this.selectedImageFileName = '';
      // 不清空cardForm.image，保留用户之前的输入
    },

    toggleImageUrlInput() {
      if (this.useManualImageUrl) {
        // 切换到手动输入时，清空上传的文件
        this.selectedImageFileName = '';
        this.cardForm.image = '';
      } else {
        // 切换到文件上传时，清空手动输入的URL
        this.cardForm.image = '';
      }
      // 清空错误提示
      this.clearCardFormErrors();
    },

    // 处理图片加载错误
    handleImageError(event) {
      console.error('图片加载失败:', event.target.src);
      // 可以在这里添加默认图片或错误提示
    },

    // 获取Token状态
    getTokenStatus() {
      const token = localStorage.getItem('adminToken');
      if (!token) {
        return '未登录';
      }
      // 简单检查token格式
      if (token.length < 10) {
        return '无效Token';
      }
      return `已登录 (${token.substring(0, 10)}...)`;
    },

    async loadInitialData() {
      await Promise.all([
        this.loadStatistics(),
        this.loadCategories(),
        this.loadCards(),
        this.loadVideos()
      ]);
      
      // 初始化分类分页数据
      await this.loadCategoriesWithStats(1, 5);
    },
    
    async loadStatistics() {
      try {
        const response = await adminHealthScienceAPI.getHealthScienceStatistics();
        if (response.success) {
          this.statistics = response.data;
        }
      } catch (error) {
        console.error('加载统计数据失败:', error);
      }
    },

    async loadCategories() {
      try {
        const response = await adminHealthScienceAPI.getHealthScienceCategories();
        if (response.success) {
          this.categories = response.data;
        }
      } catch (error) {
        console.error('加载分类数据失败:', error);
      }
    },

    async loadCards() {
      this.isLoadingCards = true;
      try {
        const params = {
          categoryId: this.cardFilters.categoryId,
          page: this.cardFilters.page,
          size: this.cardFilters.size,
          sortField: this.cardFilters.sortField,
          sortDirection: this.cardFilters.sortDirection
        };

        const response = await adminHealthScienceAPI.getHealthScienceCards(params);
        if (response.success) {
          const data = response.data;
          this.cards = data.list || [];
          this.cardPagination = {
            current: data.pageNum,
            size: data.pageSize,
            total: data.total,
            pages: data.pages
          };
        }
      } catch (error) {
        console.error('加载科普卡片失败:', error);
      } finally {
        this.isLoadingCards = false;
      }
    },

    async loadVideos() {
      this.isLoadingVideos = true;
      try {
        const params = {
          categoryId: this.videoFilters.categoryId,
          page: this.videoFilters.page,
          size: this.videoFilters.size,
          sortField: this.videoFilters.sortField,
          sortDirection: this.videoFilters.sortDirection
        };

        const response = await adminHealthScienceAPI.getHealthScienceVideos(params);
        console.log('视频列表响应:', response);
        if (response.success) {
          const data = response.data;
          this.videos = data.list || [];
          console.log('视频数据:', this.videos);
          // 检查第一个视频的分类数据
          if (this.videos.length > 0) {
            console.log('第一个视频的分类数据:', this.videos[0].categories);
            console.log('第一个视频完整数据:', this.videos[0]);
          }
          this.videoPagination = {
            current: data.pageNum,
            size: data.pageSize,
            total: data.total,
            pages: data.pages
          };
          // 清空选中项（过滤掉不存在的ID）
          this.selectedVideoIds = this.selectedVideoIds.filter(id => 
            this.videos.some(v => v.id === id)
          );
        }
      } catch (error) {
        console.error('加载科普视频失败:', error);
      } finally {
        this.isLoadingVideos = false;
      }
    },

    // 刷新数据
    async refreshData() {
      this.isRefreshing = true;
      try {
        await this.loadInitialData();
        if (this.$message) {
          this.$message.success('数据刷新成功');
        } else {
          console.log('数据刷新成功');
        }
      } catch (error) {
        console.error('刷新数据失败:', error);
        if (this.$message) {
          this.$message.error('数据刷新失败，请重试');
        } else {
          alert('数据刷新失败，请重试');
        }
      } finally {
        setTimeout(() => {
          this.isRefreshing = false;
        }, 800);
      }
    },

    // 导出数据
    exportData() {
      console.log('导出健康科普数据');
      // 这里可以实现导出功能
    },

    // 切换标签页
    switchTab(tab) {
      this.activeTab = tab;
      if (tab === 'cards' && this.cards.length === 0) {
        this.loadCards();
      } else if (tab === 'videos' && this.videos.length === 0) {
        this.loadVideos();
      } else if (tab === 'categories' && this.categories.length === 0) {
        this.loadCategoriesWithStats(1, 5);
      }
    },

    // 格式化数字
    formatNumber(num) {
      if (num === undefined || num === null || isNaN(num)) {
        return '0';
      }
      const number = Number(num);
      if (number >= 1000000) {
        return (number / 1000000).toFixed(1) + 'M';
      } else if (number >= 1000) {
        return (number / 1000).toFixed(1) + 'K';
      }
      return number.toString();
    },

    // 截断文本
    truncateText(text, maxLength) {
      if (!text) return '';
      if (text.length <= maxLength) return text;
      return text.substring(0, maxLength) + '...';
    },

    // 卡片分页相关方法
    changeCardPage(page) {
      if (page < 1 || page > this.cardPagination.pages || page === this.cardPagination.current) {
        return;
      }

      // 添加平滑过渡效果
      this.isLoadingCards = true;
      this.cardFilters.page = page;

      // 短暂延迟让用户看到过渡效果
      setTimeout(() => {
        this.loadCards();
      }, 150);
    },

    handleCardPageSizeChange(event) {
      const newSize = Number(event.target.value);
      if (!newSize || newSize === this.cardFilters.size) return;

      this.isLoadingCards = true;
      this.cardFilters.size = newSize;
      this.cardFilters.page = 1;

      setTimeout(() => {
        this.loadCards();
      }, 150);
    },

    getCardPageNumbers() {
      return this.getPageNumbers(this.cardPagination);
    },

    // 视频分页相关方法
    changeVideoPage(page) {
      if (page < 1 || page > this.videoPagination.pages || page === this.videoPagination.current) {
        return;
      }

      // 添加平滑过渡效果
      this.isLoadingVideos = true;
      this.videoFilters.page = page;

      // 短暂延迟让用户看到过渡效果
      setTimeout(() => {
        this.loadVideos();
      }, 150);
    },

    handleVideoPageSizeChange(event) {
      const newSize = Number(event.target.value);
      if (!newSize || newSize === this.videoFilters.size) return;

      this.isLoadingVideos = true;
      this.videoFilters.size = newSize;
      this.videoFilters.page = 1;

      setTimeout(() => {
        this.loadVideos();
      }, 150);
    },

    getVideoPageNumbers() {
      return this.getPageNumbers(this.videoPagination);
    },

    // 通用分页数字生成（5页区分）
    getPageNumbers(pagination) {
      const current = pagination.current;
      const total = pagination.pages;
      const pages = [];

      if (total <= 5) {
        // 总页数不超过5页，显示所有页码
        for (let i = 1; i <= total; i++) {
          pages.push(i);
        }
      } else {
        // 总页数超过5页，使用省略号
        if (current <= 3) {
          // 当前页在前3页
          for (let i = 1; i <= 4; i++) {
            pages.push(i);
          }
          pages.push('...');
          pages.push(total);
        } else if (current >= total - 2) {
          // 当前页在后3页
          pages.push(1);
          pages.push('...');
          for (let i = total - 3; i <= total; i++) {
            pages.push(i);
          }
        } else {
          // 当前页在中间
          pages.push(1);
          pages.push('...');
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i);
          }
          pages.push('...');
          pages.push(total);
        }
      }
      return pages;
    },

    // 防抖筛选
    debouncedFilter(type) {
      if (this.filterDebounceTimer) {
        clearTimeout(this.filterDebounceTimer);
      }

      // 立即显示加载状态
      if (type === 'cards') {
        this.isLoadingCards = true;
      } else if (type === 'videos') {
        this.isLoadingVideos = true;
      }

      this.filterDebounceTimer = setTimeout(() => {
        if (type === 'cards') {
          this.cardFilters.page = 1;
          this.loadCards();
        } else if (type === 'videos') {
          this.videoFilters.page = 1;
          this.loadVideos();
        }
      }, 300);
    },

    // 卡片模态框方法
    showCreateCardModal() {
      console.log('显示创建卡片弹窗');
      this.isEditingCard = false;
      this.editingCardId = null;
      this.cardForm = {
        title: '',
        description: '',
        content: '',
        categoryId: '',
        image: ''
      };
      // 重置图片上传状态
      this.isUploadingImage = false;
      this.imageUploadProgress = 0;
      this.selectedImageFileName = '';
      this.useManualImageUrl = false;
      this.showImageError = false;
      this.cardFormErrors = []; // 清空错误提示
      this.showCardFormModal = true;
      console.log('卡片表单初始化:', this.cardForm);
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    showViewCardModal(card) {
      this.selectedCard = card;
      this.showCardDetailModal = true;
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    showEditCardModal(card) {
      this.isEditingCard = true;
      this.editingCardId = card.knowledgeCard.id;
      this.cardForm = {
        title: card.knowledgeCard.title || '',
        description: card.knowledgeCard.description || '',
        content: card.knowledgeCard.content || '',
        categoryId: card.category?.id || '',
        image: card.knowledgeCard.image || ''
      };
      // 设置图片上传状态（编辑时显示已有图片）
      this.isUploadingImage = false;
      this.imageUploadProgress = 0;
      this.selectedImageFileName = card.knowledgeCard.image ? '已有图片文件' : '';
      this.useManualImageUrl = !!card.knowledgeCard.image; // 如果有图片，默认显示为手动输入模式
      this.showImageError = false;
      this.cardFormErrors = []; // 清空错误提示
      this.showCardFormModal = true;
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    closeCardDetailModal() {
      this.showCardDetailModal = false;
      this.selectedCard = null;
    },

    closeCardFormModal() {
      this.showCardFormModal = false;
      this.isEditingCard = false;
      this.editingCardId = null;
      this.cardForm = {
        title: '',
        description: '',
        content: '',
        categoryId: '',
        image: ''
      };
      // 重置图片上传状态
      this.isUploadingImage = false;
      this.imageUploadProgress = 0;
      this.selectedImageFileName = '';
      this.useManualImageUrl = false;
      this.showImageError = false;
      // 清空错误提示
      this.cardFormErrors = [];
    },

    async submitCardForm() {
      console.log('=== 卡片表单提交开始 ===');
      console.log('提交卡片表单:', this.cardForm);
      console.log('表单验证状态:', this.isCardFormValid);

      // 清空之前的错误
      this.cardFormErrors = [];

      if (!this.isCardFormValid) {
        console.log('表单验证失败，获取错误信息...');
        this.cardFormErrors = this.getCardFormValidationErrors();
        console.log('错误信息:', this.cardFormErrors);

        // 滚动到错误提示区域（顶层弹窗）
        this.$nextTick(() => {
          setTimeout(() => {
            const modalBody = document.querySelector('.modal-overlay .modal-body');
            console.log('找到的modal-body:', modalBody);
            if (modalBody) {
              modalBody.scrollTop = 0; // 滚动到顶部显示错误提示
              console.log('已滚动到顶部');
            }
          }, 100);
        });
        console.log('=== 表单验证失败，已显示错误 ===');
        return;
      }

      this.isSubmittingCard = true;
      try {
        if (this.isEditingCard) {
          console.log('更新卡片:', this.editingCardId, this.cardForm);
          const response = await adminHealthScienceAPI.updateHealthScienceCard(this.editingCardId, this.cardForm);
          console.log('更新响应:', response);
          if (response.success) {
            this.$message?.success('卡片更新成功') || alert('卡片更新成功');
            this.closeCardFormModal();
            this.loadCards();
            this.loadStatistics();
          } else {
            this.$message?.error(response.message || '更新失败') || alert(response.message || '更新失败');
          }
        } else {
          console.log('创建卡片:', this.cardForm);
          const response = await adminHealthScienceAPI.createHealthScienceCard(this.cardForm);
          console.log('创建响应:', response);
          if (response.success) {
            this.$message?.success('卡片创建成功') || alert('卡片创建成功');
            this.closeCardFormModal();
            this.loadCards();
            this.loadStatistics();
          } else {
            this.$message?.error(response.message || '创建失败') || alert(response.message || '创建失败');
          }
        }
      } catch (error) {
        console.error('提交卡片表单失败:', error);
        this.$message?.error('操作失败，请重试') || alert('操作失败，请重试');
      } finally {
        this.isSubmittingCard = false;
      }
    },

    // 打开删除弹窗（单个删除）
    openDeleteModal(type, id, name) {
      this.deleteModalType = type;
      this.deleteTargetId = id;
      this.deleteTargetIds = [];
      
      const typeMap = {
        'card': { title: '删除科普卡片', content: `确定要删除科普卡片"${name}"吗？` },
        'video': { title: '删除科普视频', content: `确定要删除科普视频"${name}"吗？` },
        'category': { title: '删除分类', content: `确定要删除分类"${name}"吗？` }
      };
      
      const config = typeMap[type] || { title: '删除', content: '确定要删除吗？' };
      this.deleteModalTitle = config.title;
      this.deleteModalContent = config.content;
      this.showDeleteModal = true;
      
      // 防止背景滚动
      document.body.style.overflow = 'hidden';
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    // 打开批量删除弹窗
    openBatchDeleteModal(type) {
      this.deleteModalType = type;
      this.deleteTargetId = null;
      
      let selectedIds = [];
      let items = [];
      let title = '';
      let content = '';
      
      if (type === 'batch-card') {
        selectedIds = this.selectedCardIds;
        items = this.cards.filter(c => selectedIds.includes(c.knowledgeCard.id));
        title = '批量删除科普卡片';
        content = `确定要删除选中的 ${selectedIds.length} 条科普卡片吗？`;
      } else if (type === 'batch-video') {
        selectedIds = this.selectedVideoIds;
        items = this.videos.filter(v => selectedIds.includes(v.id));
        title = '批量删除科普视频';
        content = `确定要删除选中的 ${selectedIds.length} 条科普视频吗？`;
      } else if (type === 'batch-category') {
        selectedIds = this.selectedCategoryIds;
        items = this.categories.filter(c => selectedIds.includes(c.id));
        title = '批量删除分类';
        content = `确定要删除选中的 ${selectedIds.length} 个分类吗？`;
      }
      
      this.deleteTargetIds = selectedIds;
      this.deleteModalTitle = title;
      this.deleteModalContent = content;
      this.showDeleteModal = true;
      
      // 防止背景滚动
      document.body.style.overflow = 'hidden';
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    // 关闭删除弹窗
    closeDeleteModal() {
      this.showDeleteModal = false;
      this.deleteModalType = '';
      this.deleteTargetId = null;
      this.deleteTargetIds = [];
      this.deleteModalTitle = '';
      this.deleteModalContent = '';
      document.body.style.overflow = '';
    },

    // 获取选中项用于显示
    getSelectedItemsForDisplay() {
      if (this.deleteModalType === 'batch-card') {
        return this.cards
          .filter(c => this.deleteTargetIds.includes(c.knowledgeCard.id))
          .map(c => `ID: ${c.knowledgeCard.id} | ${c.knowledgeCard.title}`);
      } else if (this.deleteModalType === 'batch-video') {
        return this.videos
          .filter(v => this.deleteTargetIds.includes(v.id))
          .map(v => `ID: ${v.id} | ${v.title}`);
      } else if (this.deleteModalType === 'batch-category') {
        return this.categories
          .filter(c => this.deleteTargetIds.includes(c.id))
          .map(c => `ID: ${c.id} | ${c.name}`);
      }
      return [];
    },

    // 确认删除
    async confirmDelete() {
      if (this.isDeleting) return;
      
      this.isDeleting = true;
      
      try {
        if (this.deleteModalType.startsWith('batch-')) {
          // 批量删除
          await this.handleBatchDelete();
        } else {
          // 单个删除
          await this.handleSingleDelete();
        }
      } finally {
        this.isDeleting = false;
      }
    },

    // 处理单个删除
    async handleSingleDelete() {
      try {
        let response;
        if (this.deleteModalType === 'card') {
          response = await adminHealthScienceAPI.deleteHealthScienceCard(this.deleteTargetId);
        } else if (this.deleteModalType === 'video') {
          response = await adminHealthScienceAPI.deleteHealthScienceVideo(this.deleteTargetId);
        } else if (this.deleteModalType === 'category') {
          const category = this.categories.find(c => c.id === this.deleteTargetId);
          const hasContent = category && ((category.cardCount || 0) > 0 || (category.videoCount || 0) > 0);
          response = await adminCategoriesAPI.deleteCategory(this.deleteTargetId, hasContent);
        }
        
        if (response && response.success) {
          this.$message?.success('删除成功') || alert('删除成功');
          this.closeDeleteModal();
          
          // 刷新数据
          if (this.deleteModalType === 'card') {
            this.loadCards();
          } else if (this.deleteModalType === 'video') {
            this.loadVideos();
          } else if (this.deleteModalType === 'category') {
            this.loadCategoriesWithStats(this.categoryPagination.current, this.categoryPagination.size);
          }
          this.loadStatistics();
        } else {
          this.$message?.error(response?.message || '删除失败') || alert(response?.message || '删除失败');
        }
      } catch (error) {
        console.error('删除失败:', error);
        this.$message?.error('删除失败，请重试') || alert('删除失败，请重试');
      }
    },

    // 处理批量删除
    async handleBatchDelete() {
      try {
        const deletePromises = [];
        
        if (this.deleteModalType === 'batch-card') {
          for (const cardId of this.deleteTargetIds) {
            deletePromises.push(adminHealthScienceAPI.deleteHealthScienceCard(cardId));
          }
        } else if (this.deleteModalType === 'batch-video') {
          for (const videoId of this.deleteTargetIds) {
            deletePromises.push(adminHealthScienceAPI.deleteHealthScienceVideo(videoId));
          }
        } else if (this.deleteModalType === 'batch-category') {
          for (const categoryId of this.deleteTargetIds) {
            const category = this.categories.find(c => c.id === categoryId);
            const hasContent = category && ((category.cardCount || 0) > 0 || (category.videoCount || 0) > 0);
            deletePromises.push(adminCategoriesAPI.deleteCategory(categoryId, hasContent));
          }
        }
        
        const results = await Promise.allSettled(deletePromises);
        const successCount = results.filter(r => r.status === 'fulfilled' && r.value?.success).length;
        const failCount = results.length - successCount;
        
        if (successCount > 0) {
          this.$message?.success(`成功删除 ${successCount} 项${failCount > 0 ? `，${failCount} 项删除失败` : ''}`) || 
            alert(`成功删除 ${successCount} 项${failCount > 0 ? `，${failCount} 项删除失败` : ''}`);
          
          // 清空选中
          if (this.deleteModalType === 'batch-card') {
            this.selectedCardIds = [];
          } else if (this.deleteModalType === 'batch-video') {
            this.selectedVideoIds = [];
          } else if (this.deleteModalType === 'batch-category') {
            this.selectedCategoryIds = [];
          }
          
          this.closeDeleteModal();
          
          // 刷新数据
          if (this.deleteModalType === 'batch-card') {
            this.loadCards();
          } else if (this.deleteModalType === 'batch-video') {
            this.loadVideos();
          } else if (this.deleteModalType === 'batch-category') {
            this.loadCategoriesWithStats(this.categoryPagination.current, this.categoryPagination.size);
          }
          this.loadStatistics();
        } else {
          this.$message?.error('批量删除失败，请重试') || alert('批量删除失败，请重试');
        }
      } catch (error) {
        console.error('批量删除失败:', error);
        this.$message?.error('批量删除失败，请重试') || alert('批量删除失败，请重试');
      }
    },


    // 全选/取消全选卡片
    toggleSelectAllCards() {
      if (this.allCardsSelected) {
        this.selectedCardIds = [];
      } else {
        this.selectedCardIds = this.cards.map(c => c.knowledgeCard.id);
      }
    },

    // 全选/取消全选视频
    toggleSelectAllVideos() {
      if (this.allVideosSelected) {
        this.selectedVideoIds = [];
      } else {
        this.selectedVideoIds = this.videos.map(v => v.id);
      }
    },

    // 全选/取消全选分类
    toggleSelectAllCategories() {
      if (this.allCategoriesSelected) {
        this.selectedCategoryIds = [];
      } else {
        this.selectedCategoryIds = this.categories.map(c => c.id);
      }
    },

    async deleteCard(cardId) {
      // 已改为使用统一弹窗，保留此方法以兼容
      const card = this.cards.find(c => c.knowledgeCard.id === cardId);
      if (card) {
        this.openDeleteModal('card', cardId, card.knowledgeCard.title);
      }
    },

    // 视频模态框方法
    showCreateVideoModal() {
      console.log('显示创建视频弹窗');
      this.isEditingVideo = false;
      this.editingVideoId = null;
      this.videoForm = {
        title: '',
        duration: '',
        thumbnail: '',
        url: '',
        categoryId: ''
      };
      // 重置文件上传状态
      this.isUploadingVideo = false;
      this.uploadProgress = 0;
      this.selectedVideoFileName = '';
      this.useManualVideoUrl = false;
      this.showVideoError = false;
      this.videoFormErrors = []; // 清空错误提示
      console.log('视频表单初始化:', this.videoForm);
      this.showVideoFormModal = true;
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    showViewVideoModal(video) {
      this.selectedVideo = video;
      this.showVideoDetailModal = true;
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    showEditVideoModal(video) {
      console.log('编辑视频:', video);
      console.log('视频分类数据:', video.categories);
      this.isEditingVideo = true;
      this.editingVideoId = video.id;
      this.videoForm = {
        title: video.title || '',
        duration: video.duration || '',
        thumbnail: video.thumbnail || '',
        url: video.url || '',
        categoryId: video.categories?.id ? String(video.categories.id) : ''
      };
      // 设置文件上传状态（编辑时显示已有URL）
      this.isUploadingVideo = false;
      this.uploadProgress = 0;
      this.selectedVideoFileName = video.url ? '已有视频文件' : '';
      this.useManualVideoUrl = !!video.url; // 如果有URL，默认显示为手动输入模式
      this.videoFormErrors = []; // 清空错误提示
      console.log('视频表单数据:', this.videoForm);
      this.showVideoFormModal = true;
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    closeVideoDetailModal() {
      this.showVideoDetailModal = false;
      this.selectedVideo = null;
    },

    openVideoUrl() {
      if (this.selectedVideo?.url) {
        window.open(this.selectedVideo.url, '_blank');
      }
    },

    closeVideoFormModal() {
      this.showVideoFormModal = false;
      this.isEditingVideo = false;
      this.editingVideoId = null;
      this.videoForm = {
        title: '',
        duration: '',
        thumbnail: '',
        url: '',
        categoryId: ''
      };
      // 重置文件上传状态
      this.isUploadingVideo = false;
      this.uploadProgress = 0;
      this.selectedVideoFileName = '';
      this.useManualVideoUrl = false;
      this.showVideoError = false;
      // 清空错误提示
      this.videoFormErrors = [];
    },

    async submitVideoForm() {
      console.log('=== 视频表单提交开始 ===');
      console.log('提交视频表单:', this.videoForm);
      console.log('表单验证状态:', this.isVideoFormValid);
      console.log('当前错误列表:', this.videoFormErrors);

      // 清空之前的错误
      this.videoFormErrors = [];
      this.showVideoError = false;

      if (!this.isVideoFormValid) {
        console.log('表单验证失败，获取错误信息...');
        this.videoFormErrors = this.getVideoFormValidationErrors();
        console.log('错误信息:', this.videoFormErrors);

        // 如果缺少视频文件，显示视觉错误提示
        if (!this.videoForm.url || this.videoForm.url.trim() === '') {
          console.log('视频文件为空，显示视觉错误提示');
          this.showVideoError = true;
          setTimeout(() => {
            this.showVideoError = false;
          }, 3000); // 3秒后自动消失
        }

        // 滚动到错误提示区域（顶层弹窗）
        this.$nextTick(() => {
          setTimeout(() => {
            const modalBody = document.querySelector('.modal-overlay .modal-body');
            console.log('找到的modal-body:', modalBody);
            if (modalBody) {
              modalBody.scrollTop = 0; // 滚动到顶部显示错误提示
              console.log('已滚动到顶部');
            }
          }, 100);
        });
        console.log('=== 表单验证失败，已显示错误 ===');
        return;
      }

      this.isSubmittingVideo = true;
      try {
        if (this.isEditingVideo) {
          console.log('更新视频:', this.editingVideoId, this.videoForm);
          const response = await adminHealthScienceAPI.updateHealthScienceVideo(this.editingVideoId, this.videoForm);
          console.log('更新响应:', response);
          if (response.success) {
            this.$message?.success('视频更新成功') || alert('视频更新成功');
            this.closeVideoFormModal();
            this.loadVideos();
            this.loadStatistics();
          } else {
            this.$message?.error(response.message || '更新失败') || alert(response.message || '更新失败');
          }
        } else {
          console.log('创建视频:', this.videoForm);
          const response = await adminHealthScienceAPI.createHealthScienceVideo(this.videoForm);
          console.log('创建响应:', response);
          if (response.success) {
            this.$message?.success('视频创建成功') || alert('视频创建成功');
            this.closeVideoFormModal();
            this.loadVideos();
            this.loadStatistics();
          } else {
            this.$message?.error(response.message || '创建失败') || alert(response.message || '创建失败');
          }
        }
      } catch (error) {
        console.error('提交视频表单失败:', error);
        this.$message?.error('操作失败，请重试') || alert('操作失败，请重试');
      } finally {
        this.isSubmittingVideo = false;
      }
    },

    async deleteVideo(videoId) {
      // 已改为使用统一弹窗，保留此方法以兼容
      const video = this.videos.find(v => v.id === videoId);
      if (video) {
        this.openDeleteModal('video', videoId, video.title);
      }
    },



    // 文件上传相关方法
    triggerVideoFileInput() {
      this.$refs.videoFileInput.click();
    },

    handleVideoFileSelect(event) {
      const file = event.target.files[0];
      if (file) {
        this.uploadVideoFile(file);
      }
    },

    handleVideoDrop(event) {
      const files = event.dataTransfer.files;
      if (files.length > 0) {
        const file = files[0];
        if (file.type.startsWith('video/')) {
          this.uploadVideoFile(file);
        } else {
          alert('请选择视频文件');
        }
      }
    },

    async uploadVideoFile(file) {
      // 验证文件类型
      const allowedTypes = ['video/mp4', 'video/avi', 'video/mov', 'video/wmv', 'video/webm'];
      if (!allowedTypes.includes(file.type)) {
        alert('不支持的视频格式，请选择 MP4, AVI, MOV, WMV 或 WebM 格式的视频');
        return;
      }

      // 验证文件大小（限制为100MB）
      const maxSize = 100 * 1024 * 1024; // 100MB
      if (file.size > maxSize) {
        alert('视频文件过大，请选择小于100MB的视频文件');
        return;
      }

      this.isUploadingVideo = true;
      this.uploadProgress = 0;
      this.selectedVideoFileName = file.name;

      try {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('type', 'video');

        // 使用XMLHttpRequest来跟踪上传进度
        const xhr = new XMLHttpRequest();

        xhr.upload.addEventListener('progress', (event) => {
          if (event.lengthComputable) {
            this.uploadProgress = Math.round((event.loaded / event.total) * 100);
          }
        });

        xhr.addEventListener('load', () => {
          if (xhr.status === 200) {
            const response = JSON.parse(xhr.responseText);
            if (response.success) {
              this.videoForm.url = response.data.url;
              this.useManualVideoUrl = false;
              this.showVideoError = false; // 重置错误状态
              this.clearVideoFormErrors(); // 清除表单错误
              this.$message?.success('视频上传成功') || alert('视频上传成功');
            } else {
              throw new Error(response.message || '上传失败');
            }
          } else {
            throw new Error('上传失败');
          }
          this.isUploadingVideo = false;
        });

        xhr.addEventListener('error', () => {
          throw new Error('网络错误，上传失败');
        });

        xhr.open('POST', '/api/admin/upload');
        const token = localStorage.getItem('adminToken');
        xhr.setRequestHeader('Authorization', `Bearer ${token}`);
        console.log('发送视频上传请求，token:', token ? '已设置' : '未设置');
        xhr.send(formData);

      } catch (error) {
        console.error('视频上传失败:', error);
        this.$message?.error('视频上传失败: ' + error.message) || alert('视频上传失败: ' + error.message);
        this.isUploadingVideo = false;
        this.uploadProgress = 0;
        this.selectedVideoFileName = '';
        this.videoForm.url = '';
      }
    },

    toggleVideoUrlInput() {
      if (this.useManualVideoUrl) {
        // 切换到手动输入时，清空上传的文件
        this.selectedVideoFileName = '';
        this.videoForm.url = '';
      } else {
        // 切换到文件上传时，清空手动输入的URL
        this.videoForm.url = '';
      }
      // 清空错误提示
      this.clearVideoFormErrors();
    },

    // ==================== 分类管理方法 ====================
    
    // 加载分类数据（带统计信息和分页）
    async loadCategoriesWithStats(page = 1, size = 5) {
      this.isLoadingCategories = true;
      try {
        const response = await adminCategoriesAPI.getCategories();
        if (response.success) {
          const allCategories = response.data;
          
          // 计算分页
          const total = allCategories.length;
          const pages = Math.ceil(total / size);
          const startIndex = (page - 1) * size;
          const endIndex = Math.min(startIndex + size, total);
          const paginatedCategories = allCategories.slice(startIndex, endIndex);
          
          // 为每个分类加载统计信息
          const categoriesWithStats = await Promise.all(
            paginatedCategories.map(async (category) => {
              try {
                const detailsResponse = await adminCategoriesAPI.getCategoryDetails(category.id);
                console.log(`分类 ${category.id} 统计信息:`, detailsResponse);
                if (detailsResponse.success && detailsResponse.data) {
                  return {
                    ...category,
                    cardCount: detailsResponse.data.cardCount || 0,
                    videoCount: detailsResponse.data.videoCount || 0
                  };
                }
                return { ...category, cardCount: 0, videoCount: 0 };
              } catch (error) {
                console.error(`加载分类 ${category.id} 统计信息失败:`, error);
                return { ...category, cardCount: 0, videoCount: 0 };
              }
            })
          );
          
          this.categories = categoriesWithStats;
          this.categoryPagination = {
            current: page,
            size: size,
            total: total,
            pages: pages
          };
          
          console.log('分类分页信息:', {
            total: total,
            pages: pages,
            current: page,
            size: size,
            categoriesCount: categoriesWithStats.length,
            categoryPagination: this.categoryPagination
          });
        }
      } catch (error) {
        console.error('加载分类数据失败:', error);
      } finally {
        this.isLoadingCategories = false;
      }
    },

    // 获取分类表单验证错误信息
    getCategoryFormValidationErrors() {
      const errors = [];
      if (!this.categoryForm.name || this.categoryForm.name.trim() === '') {
        errors.push('请输入分类名称');
      }
      return errors;
    },

    // 清除分类表单错误提示
    clearCategoryFormErrors() {
      this.categoryFormErrors = [];
    },

    // 分类模态框方法
    showCreateCategoryModal() {
      this.isEditingCategory = false;
      this.editingCategoryId = null;
      this.categoryForm = {
        name: ''
      };
      this.categoryFormErrors = [];
      this.showCategoryFormModal = true;
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },

    // 分类分页相关方法
    changeCategoryPage(page) {
      if (page < 1 || page > this.categoryPagination.pages || page === this.categoryPagination.current) {
        return;
      }

      // 添加平滑过渡效果
      this.isLoadingCategories = true;
      
      // 短暂延迟让用户看到过渡效果
      setTimeout(() => {
        this.loadCategoriesWithStats(page, this.categoryPagination.size);
      }, 150);
    },

    getCategoryPageNumbers() {
      return this.getPageNumbers(this.categoryPagination);
    },

    handleCategoryPageSizeChange(event) {
      const newSize = Number(event.target.value);
      if (!newSize || newSize === this.categoryPagination.size) return;

      this.isLoadingCategories = true;
      this.categoryPagination.size = newSize;

      setTimeout(() => {
        this.loadCategoriesWithStats(1, this.categoryPagination.size);
      }, 150);
    },

    showEditCategoryModal(category) {
      this.isEditingCategory = true;
      this.editingCategoryId = category.id;
      this.categoryForm = {
        name: category.name || ''
      };
      this.categoryFormErrors = [];
      this.showCategoryFormModal = true;
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay');
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal);
        }
      });
    },


    closeCategoryFormModal() {
      this.showCategoryFormModal = false;
      this.isEditingCategory = false;
      this.editingCategoryId = null;
      this.categoryForm = {
        name: ''
      };
      this.categoryFormErrors = [];
    },

    async submitCategoryForm() {
      // 清空之前的错误
      this.categoryFormErrors = [];

      if (!this.isCategoryFormValid) {
        this.categoryFormErrors = this.getCategoryFormValidationErrors();
        return;
      }

      this.isSubmittingCategory = true;
      try {
        if (this.isEditingCategory) {
          const response = await adminCategoriesAPI.updateCategory(this.editingCategoryId, this.categoryForm);
          if (response.success) {
            this.$message?.success('分类更新成功') || alert('分类更新成功');
            this.closeCategoryFormModal();
            this.loadCategoriesWithStats(this.categoryPagination.current, this.categoryPagination.size);
            this.loadStatistics();
          } else {
            this.$message?.error(response.message || '更新失败') || alert(response.message || '更新失败');
          }
        } else {
          const response = await adminCategoriesAPI.addCategory(this.categoryForm);
          if (response.success) {
            this.$message?.success('分类创建成功') || alert('分类创建成功');
            this.closeCategoryFormModal();
            this.loadCategoriesWithStats(1, this.categoryPagination.size);
            this.loadStatistics();
          } else {
            this.$message?.error(response.message || '创建失败') || alert(response.message || '创建失败');
          }
        }
      } catch (error) {
        console.error('提交分类表单失败:', error);
        this.$message?.error('操作失败，请重试') || alert('操作失败，请重试');
      } finally {
        this.isSubmittingCategory = false;
      }
    },

    async deleteCategory(categoryId) {
      // 已改为使用统一弹窗，保留此方法以兼容
      const category = this.categories.find(c => c.id === categoryId);
      if (category) {
        const hasContent = (category.cardCount || 0) > 0 || (category.videoCount || 0) > 0;
        let content = `确定要删除分类"${category.name}"吗？`;
        if (hasContent) {
          content += `\n\n该分类下还有 ${category.cardCount || 0} 个卡片和 ${category.videoCount || 0} 个视频。\n删除后这些内容将无法恢复！`;
        }
        this.deleteModalType = 'category';
        this.deleteTargetId = categoryId;
        this.deleteTargetIds = [];
        this.deleteModalTitle = '删除分类';
        this.deleteModalContent = content;
        this.showDeleteModal = true;
        
        // 防止背景滚动
        document.body.style.overflow = 'hidden';
        // 将弹窗移动到body顶层
        this.$nextTick(() => {
          const modal = document.querySelector('.modal-overlay');
          if (modal && modal.parentNode !== document.body) {
            document.body.appendChild(modal);
          }
        });
      }
    }
  }
};
</script>

<style scoped lang="scss">
/* 主容器 */
.health-science-container {
  padding: 24px;
  background: linear-gradient(135deg, #f8fffe 0%, #ecf7ec 100%);
  min-height: 100vh;
}

/* 页面标题区域 */
.health-science-header {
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

.title-section {
  flex: 1;
}

.health-science-title {
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 50%, #4ade80 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.health-science-title i {
  color: #16a34a;
  font-size: 28px;
}

.health-science-subtitle {
  font-size: 16px;
  color: #16a34a;
  margin: 0;
  font-style: italic;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.refresh-btn, .export-btn {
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
}

.refresh-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
  border: 2px solid transparent;
}

.refresh-btn:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 12px 30px rgba(59, 130, 246, 0.5);
  border-color: #60a5fa;
}

.refresh-btn.refreshing {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  cursor: not-allowed;
}

.export-btn {
  background: linear-gradient(135deg, #16a34a 0%, #15803d 100%);
  color: white;
}

.export-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.4);
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

/* 统计卡片动画 */
.stats-card-enter-active {
  transition: all 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  animation: statsCardSlideIn 0.6s ease-out forwards;
}

.stats-card-enter-from {
  opacity: 0;
  transform: translateY(30px) scale(0.9);
}

@keyframes statsCardSlideIn {
  0% {
    opacity: 0;
    transform: translateY(30px) scale(0.9);
  }
  50% {
    opacity: 0.7;
    transform: translateY(10px) scale(0.95);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.stat-card {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 20px;
  padding: 24px;
  border: 2px solid #e2e8f0;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  min-height: 140px;
}

.stat-main {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

.stat-label {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e5e7eb;
  font-size: 14px;
  font-weight: 600;
  color: #6b7280;
  text-align: center;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 100%);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(22, 163, 74, 0.15);
  border-color: #bbf7d0;
}

.stat-card.total-cards::before {
  background: linear-gradient(90deg, #3b82f6 0%, #60a5fa 100%);
}

.stat-card.total-videos::before {
  background: linear-gradient(90deg, #8b5cf6 0%, #a78bfa 100%);
}

.stat-card.total-views::before {
  background: linear-gradient(90deg, #f59e0b 0%, #fbbf24 100%);
}

.stat-card.total-categories::before {
  background: linear-gradient(90deg, #ef4444 0%, #f87171 100%);
}

.stat-card.avg-views::before {
  background: linear-gradient(90deg, #06b6d4 0%, #67e8f9 100%);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
}

.stat-card.total-cards .stat-icon {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
}

.stat-card.total-videos .stat-icon {
  background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
}

.stat-card.total-views .stat-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
}

.stat-card.total-categories .stat-icon {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
}

.stat-card.avg-views .stat-icon {
  background: linear-gradient(135deg, #06b6d4 0%, #67e8f9 100%);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 800;
  color: #14532d;
  font-family: 'Courier New', monospace;
  margin-bottom: 4px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 600;
}

.stat-trend.positive {
  color: #16a34a;
}

/* 内容标签页 */
.content-tabs {
  background: white;
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.tab-header {
  display: flex;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-bottom: 2px solid #e2e8f0;
}

.tab-btn {
  flex: 1;
  padding: 20px 24px;
  border: none;
  background: transparent;
  font-size: 16px;
  font-weight: 600;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  position: relative;
}

.tab-btn:hover {
  background: rgba(22, 163, 74, 0.1);
  color: #16a34a;
}

.tab-btn.active {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 100%);
}

.tab-content {
  padding: 32px;
}

/* 区块标题 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
  flex: 1;
}

.batch-delete-btn-inline {
  padding: 8px 16px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  white-space: nowrap;
}

.batch-delete-btn-inline:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.batch-delete-btn-inline:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.select-all-checkbox,
.row-checkbox {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #16a34a;
}

.section-title i {
  color: #16a34a;
}

.filter-controls {
  display: flex;
  gap: 12px;
  align-items: center;
}

.add-btn {
  padding: 12px 20px;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.4);
}

.category-filter {
  padding: 10px 16px;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  background: white;
  font-size: 14px;
  color: #374151;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.category-filter::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(22, 163, 74, 0.1), transparent);
  transition: left 0.5s ease;
}

.category-filter:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
  transform: translateY(-1px);
}

.category-filter:focus::before {
  left: 100%;
}

/* 表格容器 */
.table-container {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #6b7280;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e5e7eb;
  border-top: 4px solid #16a34a;
  border-radius: 50%;
  animation: spin 1s linear infinite, pulse 2s ease-in-out infinite;
  margin-bottom: 16px;
  position: relative;
}

.loading-spinner::after {
  content: '';
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  border: 2px solid transparent;
  border-top: 2px solid rgba(22, 163, 74, 0.3);
  border-radius: 50%;
  animation: spin 2s linear infinite reverse;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #6b7280;
}

.empty-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: #9ca3af;
  margin-bottom: 20px;
}

.empty-state h4 {
  font-size: 18px;
  font-weight: 600;
  color: #374151;
  margin: 0 0 8px 0;
}

.empty-state p {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

/* 表格样式 */
.content-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
}

.content-table th {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  padding: 16px 20px;
  text-align: left;
  font-weight: 600;
  color: #374151;
  border-bottom: 2px solid #e2e8f0;
  font-size: 14px;
}

.content-table td {
  padding: 16px 20px;
  border-bottom: 1px solid #f1f5f9;
  vertical-align: middle;
}

.content-row:hover {
  background: linear-gradient(135deg, #f8fffe 0%, #f0fdf4 100%);
}

/* 表格列样式 */
.id-col { width: 80px; }
.title-col { width: 15%; }
.category-col { width: 120px; }
.views-col { width: 120px; }
.duration-col { width: 100px; }
.thumbnail-col { width: 100px; }
.description-col { width: 35%; }
.action-col { width: 150px; }

/* 分类管理表格列样式 */
.name-col { width: 30%; }
.cards-col { width: 150px; }
.videos-col { width: 150px; }

.id-cell {
  font-weight: 600;
  color: #6b7280;
  font-family: 'Courier New', monospace;
}

.title-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.title-text {
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 300px;
}

.category-tag {
  display: inline-block;
  padding: 4px 12px;
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.views-content, .duration-content {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #6b7280;
  font-size: 14px;
}

.views-content i {
  color: #3b82f6;
}

.duration-content i {
  color: #8b5cf6;
}

.description-text {
  color: #6b7280;
  font-size: 14px;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 400px;
}

.thumbnail-preview {
  width: 60px;
  height: 40px;
  border-radius: 8px;
  overflow: hidden;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
}

.thumbnail-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-thumbnail {
  width: 60px;
  height: 40px;
  border-radius: 8px;
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 16px;
}

/* 分类管理样式 */
.name-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.name-text {
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 200px;
}

.count-content {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #6b7280;
  font-size: 14px;
}

.count-content i {
  color: #16a34a;
}

/* 分类详情弹窗样式 */
.category-preview h4 {
  margin: 0 0 16px 0;
  font-size: 20px;
  font-weight: 600;
  color: #111827;
  line-height: 1.4;
}

.category-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding: 12px;
  background: #f3f4f6;
  border-radius: 8px;
  flex-wrap: wrap;
}

.category-meta span {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #6b7280;
}

.category-meta i {
  color: #16a34a;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 8px;
}

.action-btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.action-btn.view {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  color: white;
}

.action-btn.view:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
}

.action-btn.edit {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
  color: white;
}

.action-btn.edit:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(245, 158, 11, 0.4);
}

.action-btn.delete {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
  color: white;
}

.action-btn.delete:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(239, 68, 68, 0.4);
}

/* 分页样式 */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-top: 1px solid #e2e8f0;
}

.pagination-info {
  font-size: 14px;
  color: #6b7280;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid #e2e8f0;
  background: white;
  color: #374151;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.page-btn:hover:not(:disabled) {
  background: #16a34a;
  color: white;
  border-color: #16a34a;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 4px;
}

.page-size-wrapper {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-left: 16px;
  font-size: 14px;
  color: #4b5563;
}

.page-size-select {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 6px 10px;
  background: white;
  color: #374151;
  font-size: 14px;
  cursor: pointer;
  outline: none;
  transition: all 0.2s ease;
}

.page-size-select:hover {
  border-color: #16a34a;
  box-shadow: 0 0 0 2px rgba(22, 163, 74, 0.15);
}

.page-number {
  width: 36px;
  height: 36px;
  border: 1px solid #e2e8f0;
  background: white;
  color: #374151;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
}

.page-number:hover {
  background: #16a34a;
  color: white;
  border-color: #16a34a;
}

.page-number.active {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  border-color: #16a34a;
}

.page-ellipsis {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  font-size: 14px;
}

.page-numbers-group {
  display: flex;
  gap: 4px;
}

/* 过渡动画样式 */
/* 淡入淡出过渡 */
.fade-enter-active, .fade-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-20px) scale(0.95);
}

/* 表格行过渡动画 */
.table-row-enter-active {
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  animation: slideInUp 0.5s ease-out forwards;
}

.table-row-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: absolute;
  width: 100%;
}

.table-row-enter-from {
  opacity: 0;
  transform: translateY(30px) scale(0.95);
}

.table-row-leave-to {
  opacity: 0;
  transform: translateY(-30px) scale(0.95);
}

.table-row-move {
  transition: transform 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 表格行渐入动画 */
@keyframes slideInUp {
  0% {
    opacity: 0;
    transform: translateY(30px) scale(0.95);
  }
  50% {
    opacity: 0.7;
    transform: translateY(10px) scale(0.98);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 滑入过渡 */
.slide-up-enter-active, .slide-up-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.slide-up-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.slide-up-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

/* 分页按钮过渡 */
.page-number-enter-active, .page-number-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-number-enter-from {
  opacity: 0;
  transform: scale(0.8);
}

.page-number-leave-to {
  opacity: 0;
  transform: scale(0.8);
}

.page-number-move {
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 表格内容加载时的缓冲效果 */
.content-row {
  animation: fadeInRow 0.6s ease-out forwards;
  opacity: 0;
}

@keyframes fadeInRow {
  0% {
    opacity: 0;
    transform: translateX(-20px);
  }
  100% {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 筛选时的加载效果 */
.table-container {
  position: relative;
  overflow: hidden;
}

.loading-state, .empty-state {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 增强表格行的悬停效果 */
.content-row {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.content-row:hover {
  background: linear-gradient(135deg, #f8fffe 0%, #f0fdf4 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(22, 163, 74, 0.1);
}

/* 弹窗样式 - 参考HotArticles.vue */
.modal-overlay {
  position: fixed !important;
  top: 0 !important;
  left: 0 !important;
  right: 0 !important;
  bottom: 0 !important;
  width: 100vw !important;
  height: 100vh !important;
  background: rgba(0, 0, 0, 0.5) !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  z-index: 9999999 !important;
  backdrop-filter: blur(2px);
  overflow: auto;
  padding: 20px;
  /* 确保弹窗在最顶层 */
  isolation: isolate !important;
}

.modal-content {
  background: white !important;
  border-radius: 8px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15) !important;
  max-width: 90vw;
  max-height: 90vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  margin: auto;
  position: relative !important;
  z-index: 9999999 !important;
  border: 1px solid #e5e7eb;
}

.delete-modal {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 520px;
  width: 90%;
  max-height: 80vh;
  overflow: hidden;
  animation: modal-appear 0.3s ease;
  position: relative !important;
  z-index: 1000000 !important;
  margin: auto;
  display: flex;
  flex-direction: column;
}

@keyframes modal-appear {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.delete-modal {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 520px;
  width: 90%;
  max-height: 80vh;
  overflow: hidden;
  animation: modal-appear 0.3s ease;
  position: relative !important;
  z-index: 1000000 !important;
  margin: auto;
  display: flex;
  flex-direction: column;
}

@keyframes modal-appear {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.modal-header {
  padding: 24px 28px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  position: relative;
}

.modal-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 50%, #4ade80 100%);
  border-radius: 20px 20px 0 0;
}

.modal-header.danger {
  background: linear-gradient(135deg, #ffffff 0%, #fff7f7 100%);
  border-bottom: 1px solid #fca5a5;
}

.modal-header.danger::before {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 50%, #b91c1c 100%);
}

.modal-header.danger h3 {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 12px;
}

.delete-warning {
  padding: 0;
}

.warning-text {
  font-size: 16px;
  color: #1f2937;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.warning-text i {
  color: #ef4444;
  font-size: 20px;
}

.warning-text strong {
  color: #ef4444;
  font-size: 18px;
}

.warning-detail {
  color: #dc2626;
  font-weight: 600;
  margin-bottom: 20px;
  padding: 12px;
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-radius: 8px;
  border-left: 4px solid #ef4444;
}

.selected-records-list {
  margin-top: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  max-height: 200px;
  overflow-y: auto;
}

.list-title {
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
  font-size: 14px;
}

.selected-records-list ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.selected-records-list li {
  padding: 8px 0;
  border-bottom: 1px solid #e5e7eb;
  font-size: 14px;
  color: #6b7280;
}

.selected-records-list li:last-child {
  border-bottom: none;
}

.record-info {
  display: block;
}

.modal-footer {
  padding: 16px 24px 24px 24px;
  display: flex;
  gap: 16px;
  justify-content: flex-end;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-top: 1px solid #e2e8f0;
}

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
  min-width: 100px;
  justify-content: center;
}

.btn.btn-danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border-color: #ef4444;
}

.btn.btn-danger:hover:not(:disabled) {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 25px rgba(239, 68, 68, 0.4);
}

.btn.btn-secondary {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #374151;
  border-color: #d1d5db;
}

.btn.btn-secondary:hover:not(:disabled) {
  background: linear-gradient(135deg, #e5e7eb 0%, #d1d5db 100%);
  transform: translateY(-2px) scale(1.02);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none !important;
}

.close-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: #f3f4f6;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #6b7280;
}

.close-btn:hover {
  background: #e5e7eb;
  color: #374151;
}

.view-modal {
  width: 600px;
}

.edit-modal {
  width: 500px;
  max-width: 90vw;
}

.modal-header {
  padding: 24px 28px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  position: relative;
}

.modal-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 50%, #4ade80 100%);
  border-radius: 20px 20px 0 0;
}

.modal-header.danger {
  background: linear-gradient(135deg, #ffffff 0%, #fff7f7 100%);
  border-bottom: 1px solid #fca5a5;
}

.modal-header.danger::before {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 50%, #b91c1c 100%);
}

.modal-header.danger h3 {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 12px;
}

.close-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: #f3f4f6;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: #e5e7eb;
  color: #374151;
}

.modal-body {
  padding: 20px;
  overflow-y: auto;
  overflow-x: hidden;
  flex: 1;
}

.modal-content {
  padding: 24px 28px;
  max-height: 60vh;
  overflow-y: auto;
}

.delete-warning {
  padding: 0;
}

.warning-text {
  font-size: 16px;
  color: #1f2937;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.warning-text i {
  color: #ef4444;
  font-size: 20px;
}

.warning-text strong {
  color: #ef4444;
  font-size: 18px;
}

.warning-detail {
  color: #dc2626;
  font-weight: 600;
  margin-bottom: 20px;
  padding: 12px;
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-radius: 8px;
  border-left: 4px solid #ef4444;
}

.selected-records-list {
  margin-top: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  max-height: 200px;
  overflow-y: auto;
}

.list-title {
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
  font-size: 14px;
}

.selected-records-list ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.selected-records-list li {
  padding: 8px 0;
  border-bottom: 1px solid #e5e7eb;
  font-size: 14px;
  color: #6b7280;
}

.selected-records-list li:last-child {
  border-bottom: none;
}

.record-info {
  display: block;
}

.modal-footer {
  padding: 16px 24px 24px 24px;
  display: flex;
  gap: 16px;
  justify-content: flex-end;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-top: 1px solid #e2e8f0;
}

.btn {
  padding: 12px 20px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.btn-primary {
  background: #3b82f6;
  color: white;
}

.btn-primary:hover {
  background: #2563eb;
}

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
}

.btn-secondary:hover {
  background: #d1d5db;
}

/* 查看弹窗样式 */
.card-preview h4, .video-preview h4 {
  margin: 0 0 16px 0;
  font-size: 20px;
  font-weight: 600;
  color: #111827;
  line-height: 1.4;
}

.card-meta, .video-meta {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  padding: 12px;
  background: #f3f4f6;
  border-radius: 8px;
}

.card-meta span, .video-meta span {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #6b7280;
}

.card-description, .card-content, .video-url, .card-image, .video-thumbnail {
  margin-bottom: 20px;
}

.card-description h5, .card-content h5, .video-url h5, .card-image h5, .video-thumbnail h5 {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.card-description p, .video-url p {
  margin: 0;
  color: #6b7280;
  line-height: 1.6;
  background: #f9fafb;
  padding: 12px;
  border-radius: 8px;
  border-left: 4px solid #16a34a;
}

.url-text {
  word-break: break-all;
  font-family: 'Courier New', monospace;
  font-size: 13px;
}

.content-preview {
  background: #f9fafb;
  padding: 16px;
  border-radius: 8px;
  border-left: 4px solid #16a34a;
  line-height: 1.6;
  color: #374151;
  max-height: 200px;
  overflow-y: auto;
}

.preview-image {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 编辑弹窗样式 */
.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #374151;
}

.required {
  color: #ef4444;
}

.form-control {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s ease;
}

.form-control:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.form-hint {
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
}

/* 文件上传组件样式 */
.video-upload-container, .image-upload-container {
  width: 100%;
}

.file-upload-area {
  border: 2px dashed #d1d5db;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafafa;
  margin-bottom: 15px;
}

.file-upload-area:hover {
  border-color: #3b82f6;
  background: #f0f9ff;
}

.file-upload-area.dragover {
  border-color: #3b82f6;
  background: #eff6ff;
  transform: scale(1.02);
}

.file-upload-area.error {
  border-color: #ef4444;
  background: #fef2f2;
  animation: shake 0.5s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}

.upload-placeholder {
  color: #6b7280;
}

.upload-placeholder i {
  font-size: 48px;
  color: #9ca3af;
  margin-bottom: 15px;
  display: block;
}

.upload-placeholder p {
  font-size: 16px;
  margin: 10px 0;
  color: #374151;
}

.upload-placeholder small {
  color: #9ca3af;
}

.upload-progress {
  color: #3b82f6;
}

.upload-progress i {
  font-size: 32px;
  margin-bottom: 15px;
  display: block;
}

.upload-progress p {
  font-size: 16px;
  margin: 10px 0;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
  margin: 15px 0;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #3b82f6, #1d4ed8);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.upload-success {
  color: #16a34a;
}

.success-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 15px;
}

.success-content i {
  font-size: 24px;
  color: #16a34a;
  flex-shrink: 0;
}

.success-info {
  flex: 1;
  text-align: left;
}

.success-info p {
  font-size: 16px;
  margin: 0 0 5px 0;
  color: #16a34a;
  font-weight: 500;
}

.success-info small {
  color: #6b7280;
  font-size: 12px;
  word-break: break-all;
}

.btn-change-small {
  background: #f3f4f6;
  color: #6b7280;
  border: 1px solid #d1d5db;
  padding: 6px 8px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s ease;
  flex-shrink: 0;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-change-small:hover {
  background: #e5e7eb;
  border-color: #9ca3af;
  color: #374151;
  transform: scale(1.05);
}

.btn-change-small i {
  font-size: 12px !important;
  margin: 0 !important;
}

.manual-url-option {
  border-top: 1px solid #e5e7eb;
  padding-top: 15px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
  color: #374151;
  margin-bottom: 10px;
}

.checkbox-label input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.manual-url-input {
  margin-top: 10px;
}

.manual-url-input .form-control {
  border: 1px solid #d1d5db;
  background: #f9fafb;
}

/* 图片预览样式 */
.image-preview {
  margin-top: 15px;
  text-align: center;
}

.image-preview img {
  max-width: 200px;
  max-height: 150px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  object-fit: cover;
}

/* 错误提示样式 */
.error-alert {
  background: #fef2f2;
  border: 1px solid #fecaca;
  border-left: 4px solid #ef4444;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 20px;
  animation: slideInDown 0.3s ease-out;
}

@keyframes slideInDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.error-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-weight: 600;
  color: #dc2626;
}

.error-header i {
  font-size: 16px;
  color: #ef4444;
}

.error-list {
  margin: 0;
  padding-left: 20px;
  color: #7f1d1d;
}

.error-list li {
  margin-bottom: 6px;
  line-height: 1.5;
}

.error-list li:last-child {
  margin-bottom: 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  }
}

@media (max-width: 768px) {
  .health-science-container {
    padding: 16px;
  }

  .header-content {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
    gap: 16px;
  }

  .tab-content {
    padding: 20px;
  }

  .section-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
  }

  .filter-controls {
    justify-content: center;
  }

  .content-table {
    font-size: 12px;
  }

  .content-table th,
  .content-table td {
    padding: 12px 8px;
  }

  .pagination-container {
    flex-direction: column;
    gap: 16px;
  }

  .modal-content {
    width: 95%;
    max-height: 90vh;
  }

  .modal-header, .modal-body {
    padding: 16px;
  }

  .form-actions {
    flex-direction: column;
  }

  .btn-cancel, .btn-submit {
    width: 100%;
  }
}
</style>

