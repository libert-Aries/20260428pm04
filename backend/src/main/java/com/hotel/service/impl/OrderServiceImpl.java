package com.hotel.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hotel.entity.*;
import com.hotel.mapper.*;
import com.hotel.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private RestaurantTableMapper tableMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ReservationCancelMapper cancelMapper;

    @Override
    public Page<Order> getOrderPage(Integer pageNum, Integer pageSize, String status, String orderType) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(Order::getStatus, status);
        }
        if (StrUtil.isNotBlank(orderType)) {
            wrapper.eq(Order::getOrderType, orderType);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createReservation(Map<String, Object> params) {
        Long tableId = Long.valueOf(params.get("tableId").toString());
        String customerName = (String) params.get("customerName");
        String customerPhone = (String) params.get("customerPhone");
        String reservationTimeStr = (String) params.get("reservationTime");
        String remark = (String) params.get("remark");

        RestaurantTable table = tableMapper.selectById(tableId);
        if (table == null || !"available".equals(table.getStatus())) {
            throw new RuntimeException("该餐桌不可用");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setTableId(tableId);
        order.setCustomerName(customerName);
        order.setCustomerPhone(customerPhone);
        order.setTotalAmount(BigDecimal.ZERO);
        order.setStatus("pending");
        order.setOrderType("reservation");
        if (StrUtil.isNotBlank(reservationTimeStr)) {
            order.setReservationTime(LocalDateTime.parse(reservationTimeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        } else {
            order.setReservationTime(LocalDateTime.now().plusHours(1));
        }
        order.setRemark(remark);
        this.save(order);

        table.setStatus("reserved");
        tableMapper.updateById(table);

        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Map<String, Object> params) {
        Long tableId = Long.valueOf(params.get("tableId").toString());
        String customerName = (String) params.get("customerName");
        String customerPhone = (String) params.get("customerPhone");
        String remark = (String) params.get("remark");

        RestaurantTable table = tableMapper.selectById(tableId);
        if (table == null || ("occupied".equals(table.getStatus()))) {
            throw new RuntimeException("该餐桌不可用");
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setTableId(tableId);
        order.setCustomerName(customerName);
        order.setCustomerPhone(customerPhone);
        order.setTotalAmount(BigDecimal.ZERO);
        order.setStatus("confirmed");
        order.setOrderType("dine_in");
        order.setRemark(remark);
        this.save(order);

        table.setStatus("occupied");
        tableMapper.updateById(table);

        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order addOrderItems(Long orderId, List<Map<String, Object>> items) {
        Order order = this.getById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if ("cancelled".equals(order.getStatus()) || "refunded".equals(order.getStatus())) {
            throw new RuntimeException("订单已取消或已退订");
        }

        BigDecimal totalAmount = order.getTotalAmount();
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }

        for (Map<String, Object> item : items) {
            Long dishId = Long.valueOf(item.get("dishId").toString());
            Integer quantity = Integer.valueOf(item.get("quantity").toString());

            Dish dish = dishMapper.selectById(dishId);
            if (dish == null || dish.getStatus() != 1) {
                throw new RuntimeException("菜品不存在或已下架：" + dishId);
            }

            BigDecimal subtotal = dish.getPrice().multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(subtotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setDishId(dishId);
            orderItem.setDishName(dish.getDishName());
            orderItem.setPrice(dish.getPrice());
            orderItem.setQuantity(quantity);
            orderItem.setSubtotal(subtotal);
            orderItem.setStatus("normal");
            orderItemMapper.insert(orderItem);
        }

        order.setTotalAmount(totalAmount);
        this.updateById(order);

        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, String cancelReason, Long operatorId) {
        Order order = this.getById(orderId);
        if (order == null) {
            return false;
        }
        if ("cancelled".equals(order.getStatus()) || "refunded".equals(order.getStatus())) {
            return true;
        }

        order.setStatus("cancelled");
        this.updateById(order);

        RestaurantTable table = tableMapper.selectById(order.getTableId());
        if (table != null) {
            table.setStatus("available");
            tableMapper.updateById(table);
        }

        if ("reservation".equals(order.getOrderType())) {
            ReservationCancel cancel = new ReservationCancel();
            cancel.setOrderId(orderId);
            cancel.setCancelReason(cancelReason);
            cancel.setCancelTime(LocalDateTime.now());
            cancel.setOperatorId(operatorId);
            cancelMapper.insert(cancel);

            order.setStatus("refunded");
            this.updateById(order);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeOrder(Long orderId) {
        Order order = this.getById(orderId);
        if (order == null) {
            return false;
        }
        if ("completed".equals(order.getStatus())) {
            return true;
        }

        order.setStatus("completed");
        this.updateById(order);

        RestaurantTable table = tableMapper.selectById(order.getTableId());
        if (table != null) {
            table.setStatus("available");
            tableMapper.updateById(table);
        }

        return true;
    }

    @Override
    public Order getOrderWithDetails(Long orderId) {
        return this.getById(orderId);
    }

    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Random random = new Random();
        int suffix = random.nextInt(10000);
        return "ORD" + dateStr + String.format("%04d", suffix);
    }
}
