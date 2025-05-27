package com.health.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.Result;
import com.health.config.JwtAuthenticationFilter;
import com.health.dto.*;
import com.health.event.impl.ArticleLikeEvent;
import com.health.message.*;
import com.health.websocket.NotificationWebSocketHandler;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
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
    private static final String DEFAULT_COVER_IMAGE = "http://localhost:8080/upload/article_2.png";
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

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class); // 手动声明

   /* public void sendMessage(String content) {
        TestMessage message = new TestMessage(content);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.TEST_EXCHANGE,
                RabbitMQConfig.TEST_ROUTING_KEY,
                message
        );
        System.out.println("测试消息已发送: " + content);
    }*/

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
        // 3. 发送消息到MQ
        try {
            System.out.println("成功发送消息"); // 打印序列化后的消息内容
            ArticleLikeMessage message = new ArticleLikeMessage(articleId, userId, currentLikeStatus);

            ObjectMapper mapper = new ObjectMapper();
            log.info("Sending message: {}", mapper.writeValueAsString(message));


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
            return Result.serverError("点赞服务暂时不可用");
        }
    }

    /**
     * 文章评论（支持回复）
     * @param articleId 文章ID
     * @param userId 当前用户ID
     * @param content 评论内容
     * @param parentId 父评论ID（可为null，表示直接评论文章）
     */
    public void commentArticle(Long articleId, Long userId, String content, Long parentId) {
        ArticleCommentMessage commentMessage = new ArticleCommentMessage(articleId, userId, content, parentId);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ARTICLE_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_COMMENT,
                commentMessage
        );
        /*eventPublisher.publishEvent(new ArticleCommentEvent(articleId, userId, content, parentId));*/
    }

    /**
     * 关注/取消关注作者
     * @param followerId 当前用户ID
     * @param followingId 被关注用户ID
     */
    @Transactional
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
    @Transactional
    public void toggleCollectArticle(Long articleId, Long userId) {
        boolean isCollected = collectionRepository.existsByUserIdAndArticleId(userId, articleId);
        ArticleCollectionMessage collectionMessage = new ArticleCollectionMessage(articleId, userId, !isCollected);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ARTICLE_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY_COLLECTION,
                collectionMessage
        );
        /*eventPublisher.publishEvent(new ArticleCollectionMessage(articleId, userId,isCollected));*/
    }



    /**
     * 获取所有文章排序
     * @param page
     * @param size
     * @param mainTag
     * @param sort
     * @param authorId
     * @param currentUsername
     * @return
     */
    public Page<ArticleDTO> getFilteredArticles(
            int page, int size, String mainTag, String sort, Long authorId, String currentUsername) {

        Pageable pageable = PageRequest.of(page - 1, size, parseSort(sort));
        Page<Articles> articlesPage = articleRepository.findArticlesFull(mainTag, authorId, pageable);

        return articlesPage.map(article -> {
            ArticleDTO dto = convertToDTO(article, article.getId(),article.getAuthor().getId());

            // 当用户未登录时，互动状态全部设为false
            if (currentUsername == null) {
                dto.setIsLiked(false);
                dto.setIsFollowed(false);
                dto.setIsCollected(false);
            } else {
                // 已登录用户，查询实际互动状态
                User currentUser = userRepository.findByNickname(currentUsername)
                        .orElseThrow(() -> new RuntimeException("User not found"));
                dto.setIsLiked(likeRepository.existsByArticleAndUser(article, currentUser));
                dto.setIsFollowed(followRepository.existsByFollowerAndFollowing(currentUser, article.getAuthor()));
                dto.setIsCollected(collectionRepository.existsByArticleAndUser(article, currentUser));
            }

            return dto;
        });
    }

    private Sort parseSort(String sort) {
        switch (sort.toLowerCase()) {
            case "newest":
                return Sort.by("createdAt").descending();
            case "hottest":
                return Sort.by("views").descending();
            case "most_liked":
                return Sort.by("likeCount").descending();
            default:
                return Sort.unsorted();
        }
    }

/*    *//**
     * 保存文章
     * @param article
     * @return
     *//*
    @Transactional
    public Articles saveArticle(Articles article) {
        // 1.自动设置时间戳(如果JPA审计未启用)
        if(article.getId() == null){
            article.setCreatedAt(LocalDateTime.now());
        }
        article.setUpdatedAt(LocalDateTime.now());
        // 2. 智能封面图处理
        if (StringUtils.isEmpty(article.getCoverImage())) {
            article.setCoverImage(
                    Optional.ofNullable(article.getMedia())
                            .flatMap(media -> media.stream()
                                    .filter(m -> m.getType() == ArticleMedia.MediaType.IMAGE)
                                    .findFirst()
                                    .map(ArticleMedia::getUrl))
                            .orElse(DEFAULT_COVER_IMAGE));
        }
        // 3. 保存主实体（级联保存媒体和标签）
        return articleRepository.save(article);
    }*/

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
        // 2.查询文章列表
        // 默认按最新排序（DESC）
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        List<Articles> articles = articleRepository.findByAuthorId(authorId, sort);

        return  articles;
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
     * @param authorId
     * @param articleId
     * @return
     */
    @Transactional
    public boolean  deleteByAuthorAndArticle(Long authorId, Long articleId) {

        return articleRepository.findByAuthorIdAndId(authorId,articleId)
                .map(article ->{
                    articleRepository.delete(article);
                    return true;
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

        // 2. 构建 Articles 实体
        Articles article = new Articles();
        article.setTitle(articleDTO.getTitle());
        article.setContent(articleDTO.getContent());
        article.setMainTag(articleDTO.getMainTag());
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
        ArticleDTO dto = convertToDTO(article,article.getId(),article.getAuthor().getId());

        // 设置当前用户的互动状态
        if (nickname != null) {
            User currentUser = userRepository.findByNickname(nickname)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            dto.setIsLiked(likeRepository.existsByArticleAndUser(article, currentUser));
            dto.setIsFollowed(followRepository.existsByFollowerAndFollowing(currentUser, article.getAuthor()));
            dto.setIsCollected(collectionRepository.existsByArticleAndUser(article, currentUser));
        }
        return dto;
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
  /*      String lockKey = "like:lock:" + articleId + ":" + userId;
        if (!redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS)) {
            throw new RuntimeException("操作频繁，请稍后再试");
        }*/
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
    public void saveComment(Long articleId, Long userId, String content, Long parentId) {
        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (parentId != 0) { // 仅当 parentId 非 0 时，才查询父评论
            Optional<ArticleComment> parentComment = commentRepository.findById(parentId);
            parentComment.orElseThrow(() -> new RuntimeException("父评论不存在"));
        }
        // 创建评论
        ArticleComment comment = new ArticleComment();
        comment.setArticle(article);
        comment.setUser(user);
        comment.setContent(content);
        comment.setCreatedAt(LocalDateTime.now());


        commentRepository.save(comment);

        // 更新文章评论数
        article.setCommentCount(article.getCommentCount() + 1);
        articleRepository.save(article);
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
        AuthorDTO dto = new AuthorDTO();
        dto.setId(user.getId());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar()); // 假设有头像字段
        // 你可以根据需要添加更多字段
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
        dto.setMainTag(article.getMainTag());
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
        // 设置当前用户的互动状态
        if (article.getAuthor().getNickname() != null) {
            User currentUser = userRepository.findByNickname(article.getAuthor().getNickname())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            dto.setIsLiked(likeRepository.existsByArticleIdAndUserId(articleId, userId));
            dto.setIsFollowed(followRepository.existsByFollowerAndFollowing(currentUser, article.getAuthor()));
            dto.setIsCollected(collectionRepository.existsByArticleAndUser(article, currentUser));
        }
        return dto;
    }

    public ArticleDTO toggleLikeAndGetArticle(Long articleId, Long userId) {
        // 发送消息到MQ处理点赞逻辑
        toggleLikeArticle(articleId, userId);

      /*  // 等待一小段时间（可优化为异步回调）
        try {
            Thread.sleep(200); // 仅作示例，实际应使用更优雅的方式
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }*/

        // 获取更新后的文章数据
        Articles article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        // 转换为DTO并设置互动状态
        System.out.println("点赞状态："+likeRepository.existsByArticleIdAndUserId(articleId, userId));
        return convertToDTO(article,articleId, userId);
    }

}