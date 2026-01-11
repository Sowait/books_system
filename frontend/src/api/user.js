import request from '@/utils/request'

// ????
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

// ????
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

// ??????
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

// ??????
export function updateUser(data) {
  return request({
    url: '/user/update',
    method: 'put',
    data
  })
}

// ????????
export function getUserPage(paramsOrCurrent, size, keyword) {
  const params =
    paramsOrCurrent && typeof paramsOrCurrent === 'object'
      ? paramsOrCurrent
      : { current: paramsOrCurrent, size, keyword }
  return request({
    url: '/user/page',
    method: 'get',
    params
  })
}

// ??????
export function updateUserStatus(userId, status) {
  return request({
    url: '/user/status',
    method: 'put',
    params: { userId, status }
  })
}

export function deleteUser(userId) {
  return request({
    url: `/user/${userId}`,
    method: 'delete'
  })
}

// ?????????
export function checkUsername(username) {
  return request({
    url: '/user/check-username',
    method: 'get',
    params: { username }
  })
}

// ????????
export function checkEmail(email) {
  return request({
    url: '/user/check-email',
    method: 'get',
    params: { email }
  })
}

// ???????
export function getChildren(parentId) {
  return request({
    url: '/user/children',
    method: 'get',
    params: { parentId }
  })
}

// ?????
export function addChild(data) {
  return request({
    url: '/user/child',
    method: 'post',
    data
  })
}

// ?????
export function updateChild(data) {
  return request({
    url: `/user/child/${data.id}`,
    method: 'put',
    data
  })
}

// ?????
export function deleteChild(childId) {
  return request({
    url: `/user/child/${childId}`,
    method: 'delete'
  })
}

// ???????
export function updateChildStatus(childId, status) {
  return request({
    url: `/user/child/${childId}/status`,
    method: 'put',
    params: { childId, status }
  })
}

// ?????????
export function getChildStats(childId) {
  return request({
    url: `/user/child/${childId}/stats`,
    method: 'get'
  })
}

// ????????
export function setReadingTimeLimit(childId, dailyLimit) {
  return request({
    url: `/user/child/${childId}/reading-time`,
    method: 'post',
    params: { childId, dailyLimit }
  })
}

// ?????????
export function getChildReadingReport(childId, startDate, endDate) {
  return request({
    url: `/user/child/${childId}/reading-report`,
    method: 'get',
    params: { childId, startDate, endDate }
  })
}
// 根据ID获取用户信息
export function getById(userId) {
  return request({
    url: `/user/${userId}`,
    method: 'get'
  })
}
