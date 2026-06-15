import request from '@/utils/request'

export function listCustomer(query) {
  return request({
    url: '/customer/page',
    method: 'get',
    params: query
  })
}

export function getCustomer(id) {
  return request({
    url: '/customer/' + id,
    method: 'get'
  })
}

export function getCustomerPortrait(id) {
  return request({
    url: '/customer/' + id + '/portrait',
    method: 'get'
  })
}

export function getCustomerDashboard() {
  return request({
    url: '/customer/dashboard',
    method: 'get'
  })
}

export function addCustomer(data) {
  return request({
    url: '/customer',
    method: 'post',
    data
  })
}

export function updateCustomer(data) {
  return request({
    url: '/customer',
    method: 'put',
    data
  })
}

export function delCustomer(ids) {
  return request({
    url: '/customer/' + ids,
    method: 'delete'
  })
}

export function assignCustomer(data) {
  return request({
    url: '/customer/assign',
    method: 'put',
    data
  })
}

export function batchBindTags(data) {
  return request({
    url: '/customer/bindTags',
    method: 'put',
    data
  })
}

export function updateCustomerLevel(data) {
  return request({
    url: '/customer/updateLevel',
    method: 'put',
    data
  })
}

export function updateCustomerStatus(data) {
  return request({
    url: '/customer/updateStatus',
    method: 'put',
    data
  })
}

export function listTag(query) {
  return request({
    url: '/customer/tag/page',
    method: 'get',
    params: query
  })
}

export function listAllTag() {
  return request({
    url: '/customer/tag/list',
    method: 'get'
  })
}

export function getTag(id) {
  return request({
    url: '/customer/tag/' + id,
    method: 'get'
  })
}

export function addTag(data) {
  return request({
    url: '/customer/tag',
    method: 'post',
    data
  })
}

export function updateTag(data) {
  return request({
    url: '/customer/tag',
    method: 'put',
    data
  })
}

export function delTag(ids) {
  return request({
    url: '/customer/tag/' + ids,
    method: 'delete'
  })
}

export function toggleTagStatus(id, status) {
  return request({
    url: '/customer/tag/' + id + '/status/' + status,
    method: 'put'
  })
}

export function listInteraction(query) {
  return request({
    url: '/customer/interaction/page',
    method: 'get',
    params: query
  })
}

export function getCustomerInteractions(customerId) {
  return request({
    url: '/customer/interaction/customer/' + customerId,
    method: 'get'
  })
}

export function addInteraction(data) {
  return request({
    url: '/customer/interaction',
    method: 'post',
    data
  })
}
