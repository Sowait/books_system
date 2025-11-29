package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.books.entity.Book;
import com.books.entity.Category;
import com.books.mapper.BookMapper;
import com.books.mapper.CategoryMapper;
import com.books.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private BookMapper bookMapper;

    @Override
    public List<Category> getCategoryList() {
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        wrapper.orderByAsc("sort_order");
        return list(wrapper);
    }

    @Override
    public List<Category> getCategoryTree() {
        List<Category> allCategories = getCategoryList();
        return buildCategoryTree(allCategories, 0L);
    }

    private List<Category> buildCategoryTree(List<Category> categories, Long parentId) {
        return categories.stream()
                .filter(category -> Objects.equals(category.getParentId(), parentId))
                .peek(category -> {
                    List<Category> children = buildCategoryTree(categories, category.getId());
                    category.setChildren(children);
                })
                .collect(Collectors.toList());
    }

    @Override
    public Page<Category> getCategoryPage(Integer current, Integer size, String keyword) {
        Page<Category> page = new Page<>(current, size);
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("name", keyword)
                    .or().like("description", keyword));
        }
        
        wrapper.orderByAsc("sort_order");
        return page(page, wrapper);
    }

    @Override
    public boolean createCategory(Category category) {
        // 检查分类名称是否重复
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("name", category.getName());
        if (count(wrapper) > 0) {
            return false;
        }
        
        // 设置默认值
        if (category.getStatus() == null) {
            category.setStatus(1);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        
        return save(category);
    }

    @Override
    public boolean updateCategory(Category category) {
        // 检查分类名称是否重复（排除自己）
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("name", category.getName());
        wrapper.ne("id", category.getId());
        if (count(wrapper) > 0) {
            return false;
        }
        
        // 不能将父分类设置为自己或自己的子分类
        if (category.getParentId() != null && !Objects.equals(category.getParentId(), 0L)) {
            if (Objects.equals(category.getId(), category.getParentId())) {
                return false;
            }
            
            // 检查是否设置为自己的子分类
            List<Long> childIds = getChildCategoryIds(category.getId());
            if (childIds.contains(category.getParentId())) {
                return false;
            }
        }
        
        return updateById(category);
    }

    private List<Long> getChildCategoryIds(Long parentId) {
        List<Long> childIds = new ArrayList<>();
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", parentId);
        List<Category> children = list(wrapper);
        
        for (Category child : children) {
            childIds.add(child.getId());
            childIds.addAll(getChildCategoryIds(child.getId()));
        }
        
        return childIds;
    }

    @Override
    public boolean deleteCategory(Long id) {
        // 检查是否有子分类
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        wrapper.eq("parent_id", id);
        if (count(wrapper) > 0) {
            return false;
        }
        
        // 检查是否有图书使用此分类
        if (bookMapper.selectCount(new QueryWrapper<Book>().eq("category_id", id)) > 0) {
            return false;
        }
        
        return removeById(id);
    }

    @Override
    public boolean updateCategoryStatus(Long id, Integer status) {
        Category category = new Category();
        category.setId(id);
        category.setStatus(status);
        return updateById(category);
    }

    @Override
    public Map<String, Object> getCategoryStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总分类数
        QueryWrapper<Category> wrapper = new QueryWrapper<>();
        stats.put("totalCategories", count(wrapper));
        
        // 启用分类数
        wrapper.eq("status", 1);
        stats.put("activeCategories", count(wrapper));
        
        // 一级分类数
        wrapper.clear();
        wrapper.eq("parent_id", 0);
        stats.put("topLevelCategories", count(wrapper));
        
        // 各分类下的图书数量
        List<Map<String, Object>> categoryBookCounts = baseMapper.getCategoryBookCounts();
        stats.put("categoryBookCounts", categoryBookCounts);
        
        return stats;
    }
}