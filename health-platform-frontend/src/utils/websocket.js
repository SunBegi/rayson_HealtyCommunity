// utils/websocket.js
class WebSocketManager {
    constructor() {
        if (WebSocketManager.instance) {
            return WebSocketManager.instance;
        }
        WebSocketManager.instance = this;
        
        this.socket = null;
        // 使用数组存储多个回调函数，支持多个组件监听同一事件
        this.callbacks = {
            onNotification: [],
            onCountUpdate: [],
            onArticleStateUpdate: [],
            onDirectMessage: [],
            onDirectMessageCount: [],
            onDirectMessageError: []
        };
        this.isConnected = false;
        this.connecting = false;
        this.token = sessionStorage.getItem('token');
        
        // 不在构造函数中自动初始化，由组件主动调用init()
        // this.init();
    }

    // 初始化连接
    init() {
        if (!this.token) {
            console.log('[WebSocket] 没有token，无法连接');
            return;
        }
        if (this.connecting) {
            console.log('[WebSocket] 正在连接中，跳过重复连接');
            return;
        }
        if (this.isConnected) {
            console.log('[WebSocket] 已经连接，跳过重复连接');
            return;
        }
        
        this.connecting = true;
        // 根据环境选择WebSocket URL
        // 开发环境：直接连接后端
        // 生产环境：通过nginx代理（使用相对路径）
        let wsUrl;
        if (import.meta.env.DEV) {
            // 开发环境：直接连接localhost:8080
            wsUrl = `ws://localhost:8080/ws/notification?token=${this.token}`;
        } else {
            // 生产环境：使用相对路径，通过nginx代理
            // 根据当前页面的协议选择ws或wss
            const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
            // 使用当前页面的host，确保与页面协议一致
            const host = window.location.host;
            // 注意：nginx需要配置WebSocket代理，路径为 /ws/notification
            wsUrl = `${protocol}//${host}/ws/notification?token=${this.token}`;
        }
        console.log('[WebSocket] 尝试连接:', wsUrl.replace(/token=[^&]+/, 'token=***'));
        
        try {
            this.socket = new WebSocket(wsUrl);
        } catch (error) {
            console.error('[WebSocket] 连接异常:', error);
            this.handleError(error);
            return;
        }

        this.socket.onopen = () => {
            console.log('[WebSocket] 连接成功，发送认证消息');
            this.isConnected = true;
            this.connecting = false;
            this.sendAuthMessage();
        };

        this.socket.onmessage = (event) => this.handleMessage(event);
        this.socket.onerror = (error) => this.handleError(error);
        this.socket.onclose = (event) => this.handleClose(event);
    }

    // 发送认证消息
    sendAuthMessage() {
        if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
            console.error('[WebSocket] 连接未就绪，无法发送认证消息');
            return;
        }
        const authMessage = JSON.stringify({ type: 'auth', token: this.token });
        this.socket.send(authMessage);
    }

    // 处理接收消息
    handleMessage(event) {
        try {
            console.log('[WebSocket] 收到原始消息:', event.data);
            const data = JSON.parse(event.data);
            console.log('[WebSocket] 解析后的消息数据:', data);
            
            switch (data.type) {
                case 'auth_response':
                    console.log('[WebSocket] 收到认证响应:', data);
                    this.handleAuthResponse(data);
                    break;
                case 'notificationCount':
                    console.log('[WebSocket] 收到通知计数:', data.data);
                    this.triggerCallbacks('onCountUpdate', data.data);
                    break;
                case 'notification':
                    console.log('[WebSocket] 收到通知:', data.data);
                    if (data.data) {
                        this.triggerCallbacks('onNotification', data.data);
                    }
                    break;
                case 'articleStateUpdate':
                    console.log('[WebSocket] 收到文章状态更新:', data);
                    this.triggerCallbacks('onArticleStateUpdate', data);
                    break;
                case 'dm':
                    console.log('[WebSocket] 收到私信:', data);
                    this.triggerCallbacks('onDirectMessage', data);
                    break;
                case 'dmCount':
                    console.log('[WebSocket] 收到私信计数:', data);
                    this.triggerCallbacks('onDirectMessageCount', data);
                    break;
                case 'dmError':
                    console.log('[WebSocket] 收到私信错误:', data);
                    this.triggerCallbacks('onDirectMessageError', data);
                    break;
                default:
                    console.log('[WebSocket] 未知消息类型:', data.type);
            }
        } catch (error) {
            console.error('[WebSocket] 消息解析失败:', error);
        }
    }

    // 处理文章状态更新
    handleArticleStateUpdate(notification) {
        try {
            console.log('[WebSocket] 处理文章状态更新:', notification);
            if (!notification) {
                console.log('[WebSocket] 无效的通知数据');
                return;
            }

            let eventData = notification.eventData;
            if (typeof eventData === 'string') {
                try {
                    eventData = JSON.parse(eventData);
                } catch (e) {
                    console.error('[WebSocket] 解析eventData失败:', e);
                    return;
                }
            }

            // 根据通知类型处理不同的状态更新
            if (['LIKE', 'UNLIKE', 'COMMENT' ,'COLLECT'].includes(notification.type)) {
                const updateData = {
                    articleId: eventData.articleId || eventData.id, // 兼容两种ID字段
                    type: notification.type,
                    count: eventData.count || 0,
                    userId: eventData.userId,
                    isLiked: ['LIKE', 'UNLIKE'].includes(notification.type) ? eventData.isLiked : undefined,
                    isCollected: notification.type === 'COLLECT' ? eventData.isCollected : undefined
                };
                console.log('[WebSocket] 发送文章状态更新:', updateData);
                
                // 触发所有注册的回调
                this.triggerCallbacks('onArticleStateUpdate', updateData);
            }
        } catch (error) {
            console.error('[WebSocket] 处理文章状态更新失败:', error);
        }
    }

    // 触发所有注册的回调函数
    triggerCallbacks(callbackName, data) {
        const callbacks = this.callbacks[callbackName];
        if (Array.isArray(callbacks) && callbacks.length > 0) {
            console.log(`[WebSocket] 触发 ${callbackName} 回调，共 ${callbacks.length} 个监听器`);
            callbacks.forEach((callback, index) => {
                try {
                    callback(data);
                } catch (error) {
                    console.error(`[WebSocket] 执行回调 ${callbackName}[${index}] 失败:`, error);
                }
            });
        } else {
            console.warn(`[WebSocket] ${callbackName} 没有注册监听器`);
        }
    }

    // 处理认证响应
    handleAuthResponse(data) {
        if (data.success) {
            this.isConnected = true;
            this.connecting = false;
            console.log('[WebSocket] 认证成功');
        } else {
            this.handleError(new Error(data.message));
        }
    }

    // 处理错误
    handleError(error) {
        console.error('[WebSocket] 连接错误:', error);
        this.isConnected = false;
        this.connecting = false;
    }

    // 处理连接关闭
    handleClose(event) {
        console.log('[WebSocket] 连接关闭:', event.code, event.reason);
        this.isConnected = false;
        this.connecting = false;

        if (!event.wasClean && this.connecting) {
            setTimeout(() => this.init(), 3000); // 3秒后重连
        }
    }

    // 关闭连接
    close() {
        if (this.socket) {
            this.socket.close();
            this.socket = null;
            console.log('[WebSocket] 连接已关闭');
        }
        this.isConnected = false;
        this.connecting = false;
    }

    // 注册回调函数（支持多个监听器）
    on(event, callback) {
        const callbackMap = {
            'notification': 'onNotification',
            'countUpdate': 'onCountUpdate',
            'articleStateUpdate': 'onArticleStateUpdate',
            'dm': 'onDirectMessage',
            'dmCount': 'onDirectMessageCount',
            'dmError': 'onDirectMessageError'
        };
        
        const callbackName = callbackMap[event];
        if (callbackName) {
            // 确保是数组
            if (!Array.isArray(this.callbacks[callbackName])) {
                this.callbacks[callbackName] = [];
            }
            // 避免重复添加同一个回调
            if (!this.callbacks[callbackName].includes(callback)) {
                this.callbacks[callbackName].push(callback);
                console.log(`[WebSocket] 注册事件回调: ${event}，当前监听器数量: ${this.callbacks[callbackName].length}`);
            }
        } else {
            console.error('[WebSocket] 未知事件类型:', event);
        }
    }

    // 移除回调函数
    off(event, callback) {
        const callbackMap = {
            'notification': 'onNotification',
            'countUpdate': 'onCountUpdate',
            'articleStateUpdate': 'onArticleStateUpdate',
            'dm': 'onDirectMessage',
            'dmCount': 'onDirectMessageCount',
            'dmError': 'onDirectMessageError'
        };
        
        const callbackName = callbackMap[event];
        if (callbackName && Array.isArray(this.callbacks[callbackName])) {
            if (callback) {
                // 移除特定的回调
                const index = this.callbacks[callbackName].indexOf(callback);
                if (index > -1) {
                    this.callbacks[callbackName].splice(index, 1);
                    console.log(`[WebSocket] 移除事件回调: ${event}，剩余监听器数量: ${this.callbacks[callbackName].length}`);
                }
            } else {
                // 移除所有回调
                this.callbacks[callbackName] = [];
                console.log(`[WebSocket] 移除所有 ${event} 回调`);
            }
        } else {
            console.error('[WebSocket] 未知事件类型:', event);
        }
    }

    // 发送消息
    send(type, data) {
        if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
            console.error('[WebSocket] 连接未就绪，无法发送消息');
            return false;
        }
        
        const message = { type, ...data };
        console.log('[WebSocket] 发送消息:', message);
        this.socket.send(JSON.stringify(message));
        return true;
    }

    // 发送私信
    sendDirectMessage(messageData) {
        return this.send('dmSend', messageData);
    }

    // 注册事件监听器（兼容性方法）
    onEvent(event, callback) {
        this.on(event, callback);
    }

    // 移除事件监听器（兼容性方法）
    offEvent(event, callback) {
        this.off(event);
    }
}

// 创建并导出单例实例
const wsManager = new WebSocketManager();
export default wsManager;