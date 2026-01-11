import request from '@/utils/request'

// 获取订单列表
export function getOrderList(userId, current, size, status) {
  return request({
    url: '/order/list',
    method: 'get',
    params: { userId, current, size, status }
  })
}

// 获取订单详情
export function getOrderDetail(id) {
  return request({
    url: '/order/detail',
    method: 'get',
    params: { id }
  })
}

// 创建订单
export function createOrder(data) {
  return request({
    url: '/order/create',
    method: 'post',
    data
  })
}

// 取消订单
export function cancelOrder(id) {
  return request({
    url: '/order/cancel',
    method: 'put',
    params: { id }
  })
}

// 支付订单
export function payOrder(id, paymentMethod) {
  return request({
    url: '/order/pay',
    method: 'put',
    data: { id, paymentMethod }
  })
}

// 发货
export function shipOrder(id) {
  return request({
    url: '/order/ship',
    method: 'put',
    params: { id }
  })
}

// 完成订单
export function completeOrder(id) {
  return request({
    url: '/order/complete',
    method: 'put',
    params: { id }
  })
}

// 获取管理端订单列表
export function getManageOrders(current, size, keyword, status, paymentStatus) {
  return request({
    url: '/order/manage',
    method: 'get',
    params: { current, size, keyword, status, paymentStatus }
  })
}

// 获取订单统计信息
export function getOrderStats() {
  return request({
    url: '/order/stats',
    method: 'get'
  })
}

// 获取用户订单统计信息
export function getUserOrderStats(userId) {
  return request({
    url: '/order/user-stats',
    method: 'get',
    params: { userId }
  })
}

// 批量取消订单
export function batchCancelOrders(orderIds) {
  return request({
    url: '/order/batch-cancel',
    method: 'post',
    data: orderIds
  })
}

// 导出订单
export function exportOrders(startDate, endDate, status) {
  return request({
    url: '/order/export',
    method: 'get',
    params: { startDate, endDate, status }
  })
}
// 根据用户ID获取订单列表
export function getOrdersByUserId(userId) {
  return request({
    url: '/order/by-user',
    method: 'get',
    params: { userId }
  })
}
