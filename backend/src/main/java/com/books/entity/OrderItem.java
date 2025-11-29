package com.books.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("order_items")
public class OrderItem {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("order_id")
    private Long orderId;

    @TableField("book_id")
    private Long bookId;

    @TableField("book_title")
    private String bookTitle;

    @TableField("book_author")
    private String bookAuthor;

    @TableField("cover_image")
    private String coverImage;

    @TableField("price")
    private BigDecimal price;

    @TableField("quantity")
    private Integer quantity;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private Date createdAt;

    // 扩展字段（不映射到数据库）
    @TableField(exist = false)
    private String bookDescription;
    
    @TableField(exist = false)
    private String bookIsbn;
    
    @TableField(exist = false)
    private String bookPublisher;
    
    @TableField(exist = false)
    private BigDecimal subtotal;
    
    // 计算小计
    public BigDecimal getSubtotal() {
        if (price != null && quantity != null) {
            return price.multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
}