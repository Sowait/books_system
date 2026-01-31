package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.books.entity.Book;
import com.books.entity.Category;
import com.books.entity.Comment;
import com.books.entity.RecoBehaviorEvent;
import com.books.entity.RecoCommentAnalysis;
import com.books.entity.RecoSentimentLexicon;
import com.books.entity.RecoUserKeywordDaily;
import com.books.entity.RecoWeightConfig;
import com.books.mapper.BookMapper;
import com.books.mapper.CategoryMapper;
import com.books.mapper.RecoBehaviorEventMapper;
import com.books.mapper.RecoCommentAnalysisMapper;
import com.books.mapper.RecoSentimentLexiconMapper;
import com.books.mapper.RecoUserKeywordDailyMapper;
import com.books.mapper.RecoWeightConfigMapper;
import com.books.mapper.RecommendationBookMapper;
import com.books.mapper.UserBehaviorMapper;
import com.books.service.RecoAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class RecoAnalyticsServiceImpl implements RecoAnalyticsService {

    @Autowired
    private RecoBehaviorEventMapper recoBehaviorEventMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RecoUserKeywordDailyMapper recoUserKeywordDailyMapper;

    @Autowired
    private RecoWeightConfigMapper recoWeightConfigMapper;

    @Autowired
    private RecoSentimentLexiconMapper recoSentimentLexiconMapper;

    @Autowired
    private RecoCommentAnalysisMapper recoCommentAnalysisMapper;

    @Autowired
    private UserBehaviorMapper userBehaviorMapper;

    @Autowired
    private RecommendationBookMapper recommendationBookMapper;

    @Override
    public void recordSearch(Long userId, String keyword) {
        if (userId == null) return;
        String normalized = normalizeKeyword(keyword);
        if (!StringUtils.hasText(normalized)) return;

        LocalDateTime now = LocalDateTime.now();
        RecoBehaviorEvent event = new RecoBehaviorEvent();
        event.setUserId(userId);
        event.setBookId(null);
        event.setEventType("SEARCH");
        event.setDuration(null);
        event.setPayload(normalized);
        event.setCreatedAt(now);
        recoBehaviorEventMapper.insert(event);

        addKeywordCount(userId, normalized, "SEARCH", 1);
    }

    @Override
    public void recordComment(Comment comment) {
        if (comment == null) return;
        if (comment.getId() == null) return;
        if (comment.getUserId() == null || comment.getBookId() == null) return;
        if (!StringUtils.hasText(comment.getContent())) return;

        boolean analyzed = false;
        try {
            QueryWrapper<RecoCommentAnalysis> existingWrapper = new QueryWrapper<>();
            existingWrapper.eq("comment_id", comment.getId());
            analyzed = recoCommentAnalysisMapper.selectOne(existingWrapper) != null;
        } catch (Exception ignored) {
        }

        try {
            RecoBehaviorEvent event = new RecoBehaviorEvent();
            event.setUserId(comment.getUserId());
            event.setBookId(comment.getBookId());
            event.setEventType("COMMENT");
            event.setDuration(null);
            event.setPayload(null);
            event.setCreatedAt(LocalDateTime.now());
            recoBehaviorEventMapper.insert(event);
        } catch (Exception ignored) {
        }

        if (analyzed) return;

        try {
            String content = comment.getContent();
            int charLen = content.length();

            QueryWrapper<RecoSentimentLexicon> lexWrapper = new QueryWrapper<>();
            lexWrapper.eq("enabled", 1);
            List<RecoSentimentLexicon> lexicons = recoSentimentLexiconMapper.selectList(lexWrapper);

            int posHit = 0;
            int negHit = 0;
            double posWeighted = 0.0;
            double negWeighted = 0.0;
            Set<String> matchedKeywords = new LinkedHashSet<>();

            if (lexicons != null && !lexicons.isEmpty()) {
                for (RecoSentimentLexicon lex : lexicons) {
                    if (lex == null || !StringUtils.hasText(lex.getWord()) || lex.getPolarity() == null) continue;
                    int hit = countOccurrences(content, lex.getWord());
                    if (hit <= 0) continue;

                    matchedKeywords.add(lex.getWord());

                    double weight = lex.getWeight() != null ? lex.getWeight().doubleValue() : 1.0;
                    if (lex.getPolarity() > 0) {
                        posHit += hit;
                        posWeighted += hit * weight;
                    } else if (lex.getPolarity() < 0) {
                        negHit += hit;
                        negWeighted += hit * weight;
                    }

                    addKeywordCount(comment.getUserId(), lex.getWord(), "COMMENT", hit);
                }
            }

            double sentiment = 0.0;
            double denom = posWeighted + negWeighted + 3.0;
            if (denom > 0) {
                sentiment = (posWeighted - negWeighted) / denom;
            }
            if (sentiment > 1.0) sentiment = 1.0;
            if (sentiment < -1.0) sentiment = -1.0;

            RecoCommentAnalysis analysis = new RecoCommentAnalysis();
            analysis.setCommentId(comment.getId());
            analysis.setUserId(comment.getUserId());
            analysis.setBookId(comment.getBookId());
            analysis.setCharLen(charLen);
            analysis.setPosHit(posHit);
            analysis.setNegHit(negHit);
            analysis.setSentimentScore(BigDecimal.valueOf(sentiment).setScale(4, RoundingMode.HALF_UP));
            analysis.setExtractedKeywords(joinKeywords(matchedKeywords));
            analysis.setCreatedAt(LocalDateTime.now());
            recoCommentAnalysisMapper.insert(analysis);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void recordBookBehavior(Long userId, Long bookId, String behaviorType) {
        if (userId == null || bookId == null) return;
        if (!StringUtils.hasText(behaviorType)) return;

        String type = behaviorType.trim().toUpperCase();
        if ("VIEW".equals(type) || "COLLECT".equals(type) || "PURCHASE".equals(type)) {
            RecoBehaviorEvent event = new RecoBehaviorEvent();
            event.setUserId(userId);
            event.setBookId(bookId);
            event.setEventType(type);
            event.setDuration(null);
            event.setPayload(null);
            event.setCreatedAt(LocalDateTime.now());
            recoBehaviorEventMapper.insert(event);
        }

        Book book = null;
        try {
            book = bookMapper.selectById(bookId);
        } catch (Exception ignored) {
        }
        if (book == null) return;

        addKeywordCount(userId, book.getTitle(), "TITLE", 1);
        addKeywordCount(userId, book.getAuthor(), "AUTHOR", 1);

        if (book.getCategoryId() != null) {
            try {
                Category category = categoryMapper.selectById(book.getCategoryId());
                if (category != null) {
                    addKeywordCount(userId, category.getName(), "CATEGORY", 1);
                }
            } catch (Exception ignored) {
            }
        }

        try {
            List<String> tags = bookMapper.selectTagNamesByBookId(bookId);
            if (tags != null && !tags.isEmpty()) {
                for (String tag : tags) {
                    addKeywordCount(userId, tag, "BOOK_TAG", 1);
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public double getWeight(String signal) {
        if (!StringUtils.hasText(signal)) return 0.0;
        RecoWeightConfig config = recoWeightConfigMapper.selectById(signal);
        if (config != null) {
            if (config.getEnabled() != null && config.getEnabled() == 0) return 0.0;
            if (config.getWeight() != null) return config.getWeight().doubleValue();
        }

        if ("SEARCH".equals(signal)) return 0.15;
        if ("VIEW".equals(signal)) return 0.20;
        if ("COLLECT".equals(signal)) return 0.18;
        if ("PURCHASE".equals(signal)) return 0.22;
        if ("COMMENT".equals(signal)) return 0.12;
        if ("RECOMMENDER".equals(signal)) return 0.13;
        if ("AGE".equals(signal)) return 0.30;
        return 0.0;
    }

    @Override
    public List<Map<String, Object>> getTopKeywords(Long userId, Integer days, Integer limit) {
        if (userId == null) return new ArrayList<>();
        int safeDays = days != null && days > 0 ? days : 30;
        int safeLimit = limit != null && limit > 0 ? limit : 10;
        LocalDate fromDay = LocalDate.now().minusDays(safeDays - 1L);
        LocalDate toDay = LocalDate.now();
        return recoUserKeywordDailyMapper.getTopKeywords(userId, fromDay, toDay, safeLimit);
    }

    @Override
    public double getBookCommentSubScore(Long bookId, Integer days) {
        if (bookId == null) return 0.0;
        int safeDays = days != null && days > 0 ? days : 30;
        LocalDateTime fromTime = LocalDateTime.now().minusDays(safeDays);
        Map<String, Object> agg = recoCommentAnalysisMapper.getBookCommentAgg(bookId, fromTime);
        if (agg == null || agg.get("cnt") == null) return 0.0;

        long cnt = ((Number) agg.get("cnt")).longValue();
        if (cnt <= 0) return 0.0;

        long charSum = agg.get("charSum") != null ? ((Number) agg.get("charSum")).longValue() : 0L;
        long posSum = agg.get("posSum") != null ? ((Number) agg.get("posSum")).longValue() : 0L;
        long negSum = agg.get("negSum") != null ? ((Number) agg.get("negSum")).longValue() : 0L;

        double cntScore = Math.min(1.0, cnt / 20.0);
        double avgLen = charSum / (double) cnt;
        double lenScore = Math.min(1.0, avgLen / 60.0);
        double sentimentRaw = (posSum - negSum) / (double) (posSum + negSum + 3.0);
        if (sentimentRaw > 1.0) sentimentRaw = 1.0;
        if (sentimentRaw < -1.0) sentimentRaw = -1.0;
        double sentiment01 = (sentimentRaw + 1.0) / 2.0;

        return 0.4 * cntScore + 0.2 * lenScore + 0.4 * sentiment01;
    }

    @Override
    public double getBookCollectSubScore(Long bookId, Integer days) {
        if (bookId == null) return 0.0;
        int safeDays = days != null && days > 0 ? days : 30;
        LocalDateTime fromTime = LocalDateTime.now().minusDays(safeDays);
        QueryWrapper<com.books.entity.UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId);
        wrapper.eq("behavior_type", "COLLECT");
        wrapper.ge("created_at", fromTime);
        long cnt = userBehaviorMapper.selectCount(wrapper);
        return logNormalized(cnt, 50.0);
    }

    @Override
    public double getBookPurchaseSubScore(Long bookId, Integer days) {
        if (bookId == null) return 0.0;
        int safeDays = days != null && days > 0 ? days : 30;
        LocalDateTime fromTime = LocalDateTime.now().minusDays(safeDays);
        QueryWrapper<com.books.entity.UserBehavior> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId);
        wrapper.eq("behavior_type", "PURCHASE");
        wrapper.ge("created_at", fromTime);
        long cnt = userBehaviorMapper.selectCount(wrapper);
        return logNormalized(cnt, 20.0);
    }

    @Override
    public double getBookRecommenderSubScore(Long bookId) {
        if (bookId == null) return 0.0;
        QueryWrapper<com.books.entity.RecommendationBook> wrapper = new QueryWrapper<>();
        wrapper.eq("book_id", bookId);
        long cnt = recommendationBookMapper.selectCount(wrapper);
        return cnt > 0 ? 1.0 : 0.0;
    }

    private void addKeywordCount(Long userId, String keyword, String keywordType, int inc) {
        if (userId == null) return;
        String normalized = normalizeKeyword(keyword);
        if (!StringUtils.hasText(normalized)) return;
        if (inc <= 0) return;

        LocalDate today = LocalDate.now();
        QueryWrapper<RecoUserKeywordDaily> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.eq("keyword", normalized);
        wrapper.eq("keyword_type", keywordType);
        wrapper.eq("day", today);

        RecoUserKeywordDaily existing = recoUserKeywordDailyMapper.selectOne(wrapper);
        if (existing != null) {
            RecoUserKeywordDaily update = new RecoUserKeywordDaily();
            update.setId(existing.getId());
            int currentCnt = existing.getCnt() != null ? existing.getCnt() : 0;
            update.setCnt(currentCnt + inc);
            recoUserKeywordDailyMapper.updateById(update);
            return;
        }

        RecoUserKeywordDaily daily = new RecoUserKeywordDaily();
        daily.setUserId(userId);
        daily.setKeyword(normalized);
        daily.setKeywordType(keywordType);
        daily.setDay(today);
        daily.setCnt(inc);
        recoUserKeywordDailyMapper.insert(daily);
    }

    private String normalizeKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) return null;
        String normalized = keyword.trim();
        if (normalized.length() > 100) {
            normalized = normalized.substring(0, 100);
        }
        return normalized;
    }

    private int countOccurrences(String content, String word) {
        int count = 0;
        int idx = 0;
        while (true) {
            idx = content.indexOf(word, idx);
            if (idx < 0) break;
            count++;
            idx += word.length();
        }
        return count;
    }

    private String joinKeywords(Set<String> keywords) {
        if (keywords == null || keywords.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (String k : keywords) {
            if (!StringUtils.hasText(k)) continue;
            if (sb.length() > 0) sb.append(",");
            sb.append(k.trim());
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    private double logNormalized(long cnt, double max) {
        if (cnt <= 0) return 0.0;
        double value = Math.log1p(cnt) / Math.log1p(max);
        if (value > 1.0) value = 1.0;
        if (value < 0.0) value = 0.0;
        return value;
    }
}
