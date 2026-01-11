import request from '@/utils/request'

export const getBookList = (params) => {
  return request({
    url: '/book/list',
    method: 'get',
    params
  })
}

export const getManageBookList = (params) => {
  return request({
    url: '/book/manage',
    method: 'get',
    params
  })
}

export const getBookDetail = (id) => {
  return request({
    url: '/book/detail',
    method: 'get',
    params: { id }
  })
}

export const searchBooks = (params) => {
  return request({
    url: '/book/search',
    method: 'get',
    params
  })
}

export const getHotBooks = (limit = 10) => {
  return request({
    url: '/book/hot',
    method: 'get',
    params: { limit }
  })
}

export const getRecommendBooks = (userId, limit = 10) => {
  return request({
    url: '/book/recommend',
    method: 'get',
    params: { userId, limit }
  })
}

export const createBook = (data) => {
  return request({
    url: '/book/create',
    method: 'post',
    data
  })
}

export const updateBook = (data) => {
  return request({
    url: '/book/update',
    method: 'put',
    data
  })
}

export const updateBookStatus = (bookId, status) => {
  return request({
    url: '/book/status',
    method: 'put',
    params: { bookId, status }
  })
}

export const deleteBook = (bookId) => {
  return request({
    url: '/book/delete',
    method: 'delete',
    params: { bookId }
  })
}

// 根据用户行为获取图书列表
export function getBooksByUserBehavior(userId, behaviorType) {
  return request({
    url: '/book/user-behavior',
    method: 'get',
    params: { userId, behaviorType }
  })
}
