import request from '@/utils/request'

export function listCampaign(query) {
  return request({
    url: '/marketing/campaign/page',
    method: 'get',
    params: query
  })
}

export function getCampaign(id) {
  return request({
    url: '/marketing/campaign/' + id,
    method: 'get'
  })
}

export function addCampaign(data) {
  return request({
    url: '/marketing/campaign',
    method: 'post',
    data
  })
}

export function updateCampaign(data) {
  return request({
    url: '/marketing/campaign',
    method: 'put',
    data
  })
}

export function delCampaign(ids) {
  return request({
    url: '/marketing/campaign/' + ids,
    method: 'delete'
  })
}

export function startCampaign(id) {
  return request({
    url: '/marketing/campaign/' + id + '/start',
    method: 'put'
  })
}

export function pauseCampaign(id) {
  return request({
    url: '/marketing/campaign/' + id + '/pause',
    method: 'put'
  })
}

export function endCampaign(id) {
  return request({
    url: '/marketing/campaign/' + id + '/end',
    method: 'put'
  })
}

export function getCampaignFunnel(id) {
  return request({
    url: '/marketing/campaign/' + id + '/funnel',
    method: 'get'
  })
}

export function estimateAudience(data) {
  return request({
    url: '/marketing/campaign/estimate',
    method: 'post',
    data
  })
}

export function listCoupon(query) {
  return request({
    url: '/marketing/coupon/page',
    method: 'get',
    params: query
  })
}

export function getCoupon(id) {
  return request({
    url: '/marketing/coupon/' + id,
    method: 'get'
  })
}

export function addCoupon(data) {
  return request({
    url: '/marketing/coupon',
    method: 'post',
    data
  })
}

export function updateCoupon(data) {
  return request({
    url: '/marketing/coupon',
    method: 'put',
    data
  })
}

export function delCoupon(ids) {
  return request({
    url: '/marketing/coupon/' + ids,
    method: 'delete'
  })
}

export function issueCoupon(data) {
  return request({
    url: '/marketing/coupon/issue',
    method: 'post',
    data
  })
}

export function batchIssueCoupon(data) {
  return request({
    url: '/marketing/coupon/batchIssue',
    method: 'post',
    data
  })
}

export function getCouponStats(id) {
  return request({
    url: '/marketing/coupon/' + id + '/stats',
    method: 'get'
  })
}

export function listTrigger(query) {
  return request({
    url: '/marketing/trigger/page',
    method: 'get',
    params: query
  })
}

export function toggleTrigger(id, status) {
  return request({
    url: '/marketing/trigger/' + id + '/status/' + status,
    method: 'put'
  })
}

export function listAbTest(query) {
  return request({
    url: '/marketing/abtest/page',
    method: 'get',
    params: query
  })
}

export function getAbTestStats(id) {
  return request({
    url: '/marketing/abtest/' + id + '/stats',
    method: 'get'
  })
}
