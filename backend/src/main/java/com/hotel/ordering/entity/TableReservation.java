package com.hotel.ordering.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("table_reservations")
public class TableReservation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String reservationNo;

    private Long userId;

    private Long tableId;

    private LocalDateTime reservationTime;

    private Integer peopleCount;

    private String contactName;

    private String contactPhone;

    private Integer status;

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
}