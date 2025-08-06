package com.health.controller.admin;

import com.health.common.PageResult;
import com.health.common.Result;
import com.health.dto.ArticleCreateDTO;
import com.health.dto.ArticleDTO;
import com.health.dto.TagDTO;
import com.health.entity.Articles;
import com.health.entity.User;
import com.health.repository.*;
import com.health.service.ArticleService;
import com.health.service.CommentService;
import com.health.utils.ArticleConverter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Author: 黄日盛
 * @ClassName: ArticleController
 * @Description: 文章控制层，针对文章设计
 * @Date: 2025-03-24 15:12
 * @Version: 1.0
 */
@Tag(name = "文章处理接口", description = "管理文章接口")
@RestController
@RequestMapping("/api/admin/article")
@RequiredArgsConstructor
@Slf4j
public class AdminArticleController {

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
    private ArticleRepository articleRepository;
    @Autowired
    private CommentService commentService;
/*    *//**
     * 获取文章资源
     * @param page 页码，默认值为 1
     * @param size 每页数量，默认值为 10
     * @return 分页的文章 DTO 列表
     *//*
    @Operation(summary = "获取文章列表", description = "根据分页、标签、排序、作者等条件获取文章列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章列表",
                    content = @Content(schema = @Schema(implementation = Page.class)))
    })
    @GetMapping("/getAllArticles")
    public ResponseEntity<Result<PageResult<ArticleDTO>>> getAllArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortField,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(required = false) String period  // 新增时间筛选参数
    ) {
        PageResult<ArticleDTO> articles = articleService.getAdminFilteredArticles(
                page, size, sortField, sortDirection, period
        );
        return ResponseEntity.ok(Result.success(articles));
    }*/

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
                ResponseEntity.ok(Map.of("code", 200, "message", "删除成功")) :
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
            return ResponseEntity.ok(Map.of("code", 200, "message", "修改成功", "data", updatedArticle));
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
                User currentUser = userRepository.findByNickname(username)
                        .orElseThrow(() -> new RuntimeException("用户不存在"));
                dto.setIsLiked(likeRepository.existsByArticleAndUser(article, currentUser));
                dto.setIsFollowed(followRepository.existsByFollowerAndFollowing(currentUser, article.getAuthor()));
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

    @Operation(summary = "获取文章详情", description = "根据文章 ID 获取该文章的详细信息")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取文章详情",
                    content = @Content(schema = @Schema(implementation = ArticleDTO.class))),
            @ApiResponse(responseCode = "404", description = "文章不存在", content = @Content)
    })
    @GetMapping("/{articleId}")
    public ResponseEntity<Result<ArticleDTO>> getArticleById(@PathVariable Long articleId) {
        try {
            // 调用服务层获取 DTO（服务层会处理文章不存在的情况）
            ArticleDTO article = articleService.getArticlesById(articleId);
            return ResponseEntity.ok(Result.success(article));
        } catch (RuntimeException e) {
            // 捕获服务层抛出的“文章不存在”异常，返回 404
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取文章列表（用于文章管理页面）
     */
    @Operation(summary = "获取文章列表", description = "获取所有文章列表，支持分页和排序")
    @GetMapping("/getAllArticles")
    public ResponseEntity<Result<PageResult<ArticleDTO>>> getAllArticles(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortField,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(required = false) String tagName // 可选的标签筛选
    ) {
        PageResult<ArticleDTO> articles;

        if (tagName != null && !tagName.trim().isEmpty()) {
            // 根据标签筛选文章
            articles = articleService.getArticlesByTag(page, size, sortField, sortDirection, tagName);
        } else {
            // 获取所有文章
            articles = articleService.getAllArticlesForManagement(page, size, sortField, sortDirection);
        }

        return ResponseEntity.ok(Result.success(articles));
    }

    /**
     * 获取所有标签
     */
    @Operation(summary = "获取标签列表", description = "获取所有标签及其文章数量")
    @GetMapping("/getAllTags")
    public ResponseEntity<Result<List<TagDTO>>> getAllTags() {
        List<TagDTO> tags = articleService.getAllTagsWithCount();
        return ResponseEntity.ok(Result.success(tags));
    }




    /**
     * 清理Redis缓存（测试用）
     */
    @Operation(summary = "清理Redis缓存（测试用）", description = "清理Redis缓存（测试用）")
    @PostMapping("/clearCache/{articleId}")
    public ResponseEntity<Result> clearCache(@PathVariable Long articleId) {
        try {
            articleService.clearRedisCache(articleId);
            return ResponseEntity.ok(Result.success("缓存清理成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("缓存清理失败: " + e.getMessage()));
        }
    }

    /**
     * 同步文章评论计数（测试用）
     */
    @Operation(summary = "同步文章评论计数（测试用）", description = "同步文章评论计数（测试用）")
    @PostMapping("/syncCommentCount/{articleId}")
    public ResponseEntity<Result> syncCommentCount(@PathVariable Long articleId) {
        try {
            articleService.syncArticleCommentCount(articleId);
            return ResponseEntity.ok(Result.success("评论计数同步成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("评论计数同步失败: " + e.getMessage()));
        }
    }

    /**
     * 删除评论（测试用）
     */
    @Operation(summary = "删除评论（测试用）", description = "删除评论（测试用）")
    @DeleteMapping("/deleteComment/{commentId}")
    public ResponseEntity<Result> deleteComment(@PathVariable Long commentId) {
        try {
            articleService.deleteCommentAndUpdateCount(commentId);
            return ResponseEntity.ok(Result.success("评论删除成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("评论删除失败: " + e.getMessage()));
        }
    }

    /**
     * 批量同步所有文章评论计数（测试用）
     */
    @Operation(summary = "批量同步所有文章评论计数（测试用）", description = "批量同步所有文章评论计数（测试用）")
    @PostMapping("/syncAllCommentCounts")
    public ResponseEntity<Result> syncAllCommentCounts() {
        try {
            articleService.syncAllArticleCommentCounts();
            return ResponseEntity.ok(Result.success("批量同步成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("批量同步失败: " + e.getMessage()));
        }
    }

    /**
     * 数据转换 将一个复杂的 Articles 实体对象转换为一个轻量的 ArticleDTO 对象
     * @param article 文章实体
     * @return 文章 DTO
     */
    private ArticleDTO convertToDTO(Articles article) {
        return ArticleConverter.toDTO(article);
    }

    @Operation(summary = "添加标签", description = "新增标签（名称不可重复）")
    @PostMapping("/add")
    public ResponseEntity<Result> addTag(
            @RequestParam @NotBlank(message = "标签名称不能为空")
            @Size(min = 1, max = 20, message = "标签名称长度必须在1-20之间") String tagName) {

        boolean isSuccess = articleService.addTag(tagName);
        if (isSuccess) {
            return ResponseEntity.ok(Result.success("标签添加成功"));
        } else {
            return ResponseEntity.ok(Result.error("标签已存在，添加失败"));
        }
    }
    @Operation(summary = "修改标签", description = "根据标签ID修改标签名称")
    @PutMapping("/update")
    public ResponseEntity<Result> updateTags(
            @RequestParam @NotNull(message = "标签ID不能为空") Long tagId,
            @RequestParam @NotNull(message = "标签名称不能为空") String tagName) {

        boolean isUpdated = articleService.updateTags(tagId, tagName);
        if (isUpdated) {
            return ResponseEntity.ok(Result.success("标签修改成功"));
        } else {
            return ResponseEntity.ok(Result.error("标签修改失败，标签不存在或未发生变更"));
        }
    }
    @Operation (summary = "删除标签", description = "根据标签 ID 删除标签")
    @DeleteMapping ("/{tagId}") // 使用 DELETE 方法 + 路径参数，符合 RESTful 规范
    public ResponseEntity<Result> deleteTag (
            @PathVariable @NotNull (message = "标签 ID 不能为空") Long tagId) {

        boolean isDeleted = articleService.deleteTag (tagId);
        if (isDeleted) {
            return ResponseEntity.ok (Result.success ("标签删除成功"));
        } else {
            return ResponseEntity.badRequest ().body (Result.error ("标签不存在或删除失败"));
        }
    }
}