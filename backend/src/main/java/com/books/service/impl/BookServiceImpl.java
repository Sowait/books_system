package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.books.entity.Book;
import com.books.entity.UserBehavior;
import com.books.mapper.BookMapper;
import com.books.mapper.UserBehaviorMapper;
import com.books.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Override
    public Page<Book> getBookPage(Page<Book> page, String keyword, Long categoryId, String ageRange, String sortBy, Integer status) {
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