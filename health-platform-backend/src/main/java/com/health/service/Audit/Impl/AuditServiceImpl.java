package com.health.service.Audit.Impl;

import com.baidu.aip.contentcensor.AipContentCensor;
import com.health.entity.ArticleComment;
import com.health.entity.Audit.AuditLog;
import com.health.enums.CommentAuditStatus;
import com.health.repository.Audit.ArticleCommentRepository;
import com.health.repository.Audit.AuditLogRepository;
import com.health.repository.CommentRepository;
import com.health.service.Audit.AuditService;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class AuditServiceImpl implements AuditService {

    @Value("${baidu.audit.app-id}")
    private String baiduAppId;

    @Value("${baidu.audit.api-key}")
    private String baiduApiKey;

    @Value("${baidu.audit.secret-key}")
    private String baiduSecretKey;

    private final CommentRepository commentRepository;
    private final AuditLogRepository auditLogRepository;

    @Autowired
    public AuditServiceImpl(CommentRepository commentRepository, AuditLogRepository auditLogRepository) {
        this.commentRepository = commentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    // 初始化百度云内容审核客户端
    private AipContentCensor getBaiduClient() {
        AipContentCensor client = new AipContentCensor(baiduAppId, baiduApiKey, baiduSecretKey);
        // 设置连接超时和读取超时
        client.setConnectionTimeoutInMillis(2000);
        client.setSocketTimeoutInMillis(60000);
        return client;
    }

    /**
     * AI 自动审核实现
     * 注意：异步方法不使用@Transactional，在内部方法中处理事务
     */
    @Override
    @Async("auditExecutor") // 使用自定义线程池执行异步任务
    public CompletableFuture<AuditLog> autoAuditComment(ArticleComment comment) {
        // 检查评论状态，避免重复审核
        if (!CommentAuditStatus.PENDING.equals(comment.getAuditStatus())) {
            return CompletableFuture.completedFuture(null);
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setCommentId(comment.getId());
        auditLog.setIsAiAudit(true);
        auditLog.setAuditTime(LocalDateTime.now());
        auditLog.setAuditorId(-1L); // AI 审核标记

        try {
            // 带重试的AI审核调用
            JSONObject response = callAiAuditWithRetry(comment.getContent(), 3);
            auditLog.setAuditDetails(response.toString());

            // 解析百度云审核结果
            CommentAuditStatus status = parseAiAuditStatus(response);
            auditLog.setStatus(status);
            auditLog.setReason(parseAiAuditReason(response));

            // 在事务中更新评论状态和保存审核日志
            saveAuditResultInTransaction(comment, status, auditLog.getReason(), auditLog);

        } catch (Exception e) {
            // 根据异常类型进行分类处理
            handleAuditException(comment, auditLog, e);
            // 异常情况下也要保存审核日志
            saveAuditLogInTransaction(auditLog);
        }

        return CompletableFuture.completedFuture(auditLog);
    }

    /**
     * 人工审核实现
     */
    @Override
    @Transactional
    public AuditLog manualAuditComment(Long commentId, CommentAuditStatus status, String reason, Long auditorId) {
        ArticleComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在：" + commentId));

        // 检查是否允许人工审核此状态的评论
        if (!isManualAuditableStatus(comment.getAuditStatus())) {
            throw new RuntimeException("此评论状态不允许人工审核: " + comment.getAuditStatus());
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setCommentId(commentId);
        auditLog.setStatus(status);
        auditLog.setReason(reason);
        auditLog.setAuditTime(LocalDateTime.now());
        auditLog.setAuditorId(auditorId);
        auditLog.setIsAiAudit(false);
        auditLog.setAuditDetails("人工审核操作，状态变更为：" + status.getDescription());

        // 更新评论状态（使用人工审核专用方法）
        updateCommentStatusManual(comment, status, reason, auditorId);

        return auditLogRepository.save(auditLog);
    }

    /**
     * 查询待人工审核的评论
     */
    @Override
    public Page<ArticleComment> getPendingHumanAuditComments(Pageable pageable) {
        List<CommentAuditStatus> statuses = List.of(
                CommentAuditStatus.PENDING_HUMAN,
                CommentAuditStatus.FAILED
        );
        return commentRepository.findByAuditStatusIn(statuses, pageable);
    }

    /**
     * 查询审核日志
     */
    @Override
    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    /**
     * 查询需要人工处理的审核日志
     */
    @Override
    public Page<AuditLog> getPendingManualReviewLogs(Pageable pageable) {
        return auditLogRepository.findPendingManualReviewLogs(pageable);
    }

    /**
     * 获取评论的审核历史
     */
    @Override
    public java.util.List<AuditLog> getCommentAuditHistory(Long commentId) {
        return auditLogRepository.findByCommentIdOrderByAuditTimeDesc(commentId);
    }

    // --------------------- 私有方法 ---------------------

    /**
     * 解析百度云 AI 审核状态
     */
    private CommentAuditStatus parseAiAuditStatus(JSONObject response) {
        if (response.has("error_code") || response.has("error_msg")) {
            return CommentAuditStatus.FAILED;
        }
        int conclusionType = response.optInt("conclusionType", 3);
        return switch (conclusionType) {
            case 1 -> CommentAuditStatus.APPROVED;   // 合规
            case 2 -> CommentAuditStatus.REJECTED;   // 不合规
            default -> CommentAuditStatus.PENDING_HUMAN; // 疑似/不确定
        };
    }

    /**
     * 解析百度云 AI 审核拒绝/提示原因
     */
    private String parseAiAuditReason(JSONObject response) {
        if (response.has("error_msg")) {
            return response.optString("error_msg", "AI 审核异常");
        }
        JSONArray dataArray = response.optJSONArray("data");
        if (dataArray == null || dataArray.isEmpty()) {
            return "无详细原因";
        }
        StringBuilder reason = new StringBuilder();
        dataArray.forEach(item -> {
            JSONObject data = (JSONObject) item;
            reason.append(data.optString("msg", "未知违规内容")).append("（类型：")
                    .append(data.optString("subType", "未知"))
                    .append("）\n");
        });
        return reason.toString();
    }

    /**
     * 更新评论状态（AI审核专用）
     */
    private void updateCommentStatus(ArticleComment comment, CommentAuditStatus status, String reason) {
        comment.setAuditStatus(status);
        comment.setAuditReason(reason);
        comment.setAuditTime(LocalDateTime.now());
        comment.setIsAiAudit(true); // AI审核标记
        comment.setReviewCount((comment.getReviewCount() != null ? comment.getReviewCount() : 0) + 1);

        if (CommentAuditStatus.REJECTED.equals(status)) {
            // 按照您的需求：不通过就删除该评论
            comment.setDeleted(true);
            commentRepository.save(comment);
        } else {
            commentRepository.save(comment);
        }
    }

    /**
     * 更新评论状态（人工审核专用）
     */
    private void updateCommentStatusManual(ArticleComment comment, CommentAuditStatus status, String reason, Long auditorId) {
        comment.setAuditStatus(status);
        comment.setAuditReason(reason);
        comment.setAuditTime(LocalDateTime.now());
        comment.setIsAiAudit(false); // 人工审核标记
        comment.setAuditorId(auditorId); // 设置审核人ID
        comment.setReviewCount((comment.getReviewCount() != null ? comment.getReviewCount() : 0) + 1);

        if (CommentAuditStatus.REJECTED.equals(status)) {
            // 人工审核拒绝也删除评论
            comment.setDeleted(true);
            commentRepository.save(comment);
        } else {
            commentRepository.save(comment);
        }
    }

    /**
     * 检查评论状态是否允许人工审核
     */
    private boolean isManualAuditableStatus(CommentAuditStatus status) {
        return status == CommentAuditStatus.PENDING_HUMAN ||
                status == CommentAuditStatus.FAILED ||
                status == CommentAuditStatus.REJECTED; // 允许重新审核已拒绝的评论
    }

    /**
     * 带重试的AI审核调用
     */
    private JSONObject callAiAuditWithRetry(String content, int maxRetries) throws Exception {
        Exception lastException = null;

        for (int i = 0; i < maxRetries; i++) {
            try {
                AipContentCensor client = getBaiduClient();
                JSONObject response = client.textCensorUserDefined(content);

                // 检查响应是否有效
                if (response != null && !response.has("error_code")) {
                    return response;
                }

                // 如果是API限流，等待后重试
                if (response != null && response.optInt("error_code") == 18) {
                    Thread.sleep(1000 * (i + 1)); // 递增等待时间
                    continue;
                }

                throw new RuntimeException("AI审核API返回错误: " + response);

            } catch (Exception e) {
                lastException = e;
                if (i < maxRetries - 1) {
                    // 网络异常等，等待后重试
                    try {
                        Thread.sleep(500 * (i + 1));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("审核重试被中断", ie);
                    }
                }
            }
        }

        throw new RuntimeException("AI审核重试失败", lastException);
    }

    /**
     * 处理审核异常
     */
    private void handleAuditException(ArticleComment comment, AuditLog auditLog, Exception e) {
        String errorMessage = e.getMessage();

        if (errorMessage.contains("网络") || errorMessage.contains("timeout") || errorMessage.contains("连接")) {
            // 网络相关异常，标记为需要人工审核
            auditLog.setStatus(CommentAuditStatus.PENDING_HUMAN);
            auditLog.setReason("网络异常，需要人工审核：" + errorMessage);
            saveAuditResultInTransaction(comment, CommentAuditStatus.PENDING_HUMAN, auditLog.getReason(), auditLog);
        } else if (errorMessage.contains("限流") || errorMessage.contains("quota")) {
            // API限流异常，标记为失败
            auditLog.setStatus(CommentAuditStatus.FAILED);
            auditLog.setReason("API调用限流：" + errorMessage);
            saveAuditResultInTransaction(comment, CommentAuditStatus.PENDING_HUMAN, auditLog.getReason(), auditLog);
        } else {
            // 其他异常，标记为失败
            auditLog.setStatus(CommentAuditStatus.FAILED);
            auditLog.setReason("AI审核服务异常：" + errorMessage);
            saveAuditResultInTransaction(comment, CommentAuditStatus.PENDING_HUMAN, auditLog.getReason(), auditLog);
        }

        auditLog.setAuditDetails("异常详情：" + e.toString());
    }

    /**
     * 在事务中保存审核结果
     */
    @Transactional
    public void saveAuditResultInTransaction(ArticleComment comment, CommentAuditStatus status, String reason, AuditLog auditLog) {
        updateCommentStatus(comment, status, reason);
        auditLogRepository.save(auditLog);
    }

    /**
     * 在事务中保存审核日志
     */
    @Transactional
    public void saveAuditLogInTransaction(AuditLog auditLog) {
        auditLogRepository.save(auditLog);
    }
}