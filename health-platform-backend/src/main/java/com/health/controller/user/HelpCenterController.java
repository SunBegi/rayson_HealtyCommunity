package com.health.controller.user;

import com.health.common.PageResult;
import com.health.common.Result;
import com.health.dto.helpCenter.HelpArticleDTO;
import com.health.dto.helpCenter.HelpCategoryDTO;
import com.health.service.HelpCenter.HelpCenterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: HelpCenterController
 * @Description: 帮助中心控制器
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@RestController
@RequestMapping("/api/help")
@Tag(name = "帮助中心", description = "帮助中心相关接口")
@Slf4j
public class HelpCenterController {

    @Autowired
    private HelpCenterService helpCenterService;

    // ==================== 分类相关 ====================

    /**
     * 获取所有分类
     */
    @Operation(summary = "获取帮助分类", description = "获取所有启用的帮助分类")
    @GetMapping("/categories")
    public ResponseEntity<Result<List<HelpCategoryDTO>>> getCategories() {
        try {
            List<HelpCategoryDTO> categories = helpCenterService.getCategoriesWithArticleCount();
            return ResponseEntity.ok(Result.success(categories));
        } catch (Exception e) {
            log.error("获取帮助分类失败", e);
            return ResponseEntity.ok(Result.error("获取分类失败"));
        }
    }

    // ==================== 文章相关 ====================

    /**
     * 获取文章列表
     */
    @Operation(summary = "获取帮助文章列表", description = "根据分类获取帮助文章列表")
    @GetMapping("/articles")
    public ResponseEntity<Result<PageResult<HelpArticleDTO>>> getArticles(
            @Parameter(description = "分类ID，不传则获取所有文章") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        try {
            PageResult<HelpArticleDTO> articles = helpCenterService.getArticlesByCategory(categoryId, page, size);
            return ResponseEntity.ok(Result.success(articles));
        } catch (Exception e) {
            log.error("获取帮助文章失败", e);
            return ResponseEntity.ok(Result.error("获取文章失败"));
        }
    }

    /**
     * 搜索文章
     */
    @Operation(summary = "搜索帮助文章", description = "根据关键词搜索帮助文章")
    @GetMapping("/articles/search")
    public ResponseEntity<Result<PageResult<HelpArticleDTO>>> searchArticles(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size) {
        try {
            PageResult<HelpArticleDTO> articles = helpCenterService.searchArticles(keyword, page, size);
            return ResponseEntity.ok(Result.success(articles));
        } catch (Exception e) {
            log.error("搜索帮助文章失败", e);
            return ResponseEntity.ok(Result.error("搜索文章失败"));
        }
    }

    /**
     * 获取文章详情
     */
    @Operation(summary = "获取帮助文章详情", description = "根据ID获取帮助文章详情")
    @GetMapping("/articles/{id}")
    public ResponseEntity<Result<HelpArticleDTO>> getArticleById(
            @Parameter(description = "文章ID") @PathVariable Long id) {
        try {
            HelpArticleDTO article = helpCenterService.getArticleById(id);
            if (article != null) {
                return ResponseEntity.ok(Result.success(article));
            } else {
                return ResponseEntity.ok(Result.error("文章不存在"));
            }
        } catch (Exception e) {
            log.error("获取帮助文章详情失败", e);
            return ResponseEntity.ok(Result.error("获取文章详情失败"));
        }
    }

    /**
     * 获取热门文章
     */
    @Operation(summary = "获取热门帮助文章", description = "获取浏览量最高的帮助文章")
    @GetMapping("/articles/popular")
    public ResponseEntity<Result<List<HelpArticleDTO>>> getPopularArticles(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "5") int limit) {
        try {
            List<HelpArticleDTO> articles = helpCenterService.getPopularArticles(limit);
            return ResponseEntity.ok(Result.success(articles));
        } catch (Exception e) {
            log.error("获取热门帮助文章失败", e);
            return ResponseEntity.ok(Result.error("获取热门文章失败"));
        }
    }

    /**
     * 获取最新文章
     */
    @Operation(summary = "获取最新帮助文章", description = "获取最新发布的帮助文章")
    @GetMapping("/articles/latest")
    public ResponseEntity<Result<List<HelpArticleDTO>>> getLatestArticles(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "5") int limit) {
        try {
            List<HelpArticleDTO> articles = helpCenterService.getLatestArticles(limit);
            return ResponseEntity.ok(Result.success(articles));
        } catch (Exception e) {
            log.error("获取最新帮助文章失败", e);
            return ResponseEntity.ok(Result.error("获取最新文章失败"));
        }
    }

    /**
     * 获取置顶文章
     */
    @Operation(summary = "获取置顶帮助文章", description = "获取置顶的帮助文章")
    @GetMapping("/articles/pinned")
    public ResponseEntity<Result<List<HelpArticleDTO>>> getPinnedArticles() {
        try {
            List<HelpArticleDTO> articles = helpCenterService.getPinnedArticles();
            return ResponseEntity.ok(Result.success(articles));
        } catch (Exception e) {
            log.error("获取置顶帮助文章失败", e);
            return ResponseEntity.ok(Result.error("获取置顶文章失败"));
        }
    }

    /**
     * 标记文章为有帮助
     */
    @Operation(summary = "标记文章有帮助", description = "用户标记文章对其有帮助")
    @PostMapping("/articles/{id}/helpful")
    public ResponseEntity<Result<String>> markArticleHelpful(
            @Parameter(description = "文章ID") @PathVariable Long id) {
        try {
            boolean success = helpCenterService.markArticleHelpful(id);
            if (success) {
                return ResponseEntity.ok(Result.success("感谢您的反馈"));
            } else {
                return ResponseEntity.ok(Result.error("操作失败"));
            }
        } catch (Exception e) {
            log.error("标记文章有帮助失败", e);
            return ResponseEntity.ok(Result.error("操作失败"));
        }
    }

}
