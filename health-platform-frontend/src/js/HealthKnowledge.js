import {computed, onMounted, reactive, ref} from 'vue';
import {analyzeFood, getCategories, getKnowledgeCards, getRecommendedVideos} from '@/api/healthKnowledge.js';
import {getFilesUrl} from '@/utils/filePath';
import foodAnalyse from '@/assets/picture/healthCard/生成食物热量分析图片.png'
// 定义前端颜色映射（与后端分类ID对应）
export const CATEGORY_COLORS = {
    1: '#40c9a7', // 全部
    2: '#64b5f6', // 减脂餐谱
    3: '#ffb74d', // 养生膳食
    4: '#81d4fa', // 有氧运动
    5: '#f57c00', // 力量训练
    6: '#d06bf1', // 疾病调理
    7: '#23e771', // 营养科学
    8: '#dc0b43', // 食品安全
    9: '#e91e63', // 急救常识 - 粉红色
    10: '#9c27b0', // 心理疏导 - 紫色
    11: '#2196f3', // 睡眠健康 - 蓝色
    12: '#4caf50', // 中医 - 绿色
    13: '#00bcd4', // 慢病管理 - 青色
    14: '#ff9800', // 控烟限酒 - 橙色
    15: '#795548', // 体检指南 - 棕色
    16: '#607d8b', // 运动防护 - 蓝灰色
    17: '#3f51b5', // 运动康复 - 靛蓝色
};

export const useHealthData = () => {
    // 分类数据
    const categories = ref([]);
    const categoriesLoading = ref(false);
    const categoriesError = ref(null);

    // 知识卡片数据（注意：后端返回的卡片包含在knowledgeCard属性中）
    const cards = ref([]);
    const cardsLoading = ref(false);
    const cardsError = ref(null);
    
    // 分页信息
    const cardsTotal = ref(0);
    const cardsPageNum = ref(1);
    const cardsPageSize = ref(6);

    // 视频推荐数据
    const videos = ref([]);
    const videosLoading = ref(false);
    const videosError = ref(null);
    
    // 视频分页信息
    const videosTotal = ref(0);
    const videosPageNum = ref(1);
    const videosPageSize = ref(6);

    // 当前选中分类（使用分类ID）
    const activeCategory = ref(1);

    // 食物识别状态
    const state = reactive({
        uploadedImage: null,
        estimatedCalories: '---',
        foodName: '',
        uploading: false,
        errorMessage: null
    });
    
    // 使用 computed 动态计算默认图片URL，确保每次访问时都使用最新的环境配置
    const defaultFoodImg = computed(() => {
        // 使用 getFilesUrl 处理文件路径，确保正确使用 /files/ 路径
        // 注意：文件名包含中文字符，getFilesUrl 会正确处理
        // 移除查询参数，因为文件URL不应该包含查询参数
        return foodAnalyse; // 直接返回URL，不添加查询参数
    });

    // 过滤卡片：现在数据已经是按分类获取的，直接返回
    const filteredCards = computed(() => {
        console.log("当前分类ID:", activeCategory.value, "卡片数据:", cards.value);
        return cards.value; // 直接返回当前分类的数据
    });

    // 获取分类数据（适配后端接口返回结构）
    const fetchCategories = async () => {
        categoriesLoading.value = true;
        categoriesError.value = null;

        try {
            const data = await getCategories();
            // 直接使用后端返回的分类数据（已包含id和name）
            categories.value = data.map(cat => ({
                ...cat,
                color: CATEGORY_COLORS[cat.id] || '#40c9a7' // 映射颜色
            }));
        } catch (error) {
            categoriesError.value = error.message || '获取分类数据失败';
        } finally {
            categoriesLoading.value = false;
        }
    };

    // 获取知识卡片数据（根据分类ID获取数据）
    const fetchKnowledgeCards = async (categoryId = 1, page = 1, pageSize = 6, searchKeyword = null) => {
        cardsLoading.value = true;
        cardsError.value = null;

        try {
            // 根据分类ID获取卡片数据，传递分页参数和搜索关键词
            const response = await getKnowledgeCards(categoryId, page, pageSize, searchKeyword);
            console.log("API返回的知识卡片响应:", response);

            if (!response || !response.list || !Array.isArray(response.list)) {
                console.warn("获取到的知识卡片数据为空");
                cards.value = [];
                return;
            }

            // 保存分页信息
            cardsTotal.value = response.total || 0;
            cardsPageNum.value = response.pageNum || 1;
            cardsPageSize.value = response.pageSize || 6;

            // 转换数据结构，确保正确提取knowledgeCard中的字段
            cards.value = response.list.map(card => {
                console.log("处理单个卡片:", card);

                // 检查card是否包含knowledgeCard字段
                if (!card.knowledgeCard) {
                    console.warn("卡片不包含knowledgeCard字段:", card);
                    return null;
                }

                return {
                    // 直接从knowledgeCard中提取主要字段
                    id: card.knowledgeCard.id,
                    title: card.knowledgeCard.title,
                    description: card.knowledgeCard.description,
                    content: card.knowledgeCard.content,
                    views: card.knowledgeCard.views,
                    // 处理图片URL，统一使用getFilesUrl处理
                    image: card.knowledgeCard.image ? getFilesUrl(card.knowledgeCard.image) : 'https://picsum.photos/300/200',

                    // 保留category和其他信息
                    category: card.category,
                    categoryColor: CATEGORY_COLORS[card.category.id] || '#40c9a7'
                };
            }).filter(Boolean); // 过滤掉null值

            console.log("处理后的卡片数据:", cards.value);
            console.log("分页信息 - 总数:", cardsTotal.value, "当前页:", cardsPageNum.value, "每页:", cardsPageSize.value);
        } catch (error) {
            cardsError.value = error.message || '获取知识卡片失败';
        } finally {
            cardsLoading.value = false;
        }
    };

    // 获取视频推荐数据（支持分页）
    const fetchRecommendedVideos = async (categoryId = 1, page = 1, pageSize = 6, searchKeyword = null) => {
        videosLoading.value = true;
        videosError.value = null;

        try {
            const response = await getRecommendedVideos(categoryId, page, pageSize, searchKeyword);
            console.log("API返回的视频响应:", response);

            if (!response || !response.list || !Array.isArray(response.list)) {
                console.warn("获取到的视频数据为空");
                videos.value = [];
                return;
            }

            // 保存分页信息
            videosTotal.value = response.total || 0;
            videosPageNum.value = response.pageNum || 1;
            videosPageSize.value = response.pageSize || 6;

            // 处理视频数据
            videos.value = response.list.map(video => {
                // 处理视频URL - 确保正确处理
                let videoUrl = '';
                if (video.url) {
                    // 如果URL已经是完整路径，直接使用getFilesUrl处理
                    videoUrl = getFilesUrl(video.url);
                } else {
                    console.warn('视频ID', video.id, '的URL为空');
                }
                
                console.log('处理视频数据:', {
                    id: video.id,
                    title: video.title,
                    originalUrl: video.url,
                    processedUrl: videoUrl
                });
                
                return {
                    id: video.id,
                    title: video.title,
                    duration: video.duration,
                    thumbnail: video.thumbnail ? getFilesUrl(video.thumbnail) : 'https://picsum.photos/300/200',
                    url: videoUrl,
                    description: video.description || '精彩的健康科普视频内容',
                    category: video.categories,
                    categoryColor: CATEGORY_COLORS[video.categories?.id] || '#40c9a7'
                };
            });

            console.log("处理后的视频数据:", videos.value);
            console.log("视频分页信息 - 总数:", videosTotal.value, "当前页:", videosPageNum.value, "每页:", videosPageSize.value);
        } catch (error) {
            videosError.value = error.message || '获取推荐视频失败';
        } finally {
            videosLoading.value = false;
        }
    };

    // 食物图片上传和分析（保持不变）
    const handleUpload = async (e) => {
        const file = e.target.files[0];
        if (!file) return;

        try {
            state.uploading = true;
            const result = await analyzeFood(file);
            state.uploadedImage = URL.createObjectURL(file);
            state.estimatedCalories = result.calories;
            state.foodName = result.foodName;
        } catch (error) {
            console.error('食物分析失败:', error);
            state.errorMessage = error.message || '食物分析失败';
        } finally {
            state.uploading = false;
        }
    };

    // 初始化数据（挂载时加载）
    onMounted(() => {
        fetchCategories();
        fetchKnowledgeCards(1, 1, 6); // 明确传递参数：分类1，第1页，每页6条
        fetchRecommendedVideos(1, 1, 6); // 明确传递参数：分类1，第1页，每页6条
    });

    // 分类切换处理
    const handleCategoryChange = (id) => {
        activeCategory.value = id;
        // 重新获取对应分类的数据，重置分页到第一页
        fetchKnowledgeCards(id, 1, cardsPageSize.value);
        fetchRecommendedVideos(id, 1, videosPageSize.value);
    };

    return {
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
    };
};