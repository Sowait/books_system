package com.books.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.books.common.PageResult;
import com.books.entity.Order;

import java.util.List;
import java.util.Map;

public interface OrderService extends IService<Order> {
    
    /**
     * 获取用户订单列表
     */
    PageResult<Order> getOrderList(Long userId, Integer current, Integer size, String status);
    
    /**
     * 获取订单详情
     */
    Order getOrderDetail(Long id);
    
    /**
     * 创建订单
     */
    String createOrder(Order order) throws Exception;
    
    /**
     * 取消订单
     */
    boolean cancelOrder(Long id);
    
    /**
     * 支付订单
     */
    boolean payOrder(Long id, String paymentMethod);
    
    /**
     * 发货
     */
    boolean shipOrder(Long id);
    
    /**
     * 完成订单
     */
    boolean completeOrder(Long id);
    
    /**
     * 获取管理端订单列表
     */
    PageResult<Order> getManageOrders(Integer current, Integer size, String keyword, String status, String paymentStatus);
    
    /**
     * 获取订单统计信息
     */
    Map<String, Object> getOrderStats();
    
    /**
     * 获取用户订单统计信息
     */
    Map<String, Object> getUserOrderStats(Long userId);
    
    /**
     * 批量取消订单
     */
    boolean batchCancelOrders(List<Long> orderIds);
    
    /**
     * 导出订单
     */
    String exportOrders(String startDate, String endDate, String status);
    
    /**
     * 根据用户ID获取订单列表
     */
    List<Order> getOrdersByUserId(Long userId);
}