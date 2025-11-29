package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.books.entity.*;
import com.books.mapper.*;
import com.books.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private BookMapper bookMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private UserBehaviorMapper userBehaviorMapper;
    
    @Autowired
    private RecommendationListMapper recommendationListMapper;

    @Override
    public Map<String, Object> getSystemOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        // 用户总数
        QueryWrapper<User> userWrapper = new QueryWrapper<>();
        overview.put("totalUsers", userMapper.selectCount(userWrapper));
        
        // 图书总数
        QueryWrapper<Book> bookWrapper = new QueryWrapper<>();
        overview.put("totalBooks", bookMapper.selectCount(bookWrapper));
        
        // 订单总数
        QueryWrapper<Order> orderWrapper = new QueryWrapper<>();
        overview.put("totalOrders", orderMapper.selectCount(orderWrapper));
        
        // 评论总数
        QueryWrapper<Comment> commentWrapper = new QueryWrapper<>();
        overview.put("totalComments", commentMapper.selectCount(commentWrapper));
        
        // 今日新增用户
        QueryWrapper<User> todayUserWrapper = new QueryWrapper<>();
        todayUserWrapper.apply("DATE(created_at) = CURDATE()");
        overview.put("todayNewUsers", userMapper.selectCount(todayUserWrapper));
        
        // 今日订单数
        QueryWrapper<Order> todayOrderWrapper = new QueryWrapper<>();
        todayOrderWrapper.apply("DATE(created_at) = CURDATE()");
        overview.put("todayOrders", orderMapper.selectCount(todayOrderWrapper));
        
        // 今日销售额
        QueryWrapper<Order> todaySalesWrapper = new QueryWrapper<>();
        todaySalesWrapper.apply("DATE(created_at) = CURDATE()");
        todaySalesWrapper.eq("payment_status", 1);
        List<Order> todayOrders = orderMapper.selectList(todaySalesWrapper);
        double todaySales = todayOrders.stream()
                .mapToDouble(order -> order.getTotalAmount() != null ? order.getTotalAmount().doubleValue() : 0.0)
                .sum();
        overview.put("todaySales", todaySales);
        
        return overview;
    }

    @Override
    public Map<String, Object> getUserStatistics(String startDate, String endDate) {
        Map<String, Object> userStats = new HashMap<>();
        
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            wrapper.between("created_at", startDate, endDate);
        }
        
        List<User> users = userMapper.selectList(wrapper);
        
        // 用户总数
        userStats.put("totalUsers", users.size());
        
        // 按角色分组统计
        Map<String, Long> roleStats = users.stream()
                .collect(Collectors.groupingBy(
                    user -> user.getRole() != null ? user.getRole() : "UNKNOWN",
                    Collectors.counting()
                ));
        userStats.put("roleStats", roleStats);
        
        // 按状态分组统计
        Map<String, Long> statusStats = users.stream()
                .collect(Collectors.groupingBy(
                    user -> user.getStatus() == 1 ? "ACTIVE" : "INACTIVE",
                    Collectors.counting()
                ));
        userStats.put("statusStats", statusStats);
        
        return userStats;
    }

    @Override
    public Map<String, Object> getBookStatistics(String startDate, String endDate) {
        Map<String, Object> bookStats = new HashMap<>();
        
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            wrapper.between("created_at", startDate, endDate);
        }
        
        List<Book> books = bookMapper.selectList(wrapper);
        
        // 图书总数
        bookStats.put("totalBooks", books.size());
        
        // 按分类分组统计
        Map<String, Long> categoryStats = books.stream()
                .collect(Collectors.groupingBy(
                    book -> book.getCategoryId() != null ? book.getCategoryId().toString() : "UNCATEGORIZED",
                    Collectors.counting()
                ));
        bookStats.put("categoryStats", categoryStats);
        
        // 平均价格
        double avgPrice = books.stream()
                .filter(book -> book.getPrice() != null)
                .mapToDouble(book -> book.getPrice().doubleValue())
                .average()
                .orElse(0.0);
        bookStats.put("averagePrice", avgPrice);
        
        return bookStats;
    }

    @Override
    public Map<String, Object> getOrderStatistics(String startDate, String endDate) {
        Map<String, Object> orderStats = new HashMap<>();
        
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            wrapper.between("created_at", startDate, endDate);
        }
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        // 订单总数
        orderStats.put("totalOrders", orders.size());
        
        // 按状态分组统计
        Map<String, Long> statusStats = orders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getStatus() != null ? order.getStatus().toString() : "UNKNOWN",
                    Collectors.counting()
                ));
        orderStats.put("statusStats", statusStats);
        
        // 按支付状态分组统计
        Map<String, Long> paymentStats = orders.stream()
                .collect(Collectors.groupingBy(
                    order -> order.getPaymentStatus() == 1 ? "PAID" : "UNPAID",
                    Collectors.counting()
                ));
        orderStats.put("paymentStats", paymentStats);
        
        // 总销售额
        double totalSales = orders.stream()
                .filter(order -> order.getPaymentStatus() == 1 && order.getTotalAmount() != null)
                .mapToDouble(order -> order.getTotalAmount().doubleValue())
                .sum();
        orderStats.put("totalSales", totalSales);
        
        // 平均订单金额
        double avgOrderAmount = orders.stream()
                .filter(order -> order.getTotalAmount() != null)
                .mapToDouble(order -> order.getTotalAmount().doubleValue())
                .average()
                .orElse(0.0);
        orderStats.put("averageOrderAmount", avgOrderAmount);
        
        return orderStats;
    }

    @Override
    public Map<String, Object> getCategoryStatistics() {
        Map<String, Object> categoryStats = new HashMap<>();
        
        List<Category> categories = categoryMapper.selectList(new QueryWrapper<>());
        
        // 分类总数
        categoryStats.put("totalCategories", categories.size());
        
        // 每个分类的图书数量
        Map<String, Long> bookCountByCategory = new HashMap<>();
        for (Category category : categories) {
            QueryWrapper<Book> bookWrapper = new QueryWrapper<>();
            bookWrapper.eq("category_id", category.getId());
            long bookCount = bookMapper.selectCount(bookWrapper);
            bookCountByCategory.put(category.getName(), bookCount);
        }
        categoryStats.put("bookCountByCategory", bookCountByCategory);
        
        return categoryStats;
    }

    @Override
    public Map<String, Object> getReadingStatistics(String startDate, String endDate, Long userId) {
        Map<String, Object> readingStats = new HashMap<>();
        
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("behavior_type", "VIEW");
        if (startDate != null && endDate != null) {
            wrapper.between("created_at", startDate, endDate);
        }
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        
        List<UserBehavior> readingBehaviors = userBehaviorMapper.selectList(wrapper);
        
        // 总阅读次数
        readingStats.put("totalReadings", readingBehaviors.size());
        
        // 总阅读时长（分钟）
        int totalReadingTime = readingBehaviors.stream()
                .filter(behavior -> behavior.getDuration() != null)
                .mapToInt(UserBehavior::getDuration)
                .sum();
        readingStats.put("totalReadingTime", totalReadingTime);
        
        // 平均阅读时长
        double avgReadingTime = readingBehaviors.stream()
                .filter(behavior -> behavior.getDuration() != null)
                .mapToInt(UserBehavior::getDuration)
                .average()
                .orElse(0.0);
        readingStats.put("averageReadingTime", avgReadingTime);
        
        return readingStats;
    }

    @Override
    public Map<String, Object> getBehaviorStatistics(String startDate, String endDate, Long userId) {
        Map<String, Object> behaviorStats = new HashMap<>();
        
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        if (startDate != null && endDate != null) {
            wrapper.between("created_at", startDate, endDate);
        }
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        
        List<UserBehavior> behaviors = userBehaviorMapper.selectList(wrapper);
        
        // 总行为次数
        behaviorStats.put("totalBehaviors", behaviors.size());
        
        // 按行为类型分组统计
        Map<String, Long> typeStats = behaviors.stream()
                .collect(Collectors.groupingBy(
                    behavior -> behavior.getBehaviorType() != null ? behavior.getBehaviorType() : "UNKNOWN",
                    Collectors.counting()
                ));
        behaviorStats.put("typeStats", typeStats);
        
        return behaviorStats;
    }

    @Override
    public Map<String, Object> getPopularBooks(Integer days, Integer limit) {
        Map<String, Object> popularBooks = new HashMap<>();
        
        // 这里需要实现基于用户行为的图书热度统计
        // 暂时返回模拟数据
        List<Map<String, Object>> books = new ArrayList<>();
        for (int i = 1; i <= limit; i++) {
            Map<String, Object> book = new HashMap<>();
            book.put("id", i);
            book.put("title", "热门图书" + i);
            book.put("viewCount", 100 - i * 5);
            book.put("likeCount", 50 - i * 3);
            books.add(book);
        }
        
        popularBooks.put("books", books);
        return popularBooks;
    }

    @Override
    public Map<String, Object> getActiveUsers(Integer days, Integer limit) {
        Map<String, Object> activeUsers = new HashMap<>();
        
        // 这里需要实现用户活跃度统计
        // 暂时返回模拟数据
        List<Map<String, Object>> users = new ArrayList<>();
        for (int i = 1; i <= limit; i++) {
            Map<String, Object> user = new HashMap<>();
            user.put("id", i);
            user.put("username", "活跃用户" + i);
            user.put("activityScore", 100 - i * 5);
            users.add(user);
        }
        
        activeUsers.put("users", users);
        return activeUsers;
    }

    @Override
    public Map<String, Object> getSalesTrend(String startDate, String endDate) {
        Map<String, Object> salesTrend = new HashMap<>();
        
        // 这里需要实现销售趋势统计
        // 暂时返回模拟数据
        List<Map<String, Object>> trend = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        
        for (int i = 6; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_MONTH, -i);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", sdf.format(cal.getTime()));
            dayData.put("sales", Math.random() * 1000 + 500);
            dayData.put("orderCount", (int)(Math.random() * 50 + 10));
            trend.add(dayData);
        }
        
        salesTrend.put("trend", trend);
        return salesTrend;
    }

    @Override
    public Map<String, Object> getUserGrowth(String startDate, String endDate) {
        Map<String, Object> userGrowth = new HashMap<>();
        
        // 这里需要实现用户增长趋势统计
        // 暂时返回模拟数据
        List<Map<String, Object>> growth = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        
        for (int i = 6; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_MONTH, -i);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", sdf.format(cal.getTime()));
            dayData.put("newUsers", (int)(Math.random() * 20 + 5));
            growth.add(dayData);
        }
        
        userGrowth.put("growth", growth);
        return userGrowth;
    }

    @Override
    public Map<String, Object> getReadingTimeDistribution(String startDate, String endDate, Long userId) {
        Map<String, Object> distribution = new HashMap<>();
        
        // 这里需要实现阅读时间分布统计
        // 暂时返回模拟数据
        Map<String, Integer> timeDistribution = new HashMap<>();
        timeDistribution.put("0-30分钟", 25);
        timeDistribution.put("30-60分钟", 35);
        timeDistribution.put("1-2小时", 28);
        timeDistribution.put("2小时以上", 12);
        
        distribution.put("distribution", timeDistribution);
        return distribution;
    }

    @Override
    public Map<String, Object> getAgeDistribution() {
        Map<String, Object> ageDistribution = new HashMap<>();
        
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.isNotNull("age_range");
        List<User> users = userMapper.selectList(wrapper);
        
        Map<String, Long> distribution = users.stream()
                .collect(Collectors.groupingBy(
                    user -> user.getAgeRange() != null ? user.getAgeRange() : "UNKNOWN",
                    Collectors.counting()
                ));
        
        ageDistribution.put("distribution", distribution);
        return ageDistribution;
    }

    @Override
    public Map<String, Object> getParentChildStatistics() {
        Map<String, Object> parentChildStats = new HashMap<>();
        
        // 家长数量
        QueryWrapper<User> parentWrapper = new QueryWrapper<>();
        parentWrapper.eq("role", "PARENT");
        long parentCount = userMapper.selectCount(parentWrapper);
        
        // 子账户数量
        QueryWrapper<User> childWrapper = new QueryWrapper<>();
        childWrapper.eq("role", "CHILD");
        long childCount = userMapper.selectCount(childWrapper);
        
        parentChildStats.put("parentCount", parentCount);
        parentChildStats.put("childCount", childCount);
        parentChildStats.put("averageChildrenPerParent", parentCount > 0 ? (double) childCount / parentCount : 0.0);
        
        return parentChildStats;
    }

    @Override
    public Map<String, Object> getRecommendationStatistics() {
        Map<String, Object> recommendationStats = new HashMap<>();
        
        QueryWrapper<RecommendationList> wrapper = new QueryWrapper<>();
        List<RecommendationList> lists = recommendationListMapper.selectList(wrapper);
        
        // 推荐书单总数
        recommendationStats.put("totalLists", lists.size());
        
        // 总浏览量
        int totalViews = lists.stream()
                .mapToInt(list -> list.getViewCount() != null ? list.getViewCount() : 0)
                .sum();
        recommendationStats.put("totalViews", totalViews);
        
        // 总点赞数
        int totalLikes = lists.stream()
                .mapToInt(list -> list.getLikeCount() != null ? list.getLikeCount() : 0)
                .sum();
        recommendationStats.put("totalLikes", totalLikes);
        
        return recommendationStats;
    }

    @Override
    public String exportStatistics(String type, String startDate, String endDate) {
        // 这里需要实现统计数据导出功能
        // 返回导出文件的URL
        return "/exports/statistics_" + type + "_" + System.currentTimeMillis() + ".xlsx";
    }
}