package com.hotel.ordering.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.ordering.entity.Order;
import com.hotel.ordering.entity.OrderItem;
import com.hotel.ordering.mapper.OrderItemMapper;
import com.hotel.ordering.mapper.OrderMapper;
import com.hotel.ordering.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Resource
    private OrderItemMapper orderItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Order order, List<OrderItem> orderItems) {
        String orderNo = "ORD" + IdUtil.getSnowflakeNextIdStr();
        order.setOrderNo(orderNo);
        order.setStatus(0);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItem item : orderItems) {
            totalAmount = totalAmount.add(item.getAmount());
        }
        order.setTotalAmount(totalAmount);

        save(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        return order;
    }

    @Override
    public List<Order> getByUserId(Long userId) {
        List<Order> orders = baseMapper.getByUserIdWithDetail(userId);
        for (Order order : orders) {
            List<OrderItem> orderItems = orderItemMapper.getByOrderIdWithDish(order.getId());
            order.setOrderItems(orderItems);
        }
        return orders;
    }

    @Override
    public List<Order> listWithDetail() {
        List<Order> orders = baseMapper.listWithDetail();
        for (Order order : orders) {
            List<OrderItem> orderItems = orderItemMapper.getByOrderIdWithDish(order.getId());
            order.setOrderItems(orderItems);
        }
        return orders;
    }

    @Override
    public Order getByIdWithDetail(Long id) {
        Order order = baseMapper.getByIdWithDetail(id);
        if (order != null) {
            List<OrderItem> orderItems = orderItemMapper.getByOrderIdWithDish(order.getId());
            order.setOrderItems(orderItems);
        }
        return order;
    }

    @Override
    public boolean updateOrderStatus(Long orderId, Integer status) {
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        order.setStatus(status);
        if (status == 2) {
            order.setActualTime(LocalDateTime.now());
        }
        return updateById(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null) {
            return false;
        }
        if (order.getStatus() == 2 || order.getStatus() == 3) {
            return false;
        }
        order.setStatus(3);
        return updateById(order);
    }
}