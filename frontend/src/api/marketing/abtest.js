import request from '@/utils/request'

export function getAbTestPage(params) {
  return request({
    url: '/marketing/abtest/page',
    method: 'get',
    params
  })
}

export function getAbTestDetail(id) {
  return request({
    url: `/marketing/abtest/${id}`,
    method: 'get'
  })
}

export function createAbTest(data) {
  return request({
    url: '/marketing/abtest',
    method: 'post',
    data
  })
}

export function updateAbTest(data) {
  return request({
    url: '/marketing/abtest',
    method: 'put',
    data
  })
}

export function deleteAbTest(id) {
  return request({
    url: `/marketing/abtest/${id}`,
    method: 'delete'
  })
}

export function startAbTest(id) {
  return request({
    url: `/marketing/abtest/${id}/start`,
    method: 'post'
  })
}

export function endAbTest(id) {
  return request({
    url: `/marketing/abtest/${id}/end`,
    method: 'post'
  })
}

export function getVariantStats(id) {
  return request({
    url: `/marketing/abtest/${id}/variant-stats`,
    method: 'get'
  })
}

export function checkSignificance(id) {
  return request({
    url: `/marketing/abtest/${id}/significance`,
    method: 'get'
  })
}

export function drawConclusion(id) {
  return request({
    url: `/marketing/abtest/${id}/conclusion`,
    method: 'post'
  })
}
