package com.health.controller.admin;

import com.health.annotation.AdminOperationLog;
import com.health.common.PageResult;
import com.health.common.Result;
import com.health.dto.KnowledgeCardDTO;
import com.health.dto.admin.CreateKnowledgeCardRequest;
import com.health.dto.admin.CreateKnowledgeVideoRequest;
import com.health.dto.admin.UpdateKnowledgeCardRequest;
import com.health.dto.admin.UpdateKnowledgeVideoRequest;
import com.health.entity.Categories;
import com.health.entity.KnowledgeCards;
import com.health.entity.KnowledgeVideos;
import com.health.service.CategoriesService;
import com.health.service.KnowledgeCardsService;
import com.health.service.KnowledgeVideosService;
import com.health.service.Admin.AdminHealthScienceService;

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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: 黄日盛
 * @ClassName: AdminHealthScienceController
 * @Description: 管理端健康科普管理
 * @Date: 2025-01-16 16:07
 * @Version: 1.0
 */
@Slf4j
@RestController
@Tag(name = "管理端健康科普管理", description = "管理端健康科普卡片和视频的管理操作接口")
@RequestMapping("/api/admin/health-science")
@RequiredArgsConstructor
@Validated
public class AdminHealthScienceController {

    @Autowired
    private KnowledgeCardsService knowledgeCardsService;
    
    @Autowired
    private CategoriesService categoriesService;
    
    @Autowired
    private KnowledgeVideosService knowledgeVideosService;
    
    @Autowired
    private AdminHealthScienceService adminHealthScienceService;

    /**
     * 获取健康科普卡片列表（管理端）
     */
    @Operation(summary = "获取健康科普卡片列表", description = "管理端获取健康科普卡片列表，支持分页、分类、排序")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取",
                    content = @Content(schema = @Schema(implementation = PageResult.class)))
    })
    @GetMapping("/cards")
    public ResponseEntity<Result<PageResult<KnowledgeCardDTO>>> getAllKnowledgeCards(
            @Parameter(description = "分类ID，1为全部") @RequestParam(defaultValue = "1") int categoryId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "id") String sortField,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        try {
            PageResult<KnowledgeCardDTO> pageResult = knowledgeCardsService.getAllKnowledgeCards(
                    categoryId, page, size, sortField, sortDirection);
            return ResponseEntity.ok(Result.success(pageResult));
        } catch (Exception e) {
            log.error("获取健康科普卡片列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取健康科普卡片列表失败: " + e.getMessage()));
        }
    }

    /**
     * 获取健康科普视频列表（管理端）
     */
    @Operation(summary = "获取健康科普视频列表", description = "管理端获取健康科普视频列表，支持分页、分类、排序")
    @GetMapping("/videos")
    public ResponseEntity<Result<PageResult<KnowledgeVideos>>> getAllKnowledgeVideos(
            @Parameter(description = "分类ID，1为全部") @RequestParam(defaultValue = "1") int categoryId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "排序字段") @RequestParam(defaultValue = "id") String sortField,
            @Parameter(description = "排序方向") @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        try {
            PageResult<KnowledgeVideos> pageResult = knowledgeVideosService.getAllKnowledgeVideos(
                    categoryId, page, size, sortField, sortDirection);
            return ResponseEntity.ok(Result.success(pageResult));
        } catch (Exception e) {
            log.error("获取健康科普视频列表失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取健康科普视频列表失败: " + e.getMessage()));
        }
    }

    /**
     * 获取健康科普分类列表
     */
    @Operation(summary = "获取健康科普分类", description = "获取健康科普分类列表")
    @GetMapping("/categories")
    public ResponseEntity<Result<List<Categories>>> getAllCategories() {
        try {
            List<Categories> list = categoriesService.getAllCategories();
            return ResponseEntity.ok(Result.success(list));
        } catch (Exception e) {
            log.error("获取健康科普分类失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取健康科普分类失败: " + e.getMessage()));
        }
    }

    /**
     * 获取健康科普统计数据
     */
    @Operation(summary = "获取健康科普统计", description = "获取健康科普的统计概览信息")
    @GetMapping("/statistics")
    public ResponseEntity<Result<Map<String, Object>>> getHealthScienceStatistics() {
        try {
            Map<String, Object> statistics = adminHealthScienceService.getHealthScienceStatistics();
            return ResponseEntity.ok(Result.success(statistics));
        } catch (Exception e) {
            log.error("获取健康科普统计数据失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取健康科普统计数据失败: " + e.getMessage()));
        }
    }

    /**
     * 创建健康科普卡片
     */
    @Operation(summary = "创建健康科普卡片", description = "管理员创建新的健康科普卡片")
    @AdminOperationLog(
            actionType = "CREATE",
            actionDetail = "创建健康科普卡片: #{#request.title}",
            targetType = "HEALTH_SCIENCE_CARD",
            recordAfter = true
    )
    @PostMapping("/cards")
    public ResponseEntity<Result<KnowledgeCards>> createKnowledgeCard(
            @Valid @RequestBody CreateKnowledgeCardRequest request) {
        try {
            KnowledgeCards card = adminHealthScienceService.createKnowledgeCard(request);
            return ResponseEntity.ok(Result.success(card, "健康科普卡片创建成功"));
        } catch (Exception e) {
            log.error("创建健康科普卡片失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("创建健康科普卡片失败: " + e.getMessage()));
        }
    }

    /**
     * 更新健康科普卡片
     */
    @Operation(summary = "更新健康科普卡片", description = "管理员更新健康科普卡片信息")
    @AdminOperationLog(
            actionType = "UPDATE",
            actionDetail = "更新健康科普卡片: #{#id} -> #{#request.title}",
            targetType = "HEALTH_SCIENCE_CARD",
            targetIdParam = "id",
            recordBefore = true,
            recordAfter = true
    )
    @PutMapping("/cards/{id}")
    public ResponseEntity<Result<KnowledgeCards>> updateKnowledgeCard(
            @Parameter(description = "卡片ID") @PathVariable Long id,
            @Valid @RequestBody UpdateKnowledgeCardRequest request) {
        try {
            KnowledgeCards card = adminHealthScienceService.updateKnowledgeCard(id, request);
            return ResponseEntity.ok(Result.success(card, "健康科普卡片更新成功"));
        } catch (Exception e) {
            log.error("更新健康科普卡片失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("更新健康科普卡片失败: " + e.getMessage()));
        }
    }

    /**
     * 删除健康科普卡片
     */
    @Operation(summary = "删除健康科普卡片", description = "管理员删除健康科普卡片")
    @AdminOperationLog(
            actionType = "DELETE",
            actionDetail = "删除健康科普卡片: #{#id}",
            targetType = "HEALTH_SCIENCE_CARD",
            targetIdParam = "id",
            recordBefore = true
    )
    @DeleteMapping("/cards/{id}")
    public ResponseEntity<Result<Void>> deleteKnowledgeCard(
            @Parameter(description = "卡片ID") @PathVariable Long id) {
        try {
            adminHealthScienceService.deleteKnowledgeCard(id);
            return ResponseEntity.ok(Result.success(null, "健康科普卡片删除成功"));
        } catch (Exception e) {
            log.error("删除健康科普卡片失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("删除健康科普卡片失败: " + e.getMessage()));
        }
    }

    /**
     * 创建健康科普视频
     */
    @Operation(summary = "创建健康科普视频", description = "管理员创建新的健康科普视频")
    @AdminOperationLog(
            actionType = "CREATE",
            actionDetail = "创建健康科普视频: #{#request.title}",
            targetType = "HEALTH_SCIENCE_VIDEO",
            recordAfter = true
    )
    @PostMapping("/videos")
    public ResponseEntity<Result<KnowledgeVideos>> createKnowledgeVideo(
            @Valid @RequestBody CreateKnowledgeVideoRequest request) {
        try {
            KnowledgeVideos video = adminHealthScienceService.createKnowledgeVideo(request);
            return ResponseEntity.ok(Result.success(video, "健康科普视频创建成功"));
        } catch (Exception e) {
            log.error("创建健康科普视频失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("创建健康科普视频失败: " + e.getMessage()));
        }
    }

    /**
     * 更新健康科普视频
     */
    @Operation(summary = "更新健康科普视频", description = "管理员更新健康科普视频信息")
    @AdminOperationLog(
            actionType = "UPDATE",
            actionDetail = "更新健康科普视频: #{#id} -> #{#request.title}",
            targetType = "HEALTH_SCIENCE_VIDEO",
            targetIdParam = "id",
            recordBefore = true,
            recordAfter = true
    )
    @PutMapping("/videos/{id}")
    public ResponseEntity<Result<KnowledgeVideos>> updateKnowledgeVideo(
            @Parameter(description = "视频ID") @PathVariable Long id,
            @Valid @RequestBody UpdateKnowledgeVideoRequest request) {
        try {
            KnowledgeVideos video = adminHealthScienceService.updateKnowledgeVideo(id, request);
            return ResponseEntity.ok(Result.success(video, "健康科普视频更新成功"));
        } catch (Exception e) {
            log.error("更新健康科普视频失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("更新健康科普视频失败: " + e.getMessage()));
        }
    }

    /**
     * 删除健康科普视频
     */
    @Operation(summary = "删除健康科普视频", description = "管理员删除健康科普视频")
    @AdminOperationLog(
            actionType = "DELETE",
            actionDetail = "删除健康科普视频: #{#id}",
            targetType = "HEALTH_SCIENCE_VIDEO",
            targetIdParam = "id",
            recordBefore = true
    )
    @DeleteMapping("/videos/{id}")
    public ResponseEntity<Result<Void>> deleteKnowledgeVideo(
            @Parameter(description = "视频ID") @PathVariable Long id) {
        try {
            adminHealthScienceService.deleteKnowledgeVideo(id);
            return ResponseEntity.ok(Result.success(null, "健康科普视频删除成功"));
        } catch (Exception e) {
            log.error("删除健康科普视频失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("删除健康科普视频失败: " + e.getMessage()));
        }
    }
}
