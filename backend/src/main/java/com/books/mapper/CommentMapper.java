package com.books.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.books.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    
    @Select("SELECT AVG(rating) as avgRating FROM comments WHERE status = 1 AND rating IS NOT NULL")
    Map<String, Object> getAverageRating();
    
    @Select("SELECT rating, COUNT(*) as count FROM comments WHERE status = 1 AND rating IS NOT NULL GROUP BY rating ORDER BY rating")
    List<Map<String, Object>> getRatingDistribution();
}