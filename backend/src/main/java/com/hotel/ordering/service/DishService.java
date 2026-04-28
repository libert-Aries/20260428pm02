package com.hotel.ordering.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.ordering.entity.Dish;

import java.util.List;

public interface DishService extends IService<Dish> {

    List<Dish> getFeaturedDishes();

    List<Dish> listWithCategory();

    Dish getByIdWithCategory(Long id);

    boolean deleteUnpopularDishes();
}