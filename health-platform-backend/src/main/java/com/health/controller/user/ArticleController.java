package com.health.controller.user;

import com.health.common.Result;
import com.health.dto.ArticleCreateDTO;
import com.health.dto.ArticleDTO;
import com.health.dto.CommentDTO;
import com.health.dto.CommentRequest;
import com.health.dto.TagDTO;
import com.health.entity.Articles;
import com.health.entity.User;
import com.health.repository.*;
import com.health.service.ArticleService;
import com.health.service.CommentService;
import com.health.service.NotificationService;
import com.health.utils.ArticleConverter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @Author: 黄日盛
 * @ClassName: ArticleController
 * @Description: 文章控制层，针对文章设计
 * @Date: 2025-03-24 15:12
 * @Version: 1.0
 */
@Tag(name = "文章接口", description = "与文章相关的操作接口")
@RestController
@RequestMapping("/api/article")
@RequiredArgsConstructor
@Slf4j
public class ArticleController {

    private final ArticleService articleService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CollectionRepository collectionRepository;
    @Autowired
    private LikeRepository likeRepository;
    @Autowired
    private FollowRepository followRepository;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private CommentService commentService;
    
    @Value("${file.upload.dir:files}")
    private String uploadDir;

    /**
     * 获取文章资源
     * @param page 页码，默认值为 1
     * @param size 每页数量，默认值为 10
     * @param sort 排序方式，默认值为 "newest"
     * @param authorId 作者 ID，可选参数
     * @return 分页的文章 DTO 列表
     */
    @Operation(summary = "获取文章列表", description = "根据分页、标签、排序、作者等条件获取文章列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章列表",
                    content = @Content(schema = @Schema(implementation = Page.class)))
    })
    @GetMapping("/getAllArticles")
    public ResponseEntity<Page<ArticleDTO>> getAllArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(required = false) Long authorId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String userPhone = Optional.ofNullable(userDetails)
                .map(UserDetails::getUsername)
                .orElse(null);



        Page<ArticleDTO> articles = articleService.getFilteredArticles(
                page, size, sort, authorId, userPhone
        );

        return ResponseEntity.ok(articles);
    }

    /**
     * 新增文章
     * @param articleDTO 文章创建 DTO
     * @param userDetails 当前登录用户信息
     * @return 新增成功的文章 DTO
     */
    @Operation(summary = "新增文章", description = "创建一篇新的文章")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "文章创建成功",
                    content = @Content(schema = @Schema(implementation = ArticleDTO.class))),
            @ApiResponse(responseCode = "400", description = "请求参数无效", content = @Content)
    })
    @PostMapping("createArticle")
    public ResponseEntity<Result> createArticle(
            @Parameter(description = "文章创建请求体", required = true) @Valid @RequestBody ArticleCreateDTO articleDTO,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        ArticleDTO created = articleService.createArticle(articleDTO, userDetails.getUsername());
        Result result = Result.success(created);
        return ResponseEntity.ok(result);
    }

    /**
     * 通过文章id获取文章
     * @param id 文章 ID
     * @param userDetails 当前登录用户信息
     * @return 文章 DTO
     *//*
    @Operation(summary = "获取单篇文章", description = "根据文章 ID 获取文章详情")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章详情",
                    content = @Content(schema = @Schema(implementation = ArticleDTO.class))),
            @ApiResponse(responseCode = "404", description = "文章不存在", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ArticleDTO> getArticle(
            @Parameter(description = "文章 ID", required = true) @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails
    ) {
        ArticleDTO article = articleService.getArticleById(id, userDetails.getUsername());
        return ResponseEntity.ok(article);
    }*/

    /**
     * 文章点赞/取消点赞
     * @param articleId 文章 ID
     * @param userDetails 当前登录用户信息
     */
    @Operation(summary = "文章点赞/取消点赞", description = "切换文章的点赞状态")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "操作成功", content = @Content),
            @ApiResponse(responseCode = "404", description = "文章或用户不存在", content = @Content)
    })
    @PostMapping("/toggleLike/{articleId}")
    public ResponseEntity<Result> toggleLikeArticle(
            @PathVariable Long articleId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    Result.error("请先登录")
            );
        }
        User user = userRepository.findByPhone(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 只负责调用 Service，Service 里发消息到 MQ，异步处理
        // 同步处理点赞并返回更新后的文章
        ArticleDTO updatedArticle = articleService.toggleAndGetArticle(articleId, user.getId(),"LIKE");

        // 根据操作结果返回不同的状态码
        if (updatedArticle != null) {
            return ResponseEntity.ok(Result.success(updatedArticle,"操作成功"));
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.error());
        }
    }

    /**
     * 文章评论（支持回复）
     * @param articleId 文章 ID
     * @param userDetails 当前登录用户信息
     * @return 操作结果
     */
    @Operation(summary = "文章评论", description = "对文章进行评论或回复")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "评论成功", content = @Content),
            @ApiResponse(responseCode = "404", description = "文章或用户不存在", content = @Content),
            @ApiResponse(responseCode = "400", description = "请求参数无效", content = @Content)
    })
    @PostMapping("/comment/{articleId}")
    public ResponseEntity<Result> commentArticle(
            @PathVariable Long articleId,
            @RequestParam(value = "content", required = false, defaultValue = "") String content,
            @RequestParam(value = "parentId", required = false) Long parentId,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "images", required = false) MultipartFile[] images,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        User user = userRepository.findByPhone(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        try {
            // 如果content为null，设置为空字符串
            if (content == null) {
                content = "";
            }
            
            // 处理图片上传
            List<String> imageUrls = new ArrayList<>();
            if (images != null && images.length > 0) {
                log.info("收到 {} 张图片", images.length);
                for (MultipartFile image : images) {
                    if (image != null && !image.isEmpty()) {
                        try {
                            String imageUrl = saveCommentImage(image);
                            if (imageUrl != null) {
                                imageUrls.add(imageUrl);
                                log.info("图片上传成功: {}", imageUrl);
                            }
                        } catch (Exception e) {
                            log.error("上传评论图片失败", e);
                            // 继续处理其他图片，不中断整个流程
                        }
                    }
                }
            }
            
            // 验证：至少要有文字内容或图片之一
            boolean hasContent = content != null && !content.trim().isEmpty();
            boolean hasImages = !imageUrls.isEmpty();
            

            
            if (!hasContent && !hasImages) {
                return ResponseEntity.badRequest().body(Result.error("请输入评论内容或上传图片"));
            }

            // 调用业务层处理评论（包含图片URL）
            articleService.commentArticleWithImages(
                    articleId,
                    user.getId(),
                    content,
                    parentId,
                    location,
                    imageUrls
            );

            return ResponseEntity.ok(Result.success("评论已提交"));
        } catch (Exception e) {
            log.error("提交评论失败", e);
            return ResponseEntity.internalServerError()
                    .body(Result.error("评论提交失败: " + e.getMessage()));
        }
    }
    
    /**
     * 保存评论图片到本地文件系统
     */
    private String saveCommentImage(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir, "comments").toAbsolutePath().normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : ".jpg";
        String fileName = "comment_" + System.currentTimeMillis() + "_" + 
                         UUID.randomUUID().toString().substring(0, 8) + extension;
        Path targetPath = uploadPath.resolve(fileName);
        Files.write(targetPath, file.getBytes());
        String fileUrl = "/files/comments/" + fileName;
        log.info("评论图片保存成功：{}", fileUrl);
        return fileUrl;
    }

    @Operation(summary = "获取文章评论", description = "对文章进行评论或回复")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "评论成功", content = @Content),
            @ApiResponse(responseCode = "404", description = "文章或用户不存在", content = @Content),
            @ApiResponse(responseCode = "400", description = "请求参数无效", content = @Content)
    })
    @GetMapping("/getCommentsByArticleId/{articleId}")
    public ResponseEntity<Result> getCommentsByArticleId(
            @Parameter(description = "文章 ID", required = true) @PathVariable Long articleId,
            @RequestParam(defaultValue = "created_at") String sortField
    ) {
        try {
            return ResponseEntity.ok(Result.success(commentService.getCommentsByArticleId(articleId,sortField)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取列表失败: " + e.getMessage()));
        }
    }
    /**
     * 关注/取消关注作者
     * @param folowingId 被关注用户 ID
     * @param userDetails 当前登录用户信息 获取的是用户电话
     */
    @Operation(summary = "关注/取消关注作者", description = "切换对作者的关注状态")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "操作成功", content = @Content),
            @ApiResponse(responseCode = "404", description = "用户不存在", content = @Content)
    })
    @PostMapping("/toggleFollow/{folowingId}")
    public ResponseEntity<Result> toggleFollowAuthor(
            @Parameter(description = "被关注用户 ID", required = true) @PathVariable Long folowingId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails
    ) {
            // 1) 获取当前登录用户
            User user = userRepository.findByPhone(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 2) 直接切换关注状态（内部会使用消息队列异步处理加减粉丝数等）
            articleService.toggleFollowUser(user.getId(), folowingId);

            // 3) 这里不再尝试返回 ArticleDTO（之前会去查不存在的文章导致 500）
            //    仅返回操作成功的通用结果，前端只需根据 success 做 UI 切换
            return ResponseEntity.ok(Result.success("操作成功"));
    }

    /**
     * 收藏/取消收藏文章
     * @param articleId 文章 ID
     * @param userDetails 当前登录用户信息
     */
    @Operation(summary = "收藏/取消收藏文章", description = "切换文章的收藏状态")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "操作成功", content = @Content),
            @ApiResponse(responseCode = "404", description = "文章或用户不存在", content = @Content)
    })
    @PostMapping("/toggleCollect/{articleId}")
    public ResponseEntity<Result> toggleCollectArticle(
            @Parameter(description = "文章 ID", required = true) @PathVariable Long articleId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails
    ) {

            User user = userRepository.findByPhone(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            ArticleDTO updatedArticle = articleService.toggleAndGetArticle(articleId, user.getId(),"COLLECT");

            // 根据操作结果返回不同的状态码
            if (updatedArticle != null) {
                return ResponseEntity.ok(Result.success(updatedArticle,"操作成功"));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.error());
            }
    }

    /**
     * 删除文章，通过用户id和文章id
     * @param authorId 作者 ID
     * @param articleId 文章 ID
     * @return 删除结果
     */
    @Operation(summary = "删除文章", description = "根据作者 ID 和文章 ID 删除文章")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "文章删除成功",
                    content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "文章不存在或已被删除",
                    content = @Content(schema = @Schema(implementation = Map.class)))
    })
    @DeleteMapping("/deleteArticle/{authorId}/{articleId}")
    public ResponseEntity<?> deleteArticle(@PathVariable Long authorId,
                                           @PathVariable Long articleId){

        boolean isDeleted = articleService.deleteByAuthorAndArticle(authorId, articleId);

        return isDeleted ?
                ResponseEntity.ok(Map.of("code", "200", "message", "删除成功")) :
                ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "文章不存在或已被删除"));
    }

    @Operation(summary = "修改文章", description = "根据作者 ID 和文章 ID 修改文章")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "文章修改成功",
                    content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "文章不存在",
                    content = @Content(schema = @Schema(implementation = Map.class)))
    })
    @PutMapping("/updateArticle/{articleId}")
    public ResponseEntity<?> updateArticle(@PathVariable Long articleId, @RequestBody ArticleCreateDTO articleDTO) {
        try {
            ArticleDTO updatedArticle = articleService.updateArticle(articleDTO, articleId);
            return ResponseEntity.ok(Map.of("code", "200", "message", "修改成功", "data", updatedArticle));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 通过用户的id获取当前用户所发表的文章
     * @param authorId 作者 ID
     * @return 作者发表的文章列表
     */
    @Operation(summary = "获取作者文章列表", description = "根据作者 ID 获取该作者发表的文章列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取作者文章列表",
                    content = @Content(schema = @Schema(implementation = List.class))),
            @ApiResponse(responseCode = "404", description = "作者不存在", content = @Content)
    })
    @GetMapping("/getAuthorArticles/{authorId}")
    public ResponseEntity<List<ArticleDTO>> getAuthorArticles(@PathVariable Long authorId) {
        if (!userRepository.existsById(authorId)) {
            return ResponseEntity.notFound().build();
        }

        List<Articles> articles = articleService.findByAuthorId(authorId);

        // 不强制要求用户登录，手动获取认证信息
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username;

        if (auth != null && auth.isAuthenticated()
                && !(auth instanceof AnonymousAuthenticationToken)) {
            username = auth.getName();
        } else {
            username = null;
        }

        List<ArticleDTO> dtos = articles.stream().map(article -> {
            ArticleDTO dto = convertToDTO(article);
            if (username != null) {
                // 修复：SecurityContext 中保存的是手机号，这里应按 phone 查询
                User currentUser = userRepository.findByPhone(username)
                        .orElseThrow(() -> new RuntimeException("用户不存在"));
                
                // 添加调试日志
                boolean isFollowed = followRepository.existsByFollowerAndFollowing(currentUser, article.getAuthor());
                log.info("关注状态检查 - 当前用户ID: {}, 作者ID: {}, 是否已关注: {}", 
                    currentUser.getId(), article.getAuthor().getId(), isFollowed);
                
                dto.setIsLiked(likeRepository.existsByArticleAndUser(article, currentUser));
                dto.setIsFollowed(isFollowed);
                dto.setIsCollected(collectionRepository.existsByArticleAndUser(article, currentUser));
            } else {
                dto.setIsLiked(false);
                dto.setIsFollowed(false);
                dto.setIsCollected(false);
            }
            return dto;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }


    
    /**
     * 数据转换 将一个复杂的 Articles 实体对象转换为一个轻量的 ArticleDTO 对象
     * @param article 文章实体
     * @return 文章 DTO
     */
    private ArticleDTO convertToDTO(Articles article) {
        return ArticleConverter.toDTO(article);
    }

    /**
     * 用户端：获取文章详情（包含当前用户的互动状态）
     */
    @Operation(summary = "获取单篇文章(用户端)", description = "根据文章 ID 获取文章详情，包含 isFollowed/isLiked/isCollected 等状态")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章详情",
                    content = @Content(schema = @Schema(implementation = ArticleDTO.class))),
            @ApiResponse(responseCode = "404", description = "文章不存在", content = @Content)
    })
    @GetMapping("/detail/{id}")
    public ResponseEntity<Result> getArticleDetail(
            @Parameter(description = "文章 ID", required = true) @PathVariable Long id,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails
    ) {
        String userPhone = Optional.ofNullable(userDetails).map(UserDetails::getUsername).orElse(null);
        ArticleDTO articleDTO = articleService.getArticleById(id, userPhone);
        return ResponseEntity.ok(Result.success(articleDTO));
    }

    /**
     * 用户删除自己的评论
     * @param commentId 评论ID
     * @param userDetails 当前用户信息
     * @return 删除结果
     */
    @Operation(summary = "用户删除自己的评论", description = "用户只能删除自己发布的评论")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "评论删除成功",
                    content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "403", description = "无权删除此评论",
                    content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "404", description = "评论不存在",
                    content = @Content(schema = @Schema(implementation = Map.class)))
    })
    @DeleteMapping("/deleteComment/{commentId}")
    public ResponseEntity<?> deleteComment(
            @PathVariable Long commentId,
            @Parameter(hidden = true) @AuthenticationPrincipal UserDetails userDetails
    ) {
        try {
            // 获取当前用户ID
            if (userDetails == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("code", 401, "message", "请先登录"));
            }
            
            String phone = userDetails.getUsername();
            User currentUser = userRepository.findByPhone(phone)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            Long userId = currentUser.getId();
            
            // 删除评论（会验证用户身份）
            articleService.deleteUserComment(commentId, userId);
            
            return ResponseEntity.ok(Map.of("code", 200, "message", "删除成功", "success", true));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("无权删除")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("code", 403, "message", e.getMessage(), "success", false));
            } else if (e.getMessage().contains("不存在")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("code", 404, "message", e.getMessage(), "success", false));
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("code", 500, "message", "删除失败: " + e.getMessage(), "success", false));
            }
        }
    }
    
    /**
     * 获取所有文章标签
     * @return 文章标签列表
     */
    @Operation(summary = "获取文章标签列表", description = "获取所有文章标签及其文章数量")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章标签列表",
                    content = @Content(schema = @Schema(implementation = List.class)))
    })
    @GetMapping("/getAllTags")
    public ResponseEntity<Result<List<TagDTO>>> getAllTags() {
        try {
            List<TagDTO> tags = articleService.getAllTagsWithCount();
            return ResponseEntity.ok(Result.success(tags));
        } catch (Exception e) {
            log.error("获取标签列表失败", e);
            return ResponseEntity.ok(Result.error("获取标签列表失败: " + e.getMessage()));
        }
    }
}