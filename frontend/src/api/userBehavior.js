import request from '@/utils/request'

// 记录用户行为
export function recordBehavior(data) {
  return request({
    url: '/user-behavior/record',
    method: 'post',
    data
  })
}

// 批量记录用户行为
export function batchRecordBehaviors(data) {
  return request({
    url: '/user-behavior/batch-record',
    method: 'post',
    data
  })
}

// 获取用户行为历史
export function getBehaviorHistory(userId, bookId, behaviorType, current, size) {
  return request({
    url: '/user-behavior/history',
    method: 'get',
    params: { userId, bookId, behaviorType, current, size }
  })
}

// 获取用户收藏列表
export function getUserFavorites(userId, current, size) {
  return request({
    url: '/user-behavior/favorites',
    method: 'get',
    params: { userId, current, size }
  })
}

// 添加收藏
export function addFavorite(userId, bookId) {
  return request({
    url: '/user-behavior/favorite/add',
    method: 'post',
    data: { userId, bookId }
  })
}

// 取消收藏
export function removeFavorite(userId, bookId) {
  return request({
    url: '/user-behavior/favorite/remove',
    method: 'delete',
    data: { userId, bookId }
  })
}

// 检查是否已收藏
export function checkFavoriteStatus(userId, bookId) {
  return request({
    url: '/user-behavior/favorite/check',
    method: 'post',
    data: { userId, bookId }
  })
}

// 购买图书
export function purchaseBook(userId, bookId) {
  return request({
    url: '/user-behavior/purchase',
    method: 'post',
    data: { userId, bookId }
  })
}

// 获取推荐图书
export function getRecommendations(userId) {
  return request({
    url: '/user-behavior/recommendations',
    method: 'get',
    params: { userId }
  })
}

// 获取图书推荐（用于猜你喜欢）
export function getBookRecommendations(userId) {
  return request({
    url: '/user-behavior/book-recommendations',
    method: 'get',
    params: { userId }
  })
}

// 获取用户行为统计
export function getUserBehaviorStats(userId) {
  return request({
    url: '/user-behavior/stats',
    method: 'get',
    params: { userId }
  })
}

// 获取用户阅读进度
export function getReadingProgress(userId) {
  return request({
    url: '/user-behavior/reading-progress',
    method: 'get',
    params: { userId }
  })
}

// 删除用户行为记录
export function removeBehavior(userId, bookId, behaviorType) {
  return request({
    url: '/user-behavior/remove',
    method: 'delete',
    params: { userId, bookId, behaviorType }
  })
}

// 获取相似用户
export function getSimilarUsers(userId) {
  return request({
    url: '/user-behavior/similar-users',
    method: 'get',
    params: { userId }
  })
}

// 获取热门图书
export function getHotBooks(days) {
  return request({
    url: '/user-behavior/hot-books',
    method: 'get',
    params: { days }
  })
}

// 获取用户行为分析
export function getBehaviorAnalysis(userId) {
  return request({
    url: '/user-behavior/behavior-analysis',
    method: 'get',
    params: { userId }
  })
}
