package com.books.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.books.common.PageResult;
import com.books.common.Result;
import com.books.entity.Category;
import com.books.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public Result<List<Category>> getCategoryList() {
        List<Category> categories = categoryService.getCategoryList();
        return Result.success(categories);
    }

    @GetMapping("/tree")
    public Result<List<Category>> getCategoryTree() {
        List<Category> categoryTree = categoryService.getCategoryTree();
        return Result.success(categoryTree);
    }

    @GetMapping("/page")
    public Result<PageResult<Category>> getCategoryPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<Category> page = categoryService.getCategoryPage(current, size, keyword);
        PageResult<Category> pageResult = PageResult.of(page.getTotal(), page.getRecords(), page.getCurrent(), page.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/detail")
    public Result<Category> getCategoryDetail(@RequestParam Long id) {
        Category category = categoryService.getById(id);
        if (category == null) {
            return Result.error("分类不存在");
        }
        return Result.success(category);
    }

    @PostMapping("/create")
    public Result<String> createCategory(@RequestBody Category category) {
        boolean success = categoryService.createCategory(category);
        if (success) {
            return Result.success("分类创建成功");
        } else {
            return Result.error("分类创建失败");
        }
    }

    @PutMapping("/update")
    public Result<String> updateCategory(@RequestBody Category category) {
        boolean success = categoryService.updateCategory(category);
        if (success) {
            return Result.success("分类更新成功");
        } else {
            return Result.error("分类更新失败");
        }
    }

    @DeleteMapping("/delete")
    public Result<String> deleteCategory(@RequestParam Long id) {
        boolean success = categoryService.deleteCategory(id);
        if (success) {
            return Result.success("分类删除成功");
        } else {
            return Result.error("分类删除失败");
        }
    }

    @PutMapping("/status")
    public Result<String> updateCategoryStatus(
            @RequestParam Long id,
            @RequestParam Integer status) {
        boolean success = categoryService.updateCategoryStatus(id, status);
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getCategoryStats() {
        Map<String, Object> stats = categoryService.getCategoryStats();
        return Result.success(stats);
    }
}