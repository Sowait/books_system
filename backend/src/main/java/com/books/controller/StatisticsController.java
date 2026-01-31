package com.books.controller;

import com.books.common.Result;
import com.books.entity.RecoBehaviorEvent;
import com.books.entity.RecoWeightConfig;
import com.books.mapper.RecoBehaviorEventMapper;
import com.books.mapper.RecoUserKeywordDailyMapper;
import com.books.mapper.RecoWeightConfigMapper;
import com.books.mapper.UserBehaviorMapper;
import com.books.service.RecoAnalyticsService;
import com.books.service.StatisticsService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private RecoAnalyticsService recoAnalyticsService;

    @Autowired
    private RecoWeightConfigMapper recoWeightConfigMapper;

    @Autowired
    private RecoUserKeywordDailyMapper recoUserKeywordDailyMapper;

    @Autowired
    private RecoBehaviorEventMapper recoBehaviorEventMapper;

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getSystemOverview() {
        Map<String, Object> overview = statisticsService.getSystemOverview();
        return Result.success(overview);
    }

    @GetMapping("/user-stats")
    public Result<Map<String, Object>> getUserStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> userStats = statisticsService.getUserStatistics(startDate, endDate);
        return Result.success(userStats);
    }

    @GetMapping("/book-stats")
    public Result<Map<String, Object>> getBookStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> bookStats = statisticsService.getBookStatistics(startDate, endDate);
        return Result.success(bookStats);
    }

    @GetMapping("/order-stats")
    public Result<Map<String, Object>> getOrderStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> orderStats = statisticsService.getOrderStatistics(startDate, endDate);
        return Result.success(orderStats);
    }

    @GetMapping("/category-stats")
    public Result<Map<String, Object>> getCategoryStatistics() {
        Map<String, Object> categoryStats = statisticsService.getCategoryStatistics();
        return Result.success(categoryStats);
    }

    @GetMapping("/reading-stats")
    public Result<Map<String, Object>> getReadingStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long userId) {
        Map<String, Object> readingStats = statisticsService.getReadingStatistics(startDate, endDate, userId);
        return Result.success(readingStats);
    }

    @GetMapping("/behavior-stats")
    public Result<Map<String, Object>> getBehaviorStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long userId) {
        Map<String, Object> behaviorStats = statisticsService.getBehaviorStatistics(startDate, endDate, userId);
        return Result.success(behaviorStats);
    }

    @GetMapping("/popular-books")
    public Result<Map<String, Object>> getPopularBooks(
            @RequestParam(defaultValue = "7") Integer days,
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> popularBooks = statisticsService.getPopularBooks(days, limit);
        return Result.success(popularBooks);
    }

    @GetMapping("/active-users")
    public Result<Map<String, Object>> getActiveUsers(
            @RequestParam(defaultValue = "7") Integer days,
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> activeUsers = statisticsService.getActiveUsers(days, limit);
        return Result.success(activeUsers);
    }

    @GetMapping("/sales-trend")
    public Result<Map<String, Object>> getSalesTrend(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> salesTrend = statisticsService.getSalesTrend(startDate, endDate);
        return Result.success(salesTrend);
    }

    @GetMapping("/user-growth")
    public Result<Map<String, Object>> getUserGrowth(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        Map<String, Object> userGrowth = statisticsService.getUserGrowth(startDate, endDate);
        return Result.success(userGrowth);
    }

    @GetMapping("/reading-time-distribution")
    public Result<Map<String, Object>> getReadingTimeDistribution(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Long userId) {
        Map<String, Object> distribution = statisticsService.getReadingTimeDistribution(startDate, endDate, userId);
        return Result.success(distribution);
    }

    @GetMapping("/age-distribution")
    public Result<Map<String, Object>> getAgeDistribution() {
        Map<String, Object> ageDistribution = statisticsService.getAgeDistribution();
        return Result.success(ageDistribution);
    }

    @GetMapping("/parent-child-stats")
    public Result<Map<String, Object>> getParentChildStatistics() {
        Map<String, Object> parentChildStats = statisticsService.getParentChildStatistics();
        return Result.success(parentChildStats);
    }

    @GetMapping("/recommendation-stats")
    public Result<Map<String, Object>> getRecommendationStatistics() {
        Map<String, Object> recommendationStats = statisticsService.getRecommendationStatistics();
        return Result.success(recommendationStats);
    }

    @GetMapping("/reco/weights")
    public Result<List<Map<String, Object>>> getRecoWeights() {
        List<RecoWeightConfig> configs = recoWeightConfigMapper.selectList(new QueryWrapper<>());
        Map<String, RecoWeightConfig> configMap = new HashMap<>();
        if (configs != null) {
            for (RecoWeightConfig cfg : configs) {
                if (cfg == null || cfg.getSignal() == null) continue;
                configMap.put(cfg.getSignal(), cfg);
            }
        }

        String[] signals = new String[]{"SEARCH", "VIEW", "COLLECT", "PURCHASE", "COMMENT", "RECOMMENDER", "AGE"};
        List<Map<String, Object>> data = new ArrayList<>();
        for (String signal : signals) {
            RecoWeightConfig cfg = configMap.get(signal);
            Map<String, Object> row = new HashMap<>();
            row.put("signal", signal);
            row.put("weight", cfg != null && cfg.getWeight() != null ? cfg.getWeight() : BigDecimal.valueOf(recoAnalyticsService.getWeight(signal)));
            row.put("enabled", cfg != null && cfg.getEnabled() != null ? cfg.getEnabled() : 1);
            row.put("updatedAt", cfg != null ? cfg.getUpdatedAt() : null);
            data.add(row);
        }
        return Result.success(data);
    }

    @GetMapping("/reco/overview")
    public Result<Map<String, Object>> getRecoOverview(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        LocalDateTime fromTime = resolveFromTime(startDate);
        LocalDateTime toTime = resolveToTime(endDate);

        long searches = countRecoEvents("SEARCH", userId, fromTime, toTime);
        long comments = countRecoEvents("COMMENT", userId, fromTime, toTime);

        long clicks = countUserBehaviors("VIEW", userId, fromTime, toTime);
        long favorites = countUserBehaviors("COLLECT", userId, fromTime, toTime);
        long orders = countUserBehaviors("PURCHASE", userId, fromTime, toTime);

        double ctr = searches > 0 ? (clicks * 100.0 / searches) : 0.0;

        Map<String, Object> data = new HashMap<>();
        data.put("searches", searches);
        data.put("clicks", clicks);
        data.put("favorites", favorites);
        data.put("orders", orders);
        data.put("comments", comments);
        data.put("ctr", ctr);
        return Result.success(data);
    }

    @GetMapping("/reco/top-keywords")
    public Result<List<Map<String, Object>>> getRecoTopKeywords(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer limit) {
        int safeLimit = limit != null && limit > 0 ? limit : 20;
        LocalDate fromDay = resolveFromDay(startDate);
        LocalDate toDay = resolveToDay(endDate);

        List<Map<String, Object>> rows;
        if (userId == null) {
            rows = recoUserKeywordDailyMapper.getTopKeywordsAll(fromDay, toDay, safeLimit);
        } else {
            rows = recoUserKeywordDailyMapper.getTopKeywords(userId, fromDay, toDay, safeLimit);
        }

        boolean hasSearch = false;
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                if (row == null) continue;
                Object type = row.get("keywordType");
                if ("SEARCH".equals(type != null ? type.toString() : null)) {
                    hasSearch = true;
                    break;
                }
            }
        }

        if (userId == null || !hasSearch) {
            LocalDateTime fromTime = resolveFromTime(startDate);
            LocalDateTime toTime = resolveToTime(endDate);
            List<Map<String, Object>> searchRows = recoBehaviorEventMapper.getTopSearchKeywords(userId, fromTime, toTime, safeLimit);
            if (rows == null) rows = new ArrayList<>();
            if (searchRows != null && !searchRows.isEmpty()) {
                Set<String> existingKeys = new HashSet<>();
                for (Map<String, Object> row : rows) {
                    if (row == null) continue;
                    String keyword = row.get("keyword") != null ? row.get("keyword").toString() : "";
                    String type = row.get("keywordType") != null ? row.get("keywordType").toString() : "";
                    existingKeys.add(type + "||" + keyword);
                }
                for (Map<String, Object> sr : searchRows) {
                    if (sr == null) continue;
                    String keyword = sr.get("keyword") != null ? sr.get("keyword").toString() : "";
                    String type = sr.get("keywordType") != null ? sr.get("keywordType").toString() : "";
                    String key = type + "||" + keyword;
                    if (existingKeys.contains(key)) continue;
                    rows.add(sr);
                }
            }
        }
        return Result.success(rows);
    }

    @GetMapping("/reco/sentiment-top")
    public Result<Map<String, Object>> getRecoSentimentTop(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer limit) {
        int safeLimit = limit != null && limit > 0 ? limit : 20;
        LocalDate fromDay = resolveFromDay(startDate);
        LocalDate toDay = resolveToDay(endDate);

        List<Map<String, Object>> positive;
        List<Map<String, Object>> negative;
        if (userId == null) {
            positive = recoUserKeywordDailyMapper.getTopSentimentKeywordsAll(fromDay, toDay, 1, safeLimit);
            negative = recoUserKeywordDailyMapper.getTopSentimentKeywordsAll(fromDay, toDay, -1, safeLimit);
        } else {
            positive = recoUserKeywordDailyMapper.getTopSentimentKeywords(userId, fromDay, toDay, 1, safeLimit);
            negative = recoUserKeywordDailyMapper.getTopSentimentKeywords(userId, fromDay, toDay, -1, safeLimit);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("positive", positive != null ? positive : new ArrayList<>());
        data.put("negative", negative != null ? negative : new ArrayList<>());
        return Result.success(data);
    }

    @GetMapping("/reco/book-stats")
    public Result<List<Map<String, Object>>> getRecoBookStats(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer limit) {
        int safeLimit = limit != null && limit > 0 ? limit : 50;
        LocalDateTime fromTime = resolveFromTime(startDate);
        LocalDateTime toTime = resolveToTime(endDate);

        List<Map<String, Object>> rows = recoBehaviorEventMapper.getRecoBookStats(userId, fromTime, toTime, safeLimit);
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                long orders = row != null && row.get("orders") instanceof Number ? ((Number) row.get("orders")).longValue() : 0L;

                BigDecimal price = BigDecimal.ZERO;
                if (row != null && row.get("price") != null) {
                    Object rawPrice = row.get("price");
                    if (rawPrice instanceof BigDecimal) {
                        price = (BigDecimal) rawPrice;
                    } else if (rawPrice instanceof Number) {
                        price = BigDecimal.valueOf(((Number) rawPrice).doubleValue());
                    } else {
                        try {
                            price = new BigDecimal(String.valueOf(rawPrice));
                        } catch (Exception ignored) {
                            price = BigDecimal.ZERO;
                        }
                    }
                }

                BigDecimal amount = orders > 0 ? price.multiply(BigDecimal.valueOf(orders)) : BigDecimal.ZERO;
                if (row != null) {
                    row.put("amount", amount);
                    row.remove("price");
                }
            }
        }
        return Result.success(rows != null ? rows : new ArrayList<>());
    }

    @GetMapping("/export")
    public Result<String> exportStatistics(
            @RequestParam String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        String exportUrl = statisticsService.exportStatistics(type, startDate, endDate);
        return Result.success("导出成功", exportUrl);
    }

    private LocalDate resolveFromDay(String startDate) {
        if (startDate != null && !startDate.trim().isEmpty()) {
            return LocalDate.parse(startDate.trim());
        }
        return LocalDate.now().minusDays(29);
    }

    private LocalDate resolveToDay(String endDate) {
        if (endDate != null && !endDate.trim().isEmpty()) {
            return LocalDate.parse(endDate.trim());
        }
        return null;
    }

    private LocalDateTime resolveFromTime(String startDate) {
        if (startDate != null && !startDate.trim().isEmpty()) {
            return LocalDate.parse(startDate.trim()).atStartOfDay();
        }
        return LocalDateTime.now().minusDays(30);
    }

    private LocalDateTime resolveToTime(String endDate) {
        if (endDate != null && !endDate.trim().isEmpty()) {
            return LocalDate.parse(endDate.trim()).atTime(23, 59, 59);
        }
        return null;
    }

    private long countRecoEvents(String eventType, Long userId, LocalDateTime fromTime, LocalDateTime toTime) {
        QueryWrapper<RecoBehaviorEvent> wrapper = new QueryWrapper<>();
        wrapper.eq("event_type", eventType);
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        if (fromTime != null) {
            wrapper.ge("created_at", fromTime);
        }
        if (toTime != null) {
            wrapper.le("created_at", toTime);
        }
        return recoBehaviorEventMapper.selectCount(wrapper);
    }

    private long countUserBehaviors(String behaviorType, Long userId, LocalDateTime fromTime, LocalDateTime toTime) {
        QueryWrapper<com.books.entity.UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("behavior_type", behaviorType);
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        if (fromTime != null) {
            wrapper.ge("created_at", fromTime);
        }
        if (toTime != null) {
            wrapper.le("created_at", toTime);
        }
        return userBehaviorMapper.selectCount(wrapper);
    }
}
