import request from '@/utils/request'

export function listSession(query) {
  return request({
    url: '/channel/session/page',
    method: 'get',
    params: query
  })
}

export function getMySessions(query) {
  return request({
    url: '/channel/session/mine',
    method: 'get',
    params: query
  })
}

export function getQueueList() {
  return request({
    url: '/channel/session/queue',
    method: 'get'
  })
}

export function getSession(id) {
  return request({
    url: '/channel/session/' + id,
    method: 'get'
  })
}

export function getSessionMessages(sessionId, query) {
  return request({
    url: '/channel/message/' + sessionId,
    method: 'get',
    params: query
  })
}

export function sendMessage(data) {
  return request({
    url: '/channel/message',
    method: 'post',
    data
  })
}

export function withdrawMessage(id) {
  return request({
    url: '/channel/message/' + id + '/withdraw',
    method: 'put'
  })
}

export function markMessageRead(sessionId) {
  return request({
    url: '/channel/message/' + sessionId + '/read',
    method: 'put'
  })
}

export function acceptSession(id) {
  return request({
    url: '/channel/session/' + id + '/accept',
    method: 'put'
  })
}

export function assignSession(data) {
  return request({
    url: '/channel/session/assign',
    method: 'put',
    data
  })
}

export function transferSession(data) {
  return request({
    url: '/channel/session/transfer',
    method: 'put',
    data
  })
}

export function closeSession(id, reason) {
  return request({
    url: '/channel/session/' + id + '/close',
    method: 'put',
    params: { reason }
  })
}

export function getRecommendReplies(sessionId) {
  return request({
    url: '/channel/session/' + sessionId + '/recommend',
    method: 'get'
  })
}

export function listSkillGroup(query) {
  return request({
    url: '/channel/skillgroup/page',
    method: 'get',
    params: query
  })
}

export function listAllSkillGroup() {
  return request({
    url: '/channel/skillgroup/list',
    method: 'get'
  })
}

export function searchKnowledge(query) {
  return request({
    url: '/channel/knowledge/search',
    method: 'get',
    params: query
  })
}

export function getSessionStats() {
  return request({
    url: '/channel/session/stats',
    method: 'get'
  })
}
