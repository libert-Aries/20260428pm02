package com.hotel.ordering.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.ordering.common.Result;
import com.hotel.ordering.entity.Order;
import com.hotel.ordering.entity.OrderItem;
import com.hotel.ordering.service.OrderService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Resource
    private OrderService orderService;

    @GetMapping("/user/{userId}")
    public Result<List<Order>> getByUserId(@PathVariable Long userId) {
        List<Order> orders = orderService.getByUserId(userId);
        return Result.success(orders);
    }

    @GetMapping
    public Result<List<Order>> list() {
        List<Order> orders = orderService.listWithDetail();
        return Result.success(orders);
    }

    @GetMapping("/page")
    public Result<Page<Order>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            queryWrapper.eq(Order::getUserId, userId);
        }
        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }
        queryWrapper.orderByDesc(Order::getCreateTime);
        Page<Order> result = orderService.page(page, queryWrapper);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Order> getById(@PathVariable Long id) {
        Order order = orderService.getByIdWithDetail(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @PostMapping
    public Result<Order> create(@RequestBody Order order) {
        Order createdOrder = orderService.createOrder(order, order.getOrderItems());
        if (createdOrder != null) {
            return Result.success("下单成功", createdOrder);
        }
        return Result.error("下单失败");
    }

    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = orderService.updateOrderStatus(id, status);
        if (success) {
            return Result.success("状态更新成功", true);
        }
        return Result.error("状态更新失败");
    }

    @PostMapping("/{id}/cancel")
    public Result<Boolean> cancel(@PathVariable Long id) {
        boolean success = orderService.cancelOrder(id);
        if (success) {
            return Result.success("取消成功", true);
        }
        return Result.error("取消失败");
    }
}