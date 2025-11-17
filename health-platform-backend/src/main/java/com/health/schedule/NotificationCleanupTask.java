package com.health.schedule;

import com.health.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationCleanupTask {
    
    private final NotificationRepository notificationRepository;
    
    /**
     * 每天凌晨4点清理7天前的通知
     */
    @Scheduled(cron = "0 0 4 * * ?")
    @Transactional
    public void cleanupOldNotifications() {
        try {
            log.info("开始清理7天前的通知...");
            LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
            
            // 删除7天前的通知
            int deletedCount = notificationRepository.deleteByCreatedAtBefore(sevenDaysAgo);
            
            log.info("通知清理完成，删除了 {} 条过期通知", deletedCount);
        } catch (Exception e) {
            log.error("通知清理任务执行失败", e);
        }
    }
}

