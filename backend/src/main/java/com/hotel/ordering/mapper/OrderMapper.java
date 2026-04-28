package com.hotel.ordering.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.ordering.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT o.*, t.table_number, u.username FROM orders o " +
            "LEFT JOIN tables t ON o.table_id = t.id " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "WHERE o.deleted = 0 AND o.user_id = #{userId} " +
            "ORDER BY o.create_time DESC")
    List<Order> getByUserIdWithDetail(@Param("userId") Long userId);

    @Select("SELECT o.*, t.table_number, u.username FROM orders o " +
            "LEFT JOIN tables t ON o.table_id = t.id " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "WHERE o.deleted = 0 " +
            "ORDER BY o.create_time DESC")
    List<Order> listWithDetail();

    @Select("SELECT o.*, t.table_number, u.username FROM orders o " +
            "LEFT JOIN tables t ON o.table_id = t.id " +
            "LEFT JOIN users u ON o.user_id = u.id " +
            "WHERE o.deleted = 0 AND o.id = #{id}")
    Order getByIdWithDetail(@Param("id") Long id);
}