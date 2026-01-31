package com.books.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.books.entity.Book;

import java.util.List;

public interface BookService extends IService<Book> {
    
    /**
     * 分页查询图书
     */
    Page<Book> getBookPage(Page<Book> page, String keyword, Long categoryId, String ageRange, String sortBy, Integer status, Long userId);
    
    /**
     * 根据ID获取图书详情
     */
    Book getBookDetail(Long bookId);
    
    /**
     * 获取热门图书
     */
    List<Book> getHotBooks(Integer limit);
    
    /**
     * 获取推荐图书
     */
    List<Book> getRecommendBooks(Long userId, Integer limit);
    
    /**
     * 搜索图书
     */
    Page<Book> searchBooks(Page<Book> page, String keyword);
    
    /**
     * 更新图书状态
     */
    boolean updateBookStatus(Long bookId, Integer status);
    
    /**
     * 根据用户行为获取图书
     */
    List<Book> getBooksByUserBehavior(Long userId, String behaviorType);
}
