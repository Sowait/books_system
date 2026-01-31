package com.books.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.books.entity.RecoUserKeywordDaily;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper
public interface RecoUserKeywordDailyMapper extends BaseMapper<RecoUserKeywordDaily> {

    @Select({"<script>",
            "SELECT keyword, keyword_type AS keywordType, SUM(cnt) AS cnt ",
            "FROM reco_user_keyword_daily ",
            "WHERE user_id = #{userId} ",
            "  AND day &gt;= #{fromDay} ",
            "  <if test='toDay != null'> AND day &lt;= #{toDay} </if> ",
            "GROUP BY keyword, keyword_type ",
            "ORDER BY SUM(cnt) DESC ",
            "LIMIT #{limit}",
            "</script>"})
    List<Map<String, Object>> getTopKeywords(@Param("userId") Long userId,
                                             @Param("fromDay") LocalDate fromDay,
                                             @Param("toDay") LocalDate toDay,
                                             @Param("limit") Integer limit);

    @Select({"<script>",
            "SELECT keyword, keyword_type AS keywordType, SUM(cnt) AS cnt ",
            "FROM reco_user_keyword_daily ",
            "WHERE day &gt;= #{fromDay} ",
            "  <if test='toDay != null'> AND day &lt;= #{toDay} </if> ",
            "GROUP BY keyword, keyword_type ",
            "ORDER BY SUM(cnt) DESC ",
            "LIMIT #{limit}",
            "</script>"})
    List<Map<String, Object>> getTopKeywordsAll(@Param("fromDay") LocalDate fromDay,
                                                @Param("toDay") LocalDate toDay,
                                                @Param("limit") Integer limit);

    @Select({"<script>",
            "SELECT d.keyword AS keyword, SUM(d.cnt) AS cnt ",
            "FROM reco_user_keyword_daily d ",
            "JOIN reco_sentiment_lexicon l ON l.word = d.keyword AND l.enabled = 1 ",
            "WHERE d.user_id = #{userId} ",
            "  AND d.day &gt;= #{fromDay} ",
            "  <if test='toDay != null'> AND d.day &lt;= #{toDay} </if> ",
            "  AND d.keyword_type = 'COMMENT' ",
            "  AND l.polarity = #{polarity} ",
            "GROUP BY d.keyword ",
            "ORDER BY SUM(d.cnt) DESC ",
            "LIMIT #{limit}",
            "</script>"})
    List<Map<String, Object>> getTopSentimentKeywords(@Param("userId") Long userId,
                                                      @Param("fromDay") LocalDate fromDay,
                                                      @Param("toDay") LocalDate toDay,
                                                      @Param("polarity") Integer polarity,
                                                      @Param("limit") Integer limit);

    @Select({"<script>",
            "SELECT d.keyword AS keyword, SUM(d.cnt) AS cnt ",
            "FROM reco_user_keyword_daily d ",
            "JOIN reco_sentiment_lexicon l ON l.word = d.keyword AND l.enabled = 1 ",
            "WHERE d.day &gt;= #{fromDay} ",
            "  <if test='toDay != null'> AND d.day &lt;= #{toDay} </if> ",
            "  AND d.keyword_type = 'COMMENT' ",
            "  AND l.polarity = #{polarity} ",
            "GROUP BY d.keyword ",
            "ORDER BY SUM(d.cnt) DESC ",
            "LIMIT #{limit}",
            "</script>"})
    List<Map<String, Object>> getTopSentimentKeywordsAll(@Param("fromDay") LocalDate fromDay,
                                                         @Param("toDay") LocalDate toDay,
                                                         @Param("polarity") Integer polarity,
                                                         @Param("limit") Integer limit);
}
