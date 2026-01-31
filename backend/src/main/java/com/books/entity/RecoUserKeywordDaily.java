package com.books.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("reco_user_keyword_daily")
public class RecoUserKeywordDaily {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("keyword")
    private String keyword;

    @TableField("keyword_type")
    private String keywordType;

    @TableField("day")
    private LocalDate day;

    @TableField("cnt")
    private Integer cnt;

    @TableField(value = "last_seen_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lastSeenAt;
}

