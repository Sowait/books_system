package com.books.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.books.common.PageResult;
import com.books.entity.RecommendationList;

import java.util.List;
import java.util.Map;

public interface RecommendationService extends IService<RecommendationList> {
    
    /**
     * 创建推荐书单
     */
    boolean createRecommendationList(RecommendationList list);
    
    /**
     * 获取推荐书单列表
     */
    PageResult<RecommendationList> getRecommendationLists(Integer current, Integer size, String keyword, Long creatorId);
    
    /**
     * 获取推荐书单详情
     */
    RecommendationList getRecommendationList(Long id);
    
    /**
     * 更新推荐书单
     */
    boolean updateRecommendationList(RecommendationList list);
    
    /**
     * 删除推荐书单
     */
    boolean deleteRecommendationList(Long id);
    
    /**
     * 更新推荐书单状态
     */
    boolean updateRecommendationStatus(Long id, Integer status);
    
    /**
     * 向书单添加图书
     */
    boolean addBooksToList(Long listId, List<Long> bookIds);
    
    /**
     * 从书单移除图书
     */
    boolean removeBookFromList(Long listId, Long bookId);
    
    /**
     * 更新书单中图书的排序
     */
    boolean updateBookSort(Long listId, List<Map<String, Object>> bookSorts);
    
    /**
     * 点赞推荐书单
     */
    boolean likeRecommendationList(Long id);
    
    /**
     * 获取热门推荐书单
     */
    List<RecommendationList> getHotRecommendationLists(Integer limit);
    
    /**
     * 获取个性化推荐书单
     */
    List<RecommendationList> getPersonalizedRecommendations(Long userId, Integer limit);
    
    /**
     * 根据分类获取推荐书单
     */
    List<RecommendationList> getRecommendationsByCategory(Long categoryId, Integer limit);
    
    /**
     * 搜索推荐书单
     */
    PageResult<RecommendationList> searchRecommendationLists(String keyword, Integer current, Integer size);
    
    /**
     * 获取书单中的图书
     */
    List<Map<String, Object>> getBooksInList(Long listId);
    
    /**
     * 增加书单浏览量
     */
    boolean incrementViewCount(Long id);
}