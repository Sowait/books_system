package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.books.common.PageResult;
import com.books.entity.Book;
import com.books.entity.UserBehavior;
import com.books.mapper.BookMapper;
import com.books.mapper.UserBehaviorMapper;
import com.books.service.UserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserBehaviorServiceImpl extends ServiceImpl<UserBehaviorMapper, UserBehavior> implements UserBehaviorService {

    @Autowired
    private BookMapper bookMapper;

    @Override
    public boolean recordBehavior(UserBehavior behavior) {
        // 检查是否已存在相同的行为记录
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", behavior.getUserId());
        wrapper.eq("book_id", behavior.getBookId());
        wrapper.eq("behavior_type", behavior.getBehaviorType());
        
        UserBehavior existingBehavior = getOne(wrapper);
        
        if (existingBehavior != null) {
            // 如果已存在，更新记录
            if (behavior.getRating() != null) {
                existingBehavior.setRating(behavior.getRating());
            }
            if (behavior.getDuration() != null) {
                existingBehavior.setDuration(behavior.getDuration());
            }
            existingBehavior.setCreatedAt(LocalDateTime.now());
            return updateById(existingBehavior);
        } else {
            // 如果不存在，新增记录
            behavior.setCreatedAt(LocalDateTime.now());
            return save(behavior);
        }
    }

    @Override
    public boolean batchRecordBehaviors(List<UserBehavior> behaviors) {
        if (CollectionUtils.isEmpty(behaviors)) {
            return false;
        }
        
        boolean allSuccess = true;
        for (UserBehavior behavior : behaviors) {
            boolean success = recordBehavior(behavior);
            if (!success) {
                allSuccess = false;
            }
        }
        
        return allSuccess;
    }

    @Override
    public PageResult<UserBehavior> getBehaviorHistory(Long userId, Long bookId, String behaviorType, Integer current, Integer size) {
        Page<UserBehavior> page = new Page<>(current, size);
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        
        if (bookId != null) {
            wrapper.eq("book_id", bookId);
        }
        
        if (behaviorType != null && !behaviorType.isEmpty()) {
            wrapper.eq("behavior_type", behaviorType);
        }
        
        wrapper.orderByDesc("created_at");
        Page<UserBehavior> result = page(page, wrapper);
        
        // 填充图书信息
        if (!CollectionUtils.isEmpty(result.getRecords())) {
            result.getRecords().forEach(behavior -> {
                // 这里可以查询图书信息并设置到behavior对象中
                // behavior.setBookInfo(bookMapper.selectById(behavior.getBookId()));
            });
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<UserBehavior> getUserFavorites(Long userId, Integer current, Integer size) {
        Page<UserBehavior> page = new Page<>(current, size);
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("behavior_type", "COLLECT");
        wrapper.orderByDesc("created_at");
        
        Page<UserBehavior> result = page(page, wrapper);
        
        // 填充图书信息
        if (!CollectionUtils.isEmpty(result.getRecords())) {
            result.getRecords().forEach(behavior -> {
                try {
                    // 这里需要创建一个包含图书信息的对象
                    // 由于UserBehavior实体没有图书信息字段，我们需要创建自定义返回对象
                    // 暂时直接在controller中处理
                } catch (Exception e) {
                    System.err.println("填充图书信息失败: " + e.getMessage());
                }
            });
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }

    @Override
    public PageResult<Map<String, Object>> getUserFavoritesWithBookInfo(Long userId, Integer current, Integer size) {
        Page<UserBehavior> page = new Page<>(current, size);
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("behavior_type", "COLLECT");
        wrapper.orderByDesc("created_at");
        
        Page<UserBehavior> result = page(page, wrapper);
        
        // 转换为包含图书信息的列表
        List<Map<String, Object>> favoriteBooksWithInfo = new ArrayList<>();
        
        if (!CollectionUtils.isEmpty(result.getRecords())) {
            for (UserBehavior behavior : result.getRecords()) {
                try {
                    // 查询图书详细信息
                    Book book = bookMapper.selectById(behavior.getBookId());
                    if (book != null) {
                        Map<String, Object> favoriteBook = new HashMap<>();
                        
                        // 图书基本信息
                        favoriteBook.put("id", book.getId());
                        favoriteBook.put("title", book.getTitle());
                        favoriteBook.put("author", book.getAuthor());
                        favoriteBook.put("coverImage", book.getCoverImage());
                        favoriteBook.put("price", book.getPrice());
                        favoriteBook.put("publisher", book.getPublisher());
                        favoriteBook.put("publishDate", book.getPublishDate());
                        favoriteBook.put("ageRange", book.getAgeRange());
                        favoriteBook.put("pageCount", book.getPageCount());
                        favoriteBook.put("language", book.getLanguage());
                        favoriteBook.put("description", book.getDescription());
                        favoriteBook.put("averageRating", book.getAverageRating());
                        
                        // 收藏相关信息
                        favoriteBook.put("favoriteId", behavior.getId());
                        favoriteBook.put("favoriteTime", behavior.getCreatedAt());
                        
                        favoriteBooksWithInfo.add(favoriteBook);
                    }
                } catch (Exception e) {
                    System.err.println("获取图书信息失败，图书ID: " + behavior.getBookId() + ", 错误: " + e.getMessage());
                }
            }
        }
        
        return new PageResult<>(result.getTotal(), favoriteBooksWithInfo, result.getCurrent(), result.getSize());
    }

    @Override
    public boolean addFavorite(Long userId, Long bookId) {
        // 检查是否已经收藏
        if (checkFavoriteStatus(userId, bookId)) {
            return true; // 已经收藏，直接返回成功
        }
        
        // 创建收藏记录
        UserBehavior favorite = new UserBehavior();
        favorite.setUserId(userId);
        favorite.setBookId(bookId);
        favorite.setBehaviorType("COLLECT");
        favorite.setCreatedAt(LocalDateTime.now());
        
        return save(favorite);
    }

    @Override
    public boolean removeFavorite(Long userId, Long bookId) {
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("book_id", bookId);
        wrapper.eq("behavior_type", "COLLECT");
        
        return remove(wrapper);
    }

    @Override
    public boolean checkFavoriteStatus(Long userId, Long bookId) {
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("book_id", bookId);
        wrapper.eq("behavior_type", "COLLECT");
        
        UserBehavior favorite = getOne(wrapper);
        return favorite != null;
    }


    @Override
    public List<Map<String, Object>> getRecommendations(Long userId) {
        List<Map<String, Object>> recommendations = new ArrayList<>();
        
        // 获取用户历史行为
        QueryWrapper<UserBehavior> userWrapper = new QueryWrapper<>();
        userWrapper.eq("user_id", userId);
        List<UserBehavior> userBehaviors = list(userWrapper);
        
        if (CollectionUtils.isEmpty(userBehaviors)) {
            return getHotBooksWithDetails(20);
        }
        
        // 实现协同过滤推荐
        List<Long> collaborativeRecommendations = getCollaborativeFilteringRecommendations(userId, userBehaviors);
        
        // 实现基于内容的推荐
        List<Long> contentBasedRecommendations = getContentBasedRecommendations(userId, userBehaviors);
        
        // 合并推荐结果，避免重复
        Set<Long> recommendedBookIds = new LinkedHashSet<>();
        recommendedBookIds.addAll(collaborativeRecommendations);
        recommendedBookIds.addAll(contentBasedRecommendations);
        
        // 获取用户已互动的图书ID
        Set<Long> userBookIds = userBehaviors.stream()
                .map(UserBehavior::getBookId)
                .collect(Collectors.toSet());
        
        // 过滤掉用户已互动的图书
        recommendedBookIds.removeAll(userBookIds);
        
        // 获取图书详细信息并构建推荐结果
        int count = 0;
        for (Long bookId : recommendedBookIds) {
            if (count >= 20) break; // 限制推荐数量
            
            // 查询图书详细信息
            Book book = bookMapper.selectById(bookId);
            if (book != null && book.getStatus() == 1) { // 只推荐上架的图书
                Map<String, Object> recommendation = new HashMap<>();
                recommendation.put("bookId", bookId);
                recommendation.put("title", book.getTitle());
                recommendation.put("author", book.getAuthor());
                recommendation.put("coverImage", book.getCoverImage());
                recommendation.put("price", book.getPrice());
                recommendation.put("reason", getRecommendationReason(userId, bookId, userBehaviors));
                recommendation.put("score", calculateRecommendationScore(userId, bookId, userBehaviors));
                recommendations.add(recommendation);
                count++;
            }
        }
        
        // 如果推荐数量不足，补充热门图书
        if (recommendations.size() < 10) {
            List<Map<String, Object>> hotBooks = getHotBooksWithDetails(20);
            Set<Long> currentIds = recommendations.stream()
                    .map(rec -> (Long) rec.get("bookId"))
                    .collect(Collectors.toSet());
            
            for (Map<String, Object> hotBook : hotBooks) {
                Long hotBookId = (Long) hotBook.get("bookId");
                if (!currentIds.contains(hotBookId) && !userBookIds.contains(hotBookId)) {
                    if (recommendations.size() >= 20) break;
                    recommendations.add(hotBook);
                }
            }
        }
        
        return recommendations;
    }

    @Override
    public Map<String, Object> getUserBehaviorStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计各种行为的数量
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        
        List<UserBehavior> allBehaviors = list(wrapper);
        
        Map<String, Long> behaviorCounts = allBehaviors.stream()
                .collect(Collectors.groupingBy(UserBehavior::getBehaviorType, Collectors.counting()));
        
        stats.put("behaviorCounts", behaviorCounts);
        stats.put("totalBehaviors", allBehaviors.size());
        
        // 统计评分情况
        List<UserBehavior> ratedBehaviors = allBehaviors.stream()
                .filter(b -> b.getRating() != null)
                .collect(Collectors.toList());
        
        if (!CollectionUtils.isEmpty(ratedBehaviors)) {
            double avgRating = ratedBehaviors.stream()
                    .mapToInt(UserBehavior::getRating)
                    .average()
                    .orElse(0.0);
            stats.put("averageRating", avgRating);
            stats.put("ratedBooks", ratedBehaviors.size());
        }
        
        // 统计阅读时长
        int totalDuration = allBehaviors.stream()
                .filter(b -> b.getDuration() != null)
                .mapToInt(UserBehavior::getDuration)
                .sum();
        stats.put("totalReadingTime", totalDuration);
        
        return stats;
    }

    @Override
    public Map<String, Object> getReadingProgress(Long userId) {
        Map<String, Object> progress = new HashMap<>();
        
        // 获取用户的所有阅读行为
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("behavior_type", "VIEW");
        wrapper.orderByDesc("created_at");
        
        List<UserBehavior> viewBehaviors = list(wrapper);
        
        progress.put("totalViews", viewBehaviors.size());
        
        // 最近阅读的图书
        if (!CollectionUtils.isEmpty(viewBehaviors)) {
            List<Map<String, Object>> recentBooks = viewBehaviors.stream()
                    .limit(5)
                    .map(behavior -> {
                        Map<String, Object> bookInfo = new HashMap<>();
                        bookInfo.put("bookId", behavior.getBookId());
                        bookInfo.put("viewTime", behavior.getCreatedAt());
                        bookInfo.put("duration", behavior.getDuration());
                        return bookInfo;
                    })
                    .collect(Collectors.toList());
            progress.put("recentBooks", recentBooks);
        }
        
        return progress;
    }

    @Override
    public boolean removeBehavior(Long userId, Long bookId, String behaviorType) {
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("book_id", bookId);
        wrapper.eq("behavior_type", behaviorType);
        
        return remove(wrapper);
    }

    @Override
    public List<Map<String, Object>> getSimilarUsers(Long userId) {
        // 基于用户行为找相似用户
        List<Map<String, Object>> similarUsers = new ArrayList<>();
        
        // 获取当前用户的行为
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<UserBehavior> userBehaviors = list(wrapper);
        
        if (CollectionUtils.isEmpty(userBehaviors)) {
            return similarUsers;
        }
        
        // 这里可以实现更复杂的相似度计算算法
        // 暂时返回模拟数据
        Map<String, Object> similarUser = new HashMap<>();
        similarUser.put("userId", 2L);
        similarUser.put("username", "相似用户1");
        similarUser.put("similarity", 0.85);
        similarUser.put("commonBooks", 5);
        similarUsers.add(similarUser);
        
        return similarUsers;
    }

    @Override
    public List<Map<String, Object>> getHotBooks(Integer days) {
        List<Map<String, Object>> hotBooks = new ArrayList<>();
        
        // 获取指定天数内的热门图书
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.apply("created_at >= DATE_SUB(NOW(), INTERVAL {0} DAY)", days);
        wrapper.groupBy("book_id");
        wrapper.orderByDesc("COUNT(*)");
        wrapper.last("LIMIT 10");
        
        // 这里需要自定义查询来获取热门图书统计
        // 暂时返回模拟数据
        Map<String, Object> hotBook = new HashMap<>();
        hotBook.put("bookId", 1L);
        hotBook.put("title", "热门图书1");
        hotBook.put("viewCount", 100);
        hotBook.put("likeCount", 50);
        hotBooks.add(hotBook);
        
        return hotBooks;
    }

    @Override
    public Map<String, Object> getBehaviorAnalysis(Long userId) {
        Map<String, Object> analysis = new HashMap<>();
        
        // 获取用户的所有行为
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        List<UserBehavior> behaviors = list(wrapper);
        
        if (CollectionUtils.isEmpty(behaviors)) {
            analysis.put("message", "暂无行为数据");
            return analysis;
        }
        
        // 分析用户的阅读偏好
        Map<String, Long> behaviorTypeStats = behaviors.stream()
                .collect(Collectors.groupingBy(UserBehavior::getBehaviorType, Collectors.counting()));
        
        analysis.put("behaviorTypeStats", behaviorTypeStats);
        
        // 分析活跃时间段
        Map<Integer, Long> hourStats = behaviors.stream()
                .collect(Collectors.groupingBy(
                    behavior -> behavior.getCreatedAt().getHour(),
                    Collectors.counting()
                ));
        
        analysis.put("hourStats", hourStats);
        
        // 分析阅读趋势
        Map<String, Long> dailyStats = behaviors.stream()
                .collect(Collectors.groupingBy(
                    behavior -> behavior.getCreatedAt().toString().substring(0, 10),
                    Collectors.counting()
                ));
        
        analysis.put("dailyStats", dailyStats);
        
        return analysis;
    }

    /**
     * 协同过滤推荐算法
     */
    private List<Long> getCollaborativeFilteringRecommendations(Long userId, List<UserBehavior> userBehaviors) {
        // 找到相似用户
        List<Long> similarUsers = findSimilarUsers(userId, userBehaviors);
        
        // 获取相似用户喜欢但当前用户未接触的图书
        Set<Long> userBookIds = userBehaviors.stream()
                .map(UserBehavior::getBookId)
                .collect(Collectors.toSet());
        
        Map<Long, Double> bookScores = new HashMap<>();
        
        for (Long similarUserId : similarUsers) {
            QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", similarUserId);
            wrapper.in("behavior_type", Arrays.asList("COLLECT", "RATE", "PURCHASE"));
            List<UserBehavior> similarUserBehaviors = list(wrapper);
            
            for (UserBehavior behavior : similarUserBehaviors) {
                if (!userBookIds.contains(behavior.getBookId())) {
                    double score = calculateSimilarityScore(userId, similarUserId) * 
                                   (behavior.getRating() != null ? behavior.getRating() : 3.0);
                    bookScores.merge(behavior.getBookId(), score, Double::sum);
                }
            }
        }
        
        return bookScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(20)
                .collect(Collectors.toList());
    }

    /**
     * 获取热门图书（包含详细信息）
     */
    private List<Map<String, Object>> getHotBooksWithDetails(Integer limit) {
        List<Map<String, Object>> hotBooks = new ArrayList<>();
        
        // 获取最近有行为记录的图书ID和热度
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.in("behavior_type", Arrays.asList("VIEW", "COLLECT", "PURCHASE", "RATE"))
               .orderByDesc("created_at")
               .last("LIMIT 1000"); // 获取最近1000条行为记录
        
        List<UserBehavior> recentBehaviors = list(wrapper);
        
        // 统计每本书的热度
        Map<Long, Long> bookHeat = new HashMap<>();
        for (UserBehavior behavior : recentBehaviors) {
            bookHeat.merge(behavior.getBookId(), 1L, Long::sum);
        }
        
        // 按热度排序
        List<Long> hotBookIds = bookHeat.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(limit)
                .collect(Collectors.toList());
        
        // 查询图书详细信息
        Set<Long> processedBookIds = new HashSet<>();
        for (Long bookId : hotBookIds) {
            if (processedBookIds.contains(bookId)) continue; // 避免重复处理
            
            Book book = bookMapper.selectById(bookId);
            if (book != null && book.getStatus() == 1) { // 只返回上架的图书
                Map<String, Object> hotBook = new HashMap<>();
                hotBook.put("bookId", bookId);
                hotBook.put("title", book.getTitle());
                hotBook.put("author", book.getAuthor());
                hotBook.put("coverImage", book.getCoverImage());
                hotBook.put("price", book.getPrice());
                hotBook.put("reason", "热门图书");
                hotBook.put("score", Math.min(0.9, 0.7 + (bookHeat.get(bookId) * 0.01))); // 基于热度计算分数，限制最大值
                hotBooks.add(hotBook);
                processedBookIds.add(bookId);
            }
        }
        
        // 如果热门图书数量不足，补充一些推荐图书
        if (hotBooks.size() < limit) {
            QueryWrapper<Book> bookWrapper = new QueryWrapper<>();
            bookWrapper.eq("status", 1)
                      .notIn("id", processedBookIds) // 避免重复
                      .orderByDesc("created_at")
                      .last("LIMIT " + (limit - hotBooks.size()));
            
            List<Book> additionalBooks = bookMapper.selectList(bookWrapper);
            for (Book book : additionalBooks) {
                if (hotBooks.size() >= limit) break;
                Map<String, Object> hotBook = new HashMap<>();
                hotBook.put("bookId", book.getId());
                hotBook.put("title", book.getTitle());
                hotBook.put("author", book.getAuthor());
                hotBook.put("coverImage", book.getCoverImage());
                hotBook.put("price", book.getPrice());
                hotBook.put("reason", "推荐图书");
                hotBook.put("score", 0.7);
                hotBooks.add(hotBook);
            }
        }
        
        return hotBooks;
    }

    /**
     * 基于内容的推荐算法
     */
    private List<Long> getContentBasedRecommendations(Long userId, List<UserBehavior> userBehaviors) {
        // 获取用户喜欢的图书分类
        Set<Long> preferredCategories = getPreferredCategories(userBehaviors);
        
        // 获取用户喜欢的作者
        Set<String> preferredAuthors = getPreferredAuthors(userBehaviors);
        
        // 获取用户已互动的图书ID
        Set<Long> userBookIds = userBehaviors.stream()
                .map(UserBehavior::getBookId)
                .collect(Collectors.toSet());
        
        // 构建查询条件
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1); // 只查询上架的图书
        
        if (!preferredCategories.isEmpty()) {
            wrapper.in("category_id", preferredCategories);
        }
        
        if (!preferredAuthors.isEmpty()) {
            for (String author : preferredAuthors) {
                wrapper.or().like("author", author);
            }
        }
        
        // 排除用户已互动的图书
        if (!userBookIds.isEmpty()) {
            wrapper.notIn("id", userBookIds);
        }
        
        wrapper.orderByDesc("created_at");
        wrapper.last("LIMIT 20");
        
        List<Book> similarBooks = bookMapper.selectList(wrapper);
        
        return similarBooks.stream()
                .map(Book::getId)
                .collect(Collectors.toList());
    }

    /**
     * 找到相似用户
     */
    private List<Long> findSimilarUsers(Long userId, List<UserBehavior> userBehaviors) {
        Set<Long> userBookIds = userBehaviors.stream()
                .map(UserBehavior::getBookId)
                .collect(Collectors.toSet());
        
        // 获取其他用户的列表
        QueryWrapper<UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.ne("user_id", userId);
        wrapper.in("behavior_type", Arrays.asList("COLLECT", "RATE", "PURCHASE"));
        List<UserBehavior> otherUserBehaviors = list(wrapper);
        
        // 按用户分组
        Map<Long, List<UserBehavior>> behaviorsByUser = otherUserBehaviors.stream()
                .collect(Collectors.groupingBy(UserBehavior::getUserId));
        
        // 计算相似度
        Map<Long, Double> userSimilarities = new HashMap<>();
        
        for (Map.Entry<Long, List<UserBehavior>> entry : behaviorsByUser.entrySet()) {
            Long otherUserId = entry.getKey();
            List<UserBehavior> otherBehaviors = entry.getValue();
            
            Set<Long> otherUserBookIds = otherBehaviors.stream()
                    .map(UserBehavior::getBookId)
                    .collect(Collectors.toSet());
            
            // 计算Jaccard相似度
            Set<Long> intersection = new HashSet<>(userBookIds);
            intersection.retainAll(otherUserBookIds);
            
            Set<Long> union = new HashSet<>(userBookIds);
            union.addAll(otherUserBookIds);
            
            double similarity = union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
            
            if (similarity > 0.1) { // 只保留相似度大于0.1的用户
                userSimilarities.put(otherUserId, similarity);
            }
        }
        
        // 返回相似度最高的用户ID列表
        return userSimilarities.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * 计算用户相似度分数
     */
    private double calculateSimilarityScore(Long userId1, Long userId2) {
        // 简化实现，返回固定相似度
        // 实际应该基于用户行为计算更精确的相似度
        return 0.8;
    }

    /**
     * 获取用户偏好的分类
     */
    private Set<Long> getPreferredCategories(List<UserBehavior> userBehaviors) {
        Set<Long> preferredCategories = new HashSet<>();
        
        // 获取用户有正面行为的图书ID
        Set<Long> positiveBookIds = userBehaviors.stream()
                .filter(b -> "COLLECT".equals(b.getBehaviorType()) ||
                           "PURCHASE".equals(b.getBehaviorType()) ||
                           ("RATE".equals(b.getBehaviorType()) && b.getRating() != null && b.getRating() >= 4))
                .map(UserBehavior::getBookId)
                .collect(Collectors.toSet());
        
        if (!positiveBookIds.isEmpty()) {
            // 查询这些图书的分类
            List<Book> books = bookMapper.selectBatchIds(positiveBookIds);
            Map<Long, Long> categoryCount = new HashMap<>();
            
            for (Book book : books) {
                if (book.getCategoryId() != null) {
                    categoryCount.merge(book.getCategoryId(), 1L, Long::sum);
                }
            }
            
            // 选择出现次数最多的分类
            categoryCount.entrySet().stream()
                    .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                    .limit(3)
                    .forEach(entry -> preferredCategories.add(entry.getKey()));
        }
        
        return preferredCategories;
    }

    /**
     * 获取用户偏好的作者
     */
    private Set<String> getPreferredAuthors(List<UserBehavior> userBehaviors) {
        Set<String> preferredAuthors = new HashSet<>();
        
        // 获取用户有正面行为的图书ID
        Set<Long> positiveBookIds = userBehaviors.stream()
                .filter(b -> "COLLECT".equals(b.getBehaviorType()) || 
                           "PURCHASE".equals(b.getBehaviorType()) || 
                           ("RATE".equals(b.getBehaviorType()) && b.getRating() != null && b.getRating() >= 4))
                .map(UserBehavior::getBookId)
                .collect(Collectors.toSet());
        
        if (!positiveBookIds.isEmpty()) {
            // 查询这些图书的作者
            List<Book> books = bookMapper.selectBatchIds(positiveBookIds);
            Map<String, Long> authorCount = new HashMap<>();
            
            for (Book book : books) {
                if (book.getAuthor() != null && !book.getAuthor().trim().isEmpty()) {
                    authorCount.merge(book.getAuthor(), 1L, Long::sum);
                }
            }
            
            // 选择出现次数最多的作者
            authorCount.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(5)
                    .forEach(entry -> preferredAuthors.add(entry.getKey()));
        }
        
        return preferredAuthors;
    }

    /**
     * 获取推荐理由
     */
    private String getRecommendationReason(Long userId, Long bookId, List<UserBehavior> userBehaviors) {
        // 简化实现，返回固定理由
        // 实际应该基于推荐算法生成个性化理由
        return "基于您的阅读偏好推荐";
    }

    /**
     * 计算推荐分数
     */
    private double calculateRecommendationScore(Long userId, Long bookId, List<UserBehavior> userBehaviors) {
        // 简化实现，返回固定分数
        // 实际应该基于多种因素计算推荐分数
        return Math.random() * 0.5 + 0.5; // 返回0.5-1.0之间的分数
    }

}