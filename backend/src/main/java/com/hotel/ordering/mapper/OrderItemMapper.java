package com.hotel.ordering.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.ordering.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    @Select("SELECT oi.*, d.name as dish_name, d.image as dish_image FROM order_items oi " +
            "LEFT JOIN dishes d ON oi.dish_id = d.id " +
            "WHERE oi.order_id = #{orderId}")
    List<OrderItem> getByOrderIdWithDish(@Param("orderId") Long orderId);
}