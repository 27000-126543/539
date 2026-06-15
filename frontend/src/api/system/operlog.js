import request from '@/utils/request'

export function listOperLog(query) {
  return request({
    url: '/monitor/operlog/page',
    method: 'get',
    params: query
  })
}

export function getOperLog(operId) {
  return request({
    url: '/monitor/operlog/' + operId,
    method: 'get'
  })
}

export function delOperLog(operIds) {
  return request({
    url: '/monitor/operlog/' + operIds,
    method: 'delete'
  })
}

export function cleanOperLog() {
  return request({
    url: '/monitor/operlog/clean',
    method: 'delete'
  })
}
