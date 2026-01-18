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
     * 每天凌晨3点清理7天前的私信消息和空会话
     * 物理删除7天前的消息记录，并删除没有消息的会话
     * 注意：这是物理删除，删除后无法恢复，发送限制会重置
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupOldMessages() {
        try {
            log.info("========== 开始执行私信清理定时任务 ==========");
            int deletedCount = directMessageService.cleanupOldMessages();
            log.info("私信清理定时任务完成，共删除 {} 条记录（消息+会话）", deletedCount);
            log.info("========== 私信清理定时任务结束 ==========");
        } catch (Exception e) {
            log.error("私信清理任务执行失败", e);
        }
    }
}

