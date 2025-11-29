package com.books.controller;

import com.books.common.Result;
import com.books.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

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

    @GetMapping("/export")
    public Result<String> exportStatistics(
            @RequestParam String type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        String exportUrl = statisticsService.exportStatistics(type, startDate, endDate);
        return Result.success("导出成功", exportUrl);
    }
}