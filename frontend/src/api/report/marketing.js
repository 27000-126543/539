import request from '@/utils/request'

export function getMarketingReport(params) {
  return request({
    url: '/report/marketing',
    method: 'get',
    params
  })
}

export function getCrossReport(reportType, dimensions, metrics, filters) {
  return request({
    url: '/report/cross',
    method: 'get',
    params: { reportType, dimensions, metrics, filters }
  })
}

export function getDrillDown(reportType, dimension, filters) {
  return request({
    url: '/report/drill-down',
    method: 'get',
    params: { reportType, dimension, filters }
  })
}

export function getDashboardData() {
  return request({
    url: '/report/dashboard',
    method: 'get'
  })
}
