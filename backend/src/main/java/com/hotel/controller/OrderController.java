package com.hotel.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageResult;
import com.hotel.common.Result;
import com.hotel.entity.Order;
import com.hotel.entity.OrderItem;
import com.hotel.mapper.OrderItemMapper;
import com.hotel.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @GetMapping("/page")
    public Result<PageResult<Order>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderType) {
        Page<Order> page = orderService.getOrderPage(pageNum, pageSize, status, orderType);
        PageResult<Order> result = new PageResult<>(page.getTotal(), page.getRecords());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getDetail(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                        .eq(OrderItem::getOrderId, id)
                        .orderByAsc(OrderItem::getCreateTime)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", items);
        return Result.success(result);
    }

    @PostMapping("/reserve")
    public Result<Order> reserveTable(@RequestBody Map<String, Object> params) {
        try {
            Order order = orderService.createReservation(params);
            return Result.success("预订成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<Order> createOrder(@RequestBody Map<String, Object> params) {
        try {
            Order order = orderService.createOrder(params);
            return Result.success("开单成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{orderId}/items")
    public Result<Order> addItems(@PathVariable Long orderId, @RequestBody Map<String, Object> params) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) params.get("items");
            Order order = orderService.addOrderItems(orderId, items);
            return Result.success("添加菜品成功", order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{orderId}/cancel")
    public Result<Boolean> cancelOrder(
            @PathVariable Long orderId,
            @RequestBody(required = false) Map<String, Object> params) {
        String cancelReason = params != null ? (String) params.get("cancelReason") : null;
        Long operatorId = params != null && params.get("operatorId") != null ? Long.valueOf(params.get("operatorId").toString()) : null;

        try {
            boolean result = orderService.cancelOrder(orderId, cancelReason, operatorId);
            if (result) {
                return Result.success("取消成功", true);
            } else {
                return Result.error("取消失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{orderId}/complete")
    public Result<Boolean> completeOrder(@PathVariable Long orderId) {
        try {
            boolean result = orderService.completeOrder(orderId);
            if (result) {
                return Result.success("订单已完成", true);
            } else {
                return Result.error("完成订单失败");
            }
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/table/{tableId}/active")
    public Result<Order> getActiveOrderByTableId(@PathVariable Long tableId) {
        List<Order> orders = orderService.lambdaQuery()
                .eq(Order::getTableId, tableId)
                .in(Order::getStatus, "pending", "confirmed")
                .orderByDesc(Order::getCreateTime)
                .list();
        if (orders.isEmpty()) {
            return Result.success(null);
        }
        return Result.success(orders.get(0));
    }
}
