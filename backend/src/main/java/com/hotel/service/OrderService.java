package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hotel.entity.Order;
import com.hotel.entity.OrderItem;

import java.util.List;
import java.util.Map;

public interface OrderService extends IService<Order> {
    Page<Order> getOrderPage(Integer pageNum, Integer pageSize, String status, String orderType);

    Order createReservation(Map<String, Object> params);

    Order createOrder(Map<String, Object> params);

    Order addOrderItems(Long orderId, List<Map<String, Object>> items);

    boolean cancelOrder(Long orderId, String cancelReason, Long operatorId);

    boolean completeOrder(Long orderId);

    Order getOrderWithDetails(Long orderId);
}
