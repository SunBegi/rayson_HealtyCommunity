// 更友好的日期格式化
export const formatDate = (dateString) => {
    try {
        const date = new Date(dateString)
        const options = {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        }
        return date.toLocaleDateString('zh-CN', options)
    } catch {
        return '未知时间'
    }
}
