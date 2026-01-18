package com.health.schedule;

import com.health.service.ChatHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 聊天历史记录清理定时任务
 * 每天凌晨5点清理7天前的历史记录
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ChatHistoryCleanupTask {
    
    private final ChatHistoryService chatHistoryService;
    
    /**
     * 每天凌晨5点清理7天前的聊天历史记录
     */
    @Scheduled(cron = "0 0 5 * * ?")
    public void cleanupOldChatHistory() {
        try {
            log.info("========== 开始执行聊天历史记录清理定时任务 ==========");
            int deletedCount = chatHistoryService.deleteExpiredHistory();
            log.info("聊天历史记录清理定时任务完成，共删除 {} 条记录", deletedCount);
            log.info("========== 聊天历史记录清理定时任务结束 ==========");
        } catch (Exception e) {
            log.error("聊天历史记录清理任务执行失败", e);
        }
    }
}

