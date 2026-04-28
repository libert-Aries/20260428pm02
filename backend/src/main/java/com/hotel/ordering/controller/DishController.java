package com.hotel.ordering.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.ordering.common.Result;
import com.hotel.ordering.entity.Dish;
import com.hotel.ordering.service.DishService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

    @Resource
    private DishService dishService;

    @GetMapping("/featured")
    public Result<List<Dish>> getFeaturedDishes() {
        List<Dish> featuredDishes = dishService.getFeaturedDishes();
        return Result.success(featuredDishes);
    }

    @GetMapping
    public Result<List<Dish>> list() {
        List<Dish> dishes = dishService.listWithCategory();
        return Result.success(dishes);
    }

    @GetMapping("/page")
    public Result<Page<Dish>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId) {
        Page<Dish> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Dish::getName, name);
        }
        if (categoryId != null) {
            queryWrapper.eq(Dish::getCategoryId, categoryId);
        }
        queryWrapper.orderByDesc(Dish::getCreateTime);
        Page<Dish> result = dishService.page(page, queryWrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Dish> getById(@PathVariable Long id) {
        Dish dish = dishService.getByIdWithCategory(id);
        if (dish == null) {
            return Result.error("菜品不存在");
        }
        return Result.success(dish);
    }

    @PostMapping
    public Result<Dish> create(@RequestBody Dish dish) {
        dish.setSales(0);
        dish.setIsFeatured(0);
        boolean success = dishService.save(dish);
        if (success) {
            return Result.success("添加成功", dish);
        }
        return Result.error("添加失败");
    }

    @PutMapping("/{id}")
    public Result<Dish> update(@PathVariable Long id, @RequestBody Dish dish) {
        dish.setId(id);
        boolean success = dishService.updateById(dish);
        if (success) {
            return Result.success("更新成功", dish);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean success = dishService.removeById(id);
        if (success) {
            return Result.success("删除成功", true);
        }
        return Result.error("删除失败");
    }

    @PostMapping("/clean-unpopular")
    public Result<Boolean> cleanUnpopularDishes() {
        boolean success = dishService.deleteUnpopularDishes();
        if (success) {
            return Result.success("清理成功", true);
        }
        return Result.error("清理失败");
    }

    @PutMapping("/{id}/featured")
    public Result<Boolean> toggleFeatured(@PathVariable Long id) {
        Dish dish = dishService.getById(id);
        if (dish == null) {
            return Result.error("菜品不存在");
        }
        dish.setIsFeatured(dish.getIsFeatured() == 1 ? 0 : 1);
        boolean success = dishService.updateById(dish);
        if (success) {
            return Result.success(dish.getIsFeatured() == 1 ? "已设为特色菜" : "已取消特色菜", true);
        }
        return Result.error("操作失败");
    }
}