package com.books.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("comments")
public class Comment {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("book_id")
    private Long bookId;

    @TableField("content")
    private String content;

    @TableField("rating")
    private Integer rating;

    @TableField("like_count")
    private Integer likeCount;

    @TableField("status")
    private Integer status;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    // 添加用户名和图书标题字段（用于前端显示）
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private String bookTitle;
    
    @TableField(exist = false)
    private String userAvatar;
    
    @TableField(exist = false)
    private String bookCover;
    
    @TableField(exist = false)
    private String bookAuthor;
}