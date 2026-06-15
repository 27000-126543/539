import request from '@/utils/request'

export function getCustomerReport(params) {
  return request({
    url: '/report/customer',
    method: 'get',
    params
  })
}
