package com.books.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("books")
public class Book {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("isbn")
    private String isbn;

    @TableField("title")
    private String title;

    @TableField("subtitle")
    private String subtitle;

    @TableField("author")
    private String author;

    @TableField("publisher")
    private String publisher;

    @TableField("publish_date")
    private LocalDate publishDate;

    @TableField("category_id")
    private Long categoryId;

    @TableField("age_range")
    private String ageRange;

    @TableField("cover_image")
    private String coverImage;

    @TableField("description")
    private String description;

    @TableField("price")
    private BigDecimal price;

    @TableField("page_count")
    private Integer pageCount;

    @TableField("language")
    private String language;

    @TableField("status")
    private Integer status;

    @TableField("created_by")
    private Long createdBy;

    @TableField("reviewer_id")
    private Long reviewerId;

    @TableField("review_note")
    private String reviewNote;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    // ?????????????
    @TableField(exist = false)
    private Double averageRating;
    
    @TableField(exist = false)
    private Integer ratingCount;
    
    @TableField(exist = false)
    private String categoryName;
    
    @TableField(exist = false)
    private String creatorName;

    @TableField(exist = false)
    private Double recommendationScore;

    @TableField(exist = false)
    private List<Map<String, Object>> recommendationContributions;

}
