import request from '@/utils/request'

// 获取图书评论列表
export function getCommentList(bookId, params) {
  return request({
    url: '/comment/list',
    method: 'get',
    params: {
      bookId,
      ...params
    }
  })
}

// 获取评论详情
export function getCommentDetail(id) {
  return request({
    url: '/comment/detail',
    method: 'get',
    params: { id }
  })
}

// 创建评论
export function createComment(data) {
  return request({
    url: '/comment/create',
    method: 'post',
    data
  })
}

// 更新评论
export function updateComment(data) {
  return request({
    url: '/comment/update',
    method: 'put',
    data
  })
}

// 删除评论
export function deleteComment(id) {
  return request({
    url: '/comment/delete',
    method: 'delete',
    params: { id }
  })
}

// 点赞评论
export function likeComment(commentId) {
  return request({
    url: '/comment/like',
    method: 'post',
    params: { commentId }
  })
}

// 获取用户评论列表
export function getUserComments(userId, params) {
  return request({
    url: '/comment/user',
    method: 'get',
    params: {
      userId,
      ...params
    }
  })
}

// 获取管理员评论列表
export function getManageComments(params) {
  return request({
    url: '/comment/manage',
    method: 'get',
    params
  })
}

// 更新评论状态
export function updateCommentStatus(id, status) {
  return request({
    url: '/comment/status',
    method: 'put',
    params: { id, status }
  })
}

// 获取评论统计信息
export function getCommentStats() {
  return request({
    url: '/comment/stats',
    method: 'get'
  })
}
// 根据用户ID获取评论列表
export function getCommentsByUserId(userId) {
  return request({
    url: '/comment/by-user',
    method: 'get',
    params: { userId }
  })
}
