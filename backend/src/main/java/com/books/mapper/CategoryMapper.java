package com.books.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.books.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
    
    @Select("SELECT c.id, c.name, COUNT(b.id) as book_count " +
            "FROM categories c " +
            "LEFT JOIN books b ON c.id = b.category_id " +
            "WHERE c.status = 1 " +
            "GROUP BY c.id, c.name " +
            "ORDER BY book_count DESC")
    List<Map<String, Object>> getCategoryBookCounts();
}