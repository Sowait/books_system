import request from '@/utils/request'

// 创建推荐书单
export function createRecommendationList(data) {
  return request({
    url: '/recommendation/list',
    method: 'post',
    data
  })
}

// 获取推荐书单列表
export function getRecommendationLists(current, size, keyword, creatorId, status, adminMode) {
  return request({
    url: '/recommendation/list',
    method: 'get',
    params: { current, size, keyword, creatorId, status, adminMode }
  })
}

// 获取推荐书单详情
export function getRecommendationList(id, adminMode) {
  return request({
    url: `/recommendation/list/${id}`,
    method: 'get',
    params: { adminMode }
  })
}

// 更新推荐书单
export function updateRecommendationList(id, data) {
  return request({
    url: `/recommendation/list/${id}`,
    method: 'put',
    data
  })
}

// 删除推荐书单
export function deleteRecommendationList(id) {
  return request({
    url: `/recommendation/list/${id}`,
    method: 'delete'
  })
}

// 更新推荐书单状态
export function updateRecommendationStatus(id, status) {
  return request({
    url: `/recommendation/list/${id}/status`,
    method: 'put',
    params: { id, status }
  })
}

// 向书单添加图书
export function addBooksToList(id, bookIds) {
  return request({
    url: `/recommendation/list/${id}/books`,
    method: 'post',
    data: bookIds
  })
}

// 从书单移除图书
export function removeBookFromList(listId, bookId) {
  return request({
    url: `/recommendation/list/${listId}/books/${bookId}`,
    method: 'delete'
  })
}

// 更新书单中图书的排序
export function updateBookSort(listId, bookSorts) {
  return request({
    url: `/recommendation/list/${listId}/books/sort`,
    method: 'put',
    data: bookSorts
  })
}

// 点赞推荐书单
export function likeRecommendationList(id) {
  return request({
    url: `/recommendation/list/${id}/like`,
    method: 'post'
  })
}

// 获取热门推荐书单
export function getHotRecommendationLists(limit) {
  return request({
    url: '/recommendation/hot',
    method: 'get',
    params: { limit }
  })
}

// 获取个性化推荐书单
export function getPersonalizedRecommendations(userId, limit) {
  return request({
    url: '/recommendation/personalized',
    method: 'get',
    params: { userId, limit }
  })
}

// 根据分类获取推荐书单
export function getRecommendationsByCategory(categoryId, limit) {
  return request({
    url: `/recommendation/category/${categoryId}`,
    method: 'get',
    params: { limit }
  })
}

// 搜索推荐书单
export function searchRecommendationLists(keyword, current, size) {
  return request({
    url: '/recommendation/search',
    method: 'get',
    params: { keyword, current, size }
  })
}

// 获取书单中的图书
export function getBooksInList(id) {
  return request({
    url: `/recommendation/list/${id}/books`,
    method: 'get'
  })
}

// 增加书单浏览量
export function incrementViewCount(id) {
  return request({
    url: `/recommendation/list/${id}/view`,
    method: 'post'
  })
}