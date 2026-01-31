package com.books.service;

import com.books.entity.Comment;

import java.util.List;
import java.util.Map;

public interface RecoAnalyticsService {

    void recordSearch(Long userId, String keyword);

    void recordComment(Comment comment);

    void recordBookBehavior(Long userId, Long bookId, String behaviorType);

    double getWeight(String signal);

    List<Map<String, Object>> getTopKeywords(Long userId, Integer days, Integer limit);

    double getBookCommentSubScore(Long bookId, Integer days);

    double getBookCollectSubScore(Long bookId, Integer days);

    double getBookPurchaseSubScore(Long bookId, Integer days);

    double getBookRecommenderSubScore(Long bookId);
}
