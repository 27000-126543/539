import request from '@/utils/request'

export function listLoginLog(query) {
  return request({
    url: '/monitor/loginlog/page',
    method: 'get',
    params: query
  })
}

export function delLoginLog(infoIds) {
  return request({
    url: '/monitor/loginlog/' + infoIds,
    method: 'delete'
  })
}

export function cleanLoginLog() {
  return request({
    url: '/monitor/loginlog/clean',
    method: 'delete'
  })
}

export function unlockUser(userName) {
  return request({
    url: '/monitor/loginlog/unlock/' + userName,
    method: 'get'
  })
}
