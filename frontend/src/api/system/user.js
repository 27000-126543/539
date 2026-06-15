import request from '@/utils/request'

export function listUser(query) {
  return request({
    url: '/system/user/page',
    method: 'get',
    params: query
  })
}

export function getUser(userId) {
  return request({
    url: '/system/user/' + userId,
    method: 'get'
  })
}

export function addUser(data) {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

export function delUser(userId) {
  return request({
    url: '/system/user/' + userId,
    method: 'delete'
  })
}

export function resetUserPwd(data) {
  return request({
    url: '/system/user/resetPassword',
    method: 'put',
    data
  })
}

export function changeUserStatus(data) {
  return request({
    url: '/system/user/updateStatus',
    method: 'put',
    data
  })
}

export function assignUserRoles(data) {
  return request({
    url: '/system/user/assignRoles',
    method: 'put',
    data
  })
}

export function getRoleIdsByUserId(userId) {
  return request({
    url: '/system/user/' + userId + '/roles',
    method: 'get'
  })
}

export function exportUser(query) {
  return request({
    url: '/system/user/export',
    method: 'get',
    params: query,
    responseType: 'blob'
  })
}

export function listAllDept() {
  return request({
    url: '/system/dept/list',
    method: 'get'
  })
}

export function listAllPost() {
  return request({
    url: '/system/post/list',
    method: 'get'
  })
}

export function listAllRole() {
  return request({
    url: '/system/role/list',
    method: 'get'
  })
}
