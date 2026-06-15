import request from '@/utils/request'

export function getOverview(params) {
  return request({
    url: '/report/overview',
    method: 'get',
    params
  })
}

export function getOverviewTrend(granularity = 'DAY', startDate, endDate) {
  return request({
    url: '/report/overview/trend',
    method: 'get',
    params: { granularity, startDate, endDate }
  })
}

export function getYoyMoM(currentDate, granularity = 'DAY') {
  return request({
    url: '/report/overview/yoy-mom',
    method: 'get',
    params: { currentDate, granularity }
  })
}
