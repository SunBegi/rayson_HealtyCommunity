package com.health.service;

import com.health.common.PageResult;
import com.health.entity.Categories;
import com.health.repository.CategoriesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * @Author: 黄日盛
 * @ClassName: CategoriesService
 * @Description: 健康科普分类业务层
 * @Date: 2025-06-03 20:09
 * @Version: 1.0
 */
@Service
public class CategoriesService {

    @Autowired
    CategoriesRepository categoriesRepository;
    
    public List<Categories> getAllCategories() {
        return categoriesRepository.findAll();
    }
    
    /**
     * 根据ID获取分类
     */
    public Categories getCategoryById(Integer id) {
        Optional<Categories> category = categoriesRepository.findById(id);
        return category.orElse(null);
    }
    
    /**
     * 保存分类
     */
    public Categories saveCategory(Categories category) {
        return categoriesRepository.save(category);
    }
    
    /**
     * 删除分类
     */
    @Transactional
    public void deleteCategory(Integer id) {
        categoriesRepository.deleteById(id);
    }
    
    /**
     * 检查分类名称是否存在
     */
    public boolean existsByName(String name) {
        return categoriesRepository.existsByName(name);
    }
    
    /**
     * 根据名称查找分类
     */
    public Categories findByName(String name) {
        Optional<Categories> category = categoriesRepository.findByName(name);
        return category.orElse(null);
    }
}