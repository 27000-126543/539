import request from '@/utils/request'

export function listRole(query) {
  return request({
    url: '/system/role/page',
    method: 'get',
    params: query
  })
}

export function getRole(roleId) {
  return request({
    url: '/system/role/' + roleId,
    method: 'get'
  })
}

export function addRole(data) {
  return request({
    url: '/system/role',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/system/role',
    method: 'put',
    data
  })
}

export function delRole(roleId) {
  return request({
    url: '/system/role/' + roleId,
    method: 'delete'
  })
}

export function assignMenu(data) {
  return request({
    url: '/system/role/assignMenus',
    method: 'put',
    data
  })
}

export function assignDataScope(data) {
  return request({
    url: '/system/role/assignDataScope',
    method: 'put',
    data
  })
}
