package com.health.controller.admin;

import com.health.common.Result;
import com.health.entity.Categories;
import com.health.service.CategoriesService;
import com.health.service.KnowledgeCardsService;
import com.health.service.KnowledgeVideosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 简化的分类管理控制器
 * 提供分类的基本管理功能
 */
@Slf4j
@RestController
@Tag(name = "分类管理接口", description = "健康分类的管理操作接口")
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class SimpleCategoryController {

    @Autowired
    private CategoriesService categoriesService;
    
    @Autowired
    private KnowledgeCardsService knowledgeCardsService;
    
    @Autowired
    private KnowledgeVideosService knowledgeVideosService;

    @Operation(summary = "获取所有分类", description = "获取所有健康分类列表")
    @GetMapping("/list")
    public ResponseEntity<Result> getAllCategories() {
        try {
            List<Categories> categories = categoriesService.getAllCategories();
            return ResponseEntity.ok(Result.success(categories));
        } catch (Exception e) {
            log.error("获取分类列表失败", e);
            return ResponseEntity.ok(Result.error("获取分类列表失败: " + e.getMessage()));
        }
    }

    @Operation(summary = "获取分类详情", description = "获取分类及其关联数据统计")
    @GetMapping("/{id}/details")
    public ResponseEntity<Result> getCategoryDetails(@PathVariable Integer id) {
        try {
            Categories category = categoriesService.getCategoryById(id);
            if (category == null) {
                return ResponseEntity.ok(Result.error("分类不存在"));
            }

            // 统计关联数据
            long cardCount = knowledgeCardsService.getCardCountByCategoryId(id);
            long videoCount = knowledgeVideosService.getVideoCountByCategoryId(id);

            Map<String, Object> details = new HashMap<>();
            details.put("category", category);
            details.put("cardCount", cardCount);
            details.put("videoCount", videoCount);

            return ResponseEntity.ok(Result.success(details));
        } catch (Exception e) {
            log.error("获取分类详情失败", e);
            return ResponseEntity.ok(Result.error("获取分类详情失败: " + e.getMessage()));
        }
    }

    @Operation(summary = "添加分类", description = "添加新的健康分类")
    @PostMapping("/add")
    public ResponseEntity<Result> addCategory(@RequestBody Categories category) {
        try {
            if (category.getName() == null || category.getName().trim().isEmpty()) {
                return ResponseEntity.ok(Result.error("分类名称不能为空"));
            }

            // 检查分类名称是否已存在
            if (categoriesService.existsByName(category.getName())) {
                return ResponseEntity.ok(Result.error("分类名称已存在"));
            }

            Categories savedCategory = categoriesService.saveCategory(category);
            return ResponseEntity.ok(Result.success(savedCategory));
        } catch (Exception e) {
            log.error("添加分类失败", e);
            return ResponseEntity.ok(Result.error("添加分类失败: " + e.getMessage()));
        }
    }

    @Operation(summary = "更新分类", description = "更新分类信息")
    @PutMapping("/{id}/update")
    public ResponseEntity<Result> updateCategory(@PathVariable Integer id, @RequestBody Categories category) {
        try {
            Categories existingCategory = categoriesService.getCategoryById(id);
            if (existingCategory == null) {
                return ResponseEntity.ok(Result.error("分类不存在"));
            }

            if (category.getName() == null || category.getName().trim().isEmpty()) {
                return ResponseEntity.ok(Result.error("分类名称不能为空"));
            }

            // 检查新名称是否与其他分类重复
            if (!existingCategory.getName().equals(category.getName()) && 
                categoriesService.existsByName(category.getName())) {
                return ResponseEntity.ok(Result.error("分类名称已存在"));
            }

            existingCategory.setName(category.getName());
            Categories updatedCategory = categoriesService.saveCategory(existingCategory);
            return ResponseEntity.ok(Result.success(updatedCategory));
        } catch (Exception e) {
            log.error("更新分类失败", e);
            return ResponseEntity.ok(Result.error("更新分类失败: " + e.getMessage()));
        }
    }

    @Operation(summary = "删除分类", description = "删除分类及其关联数据")
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Result> deleteCategory(@PathVariable Integer id, 
                                                @RequestParam(defaultValue = "false") boolean forceDelete) {
        try {
            Categories category = categoriesService.getCategoryById(id);
            if (category == null) {
                return ResponseEntity.ok(Result.error("分类不存在"));
            }

            // 检查是否有关联数据
            long cardCount = knowledgeCardsService.getCardCountByCategoryId(id);
            long videoCount = knowledgeVideosService.getVideoCountByCategoryId(id);

            if (cardCount > 0 || videoCount > 0) {
                if (!forceDelete) {
                    return ResponseEntity.ok(Result.error(
                        String.format("该分类下还有 %d 个卡片和 %d 个视频，无法删除。如需强制删除，请设置 forceDelete=true", 
                        cardCount, videoCount)));
                }

                // 强制删除：先删除关联数据
                log.warn("强制删除分类 {} 及其关联数据", category.getName());
                knowledgeCardsService.deleteByCategoryId(id);
                knowledgeVideosService.deleteByCategoryId(id);
            }

            categoriesService.deleteCategory(id);
            return ResponseEntity.ok(Result.success("分类删除成功"));
        } catch (Exception e) {
            log.error("删除分类失败", e);
            return ResponseEntity.ok(Result.error("删除分类失败: " + e.getMessage()));
        }
    }

    @Operation(summary = "检查分类名称", description = "检查分类名称是否可用")
    @GetMapping("/check-name")
    public ResponseEntity<Result> checkCategoryName(@RequestParam String name, 
                                                   @RequestParam(required = false) Integer excludeId) {
        try {
            boolean exists = categoriesService.existsByName(name);
            if (excludeId != null) {
                // 排除当前分类
                Categories currentCategory = categoriesService.getCategoryById(excludeId);
                if (currentCategory != null && currentCategory.getName().equals(name)) {
                    exists = false;
                }
            }
            return ResponseEntity.ok(Result.success(Map.of("available", !exists)));
        } catch (Exception e) {
            log.error("检查分类名称失败", e);
            return ResponseEntity.ok(Result.error("检查分类名称失败: " + e.getMessage()));
        }
    }
}
