package com.books.controller;

import com.books.common.PageResult;
import com.books.common.Result;
import com.books.entity.UserBehavior;
import com.books.service.UserBehaviorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user-behavior")
public class UserBehaviorController {

    @Autowired
    private UserBehaviorService userBehaviorService;

    @PostMapping("/record")
    public Result<String> recordBehavior(@RequestBody UserBehavior behavior) {
        boolean success = userBehaviorService.recordBehavior(behavior);
        if (success) {
            return Result.success("行为记录成功");
        } else {
            return Result.error("行为记录失败");
        }
    }

    @PostMapping("/batch-record")
    public Result<String> batchRecordBehaviors(@RequestBody List<UserBehavior> behaviors) {
        boolean success = userBehaviorService.batchRecordBehaviors(behaviors);
        if (success) {
            return Result.success("批量记录成功");
        } else {
            return Result.error("批量记录失败");
        }
    }

    @GetMapping("/history")
    public Result<PageResult<UserBehavior>> getBehaviorHistory(
            @RequestParam Long userId,
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) String behaviorType,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {
        PageResult<UserBehavior> pageResult = userBehaviorService.getBehaviorHistory(
            userId, bookId, behaviorType, current, size);
        return Result.success(pageResult);
    }

    @GetMapping("/favorites")
    public Result<PageResult<Map<String, Object>>> getUserFavorites(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "20") Integer size) {
        PageResult<Map<String, Object>> pageResult = userBehaviorService.getUserFavoritesWithBookInfo(userId, current, size);
        return Result.success(pageResult);
    }

    @PostMapping("/favorite/add")
    public Result<String> addFavorite(@RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        Long bookId = request.get("bookId");
        boolean success = userBehaviorService.addFavorite(userId, bookId);
        if (success) {
            return Result.success("收藏成功");
        } else {
            return Result.error("收藏失败");
        }
    }

    @DeleteMapping("/favorite/remove")
    public Result<String> removeFavorite(@RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        Long bookId = request.get("bookId");
        boolean success = userBehaviorService.removeFavorite(userId, bookId);
        if (success) {
            return Result.success("取消收藏成功");
        } else {
            return Result.error("取消收藏失败");
        }
    }

    @PostMapping("/favorite/check")
    public Result<Boolean> checkFavoriteStatus(@RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        Long bookId = request.get("bookId");
        boolean isFavorited = userBehaviorService.checkFavoriteStatus(userId, bookId);
        return Result.success(isFavorited);
    }


    @GetMapping("/recommendations")
    public Result<List<Map<String, Object>>> getRecommendations(@RequestParam Long userId) {
        List<Map<String, Object>> recommendations = userBehaviorService.getRecommendations(userId);
        return Result.success(recommendations);
    }

    @GetMapping("/book-recommendations")
    public Result<List<Map<String, Object>>> getBookRecommendations(@RequestParam Long userId) {
        List<Map<String, Object>> recommendations = userBehaviorService.getRecommendations(userId);
        
        // 转换为包含图书信息的推荐结果
        List<Map<String, Object>> bookRecommendations = new ArrayList<>();
        for (Map<String, Object> rec : recommendations) {
            Map<String, Object> bookRec = new HashMap<>();
            bookRec.put("bookId", rec.get("bookId"));
            bookRec.put("reason", rec.get("reason"));
            bookRec.put("score", rec.get("score"));
            // 这里可以添加更多图书信息，比如书名、作者等
            bookRecommendations.add(bookRec);
        }
        
        return Result.success(recommendations);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getUserBehaviorStats(@RequestParam Long userId) {
        Map<String, Object> stats = userBehaviorService.getUserBehaviorStats(userId);
        return Result.success(stats);
    }

    @GetMapping("/reading-progress")
    public Result<Map<String, Object>> getReadingProgress(@RequestParam Long userId) {
        Map<String, Object> progress = userBehaviorService.getReadingProgress(userId);
        return Result.success(progress);
    }

    @DeleteMapping("/remove")
    public Result<String> removeBehavior(
            @RequestParam Long userId,
            @RequestParam Long bookId,
            @RequestParam String behaviorType) {
        boolean success = userBehaviorService.removeBehavior(userId, bookId, behaviorType);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    @GetMapping("/similar-users")
    public Result<List<Map<String, Object>>> getSimilarUsers(@RequestParam Long userId) {
        List<Map<String, Object>> similarUsers = userBehaviorService.getSimilarUsers(userId);
        return Result.success(similarUsers);
    }

    @GetMapping("/hot-books")
    public Result<List<Map<String, Object>>> getHotBooks(
            @RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> hotBooks = userBehaviorService.getHotBooks(days);
        return Result.success(hotBooks);
    }

    @GetMapping("/behavior-analysis")
    public Result<Map<String, Object>> getBehaviorAnalysis(@RequestParam Long userId) {
        Map<String, Object> analysis = userBehaviorService.getBehaviorAnalysis(userId);
        return Result.success(analysis);
    }
}