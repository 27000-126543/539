import request from '@/utils/request'

export function listDictType(query) {
  return request({
    url: '/system/dict/type/page',
    method: 'get',
    params: query
  })
}

export function getDictType(dictId) {
  return request({
    url: '/system/dict/type/' + dictId,
    method: 'get'
  })
}

export function addDictType(data) {
  return request({
    url: '/system/dict/type',
    method: 'post',
    data
  })
}

export function updateDictType(data) {
  return request({
    url: '/system/dict/type',
    method: 'put',
    data
  })
}

export function delDictType(dictIds) {
  return request({
    url: '/system/dict/type/' + dictIds,
    method: 'delete'
  })
}

export function listDictData(query) {
  return request({
    url: '/system/dict/data/page',
    method: 'get',
    params: query
  })
}

export function getDictData(dictCode) {
  return request({
    url: '/system/dict/data/' + dictCode,
    method: 'get'
  })
}

export function addDictData(data) {
  return request({
    url: '/system/dict/data',
    method: 'post',
    data
  })
}

export function updateDictData(data) {
  return request({
    url: '/system/dict/data',
    method: 'put',
    data
  })
}

export function delDictData(dictCodes) {
  return request({
    url: '/system/dict/data/' + dictCodes,
    method: 'delete'
  })
}

export function getDictDatas(dictType) {
  return request({
    url: '/system/dict/data/type/' + dictType,
    method: 'get'
  })
}

export function refreshCache() {
  return request({
    url: '/system/dict/type/refreshCache',
    method: 'delete'
  })
}
