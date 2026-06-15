import request from '@/utils/request'

export function pageInteraction(params) {
  return request({
    url: '/customer/interaction/page',
    method: 'get',
    params
  })
}

export function listInteraction(params) {
  return request({
    url: '/customer/interaction/list',
    method: 'get',
    params
  })
}

export function getInteraction(id) {
  return request({
    url: `/customer/interaction/${id}`,
    method: 'get'
  })
}

export function createInteraction(data) {
  return request({
    url: '/customer/interaction',
    method: 'post',
    data
  })
}

export function updateInteraction(data) {
  return request({
    url: '/customer/interaction',
    method: 'put',
    data
  })
}

export function deleteInteraction(id) {
  return request({
    url: `/customer/interaction/${id}`,
    method: 'delete'
  })
}

export function getChannelStats(params) {
  return request({
    url: '/customer/interaction/channel-stats',
    method: 'get',
    params
  })
}

export function getTimeSlotStats(params) {
  return request({
    url: '/customer/interaction/timeslot-stats',
    method: 'get',
    params
  })
}
