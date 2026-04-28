package com.hotel.ordering.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.ordering.entity.TableReservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TableReservationMapper extends BaseMapper<TableReservation> {

    @Select("SELECT tr.*, t.table_number, u.username FROM table_reservations tr " +
            "LEFT JOIN tables t ON tr.table_id = t.id " +
            "LEFT JOIN users u ON tr.user_id = u.id " +
            "WHERE tr.deleted = 0 AND tr.user_id = #{userId} " +
            "ORDER BY tr.create_time DESC")
    List<TableReservation> getByUserIdWithDetail(@Param("userId") Long userId);

    @Select("SELECT tr.*, t.table_number, u.username FROM table_reservations tr " +
            "LEFT JOIN tables t ON tr.table_id = t.id " +
            "LEFT JOIN users u ON tr.user_id = u.id " +
            "WHERE tr.deleted = 0 " +
            "ORDER BY tr.create_time DESC")
    List<TableReservation> listWithDetail();

    @Select("SELECT tr.*, t.table_number, u.username FROM table_reservations tr " +
            "LEFT JOIN tables t ON tr.table_id = t.id " +
            "LEFT JOIN users u ON tr.user_id = u.id " +
            "WHERE tr.deleted = 0 AND tr.id = #{id}")
    TableReservation getByIdWithDetail(@Param("id") Long id);
}