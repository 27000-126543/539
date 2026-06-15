import request from '@/utils/request'

export function pageKnowledge(params) {
  return request({
    url: '/channel/knowledge/page',
    method: 'get',
    params
  })
}

export function listKnowledge(params) {
  return request({
    url: '/channel/knowledge/list',
    method: 'get',
    params
  })
}

export function getKnowledge(id) {
  return request({
    url: `/channel/knowledge/${id}`,
    method: 'get'
  })
}

export function createKnowledge(data) {
  return request({
    url: '/channel/knowledge',
    method: 'post',
    data
  })
}

export function updateKnowledge(data) {
  return request({
    url: '/channel/knowledge',
    method: 'put',
    data
  })
}

export function deleteKnowledge(id) {
  return request({
    url: `/channel/knowledge/${id}`,
    method: 'delete'
  })
}

export function searchKnowledge(params) {
  return request({
    url: '/channel/knowledge/search',
    method: 'get',
    params
  })
}

export function auditKnowledge(data) {
  return request({
    url: '/channel/knowledge/audit',
    method: 'post',
    data
  })
}

export function feedbackKnowledge(data) {
  return request({
    url: '/channel/knowledge/feedback',
    method: 'post',
    data
  })
}
