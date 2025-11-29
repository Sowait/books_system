package com.books.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("orders")
public class Order {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("order_no")
    private String orderNo;

    @TableField("user_id")
    private Long userId;

    @TableField("total_amount")
    private BigDecimal totalAmount;

    @TableField("payment_method")
    private String paymentMethod;

    @TableField("payment_status")
    private Integer paymentStatus;

    @TableField("status")
    private Integer status;

    @TableField("receiver_name")
    private String receiverName;

    @TableField("receiver_phone")
    private String receiverPhone;

    @TableField("receiver_address")
    private String receiverAddress;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private Date createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private Date updatedAt;

    // ?????????????
    @TableField(exist = false)
    private List<OrderItem> orderItems;
    
    @TableField(exist = false)
    private String statusText;
    
    @TableField(exist = false)
    private String paymentStatusText;
    
    @TableField(exist = false)
    private String username;
    
    @TableField(exist = false)
    private String userAvatar;

    // ??????
    public enum OrderStatus {
        PENDING(0, "???"),
        PAID(1, "???"),
        SHIPPED(2, "???"),
        COMPLETED(3, "???"),
        CANCELLED(4, "???");

        private final Integer code;
        private final String desc;

        OrderStatus(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }

        public static String getDescByCode(Integer code) {
            for (OrderStatus status : values()) {
                if (status.getCode().equals(code)) {
                    return status.getDesc();
                }
            }
            return "????";
        }
    }

    // ??????
    public enum PaymentStatus {
        UNPAID(0, "???"),
        PAID(1, "???");

        private final Integer code;
        private final String desc;

        PaymentStatus(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }

        public static String getDescByCode(Integer code) {
            for (PaymentStatus status : values()) {
                if (status.getCode().equals(code)) {
                    return status.getDesc();
                }
            }
            return "????";
        }
    }
}