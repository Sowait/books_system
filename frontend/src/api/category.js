import request from '@/utils/request'

// 获取分类列表
export function getCategoryList() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

// 获取分类树形结构
export function getCategoryTree() {
  return request({
    url: '/category/tree',
    method: 'get'
  })
}

// 分页查询分类
export function getCategoryPage(params) {
  return request({
    url: '/category/page',
    method: 'get',
    params
  })
}

// 获取分类详情
export function getCategoryDetail(id) {
  return request({
    url: '/category/detail',
    method: 'get',
    params: { id }
  })
}

// 创建分类
export function createCategory(data) {
  return request({
    url: '/category/create',
    method: 'post',
    data
  })
}

// 更新分类
export function updateCategory(data) {
  return request({
    url: '/category/update',
    method: 'put',
    data
  })
}

// 删除分类
export function deleteCategory(id) {
  return request({
    url: '/category/delete',
    method: 'delete',
    params: { id }
  })
}

// 更新分类状态
export function updateCategoryStatus(id, status) {
  return request({
    url: '/category/status',
    method: 'put',
    params: { id, status }
  })
}

// 获取分类统计信息
export function getCategoryStats() {
  return request({
    url: '/category/stats',
    method: 'get'
  })
}