package com.books.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.books.common.PageResult;
import com.books.entity.UserBehavior;

import java.util.List;
import java.util.Map;

public interface UserBehaviorService extends IService<UserBehavior> {
    
    /**
     * 记录用户行为
     */
    boolean recordBehavior(UserBehavior behavior);
    
    /**
     * 批量记录用户行为
     */
    boolean batchRecordBehaviors(List<UserBehavior> behaviors);
    
    /**
     * 获取用户行为历史
     */
    PageResult<UserBehavior> getBehaviorHistory(Long userId, Long bookId, String behaviorType, Integer current, Integer size);
    
    /**
     * 获取用户收藏列表
     */
    PageResult<UserBehavior> getUserFavorites(Long userId, Integer current, Integer size);
    
    /**
     * 获取用户收藏列表（包含图书信息）
     */
    PageResult<Map<String, Object>> getUserFavoritesWithBookInfo(Long userId, Integer current, Integer size);
    
    /**
     * 添加收藏
     */
    boolean addFavorite(Long userId, Long bookId);
    
    /**
     * 取消收藏
     */
    boolean removeFavorite(Long userId, Long bookId);
    
    /**
     * 检查收藏状态
     */
    boolean checkFavoriteStatus(Long userId, Long bookId);
    
    
    /**
     * 获取推荐图书
     */
    List<Map<String, Object>> getRecommendations(Long userId);

    /**
     * 批量获取图书推荐分数与权重贡献明细
     */
    List<Map<String, Object>> getBookScoreDetails(Long userId, List<Long> bookIds);
    
    /**
     * 获取用户行为统计
     */
    Map<String, Object> getUserBehaviorStats(Long userId);
    
    /**
     * 获取用户阅读进度
     */
    Map<String, Object> getReadingProgress(Long userId);
    
    /**
     * 删除用户行为记录
     */
    boolean removeBehavior(Long userId, Long bookId, String behaviorType);
    
    /**
     * 获取相似用户
     */
    List<Map<String, Object>> getSimilarUsers(Long userId);
    
    /**
     * 获取热门图书
     */
    List<Map<String, Object>> getHotBooks(Integer days);
    
    /**
     * 获取用户行为分析
     */
    Map<String, Object> getBehaviorAnalysis(Long userId);
}
