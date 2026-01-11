package com.books.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.books.common.PageResult;
import com.books.common.Result;
import com.books.entity.Comment;
import com.books.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping("/list")
    public Result<PageResult<Comment>> getCommentList(
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Comment> page = commentService.getCommentList(bookId, current, size);
        PageResult<Comment> pageResult = new PageResult<>(page.getTotal(), page.getRecords(), page.getCurrent(), page.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/detail")
    public Result<Comment> getCommentDetail(@RequestParam Long id) {
        Comment comment = commentService.getById(id);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        return Result.success(comment);
    }

    @PostMapping("/create")
    public Result<String> createComment(@RequestBody Comment comment) {
        boolean success = commentService.createComment(comment);
        if (success) {
            return Result.success("评论发表成功");
        } else {
            return Result.error("评论发表失败");
        }
    }

    @PutMapping("/update")
    public Result<String> updateComment(@RequestBody Comment comment) {
        boolean success = commentService.updateComment(comment);
        if (success) {
            return Result.success("评论更新成功");
        } else {
            return Result.error("评论更新失败");
        }
    }

    @DeleteMapping("/delete")
    public Result<String> deleteComment(@RequestParam Long id) {
        boolean success = commentService.deleteComment(id);
        if (success) {
            return Result.success("评论删除成功");
        } else {
            return Result.error("评论删除失败");
        }
    }

    @PostMapping("/like")
    public Result<String> likeComment(@RequestParam Long commentId) {
        boolean success = commentService.likeComment(commentId);
        if (success) {
            return Result.success("点赞成功");
        } else {
            return Result.error("点赞失败");
        }
    }

    @GetMapping("/user")
    public Result<PageResult<Comment>> getUserComments(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Comment> page = commentService.getUserComments(userId, current, size);
        PageResult<Comment> pageResult = new PageResult<>(page.getTotal(), page.getRecords(), page.getCurrent(), page.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/manage")
    public Result<PageResult<Comment>> getManageComments(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Comment> page = commentService.getManageComments(current, size, keyword, status);
        PageResult<Comment> pageResult = new PageResult<>(page.getTotal(), page.getRecords(), page.getCurrent(), page.getSize());
        return Result.success(pageResult);
    }

    @PutMapping("/status")
    public Result<String> updateCommentStatus(
            @RequestParam Long id,
            @RequestParam Integer status) {
        boolean success = commentService.updateCommentStatus(id, status);
        if (success) {
            return Result.success("状态更新成功");
        } else {
            return Result.error("状态更新失败");
        }
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getCommentStats() {
        Map<String, Object> stats = commentService.getCommentStats();
        return Result.success(stats);
    }

    @GetMapping("/by-user")
    public Result<java.util.List<Comment>> getCommentsByUserId(@RequestParam Long userId) {
        java.util.List<Comment> comments = commentService.getCommentsByUserId(userId);
        return Result.success(comments);
    }

}
