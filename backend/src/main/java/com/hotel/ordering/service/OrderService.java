package com.hotel.ordering.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.ordering.entity.Order;
import com.hotel.ordering.entity.OrderItem;

import java.util.List;

public interface OrderService extends IService<Order> {

    Order createOrder(Order order, List<OrderItem> orderItems);

    List<Order> getByUserId(Long userId);

    List<Order> listWithDetail();

    Order getByIdWithDetail(Long id);

    boolean updateOrderStatus(Long orderId, Integer status);

    boolean cancelOrder(Long orderId);
}