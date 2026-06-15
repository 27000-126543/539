import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

export function getInfo() {
  return request({
    url: '/auth/getInfo',
    method: 'get'
  })
}

export function getRouters() {
  return request({
    url: '/auth/getRouters',
    method: 'get'
  })
}

export function captcha() {
  return request({
    url: '/auth/captcha',
    method: 'get'
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function refreshToken() {
  return request({
    url: '/auth/refreshToken',
    method: 'get'
  })
}
