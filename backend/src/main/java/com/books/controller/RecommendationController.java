package com.books.controller;

import com.books.common.PageResult;
import com.books.common.Result;
import com.books.entity.RecommendationList;
import com.books.service.RecommendationService;
import com.books.service.impl.RecommendationServiceImpl;
import com.books.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recommendation")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private JwtUtil jwtUtil;

    // 从请求中获取当前用户ID
    private Long getCurrentUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 去掉 "Bearer " 前缀
            try {
                return jwtUtil.getUserIdFromToken(token);
            } catch (Exception e) {
                // Token无效，返回默认管理员ID（临时处理）
                return 1L;
            }
        }
        // 没有token，返回默认管理员ID（临时处理）
        return 1L;
    }

    // 从请求中获取当前用户角色
    private String getCurrentUserRole(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            try {
                return jwtUtil.getRoleFromToken(token);
            } catch (Exception e) {
                // Token无效，返回默认角色
                return "ADMIN";
            }
        }
        // 没有token，返回默认角色
        return "ADMIN";
    }

    @PostMapping("/list")
    public Result<String> createRecommendationList(
            @RequestBody RecommendationList list,
            HttpServletRequest request) {
        try {
            Long currentUserId = getCurrentUserId(request);
            list.setCreatorId(currentUserId);

            boolean success = recommendationService.createRecommendationList(list);
            if (success) {
                return Result.success("推荐书单创建成功");
            } else {
                return Result.error("创建失败");
            }
        } catch (Exception e) {
            return Result.error("创建失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<PageResult<RecommendationList>> getRecommendationLists(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long creatorId,
            @RequestParam(required = false) Integer status, // 状态参数
            @RequestParam(required = false, defaultValue = "false") Boolean adminMode, // 管理员模式
            HttpServletRequest request) {
        
        String userRole = getCurrentUserRole(request);
        boolean isAdmin = "ADMIN".equals(userRole);
        

           RecommendationServiceImpl serviceImpl = (RecommendationServiceImpl) recommendationService;
            PageResult<RecommendationList> pageResult = serviceImpl.getAllRecommendationLists(
                current, size, keyword, creatorId, status);
            return Result.success(pageResult);

    }

    @GetMapping("/list/{id}")
    public Result<RecommendationList> getRecommendationList(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "false") Boolean adminMode,
            HttpServletRequest request) {
        
        RecommendationList list = recommendationService.getRecommendationList(id);
        if (list != null) {
            // 非管理员模式下，只能查看上架的书单
            if (!adminMode && list.getStatus() != 1) {
                return Result.error("书单不存在或已下架");
            }
            
            return Result.success(list);
        } else {
            return Result.error("书单不存在");
        }
    }

    @PutMapping("/list/{id}")
    public Result<String> updateRecommendationList(
            @PathVariable Long id,
            @RequestBody RecommendationList list,
            HttpServletRequest request) {
        
        // 检查权限：只有创建者或管理员可以修改
        RecommendationList existingList = recommendationService.getRecommendationList(id);
        if (existingList == null) {
            return Result.error("书单不存在");
        }
        
        Long currentUserId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        
        if (!existingList.getCreatorId().equals(currentUserId) && !"ADMIN".equals(userRole)) {
            return Result.error("没有权限修改此书单");
        }
        
        list.setId(id);
        boolean success = recommendationService.updateRecommendationList(list);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    @DeleteMapping("/list/{id}")
    public Result<String> deleteRecommendationList(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        // 检查权限：只有创建者或管理员可以删除
        RecommendationList existingList = recommendationService.getRecommendationList(id);
        if (existingList == null) {
            return Result.error("书单不存在");
        }
        
        Long currentUserId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        
        if (!existingList.getCreatorId().equals(currentUserId) && !"ADMIN".equals(userRole)) {
            return Result.error("没有权限删除此书单");
        }
        
        boolean success = recommendationService.deleteRecommendationList(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.error("删除失败");
        }
    }

    @PutMapping("/list/{id}/status")
    public Result<String> updateRecommendationStatus(
            @PathVariable Long id,
            @RequestParam Integer status,
            HttpServletRequest request) {
        
        // 检查权限：只有管理员可以修改状态
        String userRole = getCurrentUserRole(request);
        if (!"ADMIN".equals(userRole)) {
            return Result.error("没有权限修改书单状态");
        }
        
        boolean success = recommendationService.updateRecommendationStatus(id, status);
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    @PostMapping("/list/{id}/books")
    public Result<String> addBooksToList(
            @PathVariable Long id,
            @RequestBody List<Long> bookIds,
            HttpServletRequest request) {
        
        // 检查权限：只有创建者或管理员可以添加图书
        RecommendationList existingList = recommendationService.getRecommendationList(id);
        if (existingList == null) {
            return Result.error("书单不存在");
        }
        
        Long currentUserId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        
        if (!existingList.getCreatorId().equals(currentUserId) && !"ADMIN".equals(userRole)) {
            return Result.error("没有权限修改此书单");
        }
        
        boolean success = recommendationService.addBooksToList(id, bookIds);
        if (success) {
            return Result.success("添加图书成功");
        } else {
            return Result.error("添加图书失败");
        }
    }

    @DeleteMapping("/list/{listId}/books/{bookId}")
    public Result<String> removeBookFromList(
            @PathVariable Long listId,
            @PathVariable Long bookId,
            HttpServletRequest request) {
        
        // 检查权限：只有创建者或管理员可以移除图书
        RecommendationList existingList = recommendationService.getRecommendationList(listId);
        if (existingList == null) {
            return Result.error("书单不存在");
        }
        
        Long currentUserId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        
        if (!existingList.getCreatorId().equals(currentUserId) && !"ADMIN".equals(userRole)) {
            return Result.error("没有权限修改此书单");
        }
        
        boolean success = recommendationService.removeBookFromList(listId, bookId);
        if (success) {
            return Result.success("移除图书成功");
        } else {
            return Result.error("移除图书失败");
        }
    }

    @PutMapping("/list/{listId}/books/sort")
    public Result<String> updateBookSort(
            @PathVariable Long listId,
            @RequestBody List<Map<String, Object>> bookSorts,
            HttpServletRequest request) {
        
        // 检查权限：只有创建者或管理员可以修改排序
        RecommendationList existingList = recommendationService.getRecommendationList(listId);
        if (existingList == null) {
            return Result.error("书单不存在");
        }
        
        Long currentUserId = getCurrentUserId(request);
        String userRole = getCurrentUserRole(request);
        
        if (!existingList.getCreatorId().equals(currentUserId) && !"ADMIN".equals(userRole)) {
            return Result.error("没有权限修改此书单");
        }
        
        boolean success = recommendationService.updateBookSort(listId, bookSorts);
        if (success) {
            return Result.success("排序更新成功");
        } else {
            return Result.error("排序更新失败");
        }
    }

    @PostMapping("/list/{id}/like")
    public Result<String> likeRecommendationList(@PathVariable Long id) {
        boolean success = recommendationService.likeRecommendationList(id);
        if (success) {
            return Result.success("点赞成功");
        } else {
            return Result.error("点赞失败");
        }
    }

    @GetMapping("/hot")
    public Result<List<RecommendationList>> getHotRecommendationLists(
            @RequestParam(defaultValue = "10") Integer limit) {
        List<RecommendationList> hotLists = recommendationService.getHotRecommendationLists(limit);
        return Result.success(hotLists);
    }

    @GetMapping("/personalized")
    public Result<List<RecommendationList>> getPersonalizedRecommendations(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "5") Integer limit) {
        List<RecommendationList> personalizedLists = recommendationService.getPersonalizedRecommendations(userId, limit);
        return Result.success(personalizedLists);
    }

    @GetMapping("/category/{categoryId}")
    public Result<List<RecommendationList>> getRecommendationsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "10") Integer limit) {
        List<RecommendationList> categoryLists = recommendationService.getRecommendationsByCategory(categoryId, limit);
        return Result.success(categoryLists);
    }

    @GetMapping("/search")
    public Result<PageResult<RecommendationList>> searchRecommendationLists(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        PageResult<RecommendationList> pageResult = recommendationService.searchRecommendationLists(
            keyword, current, size);
        return Result.success(pageResult);
    }

    @GetMapping("/list/{id}/books")
    public Result<List<Map<String, Object>>> getBooksInList(@PathVariable Long id) {
        List<Map<String, Object>> books = recommendationService.getBooksInList(id);
        return Result.success(books);
    }

    @PostMapping("/list/{id}/view")
    public Result<String> incrementViewCount(@PathVariable Long id) {
        boolean success = recommendationService.incrementViewCount(id);
        if (success) {
            return Result.success("浏览量增加成功");
        } else {
            return Result.error("操作失败");
        }
    }
}
