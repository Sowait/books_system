package com.books.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.books.common.PageResult;
import com.books.entity.Order;
import com.books.entity.OrderItem;
import com.books.mapper.BookMapper;
import com.books.mapper.OrderMapper;
import com.books.mapper.OrderItemMapper;
import com.books.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private BookMapper bookMapper;
    
    @Autowired
    private com.books.mapper.OrderItemMapper orderItemMapper;

    @Override
    public PageResult<Order> getOrderList(Long userId, Integer current, Integer size, String status) {
        Page<Order> page = new Page<>(current, size);
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        
        if (StringUtils.hasText(status)) {
            wrapper.eq("status", status);
        }
        
        wrapper.orderByDesc("created_at");
        Page<Order> result = page(page, wrapper);
        
        // 填充订单详情和状态文本
        if (!CollectionUtils.isEmpty(result.getRecords())) {
            result.getRecords().forEach(order -> {
                setOrderExtendedFields(order);
            });
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }

    @Override
    public Order getOrderDetail(Long id) {
        Order order = getById(id);
        if (order != null) {
            // 填充订单详情和扩展字段
            setOrderExtendedFields(order);
        }
        return order;
    }

    @Override
    @Transactional
    public String createOrder(Order order) throws Exception {
        // 生成订单号
        String orderNo = generateOrderNo();
        order.setOrderNo(orderNo);
        
        // 设置默认状态
        order.setStatus(0); // 待支付
        order.setPaymentStatus(0); // 未支付
        order.setCreatedAt(new Date());
        order.setUpdatedAt(new Date());
        
        // 计算订单总金额
        BigDecimal totalAmount = calculateTotalAmount(order);
        order.setTotalAmount(totalAmount);
        
        // 保存订单
        boolean success = save(order);
        if (!success) {
            throw new Exception("订单保存失败");
        }
        
        // 保存订单详情
        saveOrderItems(order);
        
        return orderNo;
    }

    @Override
    public boolean cancelOrder(Long id) {
        Order order = getById(id);
        if (order == null) {
            return false;
        }
        
        // 只有待支付和已支付的订单可以取消
        if (order.getStatus() > 1) {
            return false;
        }
        
        order.setStatus(4); // 已取消
        order.setUpdatedAt(new Date());
        return updateById(order);
    }

    @Override
    public boolean payOrder(Long id, String paymentMethod) {
        Order order = getById(id);
        if (order == null) {
            return false;
        }
        
        // 只有待支付的订单可以支付
        if (order.getStatus() != 0) {
            return false;
        }
        
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus(1); // 已支付
        order.setStatus(1); // 已支付
        order.setUpdatedAt(new Date());
        
        return updateById(order);
    }

    @Override
    public boolean shipOrder(Long id) {
        Order order = getById(id);
        if (order == null) {
            return false;
        }
        
        // 只有已支付的订单可以发货
        if (order.getStatus() != 1) {
            return false;
        }
        
        order.setStatus(2); // 已发货
        order.setUpdatedAt(new Date());
        
        return updateById(order);
    }

    @Override
    public boolean completeOrder(Long id) {
        Order order = getById(id);
        if (order == null) {
            return false;
        }
        
        // 只有已发货的订单可以完成
        if (order.getStatus() != 2) {
            return false;
        }
        
        order.setStatus(3); // 已完成
        order.setUpdatedAt(new Date());
        
        return updateById(order);
    }

    @Override
    public PageResult<Order> getManageOrders(Integer current, Integer size, String keyword, String status, String paymentStatus) {
        Page<Order> page = new Page<>(current, size);
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like("order_no", keyword)
                    .or().like("receiver_name", keyword)
                    .or().like("receiver_phone", keyword));
        }
        
        if (StringUtils.hasText(status)) {
            wrapper.eq("status", status);
        }
        
        if (StringUtils.hasText(paymentStatus)) {
            wrapper.eq("payment_status", paymentStatus);
        }
        
        wrapper.orderByDesc("created_at");
        Page<Order> result = page(page, wrapper);
        
        return new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
    }

    @Override
    public Map<String, Object> getOrderStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总订单数
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        stats.put("totalOrders", count(wrapper));
        
        // 各状态订单数
        Map<String, Long> statusStats = new HashMap<>();
        statusStats.put("pending", count(new QueryWrapper<Order>().eq("status", 0)));
        statusStats.put("paid", count(new QueryWrapper<Order>().eq("status", 1)));
        statusStats.put("shipped", count(new QueryWrapper<Order>().eq("status", 2)));
        statusStats.put("completed", count(new QueryWrapper<Order>().eq("status", 3)));
        statusStats.put("cancelled", count(new QueryWrapper<Order>().eq("status", 4)));
        stats.put("statusStats", statusStats);
        
        // 总销售额
        QueryWrapper<Order> salesWrapper = new QueryWrapper<>();
        salesWrapper.eq("status", 3); // 已完成的订单
        List<Order> completedOrders = list(salesWrapper);
        BigDecimal totalSales = completedOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalSales", totalSales);
        
        // 今日订单数
        QueryWrapper<Order> todayWrapper = new QueryWrapper<>();
        todayWrapper.apply("DATE(created_at) = CURDATE()");
        stats.put("todayOrders", count(todayWrapper));
        
        return stats;
    }

    @Override
    public Map<String, Object> getUserOrderStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        
        // 总订单数
        stats.put("totalOrders", count(wrapper));
        
        // 各状态订单数
        Map<String, Long> statusStats = new HashMap<>();
        statusStats.put("pending", count(new QueryWrapper<Order>().eq("user_id", userId).eq("status", 0)));
        statusStats.put("paid", count(new QueryWrapper<Order>().eq("user_id", userId).eq("status", 1)));
        statusStats.put("shipped", count(new QueryWrapper<Order>().eq("user_id", userId).eq("status", 2)));
        statusStats.put("completed", count(new QueryWrapper<Order>().eq("user_id", userId).eq("status", 3)));
        statusStats.put("cancelled", count(new QueryWrapper<Order>().eq("user_id", userId).eq("status", 4)));
        stats.put("statusStats", statusStats);
        
        // 总消费金额
        QueryWrapper<Order> spentWrapper = new QueryWrapper<>();
        spentWrapper.eq("user_id", userId).eq("status", 3);
        List<Order> completedOrders = list(spentWrapper);
        BigDecimal totalSpent = completedOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalSpent", totalSpent);
        
        return stats;
    }

    @Override
    @Transactional
    public boolean batchCancelOrders(List<Long> orderIds) {
        if (CollectionUtils.isEmpty(orderIds)) {
            return false;
        }
        
        List<Order> orders = listByIds(orderIds);
        List<Order> toCancel = orders.stream()
                .filter(order -> order.getStatus() <= 1) // 只能取消待支付和已支付的订单
                .collect(Collectors.toList());
        
        if (CollectionUtils.isEmpty(toCancel)) {
            return false;
        }
        
        toCancel.forEach(order -> {
            order.setStatus(4); // 已取消
            order.setUpdatedAt(new Date());
        });
        
        return updateBatchById(toCancel);
    }

    @Override
    public String exportOrders(String startDate, String endDate, String status) {
        // 这里实现订单导出逻辑
        // 可以导出为Excel或CSV格式
        // 返回下载链接
        return "/downloads/orders_export_" + System.currentTimeMillis() + ".xlsx";
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        String random = String.valueOf((int) (Math.random() * 1000));
        return "ORD" + timestamp + random;
    }

    /**
     * 计算订单总金额
     */
    private BigDecimal calculateTotalAmount(Order order) {
        // 这里应该根据订单中的商品计算总金额
        if (order.getOrderItems() != null && order.getOrderItems().size()>0) {
            return order.getOrderItems().get(0).getPrice();
        }
        // 暂时返回一个默认值
        return BigDecimal.valueOf(100.00);
    }

    /**
     * 保存订单详情
     */
    private void saveOrderItems(Order order) {
        // 检查订单是否有订单项
        if (CollectionUtils.isEmpty(order.getOrderItems())) {
            return;
        }
        
        // 保存每个订单项
        for (OrderItem orderItem : order.getOrderItems()) {
            orderItem.setOrderId(order.getId());
            orderItem.setCreatedAt(new Date());
            
            // 如果图书信息为空，需要从图书表查询
            if (StringUtils.isEmpty(orderItem.getBookTitle()) || StringUtils.isEmpty(orderItem.getBookAuthor())) {
                // 这里可以添加查询图书信息的逻辑
                // 但为了简化，我们假设前端已经传入了完整的图书信息
            }
            
            orderItemMapper.insert(orderItem);
        }
    }

    /**
     * 设置订单扩展字段
     */
    private void setOrderExtendedFields(Order order) {
        // 设置状态文本
        order.setStatusText(getOrderStatusText(order.getStatus()));
        order.setPaymentStatusText(getPaymentStatusText(order.getPaymentStatus()));
        
        // 查询订单项
        QueryWrapper<OrderItem> itemWrapper = new QueryWrapper<>();
        itemWrapper.eq("order_id", order.getId());
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        order.setOrderItems(orderItems != null ? orderItems : new ArrayList<>());
    }

    /**
     * 获取订单状态文本
     */
    private String getOrderStatusText(Integer status) {
        switch (status) {
            case 0: return "待支付";
            case 1: return "已支付";
            case 2: return "已发货";
            case 3: return "已完成";
            case 4: return "已取消";
            default: return "未知状态";
        }
    }

    /**
     * 获取支付状态文本
     */
    private String getPaymentStatusText(Integer paymentStatus) {
        switch (paymentStatus) {
            case 0: return "未支付";
            case 1: return "已支付";
            default: return "未知状态";
        }
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        QueryWrapper<Order> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        wrapper.orderByDesc("created_at");
        List<Order> orders = list(wrapper);
        
        // 填充订单扩展字段和订单项
        if (orders != null && !orders.isEmpty()) {
            orders.forEach(this::setOrderExtendedFields);
        }
        
        return orders;
    }
}