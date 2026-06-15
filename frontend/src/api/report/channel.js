import request from '@/utils/request'

export function getChannelTrend(channelType, granularity = 'DAY', startDate, endDate) {
  return request({
    url: '/report/channel/trend',
    method: 'get',
    params: { channelType, granularity, startDate, endDate }
  })
}

export function getChannelPie(startDate, endDate, metric = 'completedCount') {
  return request({
    url: '/report/channel/pie',
    method: 'get',
    params: { startDate, endDate, metric }
  })
}

export function getChannelComparison(startDate, endDate) {
  return request({
    url: '/report/channel/comparison',
    method: 'get',
    params: { startDate, endDate }
  })
}

export function exportChannelReport(params) {
  return request({
    url: '/report/channel/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
