import request from '@/utils/request'

// 查询临分数据列表
export function listFacultative(query) {
  return request({
    url: '/huida-reinsurance/lightning/facultative/list',
    method: 'get',
    params: query
  })
}

// 查询临分数据详细
export function getFacultative(id) {
  return request({
    url: '/huida-reinsurance/lightning/facultative/' + id,
    method: 'get'
  })
}

// 新增临分数据
export function addFacultative(data) {
  return request({
    url: '/huida-reinsurance/lightning/facultative',
    method: 'post',
    data: data
  })
}

// 修改临分数据
export function updateFacultative(data) {
  return request({
    url: '/huida-reinsurance/lightning/facultative',
    method: 'put',
    data: data
  })
}

// 调整临分数据
export function adjustmentFacultative(data) {
  return request({
    url: '/huida-reinsurance/lightning/facultative/adjustment',
    method: 'put',
    data: data
  })
}

// 删除临分数据
export function delFacultative(id) {
  return request({
    url: '/huida-reinsurance/lightning/facultative/' + id,
    method: 'delete'
  })
}

// 新增临分数据
export function cedeoutTypeApi(data) {
  return request({
    url: '/huida-reinsurance/lightning/facultative/cedeoutType',
    method: 'post',
    data: data
  })
}

// 录入完毕
export function inputCompleted(ids) {
  return request({
    url: `/huida-reinsurance/lightning/facultative/inputCompleted/${ids}`,
    method: 'get'
  })
}
