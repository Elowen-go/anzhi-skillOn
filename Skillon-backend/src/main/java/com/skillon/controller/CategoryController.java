package com.skillon.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.skillon.entity.Category;
import com.skillon.entity.Response;
import com.skillon.entity.dto.CategoryTreeNode;
import com.skillon.annotation.RateLimit;
import com.skillon.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 分类控制器
 * 管理分类的增删改查，使用Redis缓存分类数据
 */
@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取所有分类
     * 使用Redis缓存，限IP限流：60秒内最多30次请求
     * @param name 分类名称（可选，用于搜索）
     * @return 分类实体列表或错误信息
     */
    @GetMapping
    @Cacheable(value = "categories", key = "'all:' + #name")
    @RateLimit(window = 60, limit = 30)
    public Response<List<Category>> getAllCategories(@RequestParam(required = false) String name) {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            queryWrapper.like("name", name);
        }
        queryWrapper.orderByAsc("sort");
        List<Category> categories = categoryService.list(queryWrapper);
        return Response.success(categories);
    }

    /**
     * 获取树形结构分类
     * 使用Redis缓存，限IP限流：60秒内最多30次请求
     * @return 树形结构分类列表
     */
    @GetMapping("/tree")
    @Cacheable(value = "categories", key = "'tree'")
    @RateLimit(window = 60, limit = 30)
    public Response<List<CategoryTreeNode>> getCategoryTree() {
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("sort");
        List<Category> allCategories = categoryService.list(queryWrapper);
        
        // 转换为树形结构
        List<CategoryTreeNode> allNodes = allCategories.stream()
            .map(CategoryTreeNode::new)
            .collect(Collectors.toList());
        
        // 构建树
        List<CategoryTreeNode> rootNodes = new ArrayList<>();
        for (CategoryTreeNode node : allNodes) {
            if (node.getParentId() == null || node.getParentId() == 0) {
                rootNodes.add(node);
            } else {
                for (CategoryTreeNode parent : allNodes) {
                    if (parent.getId().equals(node.getParentId())) {
                        parent.getChildren().add(node);
                        break;
                    }
                }
            }
        }
        
        return Response.success(rootNodes);
    }

    /**
     * 获取分类详情
     * 使用Redis缓存，限IP限流：60秒内最多30次请求
     * @param id 分类ID
     * @return 分类实体或错误信息
     */
    @GetMapping("/{id}")
    @Cacheable(value = "categories", key = "'category:' + #id")
    @RateLimit(window = 60, limit = 30)
    public Response<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        return Response.success(category);
    }

    /**
     * 创建分类
     * 创建后清除所有分类缓存
     * @param category 分类实体
     * @return 创建后的分类实体
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = "categories", allEntries = true)
    public Response<Category> createCategory(@RequestBody Category category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        boolean result = categoryService.save(category);
        if (result) {
            return Response.success(category);
        }
        return Response.error("创建分类失败");
    }

    /**
     * 更新分类
     * 更新后清除所有分类缓存
     * @param id 分类ID
     * @param category 分类实体
     * @return 更新后的分类实体
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = "categories", allEntries = true)
    public Response<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        category.setUpdateTime(LocalDateTime.now());
        boolean result = categoryService.updateById(category);
        if (result) {
            return Response.success(category);
        }
        return Response.error("更新分类失败");
    }

    /**
     * 删除分类
     * 删除后清除所有分类缓存
     * @param id 分类ID
     * @return 是否删除成功
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @CacheEvict(value = "categories", allEntries = true)
    public Response<Boolean> deleteCategory(@PathVariable Long id) {
        boolean result = categoryService.removeById(id);
        return Response.success(result);
    }
}
