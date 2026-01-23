package com.health.service;

import com.health.common.PageResult;
import com.health.common.Result;
import com.health.config.JwtAuthenticationFilter;
import com.health.dto.*;
import com.health.enums.CommentAuditStatus;
import com.health.enums.EventType;
import com.health.enums.RedisKeys;
import com.health.event.impl.ArticleCommentEvent;
import com.health.message.*;
import com.health.service.Audit.AuditService;
import com.health.utils.PageUtils;
import com.health.utils.XssUtils;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import com.health.config.RabbitMQConfig;
import com.health.entity.*;
import com.health.exception.BusinessException;
import com.health.repository.*;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @Author: 黄日盛
 * @ClassName: ArticleService
 * @Description: 文章业务层
 * @Date: 2025-03-24 16:24
 * @Version: 1.0
 */
@Service
@RequiredArgsConstructor
public class ArticleService {
    private static final String DEFAULT_COVER_IMAGE = "/files/article_2.png";
    @Autowired
    private ArticleRepository articleRepository;
    @Autowired
    private CollectionRepository collectionRepository;
    @Autowired
    private LikeRepository likeRepository;
    @Autowired
    private FollowRepository followRepository;
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    private TagRepository tagRepository;
    @Autowired
    private RabbitTemplate rabbitTemplate;
    @Autowired
    private UserRepository userRepository; // 等同authorRepository
    @Autowired
    private  RedisTemplate redisTemplate;

    @Autowired
    private AuditService auditService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class); // 手动声明

    /**
     * 文章点赞/取消点赞
     *
     * @param articleId 文章ID
     * @param userId    当前用户ID
     */
    public Result<Object> toggleLikeArticle(Long articleId, Long userId) {
        // 1. 验证资源存在性
        if (!articleRepository.existsById(articleId)) {
            return Result.notFound().message("文章不存在");
        }
        // 2. 检查当前点赞状态
        boolean currentLikeStatus = likeRepository.existsByArticleIdAndUserId(articleId, userId);
        // 修正：当前状态为true时，说明已经点赞，此时应该发送UNLIKE事件
        // 当前状态为false时，说明未点赞，此时应该发送LIKE事件
        EventType eventType = currentLikeStatus ? EventType.UNLIKE : EventType.LIKE;
        // 乐观更新Redis计数（预操作）
        updateRedisCount(RedisKeys.ARTICLE_LIKE_COUNT, articleId, eventType == EventType.LIKE);
        String operationId = UUID.randomUUID().toString(); // 生成唯一操作切换状态

        // 3. 发送消息到MQ
        try {
            System.out.println("成功发送消息"); // 打印序列化后的消息内容
            ArticleLikeMessage message = new ArticleLikeMessage(
                    articleId, userId, currentLikeStatus, operationId, eventType);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ARTICLE_EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_LIKE,
                    message,
                    msg -> {
                        msg.getMessageProperties().setMessageId(message.getOperationId());
                        msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                        return msg;
                    }
            );

            return Result.success("操作成功");
        } catch (Exception e) {
            log.error("发送点赞消息失败", e);
            rollbackRedisCount(RedisKeys.ARTICLE_LIKE_COUNT, articleId, eventType == EventType.LIKE);
            return Result.serverError("点赞服务暂时不可用");
        }
    }

    /**
     * Redis 计数更新方法
     */
    private void updateRedisCount(RedisKeys keyEnum, Long resourceId, boolean isAdd){
        String key = String.format(keyEnum.getKeyPattern(), resourceId);
        redisTemplate.opsForValue().increment(key, isAdd ? 1 : -1);
    }
    // 统一回滚方法
    private void rollbackRedisCount(RedisKeys keyEnum, Long resourceId, boolean wasAdd) {
        updateRedisCount(keyEnum, resourceId, !wasAdd); // 回滚操作
    }


     /**
     * 清理Redis缓存
     */
    public void clearRedisCache(Long articleId) {
        String commentCountKey = String.format(RedisKeys.ARTICLE_COMMENT_COUNT.getKeyPattern(), articleId);
        String likeCountKey = String.format(RedisKeys.ARTICLE_LIKE_COUNT.getKeyPattern(), articleId);
        String collectCountKey = String.format(RedisKeys.ARTICLE_COLLECT_COUNT.getKeyPattern(), articleId);
        redisTemplate.delete(likeCountKey);
        redisTemplate.delete(collectCountKey);
        redisTemplate.delete(commentCountKey);
        log.info("已清理文章{}的Redis缓存", articleId);
    }
    
    /**
     * 同步文章评论计数（从数据库重新计算）
     */
    @Transactional
    public void syncArticleCommentCount(Long articleId) {
        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        
        // 从数据库重新计算评论数量
        int actualCommentCount = commentRepository.countByArticleId(articleId);
        
        // 更新文章表的评论计数
        article.setCommentCount(actualCommentCount);
        articleRepository.save(article);
        
        log.info("已同步文章{}的评论计数: {}", articleId, actualCommentCount);
    }
    
    /**
     * 删除评论并更新文章计数
     */
    @Transactional
    public void deleteCommentAndUpdateCount(Long commentId) {
        ArticleComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        
        Long articleId = comment.getArticle().getId();
        Articles article = comment.getArticle();
        
        // 删除评论
        commentRepository.delete(comment);
        
        // 如果是根评论，减少文章评论计数
        if (comment.getParentComment() == null) {
            article.setCommentCount(Math.max(0, article.getCommentCount() - 1));
            articleRepository.save(article);
            log.info("文章{}评论计数减少1，当前计数: {}", articleId, article.getCommentCount());
        }
        
        // 清理Redis缓存
        clearRedisCache(articleId);
    }

    /**
     * 用户删除自己的评论并更新文章计数（需要验证用户身份）
     * @param commentId 评论ID
     * @param userId 当前用户ID
     * @throws RuntimeException 如果评论不存在或不属于该用户
     */
    @Transactional
    public void deleteUserComment(Long commentId, Long userId) {
        ArticleComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("评论不存在"));
        
        // 验证评论是否属于当前用户
        if (comment.getUser() == null || !comment.getUser().getId().equals(userId)) {
            throw new RuntimeException("无权删除此评论，只能删除自己的评论");
        }
        
        Long articleId = comment.getArticle().getId();
        Articles article = comment.getArticle();
        
        // 删除评论
        commentRepository.delete(comment);
        
        // 如果是根评论，减少文章评论计数
        if (comment.getParentComment() == null) {
            article.setCommentCount(Math.max(0, article.getCommentCount() - 1));
            articleRepository.save(article);
            log.info("用户{}删除评论{}，文章{}评论计数减少1，当前计数: {}", userId, commentId, articleId, article.getCommentCount());
        }
        
        // 清理Redis缓存
        clearRedisCache(articleId);
    }
    
    /**
     * 批量同步所有文章的评论计数
     */
    @Transactional
    public void syncAllArticleCommentCounts() {
        List<Articles> articles = articleRepository.findAll();
        int updatedCount = 0;
        
        for (Articles article : articles) {
            try {
                int actualCommentCount = commentRepository.countByArticleId(article.getId());
                if (article.getCommentCount() != actualCommentCount) {
                    article.setCommentCount(actualCommentCount);
                    articleRepository.save(article);
                    updatedCount++;
                    log.info("同步文章{}评论计数: {} -> {}", article.getId(), article.getCommentCount(), actualCommentCount);
                }
            } catch (Exception e) {
                log.error("同步文章{}评论计数失败: {}", article.getId(), e.getMessage());
            }
        }
        
        log.info("批量同步完成，更新了{}篇文章的评论计数", updatedCount);
    }
    
    /**
     * 定期同步Redis和数据库数据（定时任务）
     */
    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点执行
    public void scheduledSyncData() {
        log.info("开始执行定期数据同步任务");
        try {
            // 同步所有文章的评论计数
            syncAllArticleCommentCounts();
            
            // 清理过期的Redis缓存
            cleanupExpiredRedisCache();
            
            log.info("定期数据同步任务执行完成");
        } catch (Exception e) {
            log.error("定期数据同步任务执行失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 清理过期的Redis缓存
     */
    private void cleanupExpiredRedisCache() {
        try {
            // 清理过期的操作记录
            String pattern = String.format(RedisKeys.PROCESSED_OPERATIONS.getKeyPattern(), "*");
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.info("清理了{}个过期的操作记录", keys.size());
            }
        } catch (Exception e) {
            log.error("清理Redis缓存失败: {}", e.getMessage());
        }
    }

    /**
     * 文章评论（支持回复）
     * @param articleId 文章ID
     * @param userId 当前用户ID
     * @param content 评论内容
     * @param parentId 父评论ID（可为null，表示直接评论文章）
     */
    public Result<Object> commentArticle(Long articleId, Long userId, String content, Long parentId, String location) {

        // 1. 验证资源存在性
        if (!articleRepository.existsById(articleId)) {
            return Result.notFound().message("文章不存在");
        }
        updateRedisCount(RedisKeys.ARTICLE_COMMENT_COUNT, articleId,true);
        String operationId = UUID.randomUUID().toString(); // 生成唯一操作切换状态
        try {
            ArticleCommentMessage commentMessage = new ArticleCommentMessage(articleId, userId, content, parentId, operationId, location);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ARTICLE_EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_COMMENT,
                    commentMessage,
                    msg -> {
                        msg.getMessageProperties().setMessageId(commentMessage.getOperationId());
                        msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                        return msg;
                    }
            );

            return Result.success("操作成功");
        } catch (Exception e) {
            log.error("发送点赞消息失败", e);
            rollbackRedisCount(RedisKeys.ARTICLE_COMMENT_COUNT, articleId, true);
            return Result.serverError("点赞服务暂时不可用");
        }
    }

    /**
     * 关注/取消关注作者
     * @param followerId 当前用户ID
     * @param followingId 被关注用户ID
     */
    public void toggleFollowUser(Long followerId, Long followingId) {
        boolean isFollowing = followRepository.existsByFollowerIdAndFollowingId(followerId, followingId);

        UserFollowMessage followMessage = new UserFollowMessage(followerId, followingId, !isFollowing);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ARTICLE_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_FOLLOW,
                followMessage
        );
        /*eventPublisher.publishEvent(new ArticleFollowMessage(followingId, followingId, isFollowing));*/
    }

    /**
     * 收藏/取消收藏文章
     * @param articleId 文章ID
     * @param userId 当前用户ID
     */
    public Result<Object> toggleCollectArticle(Long articleId, Long userId) {
        // 1. 验证资源存在性
        if (!articleRepository.existsById(articleId)) {
            return Result.notFound().message("文章不存在");
        }
        // 2. 检查当前收藏状态
        boolean isCollected = collectionRepository.existsByUserIdAndArticleId(userId, articleId);

        EventType eventType = isCollected ? EventType.UNCOLLECT : EventType.COLLECT;
        // 乐观更新Redis计数（预操作）
        updateRedisCount(RedisKeys.ARTICLE_COLLECT_COUNT, articleId, eventType == EventType.COLLECT);

        String operationId = UUID.randomUUID().toString(); // 生成唯一操作切换状态

        try {
            ArticleCollectionMessage collectionMessage = new ArticleCollectionMessage(
                    articleId, userId, isCollected, operationId, eventType);

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.ARTICLE_EXCHANGE,
                    RabbitMQConfig.ROUTING_KEY_COLLECTION,
                    collectionMessage,
                    msg -> {
                        msg.getMessageProperties().setMessageId(collectionMessage.getOperationId());
                        msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                        return msg;
                    }
            );
            return Result.success("操作成功");
        } catch (Exception e) {
            log.error("发送收藏消息失败", e);
            rollbackRedisCount(RedisKeys.ARTICLE_COLLECT_COUNT, articleId, eventType == EventType.COLLECT);
            return Result.serverError("收藏服务暂时不可用");
        }
    }




    /**
     * 获取所有文章排序
     * @param page
     * @param size
     * @param sort
     * @param authorId
     * @param currentUsername
     * @return
     */
    public Page<ArticleDTO> getFilteredArticles(
            int page, int size, String sort,
            Long authorId, String currentUsername) {

        Pageable pageable = PageRequest.of(page - 1, size, parseSort(sort));
        Page<Articles> articlesPage = articleRepository.findArticlesFull( authorId, pageable);

        return articlesPage.map(article -> {
            ArticleDTO dto = convertToDTO(article, article.getId(),article.getAuthor().getId());

            // 当用户未登录时，互动状态全部设为false
            if (currentUsername == null) {
                dto.setIsLiked(false);
                dto.setIsFollowed(false);
                dto.setIsCollected(false);
            } else {
                // 已登录用户，查询实际互动状态
                User currentUser = userRepository.findByPhone(currentUsername)
                        .orElseThrow(() -> new RuntimeException("User not found"));
                dto.setIsLiked(likeRepository.existsByArticleAndUser(article, currentUser));
                log.info("获取到的点赞状态："+likeRepository.existsByArticleAndUser(article, currentUser));
                System.out.println("获取到的点赞状态："+likeRepository.existsByArticleAndUser(article, currentUser));
                log.info("获取到的点赞状态："+likeRepository.existsByArticleAndUser(article, currentUser));
                dto.setIsFollowed(followRepository.existsByFollowerAndFollowing(currentUser, article.getAuthor()));
                dto.setIsCollected(collectionRepository.existsByArticleAndUser(article, currentUser));
            }

            return dto;
        });
    }

    public PageResult<ArticleDTO> getAdminFilteredArticles(
            int pageNum, int pageSize,
            String sortField,
            String sortDirection,
            String period) {

        Sort sort = Sort.by(sortDirection.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortField);
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, sort);

        Page<Articles> articlesPage;

        if (period != null && !period.equals("all")) {
            // 根据时间筛选
            LocalDateTime endTime = LocalDateTime.now();
            LocalDateTime startTime;

            switch (period) {
                case "week":
                    startTime = endTime.minusWeeks(1);
                    break;
                case "month":
                    startTime = endTime.minusMonths(1);
                    break;
                default:
                    startTime = null;
            }

            if (startTime != null) {
                articlesPage = articleRepository.findAdminArticlesFullByDateRange(startTime, endTime, pageable);
            } else {
                articlesPage = articleRepository.findAdminArticlesFull(pageable);
            }
        } else {
            articlesPage = articleRepository.findAdminArticlesFull(pageable);
        }

        return PageUtils.toPageResult(articlesPage.map(article -> {
            return convertToDTO(article, article.getId(), article.getAuthor().getId());
        }), pageNum);
    }

    private Sort parseSort(String sort) {
        switch (sort.toLowerCase()) {
            case "newest":
                return Sort.by("createdAt").descending();
            case "hottest":
                // 使用 viewCount 字段（对应数据库列名 view_count）
                return Sort.by("viewCount").descending();
            case "most_liked":
                return Sort.by("likeCount").descending();
            default:
                return Sort.unsorted();
        }
    }


   /* *//**
     * 处理默认的封面图
     * @param article
     *//*
    private void setDefaultCoverImage(Articles article) {
        Optional<String> firstImage = article.getMedia().stream()
                .filter(m -> m.getType() == ArticleMedia.MediaType.IMAGE)
                .map(ArticleMedia::getUrl)
                .findFirst();

        article.setCoverImage(firstImage.orElse("/default-cover.jpg"));
    }*/

    /**
     * 删除文章，通过用户id和文章id，删除成功返回true 失败返回false
     * 删除前会先删除所有关联的评论、点赞、收藏等数据
     * @param authorId
     * @param articleId
     * @return
     */
    @Transactional
    public boolean  deleteByAuthorAndArticle(Long authorId, Long articleId) {
        return articleRepository.findByAuthorIdAndId(authorId, articleId)
                .map(article -> {
                    try {
                        // 1. 先删除所有关联的评论（包括子评论）
                        // 使用 JPA 查询所有评论（包括已删除的，因为我们要物理删除）
                        List<ArticleComment> allComments = commentRepository.findAll().stream()
                                .filter(comment -> comment.getArticle() != null && comment.getArticle().getId().equals(articleId))
                                .collect(Collectors.toList());
                        
                        if (allComments != null && !allComments.isEmpty()) {
                            // 先删除所有子评论（回复）
                            for (ArticleComment comment : allComments) {
                                if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
                                    commentRepository.deleteAll(comment.getReplies());
                                }
                            }
                            // 再删除主评论
                            commentRepository.deleteAll(allComments);
                            log.info("已删除 {} 条评论", allComments.size());
                        }
                        
                        // 2. 删除所有关联的点赞（通过 article 对象删除）
                        List<ArticleLike> likes = likeRepository.findAll().stream()
                                .filter(like -> like.getArticle() != null && like.getArticle().getId().equals(articleId))
                                .collect(Collectors.toList());
                        if (likes != null && !likes.isEmpty()) {
                            likeRepository.deleteAll(likes);
                            log.info("已删除 {} 条点赞记录", likes.size());
                        }
                        
                        // 3. 删除所有关联的收藏（通过 article 对象删除）
                        List<ArticleCollection> collections = collectionRepository.findAll().stream()
                                .filter(collection -> collection.getArticle() != null && collection.getArticle().getId().equals(articleId))
                                .collect(Collectors.toList());
                        if (collections != null && !collections.isEmpty()) {
                            collectionRepository.deleteAll(collections);
                            log.info("已删除 {} 条收藏记录", collections.size());
                        }
                        
                        // 4. 删除文章标签关联（ManyToMany 关系，JPA 会自动处理，但为了安全还是手动删除）
                        article.getTags().clear();
                        articleRepository.save(article);
                        
                        // 5. 最后删除文章本身
                        articleRepository.delete(article);
                        log.info("成功删除文章，文章ID: {}, 作者ID: {}", articleId, authorId);
                        return true;
                    } catch (Exception e) {
                        log.error("删除文章失败，文章ID: {}, 作者ID: {}, 错误: {}", articleId, authorId, e.getMessage(), e);
                        throw new RuntimeException("删除文章失败: " + e.getMessage());
                    }
                })
                .orElse(false);
    }



    /**
     * 创建文章
     * @param articleDTO 前端传来的创建DTO
     * @param phone 当前用户电话号码（唯一标识）
     * @return ArticleDTO
     */
    @Transactional
    public ArticleDTO createArticle(ArticleCreateDTO articleDTO, String phone) {
        System.out.println(phone);
        // 1. 查找作者
        User author = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 2. XSS攻击检测
        XssUtils.checkXss(articleDTO.getTitle(), "文章标题");
        if (articleDTO.getContent() != null) {
            XssUtils.checkXss(articleDTO.getContent(), "文章内容");
        }
        
        // 3. 审核标题和内容
        String auditResult = auditArticleContent(articleDTO.getTitle(), articleDTO.getContent());
        if (auditResult != null) {
            throw new BusinessException(auditResult);
        }

        // 3. 构建 Articles 实体
        Articles article = new Articles();
        article.setTitle(articleDTO.getTitle());
        article.setContent(articleDTO.getContent() != null ? articleDTO.getContent() : ""); // 处理 content 为空的情况
        article.setCoverImage(articleDTO.getCoverImage());
        article.setAuthor(author);
        article.setCreatedAt(LocalDateTime.now());
        article.setUpdatedAt(LocalDateTime.now());

        // 3. 处理媒体
        if (articleDTO.getMedia() != null) {
            List<ArticleMedia> mediaList = articleDTO.getMedia().stream()
                    .map(this::convertToArticleMedia)
                    .collect(Collectors.toList());
            article.setMedia(mediaList);
            // 级联设置
            for (ArticleMedia media : mediaList) {
                media.setArticle(article);
            }
        }

        // 4. 处理标签
        if (articleDTO.getTags() != null) {
            // 这里假设你有TagRepository和Tag实体
            List<Tags> tags = articleDTO.getTags().stream()
                    .map(tagName -> tagRepository.findByName(tagName)
                            .orElseGet(() -> {
                                Tags tag = new Tags();
                                tag.setName(tagName);
                                return tagRepository.save(tag);
                            }))
                    .collect(Collectors.toList());
            article.setTags(new HashSet<>(tags));
        }

        // 5. 保存
        Articles saved = articleRepository.save(article);

        // 发送文章发布消息到RabbitMQ
        ArticlePublishMessage publishMessage = new ArticlePublishMessage(
                saved.getId(),
                author.getId()
        );
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ARTICLE_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_PUBLISH,
                publishMessage
        );
        // 6. 转换为DTO返回
        return convertToDTO(saved,article.getId(),article.getAuthor().getId());
    }

    /**
     * 根据文章ID获取文章详情
     * @param id 文章ID
     * @param nickname 当前用户昵称
     * @return ArticleDTO
     */
    public ArticleDTO getArticleById(Long id, String nickname) {
        Articles article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        
        // 增加阅读量（用户查看文章详情时）
        article.setViewCount(article.getViewCount() + 1);
        articleRepository.save(article);
        
        ArticleDTO dto = convertToDTO(article,article.getId(),article.getAuthor().getId());

        // 设置当前用户的互动状态
        if (nickname != null) {
            // 修复：控制层传入的是登录用户名（手机号），因此应按 phone 查询
            User currentUser = userRepository.findByPhone(nickname)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            dto.setIsLiked(likeRepository.existsByArticleAndUser(article, currentUser));
            dto.setIsFollowed(followRepository.existsByFollowerAndFollowing(currentUser, article.getAuthor()));
            dto.setIsCollected(collectionRepository.existsByArticleAndUser(article, currentUser));
        }
        return dto;
    }

    /**
     * 根据作者id查找
     * @param authorId
     * @return
     */
    public List<Articles> findByAuthorId(Long authorId) {
        // 1. 验证作者是否存在
        if (!userRepository.existsById(authorId)) {
            throw new BusinessException("作者ID不存在: " + authorId);
        }
        return articleRepository.findByAuthorId(authorId);
    }

    /**
     * 分页获取指定作者的文章
     * @param authorId 作者ID
     * @param page 页码
     * @param size 每页大小
     * @param sortField 排序字段
     * @param sortDirection 排序方向
     * @return 分页结果
     */
    public PageResult<ArticleDTO> getArticlesByAuthorId(Long authorId, int page, int size, String sortField, String sortDirection) {
        // 验证作者是否存在
        if (!userRepository.existsById(authorId)) {
            throw new BusinessException("作者ID不存在: " + authorId);
        }

        // 构建排序
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDirection)
            ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, sortField);

        Pageable pageable = PageRequest.of(page - 1, size, sort);
        Page<Articles> articlePage = articleRepository.findByAuthorId(authorId, pageable);

        // 转换为DTO
        List<ArticleDTO> articleDTOs = articlePage.getContent().stream()
            .map(article -> convertToDTO(article, article.getId(), article.getAuthor().getId()))
            .collect(Collectors.toList());

        return PageUtils.toPageResult(articleDTOs, articlePage.getTotalElements(), page, size);
    }
    /**
     * 新增，仅返回实体
     * @param id 文章ID
     * @return Articles
     */
    @Transactional
    public Articles getArticleEntityById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
    }


    /**
     * 添加点赞
     */
    @Transactional
    public void addLike(Long articleId, Long userId) {
        log.info("处理点赞请求：articleId={}, userId={}", articleId, userId);
        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        boolean exists = likeRepository.existsByArticleIdAndUserId(articleId, userId);
        if (exists) {
            log.info("用户 {} 已点赞文章 {}，跳过插入", userId, articleId);
            return;
        }
        // 创建点赞记录
        ArticleLike like = new ArticleLike();
        like.setArticle(article);
        like.setUser(user);
        like.setCreatedAt(LocalDateTime.now());
        likeRepository.save(like);
        // 更新文章点赞数
        article.setLikeCount(article.getLikeCount() + 1);
        articleRepository.save(article);
        log.info("成功插入点赞记录：{}", like);
    }

    /**
     * 取消点赞
     */
    @Transactional
    public void removeLike(Long articleId, Long userId) {

        try {
            log.info("开始执行取消点赞，articleId: {}, userId: {}", articleId, userId);

            // 检查文章是否存在
            Articles article = articleRepository.findById(articleId)
                    .orElseThrow(() -> {
                        log.error("文章不存在，articleId: {}", articleId);
                        return new RuntimeException("文章不存在");
                    });

            // 检查用户是否存在
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> {
                        log.error("用户不存在，userId: {}", userId);
                        return new RuntimeException("用户不存在");
                    });

            // 检查是否存在点赞记录（避免删除不存在的记录）
            boolean exists = likeRepository.existsByArticleAndUser(article, user);
            if (!exists) {
                log.warn("点赞记录不存在，无需删除，articleId: {}, userId: {}", articleId, userId);
                return;
            }

            // 删除点赞记录
            likeRepository.deleteByArticleAndUser(article, user);
            log.info("成功删除点赞记录，articleId: {}, userId: {}", articleId, userId);

            // 更新文章点赞数
            article.setLikeCount(article.getLikeCount() - 1);
            articleRepository.save(article);
            log.info("成功更新文章点赞数，新点赞数: {}", article.getLikeCount());

        } catch (Exception e) {
            log.error("取消点赞失败，articleId: {}, userId: {}, 原因: {}", articleId, userId, e.getMessage(), e);
            throw new RuntimeException("取消点赞失败", e);
        }/*finally {
            redisTemplate.delete(lockKey);
        }*/
    }

    /**
     * 保存评论
     */
    @Transactional
    public ArticleComment saveComment(Long articleId, Long userId, String content, Long parentId, String location) {
        return saveCommentWithImages(articleId, userId, content, parentId, location, null);
    }
    
    /**
     * 保存评论（带图片）
     */
    @Transactional
    public ArticleComment saveCommentWithImages(Long articleId, Long userId, String content, Long parentId, String location, List<String> imageUrls) {
        // 查找文章和用户
        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // XSS攻击检测
        if (content != null && !content.trim().isEmpty()) {
            XssUtils.checkXss(content, "评论内容");
        }

        // 创建评论
        ArticleComment comment = new ArticleComment();
        comment.setArticle(article);
        comment.setUser(user);
        comment.setContent(content);
        comment.setLocation(location); // 保存位置信息（永久存储）
        
        // 保存图片URL（JSON格式）
        if (imageUrls != null && !imageUrls.isEmpty()) {
            try {
                com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                String imagesJson = objectMapper.writeValueAsString(imageUrls);
                comment.setImages(imagesJson);
            } catch (Exception e) {
                log.error("保存评论图片URL失败", e);
            }
        }
        
        comment.setCreatedAt(LocalDateTime.now());
        comment.setAuditStatus(CommentAuditStatus.PENDING); // 设置初始审核状态

        // 处理父评论关联
        if (parentId != null && parentId > 0) {
            ArticleComment parentComment = commentRepository.findById(parentId)
                    .orElseThrow(() -> new RuntimeException("父评论不存在"));
            comment.setParentComment(parentComment);
            parentComment.getReplies().add(comment);
        }

        // 保存评论（状态为"待审核"）
        comment = commentRepository.save(comment);

        // 更新文章评论计数（只统计根评论，不统计回复）
        if (parentId == null || parentId == 0) {
            article.setCommentCount(article.getCommentCount() + 1);
            articleRepository.save(article);
            log.info("文章{}评论计数增加1，当前计数: {}", articleId, article.getCommentCount());
        }

        // 发布评论事件（触发通知）
        try {
            ArticleCommentEvent commentEvent = new ArticleCommentEvent(articleId, userId, content, parentId);
            eventPublisher.publishEvent(commentEvent);
            log.info("评论事件已发布: articleId={}, userId={}, parentId={}", articleId, userId, parentId);
        } catch (Exception e) {
            log.error("发布评论事件失败", e);
        }

        // 异步审核评论
        auditService.autoAuditComment(comment);
        return comment;
    }
    
    /**
     * 评论文章（带图片，同步处理）
     */
    public Result<Object> commentArticleWithImages(Long articleId, Long userId, String content, Long parentId, String location, List<String> imageUrls) {
        // 1. 验证资源存在性
        if (!articleRepository.existsById(articleId)) {
            return Result.notFound().message("文章不存在");
        }
        
        try {
            // 同步保存评论（包含图片）
            saveCommentWithImages(articleId, userId, content, parentId, location, imageUrls);
            
            // 更新Redis计数
            updateRedisCount(RedisKeys.ARTICLE_COMMENT_COUNT, articleId, true);
            
            return Result.success("操作成功");
        } catch (Exception e) {
            log.error("评论文章失败", e);
            return Result.serverError("评论服务暂时不可用: " + e.getMessage());
        }
    }

    /**
     * 添加关注
     */
    @Transactional
    public void addFollow(Long followerId, Long followingId) {
        User follower = userRepository.findById(followerId)
                .orElseThrow(() -> new RuntimeException("关注者不存在"));
        User following = userRepository.findById(followingId)
                .orElseThrow(() -> new RuntimeException("被关注者不存在"));

        // 检查是否已经关注
        if (followRepository.existsByFollowerAndFollowing(follower, following)) {
            throw new RuntimeException("已经关注过了");
        }

        // 创建关注记录
        Follow follow = new Follow();
        follow.setFollower(follower);
        follow.setFollowing(following);
        follow.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        followRepository.save(follow);

        // **新增：更新关注者的关注数**
        follower.setFollowingCount(follower.getFollowingCount() + 1); // 关注者关注数+1
        userRepository.save(follower); // 保存关注者更新

        // 更新被关注者的粉丝数（原有逻辑）
        following.setFollowerCount(following.getFollowerCount() + 1);

        userRepository.save(following);
    }

    /**
     * 取消关注
     */
    @Transactional
    public void removeFollow(Long followerId, Long followingId) {
        User follower = userRepository.findById(followerId)
                .orElseThrow(() -> new RuntimeException("关注者不存在"));
        User following = userRepository.findById(followingId)
                .orElseThrow(() -> new RuntimeException("被关注者不存在"));


        if (follower.getFollowingCount() > 0) {
            follower.setFollowingCount(follower.getFollowingCount() - 1);
            userRepository.save(follower);
        }
        // 更新被关注者的粉丝数（原有逻辑）
        following.setFollowerCount(following.getFollowerCount() - 1);
        userRepository.save(following);

        followRepository.deleteByFollowerIdAndFollowingId(followerId, followingId);
    }

    /**
     * 添加收藏
     */
    @Transactional
    public void addCollection(Long articleId, Long userId) {

        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 检查是否已经收藏
        if (collectionRepository.existsByArticleAndUser(article, user)) {
            throw new RuntimeException("已经收藏过了");
        }

        // 创建收藏记录
        ArticleCollection collection = new ArticleCollection();
        collection.setArticle(article);
        collection.setUser(user);
        collection.setCreatedAt(LocalDateTime.now());
        collectionRepository.save(collection);

        // 更新文章收藏数
        article.setCollection(article.getCollection() + 1);
        articleRepository.save(article);
    }

    /**
     * 取消收藏
     */
    @Transactional
    public void removeCollection(Long articleId, Long userId) {
        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 删除收藏记录
        collectionRepository.deleteByArticleAndUser(article, user);

        // 更新文章收藏数
        article.setCollection(article.getCollection() - 1);
        articleRepository.save(article);
    }

    /**
     * 将 User 实体转换为 AuthorDTO
     */
    private AuthorDTO convertToAuthorDTO(User user) {
        if (user == null) {
            return null;
        }
        AuthorDTO dto = new AuthorDTO();
        dto.setId(user.getId());
        // 确保 nickname 不为空，如果为空则使用默认值
        dto.setNickname(user.getNickname() != null && !user.getNickname().trim().isEmpty() 
            ? user.getNickname() 
            : (user.getPhone() != null ? "用户" + user.getPhone().substring(7) : "匿名用户"));
        dto.setAvatar(user.getAvatar());
        dto.setCover(user.getCover()); // 添加封面字段
        dto.setBio(user.getBio()); // 添加简介字段
        dto.setFollowerCount(user.getFollowerCount() != null ? user.getFollowerCount() : 0); // 添加粉丝数
        dto.setFollowingCount(user.getFollowingCount() != null ? user.getFollowingCount() : 0); // 添加关注数
        dto.setIpAddress(user.getIpAddress()); // 添加IP地址字段
        return dto;
    }

    /**
     * 将 ArticleMedia 实体转换为 MediaDTO
     */
    private MediaDTO convertToMediaDTO(ArticleMedia media) {
        MediaDTO dto = new MediaDTO();
        dto.setId(Long.valueOf(media.getId()));
        dto.setType(media.getType().name());
        dto.setUrl(media.getUrl());
        return dto;
    }

    /**
     * 将 MediaDTO 转为 ArticleMedia（用于创建文章时）
     */
    private ArticleMedia convertToArticleMedia(MediaDTO dto) {
        ArticleMedia media = new ArticleMedia();
        media.setType(ArticleMedia.MediaType.valueOf(dto.getType()));
        media.setUrl(dto.getUrl());
        return media;
    }

    public ArticleWithAuthorDTO getArticleWithAuthor(Long articleId) {
        return articleRepository.findArticleWithAuthor(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found with ID: " + articleId));
    }

    /**
     * 实体转换方法
     * @param article
     * @return
     */
    private ArticleDTO convertToDTO(Articles article, Long articleId,Long userId) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(articleId);
        dto.setTitle(article.getTitle());
        dto.setContent(article.getContent());
        dto.setCoverImage(article.getCoverImage());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setUpdatedAt(article.getUpdatedAt());

        // 设置作者信息
        if (article.getAuthor() != null) {
            dto.setAuthor(convertToAuthorDTO(article.getAuthor()));
        }

        // 设置媒体信息
        if (article.getMedia() != null) {
            dto.setMedia(article.getMedia().stream()
                    .map(this::convertToMediaDTO)
                    .collect(Collectors.toList()));
        }

        // 设置标签
        if (article.getTags() != null) {
            dto.setTags(article.getTags().stream()
                    .map(Tags::getName)
                    .collect(Collectors.toList()));
        }

        // 设置计数
        dto.setLikeCount(article.getLikeCount());
        dto.setCommentCount(article.getCommentCount());
        dto.setFollowCount(article.getAuthor().getFollowerCount());
        dto.setCollection(article.getCollection());
        dto.setViewCount(article.getViewCount());
        // 设置当前用户的互动状态
        if (userId != null) {
            User currentUser = userRepository.findById(userId).orElse(null);
            if (currentUser != null) {
                dto.setIsLiked(likeRepository.existsByArticleIdAndUserId(articleId, userId));
                dto.setIsFollowed(followRepository.existsByFollowerAndFollowing(currentUser, article.getAuthor()));
                dto.setIsCollected(collectionRepository.existsByArticleAndUser(article, currentUser));
            } else {
                dto.setIsLiked(false);
                dto.setIsFollowed(false);
                dto.setIsCollected(false);
            }
        } else {
            dto.setIsLiked(false);
            dto.setIsFollowed(false);
            dto.setIsCollected(false);
        }
        return dto;
    }
    @Transactional(readOnly = true)
    public ArticleDTO toggleAndGetArticle(Long articleId, Long userId , String eventType ) {
        if(Objects.equals(eventType, "LIKE")){
            toggleLikeArticle(articleId, userId);
        }else if("COLLECT".equals(eventType)){
            toggleCollectArticle(articleId, userId);
        }else if("FOLLOWER".equals(eventType)){
            // 这里的articleId是关注者，userId为被关注者
            toggleFollowUser(articleId, userId);
        }
        // 获取更新后的文章数据
        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        return convertToDTO(article,articleId, userId);
    }

    @Transactional
    public ArticleDTO updateArticle(ArticleCreateDTO articleDTO, Long articleId) {
        // 1. 查询要更新的文章
        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        // 关键：获取并设置作者信息，确保作者关联不丢失
        User author = article.getAuthor(); // 获取原作者信息
        if (author == null) {
            throw new RuntimeException("文章作者信息丢失");
        }
        
        // 2. XSS攻击检测
        XssUtils.checkXss(articleDTO.getTitle(), "文章标题");
        if (articleDTO.getContent() != null) {
            XssUtils.checkXss(articleDTO.getContent(), "文章内容");
        }
        
        // 3. 更新基本字段
        article.setTitle(articleDTO.getTitle());
        article.setContent(articleDTO.getContent());
        article.setUpdatedAt(LocalDateTime.now());
        article.setAuthor(author); // 明确设置作者关联

        // 4. 处理标签（与创建逻辑相同）
        if (articleDTO.getTags() != null) {
            List<Tags> tags = articleDTO.getTags().stream()
                    .map(tagName -> tagRepository.findByName(tagName)
                            .orElseGet(() -> {
                                Tags tag = new Tags();
                                tag.setName(tagName);
                                return tagRepository.save(tag);
                            }))
                    .collect(Collectors.toList());
            article.setTags(new HashSet<>(tags));
        }

        // 5. 保存更新
        Articles updatedArticle = articleRepository.save(article);

        // 6. 转换为DTO返回（与创建逻辑相同）
        return convertToDTO(updatedArticle, updatedArticle.getId(), updatedArticle.getAuthor().getId());
    }

  /******************* 管理端业务*******************/
    /**
     * 获取文章列表（用于文章管理页面）
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param sortField 排序字段
     * @param sortDirection 排序方向
     * @return 文章分页结果
     */
    public PageResult<ArticleDTO> getAllArticlesForManagement(
            int pageNum, int pageSize,
            String sortField, String sortDirection) {

        Sort sort = Sort.by(sortDirection.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortField);
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, sort);

        // 使用正确的方法获取所有文章
        Page<Articles> articlesPage = articleRepository.findAllArticlesForManagement(pageable);

        return PageUtils.toPageResult(articlesPage.map(article -> {
            return convertToDTO(article, article.getId(), article.getAuthor().getId());
        }), pageNum);
    }

    /**
     * 根据标签筛选文章
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param sortField 排序字段
     * @param sortDirection 排序方向
     * @param tagName 标签名称（可选）
     * @param userId 当前用户ID（可选，用于设置互动状态）
     * @return 文章分页结果
     */
    public PageResult<ArticleDTO> getArticlesByTag(
            int pageNum, int pageSize,
            String sortField, String sortDirection,
            String tagName, Long userId) {

        Sort sort = Sort.by(sortDirection.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortField);
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, sort);

        Page<Articles> articlesPage = articleRepository.findArticlesByTag(tagName, pageable);

        return PageUtils.toPageResult(articlesPage.map(article -> {
            return convertToDTO(article, article.getId(), userId);
        }), pageNum);
    }

    /**
     * 获取所有标签及其文章数量
     * @return 标签列表
     */
    public List<TagDTO> getAllTagsWithCount() {
        try {
            // 尝试使用复杂查询获取标签及其文章数量
            List<Object[]> results = tagRepository.findTagsWithArticleCount();
            
            // 添加调试日志
            log.info("TagRepository.findTagsWithArticleCount() 返回结果: {}", results);
            
            if (results != null && !results.isEmpty()) {
                List<TagDTO> dtos = results.stream().map(result -> {
                    TagDTO dto = new TagDTO();
                    
                    // 添加调试日志
                    log.info("处理结果数组: {}, 类型: {}", result, 
                            result != null ? Arrays.toString(Arrays.stream(result).map(Object::getClass).toArray()) : "null");
                    
                    dto.setId((Long) result[0]);  // 设置ID
                    dto.setName((String) result[1]);  // 名称现在是第二个元素
                    dto.setArticleCount(((Number) result[2]).intValue());  // 文章数量现在是第三个元素
                    
                    // 添加调试日志
                    log.info("创建的TagDTO: id={}, name={}, articleCount={}", dto.getId(), dto.getName(), dto.getArticleCount());
                    
                    return dto;
                }).collect(Collectors.toList());
                
                log.info("最终返回的TagDTO列表: {}", dtos);
                return dtos;
            }
        } catch (Exception e) {
            log.warn("复杂查询失败，使用简单查询: {}", e.getMessage());
        }
        
        // 如果复杂查询失败，使用简单查询
        try {
            List<Tags> tags = tagRepository.findAllTagsOrderByName();
            log.info("使用简单查询获取标签: {}", tags);
            
            return tags.stream().map(tag -> {
                TagDTO dto = new TagDTO();
                dto.setId(tag.getId());
                dto.setName(tag.getName());
                dto.setArticleCount(0); // 暂时设为0，后续可以优化
                return dto;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("简单查询也失败: {}", e.getMessage());
            return new ArrayList<>();
        }
    }



    // 方法返回布尔值标识是否更新成功
    @Transactional
    public boolean updateTags(Long tagId, String tagName) {
        // 1. 查询标签是否存在
        Optional<Tags> tagOpt = tagRepository.findById(tagId);
        if (tagOpt.isEmpty()) {
            return false; // 标签不存在
        }
        
        Tags tag = tagOpt.get();
        
        // 2. 判断名称是否有变化
        if (tag.getName().equals(tagName)) {
            return false; // 名称未变化，无需更新
        }
        
        // 3. 检查新名称是否与其他标签重复
        Optional<Tags> existingTag = tagRepository.findByName(tagName);
        if (existingTag.isPresent() && !existingTag.get().getId().equals(tagId)) {
            return false; // 新名称与其他标签重复
        }
        
        // 4. 执行更新操作
        tag.setName(tagName);
        tagRepository.save(tag);
        return true; // 更新成功
    }

    @Transactional
    public boolean addTag(String tagName) {
        // 1. 检查标签是否已存在
        Optional<Tags> existingTag = tagRepository.findByName(tagName);
        if (existingTag.isPresent()) {
            return false; // 标签已存在，返回添加失败
        }

        // 2. 创建新标签并保存
        Tags newTag = new Tags();
        newTag.setName(tagName);
        // 如需其他字段（如创建时间）可在此设置
        // newTag.setCreateTime(LocalDateTime.now());

        tagRepository.save(newTag);
        return true; // 添加成功
    }
    @Transactional
    public boolean deleteTag (Long tagId) {
            // 1. 先判断标签是否存在
        if (tagRepository.existsById (tagId)) {
            // 2. 存在则执行删除
            tagRepository.deleteById (tagId);
            return true; // 删除成功
        }
            // 3. 不存在返回失败
        return false;
    }
    
    /**
     * 检查标签是否存在
     * @param tagId 标签ID
     * @return 是否存在
     */
    public boolean tagExists(Long tagId) {
        return tagRepository.existsById(tagId);
    }
    
    /**
     * 获取标签名称
     * @param tagId 标签ID
     * @return 标签名称，不存在返回null
     */
    public String getTagName(Long tagId) {
        return tagRepository.findById(tagId)
                .map(Tags::getName)
                .orElse(null);
    }
    
    /**
     * 检查标签名称是否已存在（排除指定ID）
     * @param tagName 标签名称
     * @param excludeTagId 要排除的标签ID，为null时不排除任何ID
     * @return 是否存在
     */
    public boolean tagNameExists(String tagName, Long excludeTagId) {
        Optional<Tags> existingTag = tagRepository.findByName(tagName);
        if (existingTag.isPresent()) {
            if (excludeTagId == null) {
                return true; // 不排除任何ID，只要存在就返回true
            }
            return !existingTag.get().getId().equals(excludeTagId);
        }
        return false;
    }

    /**
     * 获取当前文章id的内容
     * @param articleId
     * @return
     */
    @Transactional
    public ArticleDTO getArticlesById(Long articleId) {
        // 从仓库获取文章实体（带关联数据），不存在则抛异常
        Articles article = articleRepository.findArticleWithDetailsById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        
        // 增加阅读量
        article.setViewCount(article.getViewCount() + 1);
        articleRepository.save(article);
        
        // 调用已有的转换方法，将实体转为 DTO
        return convertToDTO(article, article.getId(), article.getAuthor().getId());
    }

    /**
     * 从HTML中提取纯文本
     * @param html HTML内容
     * @return 纯文本
     */
    private String extractPlainText(String html) {
        if (html == null || html.trim().isEmpty()) {
            return "";
        }
        // 移除HTML标签，保留文本内容
        String plainText = html.replaceAll("<[^>]+>", " ");
        // 解码HTML实体
        plainText = plainText.replace("&nbsp;", " ")
                             .replace("&amp;", "&")
                             .replace("&lt;", "<")
                             .replace("&gt;", ">")
                             .replace("&quot;", "\"")
                             .replace("&#39;", "'");
        // 移除多余的空白字符
        plainText = plainText.replaceAll("\\s+", " ").trim();
        return plainText;
    }

    /**
     * 审核文章内容（标题和内容）
     * @param title 标题
     * @param content 内容
     * @return 如果审核不通过，返回错误信息；如果通过，返回 null
     */
    private String auditArticleContent(String title, String content) {
        if (title == null || title.trim().isEmpty()) {
            return "标题不能为空";
        }

        // 违规词库
        List<String> violationWords = Arrays.asList(
            // 政治敏感词
            "政治", "政府", "官员", "腐败", "抗议", "示威",
            // 暴力词汇
            "暴力", "杀害", "伤害", "攻击", "打击", "破坏",
            // 不当医疗建议
            "包治百病", "神药", "特效药", "立即见效", "根治", "永不复发",
            // 虚假宣传
            "100%有效", "绝对安全", "无副作用", "立竿见影", "奇迹",
            // 其他违规内容
            "欺骗", "诈骗", "虚假", "谣言", "传销", "赌博", "垃圾", "广告", "刷单", "代购", "微商"
        );

        // 提取纯文本进行检查（避免HTML标签干扰）
        String contentPlainText = extractPlainText(content);
        String checkText = (title + " " + contentPlainText).toLowerCase();
        
        // 检查违规词
        for (String word : violationWords) {
            if (checkText.contains(word.toLowerCase())) {
                return "内容包含违规词汇\"" + word + "\"，请修改后重试";
            }
        }

        // 检查手机号（11位数字，可能包含空格、横线等）
        // 使用更严格的模式，确保是完整的手机号格式
        java.util.regex.Pattern phonePattern = java.util.regex.Pattern.compile("\\b1[3-9]\\d[\\s-]?\\d{4}[\\s-]?\\d{4}\\b|\\b1[3-9]\\d{9}\\b");
        if (phonePattern.matcher(checkText).find()) {
            return "内容不能包含手机号，请删除后重试";
        }

        // 检查QQ号（5-11位数字，必须以非数字开头或结尾，避免误判年份等）
        // 改进：QQ号通常是独立的数字串，前后应该是非数字字符或字符串边界
        java.util.regex.Pattern qqPattern = java.util.regex.Pattern.compile("(^|[^0-9])([1-9]\\d{4,10})([^0-9]|$)");
        java.util.regex.Matcher qqMatcher = qqPattern.matcher(checkText);
        // 进一步验证：QQ号不应该紧跟在常见年份、编号等后面
        while (qqMatcher.find()) {
            String qqNumber = qqMatcher.group(2);
            int start = qqMatcher.start(2);
            int end = qqMatcher.end(2);
            // 检查前后文，避免误判
            String before = start > 0 ? checkText.substring(Math.max(0, start - 10), start) : "";
            String after = end < checkText.length() ? checkText.substring(end, Math.min(checkText.length(), end + 10)) : "";
            // 如果前后文包含"年"、"号"、"第"等，可能是年份或编号，跳过
            if (!before.matches(".*[年号第个].*") && !after.matches(".*[年号第个].*")) {
                // 进一步检查：QQ号通常不会出现在URL、链接等上下文中
                if (!before.contains("http") && !before.contains("www") && 
                    !after.contains("http") && !after.contains("www")) {
                    return "内容不能包含QQ号，请删除后重试";
                }
            }
        }

        // 检查邮箱
        java.util.regex.Pattern emailPattern = java.util.regex.Pattern.compile("\\b[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}\\b");
        if (emailPattern.matcher(checkText).find()) {
            return "内容不能包含邮箱地址，请删除后重试";
        }

        return null; // 审核通过
    }
}