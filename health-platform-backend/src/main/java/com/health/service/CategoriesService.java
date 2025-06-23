package com.health.service;

import com.health.common.PageResult;
import com.health.entity.Categories;
import com.health.repository.CategoriesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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
}