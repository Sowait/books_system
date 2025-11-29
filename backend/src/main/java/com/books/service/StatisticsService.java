package com.books.service;

import java.util.Map;

public interface StatisticsService {
    
    /**
     * 获取系统概览统计
     */
    Map<String, Object> getSystemOverview();
    
    /**
     * 获取用户统计信息
     */
    Map<String, Object> getUserStatistics(String startDate, String endDate);
    
    /**
     * 获取图书统计信息
     */
    Map<String, Object> getBookStatistics(String startDate, String endDate);
    
    /**
     * 获取订单统计信息
     */
    Map<String, Object> getOrderStatistics(String startDate, String endDate);
    
    /**
     * 获取分类统计信息
     */
    Map<String, Object> getCategoryStatistics();
    
    /**
     * 获取阅读统计信息
     */
    Map<String, Object> getReadingStatistics(String startDate, String endDate, Long userId);
    
    /**
     * 获取用户行为统计信息
     */
    Map<String, Object> getBehaviorStatistics(String startDate, String endDate, Long userId);
    
    /**
     * 获取热门图书
     */
    Map<String, Object> getPopularBooks(Integer days, Integer limit);
    
    /**
     * 获取活跃用户
     */
    Map<String, Object> getActiveUsers(Integer days, Integer limit);
    
    /**
     * 获取销售趋势
     */
    Map<String, Object> getSalesTrend(String startDate, String endDate);
    
    /**
     * 获取用户增长趋势
     */
    Map<String, Object> getUserGrowth(String startDate, String endDate);
    
    /**
     * 获取阅读时间分布
     */
    Map<String, Object> getReadingTimeDistribution(String startDate, String endDate, Long userId);
    
    /**
     * 获取年龄分布
     */
    Map<String, Object> getAgeDistribution();
    
    /**
     * 获取家长子女统计
     */
    Map<String, Object> getParentChildStatistics();
    
    /**
     * 获取推荐书单统计
     */
    Map<String, Object> getRecommendationStatistics();
    
    /**
     * 导出统计数据
     */
    String exportStatistics(String type, String startDate, String endDate);
}