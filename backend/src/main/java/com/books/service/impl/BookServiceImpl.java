package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.books.entity.Book;
import com.books.entity.UserBehavior;
import com.books.mapper.BookMapper;
import com.books.mapper.UserBehaviorMapper;
import com.books.service.BookService;
import com.books.service.UserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private UserBehaviorService userBehaviorService;

    @Override
    public Page<Book> getBookPage(Page<Book> page, String keyword, Long categoryId, String ageRange, String sortBy, Integer status, Long userId) {
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword)
                    .or().like("author", keyword)
                    .or().like("description", keyword));
        }
        
        // 分类筛选
        if (categoryId != null) {
            wrapper.eq("category_id", categoryId);
        }
        
        // 年龄段筛选
        if (StringUtils.hasText(ageRange)) {
            wrapper.eq("age_range", ageRange);
        }
        
        // 状态筛选（如果不传status，则显示所有状态的图书）
        if (status != null) {
            wrapper.eq("status", status);
        }

        if ("recommendation".equals(sortBy) && userId != null) {
            List<Book> all = list(wrapper);
            if (all != null && !all.isEmpty()) {
                all.forEach(this::setBookExtendedFields);

                List<Long> ids = all.stream().map(Book::getId).collect(java.util.stream.Collectors.toList());
                List<Map<String, Object>> scoreRows = userBehaviorService.getBookScoreDetails(userId, ids);
                Map<Long, Map<String, Object>> scoreMap = new HashMap<>();
                for (Map<String, Object> row : scoreRows) {
                    if (row == null) continue;
                    Object bookIdObj = row.get("bookId");
                    if (!(bookIdObj instanceof Number)) continue;
                    scoreMap.put(((Number) bookIdObj).longValue(), row);
                }

                for (Book b : all) {
                    Map<String, Object> row = b != null ? scoreMap.get(b.getId()) : null;
                    if (row != null) {
                        Object scoreObj = row.get("score");
                        if (scoreObj instanceof Number) {
                            b.setRecommendationScore(((Number) scoreObj).doubleValue());
                        }
                        Object contribObj = row.get("contributions");
                        if (contribObj instanceof List) {
                            b.setRecommendationContributions((List<Map<String, Object>>) contribObj);
                        }
                    } else if (b != null) {
                        b.setRecommendationScore(0.0);
                        b.setRecommendationContributions(new ArrayList<>());
                    }
                }

                all.sort((a, b) -> Double.compare(
                        b != null && b.getRecommendationScore() != null ? b.getRecommendationScore() : 0.0,
                        a != null && a.getRecommendationScore() != null ? a.getRecommendationScore() : 0.0
                ));
            }

            long total = all != null ? all.size() : 0;
            long current = page.getCurrent();
            long size = page.getSize();
            int from = (int) Math.max(0, (current - 1) * size);
            int to = (int) Math.min(total, from + size);
            List<Book> records = (all != null && from < to) ? all.subList(from, to) : new ArrayList<>();

            Page<Book> result = new Page<>(current, size);
            result.setTotal(total);
            result.setRecords(records);
            return result;
        }
        
        // 排序
        switch (sortBy) {
            case "price_asc":
                wrapper.orderByAsc("price");
                break;
            case "price_desc":
                wrapper.orderByDesc("price");
                break;
            case "rating":
                // 这里需要关联评论表计算平均评分，暂时按创建时间排序
                wrapper.orderByAsc("created_at");
                break;
            default:
                wrapper.orderByAsc("created_at");
                break;
        }
        
        Page<Book> result = page(page, wrapper);
        
        // 设置扩展字段
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            result.getRecords().forEach(this::setBookExtendedFields);
        }

        if (userId != null && result.getRecords() != null && !result.getRecords().isEmpty()) {
            List<Long> ids = result.getRecords().stream().map(Book::getId).collect(java.util.stream.Collectors.toList());
            List<Map<String, Object>> scoreRows = userBehaviorService.getBookScoreDetails(userId, ids);
            Map<Long, Map<String, Object>> scoreMap = new HashMap<>();
            for (Map<String, Object> row : scoreRows) {
                if (row == null) continue;
                Object bookIdObj = row.get("bookId");
                if (!(bookIdObj instanceof Number)) continue;
                scoreMap.put(((Number) bookIdObj).longValue(), row);
            }

            for (Book b : result.getRecords()) {
                Map<String, Object> row = b != null ? scoreMap.get(b.getId()) : null;
                if (row == null) continue;
                Object scoreObj = row.get("score");
                if (scoreObj instanceof Number) {
                    b.setRecommendationScore(((Number) scoreObj).doubleValue());
                }
                Object contribObj = row.get("contributions");
                if (contribObj instanceof List) {
                    b.setRecommendationContributions((List<Map<String, Object>>) contribObj);
                }
            }
        }
        
        return result;
    }

    @Override
    public Book getBookDetail(Long bookId) {
        Book book = getById(bookId);
        if (book != null && book.getStatus() != 1) {
            return null; // 只返回已发布的图书
        }
        if (book != null) {
            setBookExtendedFields(book);
        }
        return book;
    }

    @Override
    public List<Book> getHotBooks(Integer limit) {
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        wrapper.orderByDesc("created_at");
        wrapper.last("LIMIT " + (limit != null ? limit : 10));
        List<Book> books = list(wrapper);
        
        // 设置扩展字段
        books.forEach(this::setBookExtendedFields);
        
        return books;
    }

    @Override
    public List<Book> getRecommendBooks(Long userId, Integer limit) {
        // 这里可以实现基于用户行为的推荐算法
        // 暂时返回最新的图书
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        wrapper.eq("status", 1);
        wrapper.orderByDesc("created_at");
        wrapper.last("LIMIT " + (limit != null ? limit : 10));
        List<Book> books = list(wrapper);
        
        // 设置扩展字段
        books.forEach(this::setBookExtendedFields);
        
        return books;
    }

    @Override
    public Page<Book> searchBooks(Page<Book> page, String keyword) {
        QueryWrapper<Book> wrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("title", keyword)
                    .or().like("author", keyword)
                    .or().like("description", keyword));
        }
        
        wrapper.eq("status", 1);
        wrapper.orderByDesc("created_at");
        
        Page<Book> result = page(page, wrapper);
        
        // 设置扩展字段
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            result.getRecords().forEach(this::setBookExtendedFields);
        }
        
        return result;
    }

    @Override
    public boolean updateBookStatus(Long bookId, Integer status) {
        Book book = new Book();
        book.setId(bookId);
        book.setStatus(status);
        return updateById(book);
    }

    /**
     * 设置图书扩展字段
     */
    private void setBookExtendedFields(Book book) {
        // 设置平均评分（暂时设置为默认值，实际应该从评论表计算）
        book.setAverageRating(4.5);
        book.setRatingCount(10);
        book.setCategoryName("文学艺术"); // 暂时设置默认值
        book.setCreatorName("管理员"); // 暂时设置默认值
    }

    @Override
    public List<Book> getBooksByUserBehavior(Long userId, String behaviorType) {
        QueryWrapper<UserBehavior> behaviorWrapper = new QueryWrapper<>();
        behaviorWrapper.eq("user_id", userId)
                      .eq("behavior_type", behaviorType);
        List<UserBehavior> behaviors = userBehaviorMapper.selectList(behaviorWrapper);
        
        if (behaviors.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取图书ID列表
        List<Long> bookIds = behaviors.stream()
                .map(UserBehavior::getBookId)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
        
        // 查询图书信息
        QueryWrapper<Book> bookWrapper = new QueryWrapper<>();
        bookWrapper.in("id", bookIds);
        bookWrapper.eq("status", 1); // 只返回已发布的图书
        List<Book> books = list(bookWrapper);
        
        // 设置扩展字段
        books.forEach(this::setBookExtendedFields);
        
        return books;
    }
}
