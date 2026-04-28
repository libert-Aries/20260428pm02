package com.hotel.ordering.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("orders")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private Long tableId;

    private BigDecimal totalAmount;

    private Integer status;

    private LocalDateTime reservationTime;

    private LocalDateTime actualTime;

    private String contactName;

    private String contactPhone;

    private Integer peopleCount;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String tableNumber;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private List<OrderItem> orderItems;
}