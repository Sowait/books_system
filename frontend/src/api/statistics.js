import request from '@/utils/request'

// 获取系统概览统计
export function getSystemOverview() {
  return request({
    url: '/statistics/overview',
    method: 'get'
  })
}

// 获取用户统计信息
export function getUserStatistics(startDate, endDate) {
  return request({
    url: '/statistics/user-stats',
    method: 'get',
    params: { startDate, endDate }
  })
}

// 获取图书统计信息
export function getBookStatistics(startDate, endDate) {
  return request({
    url: '/statistics/book-stats',
    method: 'get',
    params: { startDate, endDate }
  })
}

// 获取订单统计信息
export function getOrderStatistics(startDate, endDate) {
  return request({
    url: '/statistics/order-stats',
    method: 'get',
    params: { startDate, endDate }
  })
}

// 获取分类统计信息
export function getCategoryStatistics() {
  return request({
    url: '/statistics/category-stats',
    method: 'get'
  })
}

// 获取阅读统计信息
export function getReadingStatistics(startDate, endDate, userId) {
  return request({
    url: '/statistics/reading-stats',
    method: 'get',
    params: { startDate, endDate, userId }
  })
}

// 获取用户行为统计信息
export function getBehaviorStatistics(startDate, endDate, userId) {
  return request({
    url: '/statistics/behavior-stats',
    method: 'get',
    params: { startDate, endDate, userId }
  })
}

// 获取热门图书
export function getPopularBooks(days, limit) {
  return request({
    url: '/statistics/popular-books',
    method: 'get',
    params: { days, limit }
  })
}

// 获取活跃用户
export function getActiveUsers(days, limit) {
  return request({
    url: '/statistics/active-users',
    method: 'get',
    params: { days, limit }
  })
}

// 获取销售趋势
export function getSalesTrend(startDate, endDate) {
  return request({
    url: '/statistics/sales-trend',
    method: 'get',
    params: { startDate, endDate }
  })
}

// 获取用户增长趋势
export function getUserGrowth(startDate, endDate) {
  return request({
    url: '/statistics/user-growth',
    method: 'get',
    params: { startDate, endDate }
  })
}

// 获取阅读时间分布
export function getReadingTimeDistribution(startDate, endDate, userId) {
  return request({
    url: '/statistics/reading-time-distribution',
    method: 'get',
    params: { startDate, endDate, userId }
  })
}

// 获取年龄分布
export function getAgeDistribution() {
  return request({
    url: '/statistics/age-distribution',
    method: 'get'
  })
}

// 获取家长子女统计
export function getParentChildStatistics() {
  return request({
    url: '/statistics/parent-child-stats',
    method: 'get'
  })
}

// 获取推荐书单统计
export function getRecommendationStatistics() {
  return request({
    url: '/statistics/recommendation-stats',
    method: 'get'
  })
}

export function getRecoWeights() {
  return request({
    url: '/statistics/reco/weights',
    method: 'get'
  })
}

export function getRecoOverview(userId, startDate, endDate) {
  return request({
    url: '/statistics/reco/overview',
    method: 'get',
    params: { userId, startDate, endDate }
  })
}

export function getRecoTopKeywords(userId, startDate, endDate, limit) {
  return request({
    url: '/statistics/reco/top-keywords',
    method: 'get',
    params: { userId, startDate, endDate, limit }
  })
}

export function getRecoSentimentTop(userId, startDate, endDate, limit) {
  return request({
    url: '/statistics/reco/sentiment-top',
    method: 'get',
    params: { userId, startDate, endDate, limit }
  })
}

export function getRecoBookStats(userId, startDate, endDate, limit) {
  return request({
    url: '/statistics/reco/book-stats',
    method: 'get',
    params: { userId, startDate, endDate, limit }
  })
}

// 导出统计数据
export function exportStatistics(type, startDate, endDate) {
  return request({
    url: '/statistics/export',
    method: 'get',
    params: { type, startDate, endDate }
  })
}
