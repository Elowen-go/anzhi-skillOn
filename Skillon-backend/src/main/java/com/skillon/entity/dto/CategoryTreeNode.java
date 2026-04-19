package com.skillon.entity.dto;

import com.skillon.entity.Category;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CategoryTreeNode {
    private Long id;
    private String name;
    private Long parentId;
    private Integer level;
    private Integer sort;
    private List<CategoryTreeNode> children = new ArrayList<>();

    public CategoryTreeNode() {}

    public CategoryTreeNode(Category category) {
        this.id = category.getId();
        this.name = category.getName();
        this.parentId = category.getParentId();
        this.level = category.getLevel();
        this.sort = category.getSort();
    }
}
