import request from '@/utils/request'

export function pageMessage(params) {
  return request({
    url: '/channel/message/page',
    method: 'get',
    params
  })
}

export function listMessage(params) {
  return request({
    url: '/channel/message/list',
    method: 'get',
    params
  })
}

export function getMessage(id) {
  return request({
    url: `/channel/message/${id}`,
    method: 'get'
  })
}

export function sendMessage(data) {
  return request({
    url: '/channel/message/send',
    method: 'post',
    data
  })
}

export function recallMessage(id) {
  return request({
    url: `/channel/message/recall/${id}`,
    method: 'post'
  })
}

export function markRead(params) {
  return request({
    url: '/channel/message/mark-read',
    method: 'post',
    params
  })
}

export function markAllRead(sessionId) {
  return request({
    url: `/channel/message/mark-all-read/${sessionId}`,
    method: 'post'
  })
}
