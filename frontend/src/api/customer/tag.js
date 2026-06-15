import request from '@/utils/request'

export function pageTag(params) {
  return request({
    url: '/customer/tag/page',
    method: 'get',
    params
  })
}

export function listTag(params) {
  return request({
    url: '/customer/tag/list',
    method: 'get',
    params
  })
}

export function getTag(id) {
  return request({
    url: `/customer/tag/${id}`,
    method: 'get'
  })
}

export function createTag(data) {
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

export function deleteTag(id) {
  return request({
    url: `/customer/tag/${id}`,
    method: 'delete'
  })
}

export function enableTag(id) {
  return request({
    url: `/customer/tag/enable/${id}`,
    method: 'put'
  })
}

export function disableTag(id) {
  return request({
    url: `/customer/tag/disable/${id}`,
    method: 'put'
  })
}

export function updateTagStatus(data) {
  return request({
    url: '/customer/tag/status',
    method: 'put',
    data
  })
}
