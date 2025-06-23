import { ref, computed, onMounted, reactive } from 'vue';
import {
    getCategories,
    getKnowledgeCards,
    getRecommendedVideos,
    analyzeFood
} from '@/api/healthKnowledge.js';

// 定义前端颜色映射（与后端分类ID对应）
export const CATEGORY_COLORS = {
    1: '#40c9a7', // 全部
    2: '#64b5f6', // 减脂餐谱
    3: '#ffb74d', // 养生膳食
    4: '#81d4fa', // 有氧运动
    5: '#f57c00', // 力量训练
    6: '#d06bf1', // 力量训练
    7: '#23e771', // 力量训练
    8: '#dc0b43', // 力量训练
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

    // 视频推荐数据
    const videos = ref([]);
    const videosLoading = ref(false);
    const videosError = ref(null);

    // 当前选中分类（使用分类ID）
    const activeCategory = ref(1);

    // 食物识别状态
    const state = reactive({
        uploadedImage: null,
        estimatedCalories: '---',
        foodName: '',
        defaultFoodImg: 'http://localhost:8080/files/生成食物热量分析图片.png?text=点击上传食物图片',
        uploading: false,
        errorMessage: null
    });

    // 过滤卡片：根据分类ID筛选
    const filteredCards = computed(() => {
        console.log("filteredCards获取到的知识卡片数据:", cards.value.filter(card =>
            card.category.id === activeCategory.value // 从category中获取分类ID
        ));
        if (activeCategory.value === 1) return cards.value; // 全部分类
        return cards.value.filter(card =>
            card.category.id === activeCategory.value // 从category中获取分类ID
        );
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

    // 获取知识卡片数据（适配后端接口参数和返回结构）
    const fetchKnowledgeCards = async (categoryId = 1) => {
        cardsLoading.value = true;
        cardsError.value = null;

        try {
            const data = await getKnowledgeCards(categoryId);
            console.log("API返回的知识卡片数据:", data);

            if (!Array.isArray(data) || data.length === 0) {
                console.warn("获取到的知识卡片数据为空");
                cards.value = [];
                return;
            }

            // 转换数据结构，确保正确提取knowledgeCard中的字段
            cards.value = data.map(card => {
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
                    image: card.knowledgeCard.image || 'https://picsum.photos/300/200', // 添加默认图片
                    recommendedCards: card.knowledgeCard.recommendedCards || [],

                    // 保留category和其他信息
                    category: card.category,
                    categoryColor: CATEGORY_COLORS[card.category.id] || '#40c9a7',
                    relatedCards: card.relatedCards || []
                };
            }).filter(Boolean); // 过滤掉null值

            console.log("处理后的卡片数据:", cards.value);
        } catch (error) {
            cardsError.value = error.message || '获取知识卡片失败';
        } finally {
            cardsLoading.value = false;
        }
    };

    // 获取视频推荐数据（适配后端接口路径和参数）
    const fetchRecommendedVideos = async (categoryId = 1) => {
        videosLoading.value = true;
        videosError.value = null;

        try {
            // 注意：后端视频接口路径可能为'/HealthScience/getAllKnowledgeVideos'
            const data = await getRecommendedVideos(categoryId);
            videos.value = data.list; // 假设后端返回的data包含list字段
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
        fetchKnowledgeCards();
        fetchRecommendedVideos();
    });

    // 分类切换处理
    const handleCategoryChange = (id) => {
        activeCategory.value = id;
        fetchKnowledgeCards(id);
        fetchRecommendedVideos(id);
    };

    return {
        categories,
        categoriesLoading,
        categoriesError,
        cards,
        cardsLoading,
        cardsError,
        videos,
        videosLoading,
        videosError,
        activeCategory,
        filteredCards,
        state,
        handleCategoryChange,
        handleUpload
    };
};