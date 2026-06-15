import request from '@/utils/request'

export function getTriggerPage(params) {
  return request({
    url: '/marketing/trigger/page',
    method: 'get',
    params
  })
}

export function getTriggerDetail(id) {
  return request({
    url: `/marketing/trigger/${id}`,
    method: 'get'
  })
}

export function createTrigger(data) {
  return request({
    url: '/marketing/trigger',
    method: 'post',
    data
  })
}

export function updateTrigger(data) {
  return request({
    url: '/marketing/trigger',
    method: 'put',
    data
  })
}

export function deleteTrigger(id) {
  return request({
    url: `/marketing/trigger/${id}`,
    method: 'delete'
  })
}

export function enableTrigger(id) {
  return request({
    url: `/marketing/trigger/${id}/enable`,
    method: 'post'
  })
}

export function disableTrigger(id) {
  return request({
    url: `/marketing/trigger/${id}/disable`,
    method: 'post'
  })
}

export function evaluateTrigger(triggerEvent, customerId, eventData) {
  return request({
    url: '/marketing/trigger/evaluate',
    method: 'post',
    params: { triggerEvent, customerId },
    data: eventData
  })
}

export function manualTrigger(triggerId, customerIds) {
  return request({
    url: `/marketing/trigger/${triggerId}/manual`,
    method: 'post',
    data: customerIds
  })
}

export function getTriggerLogs(params) {
  return request({
    url: '/marketing/trigger/logs/page',
    method: 'get',
    params
  })
}
