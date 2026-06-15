import request from '@/utils/request'

export function getWorkorderFunnel(params) {
  return request({
    url: '/report/workorder/funnel',
    method: 'get',
    params
  })
}

export function getWorkorderSla(params) {
  return request({
    url: '/report/workorder/sla',
    method: 'get',
    params
  })
}

export function getWorkorderTypeDistribution(dimension = 'TYPE', startDate, endDate) {
  return request({
    url: '/report/workorder/type-distribution',
    method: 'get',
    params: { dimension, startDate, endDate }
  })
}

export function getWorkorderApprovalEfficiency(params) {
  return request({
    url: '/report/workorder/approval-efficiency',
    method: 'get',
    params
  })
}

export function getWorkorderTrend(granularity = 'DAY', startDate, endDate) {
  return request({
    url: '/report/workorder/trend',
    method: 'get',
    params: { granularity, startDate, endDate }
  })
}
