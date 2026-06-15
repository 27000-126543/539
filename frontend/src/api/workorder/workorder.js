import request from '@/utils/request'

export function listWorkOrder(query) {
  return request({
    url: '/workorder/page',
    method: 'get',
    params: query
  })
}

export function getWorkOrder(id) {
  return request({
    url: '/workorder/' + id,
    method: 'get'
  })
}

export function getWorkOrderDashboard() {
  return request({
    url: '/workorder/dashboard',
    method: 'get'
  })
}

export function addWorkOrder(data) {
  return request({
    url: '/workorder',
    method: 'post',
    data
  })
}

export function updateWorkOrder(data) {
  return request({
    url: '/workorder',
    method: 'put',
    data
  })
}

export function delWorkOrder(ids) {
  return request({
    url: '/workorder/' + ids,
    method: 'delete'
  })
}

export function submitApproval(id) {
  return request({
    url: '/workorder/' + id + '/submit',
    method: 'put'
  })
}

export function transferWorkOrder(data) {
  return request({
    url: '/workorder/transfer',
    method: 'put',
    data
  })
}

export function urgeWorkOrder(id) {
  return request({
    url: '/workorder/' + id + '/urge',
    method: 'put'
  })
}

export function closeWorkOrder(id, reason) {
  return request({
    url: '/workorder/' + id + '/close',
    method: 'put',
    params: { reason }
  })
}

export function evaluateWorkOrder(data) {
  return request({
    url: '/workorder/evaluate',
    method: 'put',
    data
  })
}

export function getApprovalPending(query) {
  return request({
    url: '/workorder/approval/pending',
    method: 'get',
    params: query
  })
}

export function getApprovalDone(query) {
  return request({
    url: '/workorder/approval/done',
    method: 'get',
    params: query
  })
}

export function getApprovalMine(query) {
  return request({
    url: '/workorder/approval/mine',
    method: 'get',
    params: query
  })
}

export function getApprovalHistory(workOrderId) {
  return request({
    url: '/workorder/approval/' + workOrderId + '/history',
    method: 'get'
  })
}

export function approveWorkOrder(data) {
  return request({
    url: '/workorder/approval/approve',
    method: 'put',
    data
  })
}

export function rejectWorkOrder(data) {
  return request({
    url: '/workorder/approval/reject',
    method: 'put',
    data
  })
}

export function addSignWorkOrder(data) {
  return request({
    url: '/workorder/approval/addSign',
    method: 'put',
    data
  })
}

export function transferApproval(data) {
  return request({
    url: '/workorder/approval/transfer',
    method: 'put',
    data
  })
}
