package com.books.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.books.entity.RecoBehaviorEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface RecoBehaviorEventMapper extends BaseMapper<RecoBehaviorEvent> {

    @Select("<script>" +
            "SELECT " +
            "  b.id AS bookId, " +
            "  b.title AS title, " +
            "  b.author AS author, " +
            "  c.name AS categoryName, " +
            "  b.age_range AS ageRange, " +
            "  COALESCE(SUM(CASE WHEN e.event_type = 'VIEW' THEN 1 ELSE 0 END), 0) AS clicks, " +
            "  GREATEST(" +
            "    COALESCE(SUM(CASE WHEN e.event_type = 'COLLECT' THEN 1 ELSE 0 END), 0), " +
            "    (" +
            "      SELECT COUNT(1) FROM user_behaviors ub " +
            "      WHERE ub.book_id = b.id AND ub.behavior_type = 'COLLECT' " +
            "      <if test='userId != null'> AND ub.user_id = #{userId} </if> " +
            "      <if test='fromTime != null'> AND ub.created_at <![CDATA[>=]]> #{fromTime} </if> " +
            "      <if test='toTime != null'> AND ub.created_at <![CDATA[<=]]> #{toTime} </if> " +
            "    )" +
            "  ) AS favorites, " +
            "  COALESCE(SUM(CASE WHEN e.event_type = 'PURCHASE' THEN 1 ELSE 0 END), 0) AS orders, " +
            "  GREATEST(" +
            "    COALESCE(SUM(CASE WHEN e.event_type = 'COMMENT' THEN 1 ELSE 0 END), 0), " +
            "    (" +
            "      SELECT COUNT(1) FROM comments cm " +
            "      WHERE cm.book_id = b.id AND cm.status = 1 " +
            "      <if test='userId != null'> AND cm.user_id = #{userId} </if> " +
            "      <if test='fromTime != null'> AND cm.created_at <![CDATA[>=]]> #{fromTime} </if> " +
            "      <if test='toTime != null'> AND cm.created_at <![CDATA[<=]]> #{toTime} </if> " +
            "    )" +
            "  ) AS comments, " +
            "  b.price AS price " +
            "FROM books b " +
            "LEFT JOIN categories c ON c.id = b.category_id " +
            "LEFT JOIN reco_behavior_events e ON e.book_id = b.id " +
            "  AND e.event_type IN ('VIEW', 'COLLECT', 'PURCHASE', 'COMMENT') " +
            "  <if test='userId != null'> AND e.user_id = #{userId} </if> " +
            "  <if test='fromTime != null'> AND e.created_at <![CDATA[>=]]> #{fromTime} </if> " +
            "  <if test='toTime != null'> AND e.created_at <![CDATA[<=]]> #{toTime} </if> " +
            "WHERE b.id IN (" +
            "  SELECT DISTINCT e2.book_id FROM reco_behavior_events e2 " +
            "  WHERE e2.book_id IS NOT NULL " +
            "    AND e2.event_type IN ('VIEW', 'COLLECT', 'PURCHASE', 'COMMENT') " +
            "    <if test='userId != null'> AND e2.user_id = #{userId} </if> " +
            "    <if test='fromTime != null'> AND e2.created_at <![CDATA[>=]]> #{fromTime} </if> " +
            "    <if test='toTime != null'> AND e2.created_at <![CDATA[<=]]> #{toTime} </if> " +
            "  UNION " +
            "  SELECT DISTINCT ub2.book_id FROM user_behaviors ub2 " +
            "  WHERE ub2.book_id IS NOT NULL AND ub2.behavior_type = 'COLLECT' " +
            "    <if test='userId != null'> AND ub2.user_id = #{userId} </if> " +
            "    <if test='fromTime != null'> AND ub2.created_at <![CDATA[>=]]> #{fromTime} </if> " +
            "    <if test='toTime != null'> AND ub2.created_at <![CDATA[<=]]> #{toTime} </if> " +
            "  UNION " +
            "  SELECT DISTINCT cm2.book_id FROM comments cm2 " +
            "  WHERE cm2.book_id IS NOT NULL AND cm2.status = 1 " +
            "    <if test='userId != null'> AND cm2.user_id = #{userId} </if> " +
            "    <if test='fromTime != null'> AND cm2.created_at <![CDATA[>=]]> #{fromTime} </if> " +
            "    <if test='toTime != null'> AND cm2.created_at <![CDATA[<=]]> #{toTime} </if> " +
            ") " +
            "GROUP BY b.id, b.title, b.author, c.name, b.age_range, b.price " +
            "ORDER BY clicks DESC, favorites DESC, orders DESC, comments DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<Map<String, Object>> getRecoBookStats(@Param("userId") Long userId,
                                              @Param("fromTime") LocalDateTime fromTime,
                                              @Param("toTime") LocalDateTime toTime,
                                              @Param("limit") Integer limit);

    @Select("<script>" +
            "SELECT " +
            "  e.payload AS keyword, " +
            "  'SEARCH' AS keywordType, " +
            "  COUNT(1) AS cnt " +
            "FROM reco_behavior_events e " +
            "WHERE e.event_type = 'SEARCH' " +
            "  AND e.payload IS NOT NULL AND e.payload != '' " +
            "  <if test='userId != null'> AND e.user_id = #{userId} </if> " +
            "  <if test='fromTime != null'> AND e.created_at <![CDATA[>=]]> #{fromTime} </if> " +
            "  <if test='toTime != null'> AND e.created_at <![CDATA[<=]]> #{toTime} </if> " +
            "GROUP BY e.payload " +
            "ORDER BY COUNT(1) DESC " +
            "LIMIT #{limit}" +
            "</script>")
    List<Map<String, Object>> getTopSearchKeywords(@Param("userId") Long userId,
                                                  @Param("fromTime") LocalDateTime fromTime,
                                                  @Param("toTime") LocalDateTime toTime,
                                                  @Param("limit") Integer limit);
}
