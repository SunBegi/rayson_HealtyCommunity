import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { formatDate } from '@/utils/date'
import like from '@/assets/like.png'
import { Close, ArrowLeft, ArrowRight, View, Comment } from '@element-plus/icons-vue'

// 主函数导出
export function useArticleList(props) {
    // 1. 数据格式化
    const safeArticles = computed(() => {
        return props.articles.map(article => {
            // 处理作者信息
            const author = {
                name: typeof article.author === 'string' ? article.author : article.author?.name || '匿名作者',
                avatar: article.avatar || article.author?.avatar || require('@/assets/auth.png')
            }

            // 处理标签
            const tags = article.tags?.map(tag => {
                return typeof tag === 'string' ? tag : tag.name
            }) || []

            // 转换media数据
            const media = []

            // 处理旧版cover字段（兼容旧数据）
            if (article.cover) {
                media.push({ type: 'IMAGE', url: article.cover })
            }

            // 处理新版media字段
            if (article.media) {
                media.push(...article.media.map(item => ({
                    type: item.type || (item.url.match(/\.(mp4|webm)$/) ? 'VIDEO' : 'IMAGE'),
                    url: item.url,
                    poster: item.poster || article.cover
                })))
            }

            return {
                media: media.slice(0, 9), // 最多显示9个
                id: article.id,
                avatar: article.avatar,
                title: article.title || '无标题',
                cover: article.cover, // 保持原始封面地址
                views: article.views || 0,
                comments: article.comments || 0,
                likes: article.likes || 0,
                createTime: article.createdAt ? formatDate(article.createdAt) : '未知时间',
                author,
                tags,
                content: article.content || '无内容'
            }
        })
    })

    // 2. 视频处理逻辑
    const videoElements = ref([])

    const playVideo = (index) => {
        const video = videoElements.value[index]
        if (video.paused) {
            video.play()
        } else {
            video.pause()
        }
    }

    const handleVideoHover = (event, isHover) => {
        const video = event.target
        if (isHover) {
            video.play().catch(e => console.log('自动播放失败:', e))
        } else {
            video.pause()
        }
    }

    // 3. 图片查看器逻辑
    const showLightbox = ref(false)
    const currentImages = ref([])
    const currentImageIndex = ref(0)

    const imageStyle = computed(() => {
        return {
            maxWidth: '80vw',
            maxHeight: '80vh',
            width: 'auto',
            height: 'auto',
            objectFit: 'contain'
        }
    })

    const openLightbox = (media, index) => {
        currentImages.value = media.filter(item => item.type === 'IMAGE')
        if (currentImages.value.length > 0) {
            currentImageIndex.value = Math.min(index, currentImages.value.length - 1)
            showLightbox.value = true
            document.body.style.overflow = 'hidden'
        }
    }

    const closeLightbox = () => {
        showLightbox.value = false
        document.body.style.overflow = ''
    }

    const prevImage = () => {
        currentImageIndex.value = (currentImageIndex.value - 1 + currentImages.value.length) % currentImages.value.length
    }

    const nextImage = () => {
        currentImageIndex.value = (currentImageIndex.value + 1) % currentImages.value.length
    }

    // 4. 放大镜逻辑
    const activeMagnifierIndex = ref(null)
    const magnifierStyle = ref({})
    const magnifierSize = 100
    const zoomLevel = 2

    const handleMagnifier = (event) => {
        const img = event.target
        const rect = img.getBoundingClientRect()
        const x = event.clientX - rect.left
        const y = event.clientY - rect.top

        const posX = Math.max(0, Math.min(x, img.width))
        const posY = Math.max(0, Math.min(y, img.height))

        magnifierStyle.value = {
            left: `${posX - magnifierSize/2}px`,
            top: `${posY - magnifierSize/2}px`,
            width: `${magnifierSize}px`,
            height: `${magnifierSize}px`,
            backgroundImage: `url(${img.src})`,
            backgroundSize: `${img.width * zoomLevel}px ${img.height * zoomLevel}px`,
            backgroundPosition: `-${posX * zoomLevel - magnifierSize/2}px -${posY * zoomLevel - magnifierSize/2}px`
        }
    }

    // 5. 键盘事件处理
    const handleKeyDown = (e) => {
        if (showLightbox.value) {
            if (e.key === 'Escape') closeLightbox()
            if (e.key === 'ArrowLeft') prevImage()
            if (e.key === 'ArrowRight') nextImage()
        }
    }

    onMounted(() => {
        window.addEventListener('keydown', handleKeyDown)
    })

    onBeforeUnmount(() => {
        window.removeEventListener('keydown', handleKeyDown)
    })

    // 返回所有需要暴露的变量和方法
    return {
        // 数据
        safeArticles,
        videoElements,
        showLightbox,
        currentImages,
        currentImageIndex,
        activeMagnifierIndex,
        magnifierStyle,

        // 方法
        playVideo,
        handleVideoHover,
        openLightbox,
        closeLightbox,
        prevImage,
        nextImage,
        handleMagnifier,

        // 组件/图标
        Close,
        ArrowLeft,
        ArrowRight,
        View,
        Comment,
        like,

        // 计算属性
        imageStyle
    }
}