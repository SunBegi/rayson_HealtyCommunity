package com.health.service.Audit.Impl;

import com.baidu.aip.contentcensor.AipContentCensor;
import com.health.common.PageResult;
import com.health.dto.UserDTO;
import com.health.dto.audit.ArticleCommentAuditDTO;
import com.health.dto.audit.ArticleSimpleDTO;
import com.health.dto.audit.AuditStatisticsDTO;
import com.health.entity.ArticleComment;
import com.health.entity.Articles;
import com.health.entity.Audit.AuditLog;
import com.health.enums.CommentAuditStatus;
import com.health.repository.Audit.ArticleCommentRepository;
import com.health.repository.Audit.AuditLogRepository;
import com.health.repository.ArticleRepository;
import com.health.repository.CommentRepository;
import com.health.service.Audit.AuditService;
import com.health.utils.PageUtils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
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
    private final ArticleRepository articleRepository;

    @Autowired
    public AuditServiceImpl(CommentRepository commentRepository, AuditLogRepository auditLogRepository, ArticleRepository articleRepository) {
        this.commentRepository = commentRepository;
        this.auditLogRepository = auditLogRepository;
        this.articleRepository = articleRepository;
    }

    // 初始化百度云内容审核客户端
    public AipContentCensor getBaiduClient() {
        log.info("初始化百度云内容审核客户端 - AppID: {}, API Key: {}", baiduAppId, baiduApiKey);
        AipContentCensor client = new AipContentCensor(baiduAppId, baiduApiKey, baiduSecretKey);
        // 增加连接超时时间
        client.setConnectionTimeoutInMillis(10000); // 改为10秒
        client.setSocketTimeoutInMillis(60000);
        return client;
    }

    /**
     * AI 自动审核实现
     * 注意：异步方法不使用@Transactional，在内部方法中处理事务
     */
    @Override
    @Async("auditExecutor")
    public CompletableFuture<AuditLog> autoAuditComment(ArticleComment comment) {
        log.info("开始AI审核评论: ID={}, 内容长度={}", comment.getId(), comment.getContent().length());

        // 检查评论状态，避免重复审核
        if (!CommentAuditStatus.PENDING.equals(comment.getAuditStatus())) {
            log.warn("评论状态不是PENDING，跳过审核: ID={}, 状态={}", comment.getId(), comment.getAuditStatus());
            return CompletableFuture.completedFuture(null);
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setCommentId(comment.getId());
        auditLog.setIsAiAudit(true);
        auditLog.setAuditTime(LocalDateTime.now());
        auditLog.setAuditorId(-1L);

        try {
            // 带重试的AI审核调用
            JSONObject response = callAiAuditWithRetry(comment.getContent(), 3);
            auditLog.setAuditDetails(response.toString());

            // 解析百度云审核结果
            CommentAuditStatus status = parseAiAuditStatus(response);
            auditLog.setStatus(status);
            auditLog.setReason(parseAiAuditReason(response));

            log.info("AI审核完成: 评论ID={}, 状态={}, 原因={}", comment.getId(), status, auditLog.getReason());

            // 在事务中更新评论状态和保存审核日志
            saveAuditResultInTransaction(comment, status, auditLog.getReason(), auditLog);

        } catch (Exception e) {
            log.error("AI审核失败: 评论ID={}, 错误={}", comment.getId(), e.getMessage(), e);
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
    public AuditLog manualAuditComment(Long commentId, CommentAuditStatus status, String reason, Long adminId) {
        log.info("开始人工审核: 评论ID={}, 目标状态={}, 审核人ID={}", commentId, status, adminId);
        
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
        auditLog.setAuditorId(adminId);
        auditLog.setIsAiAudit(false);
        auditLog.setAuditDetails("人工审核操作，状态变更为：" + status.getDescription());

        // 更新评论状态（使用人工审核专用方法）
        updateCommentStatusManual(comment, status, reason, adminId);

        log.info("人工审核完成: 评论ID={}, 状态={}", commentId, status);
        return auditLogRepository.save(auditLog);
    }

    /**
     * 查询待人工审核的评论
     */
    @Override
    public PageResult<ArticleCommentAuditDTO> getPendingHumanAuditComments(Pageable pageable, String auditStatus) {
        CommentAuditStatus statusEnum = null;
        if (auditStatus != null && !auditStatus.trim().isEmpty()) {
            try {
                statusEnum = CommentAuditStatus.valueOf(auditStatus);
            } catch (IllegalArgumentException e) {
                log.warn("无效的审核状态: {}", auditStatus);
            }
        }

        Page<ArticleComment> page = commentRepository.findPendingCommentsWithFilter(statusEnum, pageable);

        List<ArticleCommentAuditDTO> dtoList = page.getContent().stream()
                .map(this::toAuditDTO)
                .collect(Collectors.toList());

        return PageUtils.toPageResult(
                dtoList,
                page.getTotalElements(),
                pageable.getPageNumber(),
                pageable.getPageSize()
        );
    }

    /**
     * 按审核状态查询评论（通用方法，支持任意状态包括FAILED）
     */
    @Override
    public PageResult<ArticleCommentAuditDTO> getCommentsByAuditStatus(Pageable pageable, String auditStatus) {
        CommentAuditStatus statusEnum = null;
        if (auditStatus != null && !auditStatus.trim().isEmpty()) {
            try {
                statusEnum = CommentAuditStatus.valueOf(auditStatus);
            } catch (IllegalArgumentException e) {
                log.warn("无效的审核状态: {}", auditStatus);
                // 如果状态无效，返回空结果
                return PageUtils.toPageResult(
                        new java.util.ArrayList<>(),
                        0L,
                        pageable.getPageNumber(),
                        pageable.getPageSize()
                );
            }
        }

        // 查询逻辑：
        // 1) 未传 auditStatus => 管理端“全部状态”，返回所有评论（含逻辑删除，便于审计）
        // 2) REJECTED => 包含逻辑删除记录
        // 3) 其他状态 => 按状态查询
        Page<ArticleComment> page;
        if (statusEnum == null) {
            page = commentRepository.findAllCommentsForAudit(pageable);
        } else if (statusEnum == CommentAuditStatus.REJECTED) {
            page = commentRepository.findRejectedIncludeDeleted(pageable);
        } else {
            page = commentRepository.findCommentsByAuditStatus(statusEnum, pageable);
        }

        List<ArticleCommentAuditDTO> dtoList = page.getContent().stream()
                .map(this::toAuditDTO)
                .collect(Collectors.toList());

        return PageUtils.toPageResult(
                dtoList,
                page.getTotalElements(),
                pageable.getPageNumber(),
                pageable.getPageSize()
        );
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
            log.warn("API返回错误: {}", response.toString());
            return CommentAuditStatus.FAILED;
        }
        int conclusionType = response.optInt("conclusionType", 3);
        log.info("API审核结论类型: {}", conclusionType);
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
        // 记录之前的状态，用于判断是否需要恢复计数
        CommentAuditStatus previousStatus = comment.getAuditStatus();
        boolean wasRejected = CommentAuditStatus.REJECTED.equals(previousStatus);
        boolean wasDeleted = Boolean.TRUE.equals(comment.getDeleted());
        
        comment.setAuditStatus(status);
        comment.setAuditReason(reason);
        comment.setAuditTime(LocalDateTime.now());
        comment.setIsAiAudit(true); // AI审核标记
        comment.setReviewCount((comment.getReviewCount() != null ? comment.getReviewCount() : 0) + 1);

        if (CommentAuditStatus.REJECTED.equals(status)) {
            // 按照您的需求：不通过就删除该评论
            comment.setDeleted(true);
            commentRepository.save(comment);
            
            // 如果是根评论，减少文章评论计数（只有在之前没有被拒绝过的情况下才减少）
            if (comment.getParentComment() == null && !wasRejected) {
                Articles article = comment.getArticle();
                article.setCommentCount(Math.max(0, article.getCommentCount() - 1));
                articleRepository.save(article);
                log.info("AI审核拒绝评论，文章{}评论计数减少1，当前计数: {}", article.getId(), article.getCommentCount());
            }
            
            log.info("评论被拒绝并删除: ID={}", comment.getId());
        } else if (CommentAuditStatus.APPROVED.equals(status)) {
            // AI审核通过：如果之前被拒绝过，需要恢复计数和删除标记
            if (wasRejected || wasDeleted) {
                comment.setDeleted(false);
                commentRepository.save(comment);
                
                // 如果是根评论，且之前被拒绝过，需要恢复计数
                if (comment.getParentComment() == null && wasRejected) {
                    Articles article = comment.getArticle();
                    article.setCommentCount(article.getCommentCount() + 1);
                    articleRepository.save(article);
                    log.info("AI审核通过评论（从拒绝状态恢复），文章{}评论计数增加1，当前计数: {}", article.getId(), article.getCommentCount());
                }
            } else {
                commentRepository.save(comment);
            }
            log.info("AI审核通过评论: ID={}, 状态={}", comment.getId(), status);
        } else {
            commentRepository.save(comment);
            log.info("评论状态更新: ID={}, 状态={}", comment.getId(), status);
        }
    }

    /**
     * 更新评论状态（人工审核专用）
     */
    private void updateCommentStatusManual(ArticleComment comment, CommentAuditStatus status, String reason, Long auditorId) {
        // 记录之前的状态，用于判断是否需要恢复计数
        CommentAuditStatus previousStatus = comment.getAuditStatus();
        boolean wasRejected = CommentAuditStatus.REJECTED.equals(previousStatus);
        boolean wasDeleted = Boolean.TRUE.equals(comment.getDeleted());
        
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
            
            // 如果是根评论，减少文章评论计数（只有在之前没有被拒绝过的情况下才减少）
            if (comment.getParentComment() == null && !wasRejected) {
                Articles article = comment.getArticle();
                article.setCommentCount(Math.max(0, article.getCommentCount() - 1));
                articleRepository.save(article);
                log.info("人工审核拒绝评论，文章{}评论计数减少1，当前计数: {}", article.getId(), article.getCommentCount());
            }
            
            log.info("人工审核拒绝并删除评论: ID={}", comment.getId());
        } else if (CommentAuditStatus.APPROVED.equals(status)) {
            // 审核通过：如果之前被拒绝过，需要恢复计数和删除标记
            if (wasRejected || wasDeleted) {
                comment.setDeleted(false);
                commentRepository.save(comment);
                
                // 如果是根评论，且之前被拒绝过，需要恢复计数
                if (comment.getParentComment() == null && wasRejected) {
                    Articles article = comment.getArticle();
                    article.setCommentCount(article.getCommentCount() + 1);
                    articleRepository.save(article);
                    log.info("人工审核通过评论（从拒绝状态恢复），文章{}评论计数增加1，当前计数: {}", article.getId(), article.getCommentCount());
                }
            } else {
                commentRepository.save(comment);
            }
            log.info("人工审核通过评论: ID={}, 状态={}", comment.getId(), status);
        } else {
            commentRepository.save(comment);
            log.info("人工审核更新评论状态: ID={}, 状态={}", comment.getId(), status);
        }
    }

    /**
     * 检查评论状态是否允许人工审核
     */
    private boolean isManualAuditableStatus(CommentAuditStatus status) {
        return status == CommentAuditStatus.PENDING ||
                status == CommentAuditStatus.PENDING_HUMAN ||
                status == CommentAuditStatus.FAILED ||
                status == CommentAuditStatus.REJECTED; // 允许重新审核已拒绝的评论
    }

    /**
     * 带重试的AI审核调用
     */
    private JSONObject callAiAuditWithRetry(String content, int maxRetries) throws Exception {
        log.info("开始调用百度云内容审核API，内容长度: {}", content.length());
        Exception lastException = null;

        for (int i = 0; i < maxRetries; i++) {
            try {
                log.info("第{}次尝试调用API", i + 1);
                AipContentCensor client = getBaiduClient();
                JSONObject response = client.textCensorUserDefined(content);

                log.info("API响应: {}", response.toString());

                // 检查响应是否有效
                if (response != null && !response.has("error_code")) {
                    log.info("API调用成功");
                    return response;
                }

                // 如果是API限流，等待后重试
                if (response != null && response.optInt("error_code") == 18) {
                    log.warn("API限流，等待后重试");
                    Thread.sleep(1000 * (i + 1));
                    continue;
                }

                log.error("API返回错误: {}", response);
                throw new RuntimeException("AI审核API返回错误: " + response);

            } catch (Exception e) {
                log.error("第{}次API调用失败: {}", i + 1, e.getMessage(), e);
                lastException = e;
                if (i < maxRetries - 1) {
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
        log.error("处理审核异常: 评论ID={}, 错误={}", comment.getId(), errorMessage);

        if (errorMessage.contains("网络") || errorMessage.contains("timeout") || errorMessage.contains("连接")) {
            // 网络相关异常，标记为需要人工审核
            auditLog.setStatus(CommentAuditStatus.PENDING_HUMAN);
            auditLog.setReason("网络异常，需要人工审核：" + errorMessage);
            saveAuditResultInTransaction(comment, CommentAuditStatus.PENDING_HUMAN, auditLog.getReason(), auditLog);
        } else if (errorMessage.contains("限流") || errorMessage.contains("quota")) {
            // API限流异常，标记为失败
            auditLog.setStatus(CommentAuditStatus.FAILED);
            auditLog.setReason("API调用限流：" + errorMessage);
            saveAuditResultInTransaction(comment, CommentAuditStatus.FAILED, auditLog.getReason(), auditLog); // 修复这里
        } else {
            // 其他异常，标记为失败
            auditLog.setStatus(CommentAuditStatus.FAILED);
            auditLog.setReason("AI审核服务异常：" + errorMessage);
            saveAuditResultInTransaction(comment, CommentAuditStatus.FAILED, auditLog.getReason(), auditLog); // 修复这里
        }

        auditLog.setAuditDetails("异常详情：" + e.toString());
    }

    /**
     * 获取审核统计数据
     */
    public AuditStatisticsDTO getAuditStatistics() {
        AuditStatisticsDTO statistics = new AuditStatisticsDTO();

        try {
            // 获取当前日期
            LocalDate today = LocalDate.now();
            LocalDateTime startOfDay = today.atStartOfDay();
            LocalDateTime endOfDay = today.atTime(23, 59, 59);

            // 1. AI审核中的数量：按你的新规则，统一交由人工处理，AI处理中固定为0
            statistics.setAiProcessing(0L);

            // 2. 待人工审核数量：合并 PENDING 与 PENDING_HUMAN 两种状态
            long pendingAuto = commentRepository.countByAuditStatus(CommentAuditStatus.PENDING);
            long pendingHuman = commentRepository.countByAuditStatus(CommentAuditStatus.PENDING_HUMAN);
            statistics.setPendingHuman(pendingAuto + pendingHuman);

            // 3/4. 今日通过/拒绝数量：优先按评论updatedAt统计，避免时区/日志缺失导致不准确
            Long approvedToday = commentRepository.countByAuditStatusAndUpdatedAtBetween(
                    CommentAuditStatus.APPROVED, startOfDay, endOfDay);
            Long rejectedToday = commentRepository.countByAuditStatusAndUpdatedAtBetween(
                    CommentAuditStatus.REJECTED, startOfDay, endOfDay);
            statistics.setApprovedToday(approvedToday == null ? 0L : approvedToday);
            statistics.setRejectedToday(rejectedToday == null ? 0L : rejectedToday);

            // 5. 计算总体审核通过率（基于评论的当前状态，而不是审核日志）
            Long totalApproved = commentRepository.countByAuditStatus(CommentAuditStatus.APPROVED);
            Long totalRejected = commentRepository.countByAuditStatus(CommentAuditStatus.REJECTED);
            Long totalPending = commentRepository.countByAuditStatus(CommentAuditStatus.PENDING);
            Long totalPendingHuman = commentRepository.countByAuditStatus(CommentAuditStatus.PENDING_HUMAN);
            Long totalFailed = commentRepository.countByAuditStatus(CommentAuditStatus.FAILED);
            Long totalAudited = totalApproved + totalRejected + totalFailed;

            // 查询所有评论的总数进行对比
            Long totalComments = commentRepository.count();

          /*  log.info("=== 审核状态统计详情 ===");
            log.info("评论总数: {}", totalComments);
            log.info("APPROVED(已通过): {}", totalApproved);
            log.info("REJECTED(已拒绝): {}", totalRejected);
            log.info("PENDING(待审核): {}", totalPending);
            log.info("PENDING_HUMAN(待人工审核): {}", totalPendingHuman);
            log.info("FAILED(审核失败): {}", totalFailed);
            log.info("总审核数(通过+拒绝): {}", totalAudited);
            log.info("状态分布验证: {} + {} + {} + {} + {} = {}",
                    totalApproved, totalRejected, totalPending, totalPendingHuman, totalFailed,
                    totalApproved + totalRejected + totalPending + totalPendingHuman + totalFailed);*/

            // 设置总体统计数据
            statistics.setTotalApproved(totalApproved);
            statistics.setTotalRejected(totalRejected);
            statistics.setTotalFailed(totalFailed);
            statistics.setTotalAudited(totalAudited);

            // 计算总体审核通过率
            if (totalAudited > 0) {
                double overallApprovalRate = (double) totalApproved / totalAudited * 100;
                statistics.setApprovalRate(Math.round(overallApprovalRate * 100.0) / 100.0);
                log.info("计算通过率(总体): {} / {} * 100 = {}%", totalApproved, totalAudited, statistics.getApprovalRate());
            } else {
                // 如果没有审核记录，默认通过率为100%（因为大部分都能通过）
                statistics.setApprovalRate(100.0);
                log.info("没有审核记录，设置默认通过率: 100%");
            }

            // 6. 计算今日审核数据
            statistics.calculateTotalAudited();

            log.info("审核统计数据: 总通过={}, 总拒绝={}, 总体通过率={}%",
                    totalApproved, totalRejected, statistics.getApprovalRate());

        } catch (Exception e) {
            log.error("获取审核统计失败", e);
            // 返回默认值，审核通过率默认为100%
            statistics.setApprovalRate(100.0);
        }

        return statistics;
    }

    /**
     * 在事务中保存审核结果
     */
    @Transactional
    public void saveAuditResultInTransaction(ArticleComment comment, CommentAuditStatus status, String reason, AuditLog auditLog) {
        updateCommentStatus(comment, status, reason);
        auditLogRepository.save(auditLog);
        log.info("审核结果已保存: 评论ID={}, 状态={}", comment.getId(), status);
    }

    /**
     * 在事务中保存审核日志
     */
    @Transactional
    public void saveAuditLogInTransaction(AuditLog auditLog) {
        auditLogRepository.save(auditLog);
        log.info("审核日志已保存: 评论ID={}, 状态={}", auditLog.getCommentId(), auditLog.getStatus());
    }

    /**
     * DTO转换
     * @param comment
     * @return
     */
    public ArticleCommentAuditDTO toAuditDTO(ArticleComment comment) {
        if (comment == null) return null;
        ArticleCommentAuditDTO dto = new ArticleCommentAuditDTO();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());
        dto.setUser(new UserDTO(
                comment.getUser().getId(),
                comment.getUser().getNickname(),
                comment.getUser().getAvatar(),
                comment.getUser().getPhone(),
                comment.getUser().getFollowingCount(),
                comment.getUser().getFollowerCount(),
                comment.getUser().getCreatedAt()
        ));
        dto.setArticle(new ArticleSimpleDTO(
                comment.getArticle().getId(),
                comment.getArticle().getTitle()
        ));
        dto.setLocation(comment.getLocation());
        dto.setUrl(comment.getUrl());
        dto.setCommentLikeCount(comment.getCommentLikeCount());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setAuditStatus(comment.getAuditStatus() != null ? comment.getAuditStatus().name() : null);
        dto.setAuditReason(comment.getAuditReason());
        dto.setAuditTime(comment.getAuditTime());
        dto.setIsAiAudit(comment.getIsAiAudit());
        
        // 映射图片字段，确保即使为null也设置
        String images = comment.getImages();
        dto.setImages(images); // 映射图片字段
        
        // 调试日志：记录评论内容和图片信息
        log.debug("转换评论DTO - ID: {}, Content长度: {}, Images: {}", 
                comment.getId(), 
                comment.getContent() != null ? comment.getContent().length() : 0,
                images != null ? images : "null");
        
        return dto;
    }
}