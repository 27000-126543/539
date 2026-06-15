import request from '@/utils/request'

export function pageFlow(params) {
  return request({
    url: '/workorder/flow/page',
    method: 'get',
    params
  })
}

export function listFlow(params) {
  return request({
    url: '/workorder/flow/list',
    method: 'get',
    params
  })
}

export function getFlow(id) {
  return request({
    url: `/workorder/flow/${id}`,
    method: 'get'
  })
}

export function createFlow(data) {
  return request({
    url: '/workorder/flow',
    method: 'post',
    data
  })
}

export function updateFlow(data) {
  return request({
    url: '/workorder/flow',
    method: 'put',
    data
  })
}

export function deleteFlow(id) {
  return request({
    url: `/workorder/flow/${id}`,
    method: 'delete'
  })
}

export function enableFlow(id) {
  return request({
    url: `/workorder/flow/enable/${id}`,
    method: 'put'
  })
}

export function disableFlow(id) {
  return request({
    url: `/workorder/flow/disable/${id}`,
    method: 'put'
  })
}
