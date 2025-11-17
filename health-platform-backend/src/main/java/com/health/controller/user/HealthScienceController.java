package com.health.controller.user;

import com.health.common.PageResult;
import com.health.common.Result;
import com.health.dto.KnowledgeCardDTO;
import com.health.entity.Categories;
import com.health.entity.KnowledgeVideos;
import com.health.service.CategoriesService;
import com.health.service.KnowledgeCardsService;
import com.health.service.KnowledgeVideosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: HealthCardController
 * @Description: 健康科普区
 * @Date: 2025-06-03 16:07
 * @Version: 1.0
 */
@Slf4j
@RestController
@Tag(name = "健康科普区接口", description = "与健康科普区相关的操作接口")
@RequestMapping("/api/HealthScience")
@RequiredArgsConstructor
public class HealthScienceController {
    @Autowired
    private KnowledgeCardsService knowledgeCardsService;
    @Autowired
    private CategoriesService categoriesService;
    @Autowired
    private KnowledgeVideosService knowledgeVideosService;
    @Operation(summary = "获取(卡片)健康科普区列表", description = "根据分页、分类、排序等条件获取文章列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取",
                    content = @Content(schema = @Schema(implementation = Page.class)))
    })
    @GetMapping("/getAllKnowledgeCards")
    public ResponseEntity<Result<PageResult<KnowledgeCardDTO>>> getAllKnowledgeCards(
            @RequestParam(defaultValue = "1") int categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,  // 修改默认值为6
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(required = false) String searchKeyword
    ){
        PageResult<KnowledgeCardDTO> pageResult = knowledgeCardsService.getAllKnowledgeCards(
                categoryId,page,size,sortField,sortDirection,searchKeyword);
        return ResponseEntity.ok(Result.success(pageResult));
    }

    @Operation(summary = "获取(视频)健康科普区列表", description = "根据分页、分类、排序等条件获取文章列表")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取",
                    content = @Content(schema = @Schema(implementation = Page.class)))
    })
    @GetMapping("/getAllKnowledgeVideos")
    public ResponseEntity<Result<PageResult<KnowledgeVideos>>> getAllKnowledgeVideos(
            @RequestParam(defaultValue = "1") int categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(required = false) String searchKeyword
    ){
        PageResult<KnowledgeVideos> pageResult = knowledgeVideosService.getAllKnowledgeVideos(
                categoryId,page,size,sortField,sortDirection,searchKeyword);
        return ResponseEntity.ok(Result.success(pageResult));
    }
    @Operation(summary = "获取健康科普分类", description = "获取健康科普分类")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "成功获取",
                    content = @Content(schema = @Schema(implementation = Page.class)))
    })
    @GetMapping("/getAllCategories")
    public ResponseEntity<Result<List<Categories>>> getAllCategories(

    ){
        List<Categories> list = categoriesService.getAllCategories();
        return ResponseEntity.ok(Result.success(list));
    }
    
    /**
     * 更新视频时长
     */
    @Operation(summary = "更新视频时长", description = "根据视频ID更新视频时长，自动识别并持久化到数据库")
    @PutMapping("/updateVideoDuration/{videoId}")
    public ResponseEntity<Result<KnowledgeVideos>> updateVideoDuration(
            @PathVariable Long videoId,
            @RequestParam String duration
    ) {
        try {
            KnowledgeVideos video = knowledgeVideosService.updateVideoDuration(videoId, duration);
            return ResponseEntity.ok(Result.success(video, "视频时长更新成功"));
        } catch (Exception e) {
            log.error("更新视频时长失败", e);
            return ResponseEntity.ok(Result.error("更新视频时长失败: " + e.getMessage()));
        }
    }
}