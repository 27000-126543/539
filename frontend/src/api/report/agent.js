import request from '@/utils/request'

export function getAgentRanking(params) {
  return request({
    url: '/report/agent/ranking',
    method: 'get',
    params
  })
}

export function getAgentWorkStatus(userId, startDate, endDate) {
  return request({
    url: '/report/agent/work-status',
    method: 'get',
    params: { userId, startDate, endDate }
  })
}

export function getAgentEfficiency(userIds, startDate, endDate) {
  return request({
    url: '/report/agent/efficiency',
    method: 'get',
    params: { userIds, startDate, endDate }
  })
}

export function getAgentTrend(userId, granularity = 'DAY', startDate, endDate) {
  return request({
    url: '/report/agent/trend',
    method: 'get',
    params: { userId, granularity, startDate, endDate }
  })
}

export function exportAgentReport(params) {
  return request({
    url: '/report/agent/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
