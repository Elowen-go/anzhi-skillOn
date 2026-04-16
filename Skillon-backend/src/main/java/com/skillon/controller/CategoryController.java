package com.skillon.controller;

import com.skillon.entity.Category;
import com.skillon.entity.Response;
import com.skillon.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取所有分类
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param pageSize 搜索关键词
     * @return 分类实体列表或错误信息
     */
    @GetMapping
    public Response<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.list();
        return Response.success(categories);
    }

    /**
     * 获取分类详情
     * @param id 分类ID
     * @return 分类实体或错误信息
     */
    @GetMapping("/{id}")
    public Response<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getById(id);
        return Response.success(category);
    }
}
