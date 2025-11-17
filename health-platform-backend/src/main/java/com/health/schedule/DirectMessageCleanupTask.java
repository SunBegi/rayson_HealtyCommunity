package com.health.schedule;

import com.health.service.DirectMessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DirectMessageCleanupTask {
    
    private final DirectMessageService directMessageService;
    
    /**
     * 每天凌晨3点清理7天前的私信
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupOldMessages() {
        try {
            log.info("开始清理7天前的私信...");
            int deletedCount = directMessageService.cleanupOldMessages();
            log.info("私信清理完成，删除了 {} 条过期消息", deletedCount);
        } catch (Exception e) {
            log.error("私信清理任务执行失败", e);
        }
    }
}

