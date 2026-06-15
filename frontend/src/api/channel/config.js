import request from '@/utils/request'

export function pageConfig(params) {
  return request({
    url: '/channel/config/page',
    method: 'get',
    params
  })
}

export function listConfig(params) {
  return request({
    url: '/channel/config/list',
    method: 'get',
    params
  })
}

export function getConfig(id) {
  return request({
    url: `/channel/config/${id}`,
    method: 'get'
  })
}

export function createConfig(data) {
  return request({
    url: '/channel/config',
    method: 'post',
    data
  })
}

export function updateConfig(data) {
  return request({
    url: '/channel/config',
    method: 'put',
    data
  })
}

export function deleteConfig(id) {
  return request({
    url: `/channel/config/${id}`,
    method: 'delete'
  })
}

export function enableConfig(id) {
  return request({
    url: `/channel/config/enable/${id}`,
    method: 'put'
  })
}

export function disableConfig(id) {
  return request({
    url: `/channel/config/disable/${id}`,
    method: 'put'
  })
}
