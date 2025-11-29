package com.books.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.books.entity.Category;

import java.util.List;
import java.util.Map;

public interface CategoryService extends IService<Category> {
    
    /**
     * 获取分类列表
     */
    List<Category> getCategoryList();
    
    /**
     * 获取分类树形结构
     */
    List<Category> getCategoryTree();
    
    /**
     * 分页查询分类
     */
    Page<Category> getCategoryPage(Integer current, Integer size, String keyword);
    
    /**
     * 创建分类
     */
    boolean createCategory(Category category);
    
    /**
     * 更新分类
     */
    boolean updateCategory(Category category);
    
    /**
     * 删除分类
     */
    boolean deleteCategory(Long id);
    
    /**
     * 更新分类状态
     */
    boolean updateCategoryStatus(Long id, Integer status);
    
    /**
     * 获取分类统计信息
     */
    Map<String, Object> getCategoryStats();
}