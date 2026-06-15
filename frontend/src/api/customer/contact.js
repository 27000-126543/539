import request from '@/utils/request'

export function pageContact(params) {
  return request({
    url: '/customer/contact/page',
       method: 'get',
    params
  })
}

export function listContact(params) {
  return request({
    url: '/customer/contact/list',
    method: 'get',
    params
  })
}

export function getContact(id) {
  return request({
    url: `/customer/contact/${id}`,
    method: 'get'
  })
}

export function createContact(data) {
  return request({
    url: '/customer/contact',
    method: 'post',
    data
  })
}

export function updateContact(data) {
  return request({
    url: '/customer/contact',
    method: 'put',
    data
  })
}

export function deleteContact(id) {
  return request({
    url: `/customer/contact/${id}`,
    method: 'delete'
  })
}
