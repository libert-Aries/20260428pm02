package com.hotel.ordering.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hotel.ordering.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    @Select("SELECT d.*, c.name as category_name FROM dishes d " +
            "LEFT JOIN categories c ON d.category_id = c.id " +
            "WHERE d.deleted = 0 AND d.is_featured = 1 AND d.status = 1 " +
            "ORDER BY d.popularity_score DESC LIMIT 10")
    List<Dish> getFeaturedDishes();

    @Select("SELECT d.*, c.name as category_name FROM dishes d " +
            "LEFT JOIN categories c ON d.category_id = c.id " +
            "WHERE d.deleted = 0 AND d.status = 1 " +
            "ORDER BY d.sales DESC")
    List<Dish> listWithCategory();

    @Select("SELECT d.*, c.name as category_name FROM dishes d " +
            "LEFT JOIN categories c ON d.category_id = c.id " +
            "WHERE d.deleted = 0 AND d.id = #{id}")
    Dish getByIdWithCategory(@Param("id") Long id);
}