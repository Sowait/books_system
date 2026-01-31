package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.books.entity.Comment;
import com.books.entity.User;
import com.books.entity.Book;
import com.books.mapper.CommentMapper;
import com.books.service.CommentService;
import com.books.service.RecoAnalyticsService;
import com.books.service.UserService;
import com.books.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private UserService userService;
    
    @Autowired
    private BookService bookService;

    @Autowired
    private RecoAnalyticsService recoAnalyticsService;

    @Override
    public Page<Comment> getCommentList(Long bookId, Integer current, Integer size) {
        Page<Comment> page = new Page<>(current, size);
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        
        wrapper.eq("book_id", bookId);
        wrapper.eq("status", 1); // 只显示正常状态的评论
        wrapper.orderByDesc("created_at");
        
        return page(page, wrapper);
    }

    @Override
    public boolean createComment(Comment comment) {
        // 设置默认值
        if (comment.getStatus() == null) {
            comment.setStatus(1);
        }
        if (comment.getLikeCount() == null) {
            comment.setLikeCount(0);
        }
        comment.setCreatedAt(LocalDateTime.now());

        boolean success = save(comment);
        if (success) {
            try {
                recoAnalyticsService.recordComment(comment);
            } catch (Exception ignored) {
            }
        }
        return success;
    }

    @Override
    public boolean updateComment(Comment comment) {
        // 检查评论是否存在
        Comment existingComment = getById(comment.getId());
        if (existingComment == null) {
            return false;
        }
        
        // 只允许更新内容和评分
        Comment updateComment = new Comment();
        updateComment.setId(comment.getId());
        updateComment.setContent(comment.getContent());
        updateComment.setRating(comment.getRating());
        
        return updateById(updateComment);
    }

    @Override
    public boolean deleteComment(Long id) {
        Comment comment = getById(id);
        if (comment == null) {
            return false;
        }
        
        // 软删除：设置状态为0
        comment.setStatus(0);
        return updateById(comment);
    }

    @Override
    public boolean likeComment(Long commentId) {
        Comment comment = getById(commentId);
        if (comment == null) {
            return false;
        }
        
        // 增加点赞数
        comment.setLikeCount(comment.getLikeCount() + 1);
        return updateById(comment);
    }

    @Override
    public Page<Comment> getUserComments(Long userId, Integer current, Integer size) {
        Page<Comment> page = new Page<>(current, size);
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("created_at");
        
        return page(page, wrapper);
    }

    @Override
    public Page<Comment> getManageComments(Integer current, Integer size, String keyword, Integer status) {
        Page<Comment> page = new Page<>(current, size);
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("content", keyword)
                    .or().like("book_title", keyword));
        }
        
        if (status != null) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("created_at");
        
        Page<Comment> result = page(page, wrapper);
        
        // 设置扩展字段
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            result.getRecords().forEach(this::setCommentExtendedFields);
        }
        
        return result;
    }
    
    /**
     * 设置评论扩展字段
     */
    private void setCommentExtendedFields(Comment comment) {
        try {
            // 获取用户信息
            User user = userService.getById(comment.getUserId());
            if (user != null) {
                comment.setUsername(user.getUsername());
                comment.setUserAvatar(user.getAvatar() != null ? user.getAvatar() : "/default-avatar.jpg");
            } else {
                comment.setUsername("未知用户");
                comment.setUserAvatar("/default-avatar.jpg");
            }
            
            // 获取图书信息
            Book book = bookService.getById(comment.getBookId());
            if (book != null) {
                comment.setBookTitle(book.getTitle());
            } else {
                comment.setBookTitle("未知图书");
            }
        } catch (Exception e) {
            // 异常处理，设置默认值
            comment.setUsername("用户" + comment.getUserId());
            comment.setUserAvatar("/default-avatar.jpg");
            comment.setBookTitle("图书" + comment.getBookId());
        }
    }

    @Override
    public boolean updateCommentStatus(Long id, Integer status) {
        Comment comment = new Comment();
        comment.setId(id);
        comment.setStatus(status);
        return updateById(comment);
    }

    @Override
    public Map<String, Object> getCommentStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总评论数
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        stats.put("totalComments", count(wrapper));
        
        // 正常评论数
        wrapper.eq("status", 1);
        stats.put("activeComments", count(wrapper));
        
        // 平均评分
        Map<String, Object> avgRating = baseMapper.getAverageRating();
        stats.put("averageRating", avgRating.get("avgRating"));
        
        // 各评分分布
        stats.put("ratingDistribution", baseMapper.getRatingDistribution());
        
        return stats;
    }

    @Override
    public List<Comment> getCommentsByUserId(Long userId) {
        QueryWrapper<Comment> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("created_at");
        List<Comment> comments = list(wrapper);
        
        // 设置图书信息
        comments.forEach(comment -> {
            Book book = bookService.getById(comment.getBookId());
            if (book != null) {
                comment.setBookTitle(book.getTitle());
                comment.setBookCover(book.getCoverImage());
                comment.setBookAuthor(book.getAuthor());
            }
        });
        
        return comments;
    }
}
