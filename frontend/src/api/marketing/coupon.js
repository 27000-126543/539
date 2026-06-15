import request from '@/utils/request'

export function getCouponPage(params) {
  return request({
    url: '/marketing/coupon/page',
    method: 'get',
    params
  })
}

export function getCouponDetail(id) {
  return request({
    url: `/marketing/coupon/${id}`,
    method: 'get'
  })
}

export function createCoupon(data) {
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

export function deleteCoupon(id) {
  return request({
    url: `/marketing/coupon/${id}`,
    method: 'delete'
  })
}

export function issueCouponToCustomer(couponId, customerId, sourceType = 'MANUAL') {
  return request({
    url: `/marketing/coupon/${couponId}/issue/customer`,
    method: 'post',
    params: { customerId, sourceType }
  })
}

export function issueCouponBatch(couponId, customerIds, sourceType = 'BATCH') {
  return request({
    url: `/marketing/coupon/${couponId}/issue/batch`,
    method: 'post',
    data: customerIds,
    params: { sourceType }
  })
}

export function issueCouponToSegment(couponId, segmentConfig, sourceType = 'SEGMENT') {
  return request({
    url: `/marketing/coupon/${couponId}/issue/segment`,
    method: 'post',
    data: segmentConfig,
    params: { sourceType }
  })
}

export function getCouponStats(id) {
  return request({
    url: `/marketing/coupon/${id}/stats`,
    method: 'get'
  })
}

export function getCouponUsageRecords(id, params) {
  return request({
    url: `/marketing/coupon/${id}/usage-records`,
    method: 'get',
    params
  })
}
