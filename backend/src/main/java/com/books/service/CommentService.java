package com.books.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.books.entity.Comment;

import java.util.List;
import java.util.Map;

public interface CommentService extends IService<Comment> {
    
    /**
     * 获取图书评论列表
     */
    Page<Comment> getCommentList(Long bookId, Integer current, Integer size);
    
    /**
     * 创建评论
     */
    boolean createComment(Comment comment);
    
    /**
     * 更新评论
     */
    boolean updateComment(Comment comment);
    
    /**
     * 删除评论
     */
    boolean deleteComment(Long id);
    
    /**
     * 点赞评论
     */
    boolean likeComment(Long commentId);
    
    /**
     * 获取用户评论列表
     */
    Page<Comment> getUserComments(Long userId, Integer current, Integer size);
    
    /**
     * 获取管理员评论列表
     */
    Page<Comment> getManageComments(Integer current, Integer size, String keyword, Integer status);
    
    /**
     * 更新评论状态
     */
    boolean updateCommentStatus(Long id, Integer status);
    
    /**
     * 获取评论统计信息
     */
    Map<String, Object> getCommentStats();
    
    /**
     * 根据用户ID获取评论
     */
    List<Comment> getCommentsByUserId(Long userId);
}
