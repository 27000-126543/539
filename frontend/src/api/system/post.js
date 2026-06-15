import request from '@/utils/request'

export function listPost(query) {
  return request({
    url: '/system/post/page',
    method: 'get',
    params: query
  })
}

export function listAllPost() {
  return request({
    url: '/system/post/list',
    method: 'get'
  })
}

export function getPost(postId) {
  return request({
    url: '/system/post/' + postId,
    method: 'get'
  })
}

export function addPost(data) {
  return request({
    url: '/system/post',
    method: 'post',
    data
  })
}

export function updatePost(data) {
  return request({
    url: '/system/post',
    method: 'put',
    data
  })
}

export function delPost(postId) {
  return request({
    url: '/system/post/' + postId,
    method: 'delete'
  })
}
