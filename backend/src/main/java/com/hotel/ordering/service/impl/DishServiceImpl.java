package com.hotel.ordering.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.ordering.entity.Dish;
import com.hotel.ordering.mapper.DishMapper;
import com.hotel.ordering.service.DishService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    @Override
    public List<Dish> getFeaturedDishes() {
        return baseMapper.getFeaturedDishes();
    }

    @Override
    public List<Dish> listWithCategory() {
        return baseMapper.listWithCategory();
    }

    @Override
    public Dish getByIdWithCategory(Long id) {
        return baseMapper.getByIdWithCategory(id);
    }

    @Override
    public boolean deleteUnpopularDishes() {
        LambdaUpdateWrapper<Dish> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.lt(Dish::getPopularityScore, 4.0)
                .or()
                .eq(Dish::getSales, 0);
        return remove(updateWrapper);
    }
}