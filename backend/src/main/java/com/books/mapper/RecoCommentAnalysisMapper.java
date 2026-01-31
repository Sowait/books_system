package com.books.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.books.entity.RecoCommentAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.Map;

@Mapper
public interface RecoCommentAnalysisMapper extends BaseMapper<RecoCommentAnalysis> {

    @Select("SELECT COUNT(1) AS cnt, " +
            "COALESCE(SUM(char_len), 0) AS charSum, " +
            "COALESCE(SUM(pos_hit), 0) AS posSum, " +
            "COALESCE(SUM(neg_hit), 0) AS negSum " +
            "FROM reco_comment_analysis " +
            "WHERE user_id = #{userId} AND book_id = #{bookId} AND created_at >= #{fromTime}")
    Map<String, Object> getUserBookCommentAgg(@Param("userId") Long userId,
                                             @Param("bookId") Long bookId,
                                             @Param("fromTime") LocalDateTime fromTime);

    @Select("SELECT COUNT(1) AS cnt, " +
            "COALESCE(SUM(char_len), 0) AS charSum, " +
            "COALESCE(SUM(pos_hit), 0) AS posSum, " +
            "COALESCE(SUM(neg_hit), 0) AS negSum " +
            "FROM reco_comment_analysis " +
            "WHERE book_id = #{bookId} AND created_at >= #{fromTime}")
    Map<String, Object> getBookCommentAgg(@Param("bookId") Long bookId,
                                         @Param("fromTime") LocalDateTime fromTime);
}
