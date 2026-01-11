package com.books.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.books.common.PageResult;
import com.books.common.Result;
import com.books.entity.Order;
import com.books.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    public Result<PageResult<Order>> getOrderList(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        
        PageResult<Order> pageResult = orderService.getOrderList(userId, current, size, status);
        return Result.success(pageResult);
    }

    @GetMapping("/detail")
    public Result<Order> getOrderDetail(@RequestParam Long id) {
        Order order = orderService.getOrderDetail(id);
        if (order != null) {
            return Result.success(order);
        } else {
            return Result.error("订单不存在");
        }
    }

    @PostMapping("/create")
    public Result<String> createOrder(@RequestBody Order order) {
        try {
            String orderNo = orderService.createOrder(order);
            return Result.success("订单创建成功", orderNo);
        } catch (Exception e) {
            return Result.error("订单创建失败：" + e.getMessage());
        }
    }

    @PutMapping("/cancel")
    public Result<String> cancelOrder(@RequestParam Long id) {
        boolean success = orderService.cancelOrder(id);
        if (success) {
            return Result.success("订单取消成功");
        } else {
            return Result.error("订单取消失败");
        }
    }

    @PutMapping("/pay")
    public Result<String> payOrder(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String paymentMethod = params.get("paymentMethod").toString();
        boolean success = orderService.payOrder(id, paymentMethod);
        if (success) {
            return Result.success("订单支付成功");
        } else {
            return Result.error("订单支付失败");
        }
    }

    @PutMapping("/ship")
    public Result<String> shipOrder(@RequestParam Long id) {
        boolean success = orderService.shipOrder(id);
        if (success) {
            return Result.success("订单发货成功");
        } else {
            return Result.error("订单发货失败");
        }
    }

    @PutMapping("/complete")
    public Result<String> completeOrder(@RequestParam Long id) {
        boolean success = orderService.completeOrder(id);
        if (success) {
            return Result.success("订单完成成功");
        } else {
            return Result.error("订单完成失败");
        }
    }

    @GetMapping("/manage")
    public Result<PageResult<Order>> getManageOrders(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentStatus) {
        
        PageResult<Order> pageResult = orderService.getManageOrders(current, size, keyword, status, paymentStatus);
        return Result.success(pageResult);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getOrderStats() {
        Map<String, Object> stats = orderService.getOrderStats();
        return Result.success(stats);
    }

    @GetMapping("/user-stats")
    public Result<Map<String, Object>> getUserOrderStats(@RequestParam Long userId) {
        Map<String, Object> stats = orderService.getUserOrderStats(userId);
        return Result.success(stats);
    }

    @PostMapping("/batch-cancel")
    public Result<String> batchCancelOrders(@RequestBody List<Long> orderIds) {
        boolean success = orderService.batchCancelOrders(orderIds);
        if (success) {
            return Result.success("批量取消订单成功");
        } else {
            return Result.error("批量取消订单失败");
        }
    }

    @GetMapping("/export")
    public Result<String> exportOrders(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String status) {
        String exportUrl = orderService.exportOrders(startDate, endDate, status);
        return Result.success("订单导出成功", exportUrl);
    }

    @GetMapping("/by-user")
    public Result<java.util.List<Order>> getOrdersByUserId(@RequestParam Long userId) {
        java.util.List<Order> orders = orderService.getOrdersByUserId(userId);
        return Result.success(orders);
    }
}
