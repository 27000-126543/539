import request from '@/utils/request'

export function pageSkillGroup(params) {
  return request({
    url: '/channel/skill-group/page',
    method: 'get',
    params
  })
}

export function listSkillGroup(params) {
  return request({
    url: '/channel/skill-group/list',
    method: 'get',
    params
  })
}

export function getSkillGroup(id) {
  return request({
    url: `/channel/skill-group/${id}`,
    method: 'get'
  })
}

export function createSkillGroup(data) {
  return request({
    url: '/channel/skill-group',
    method: 'post',
    data
  })
}

export function updateSkillGroup(data) {
  return request({
    url: '/channel/skill-group',
    method: 'put',
    data
  })
}

export function deleteSkillGroup(id) {
  return request({
    url: `/channel/skill-group/${id}`,
    method: 'delete'
  })
}

export function addMembers(data) {
  return request({
    url: '/channel/skill-group/members/add',
    method: 'post',
    data
  })
}

export function removeMembers(data) {
  return request({
    url: '/channel/skill-group/members/remove',
    method: 'post',
    data
  })
}

export function listMembers(groupId) {
  return request({
    url: `/channel/skill-group/${groupId}/members`,
    method: 'get'
  })
}

export function updateSkillGroupStatus(data) {
  return request({
    url: '/channel/skill-group/status',
    method: 'put',
    data
  })
}
