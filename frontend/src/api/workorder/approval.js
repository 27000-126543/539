import request from '@/utils/request'

export function pagePendingApproval(params) {
  return request({
    url: '/workorder/approval/pending/page',
    method: 'get',
    params
  })
}

export function pageApproved(params) {
  return request({
    url: '/workorder/approval/approved/page',
    method: 'get',
    params
  })
}

export function pageMyInitiated(params) {
  return request({
    url: '/workorder/approval/initiated/page',
    method: 'get',
    params
  })
}

export function getApproval(id) {
  return request({
    url: `/workorder/approval/${id}`,
    method: 'get'
  })
}

export function approve(data) {
  return request({
    url: '/workorder/approval/approve',
    method: 'post',
    data
  })
}

export function reject(data) {
  return request({
    url: '/workorder/approval/reject',
    method: 'post',
    data
  })
}

export function addSign(data) {
  return request({
    url: '/workorder/approval/add-sign',
    method: 'post',
    data
  })
}

export function transferApproval(data) {
  return request({
    url: '/workorder/approval/transfer',
    method: 'post',
    data
  })
}

export function getApprovalHistory(workOrderId) {
  return request({
    url: `/workorder/approval/history/${workOrderId}`,
    method: 'get'
  })
}
