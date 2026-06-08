import request from '@/utils/request'

// 查询列表
export function liabilityList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/liability/list',
    method: 'get',
    params: query
  })
}

// 查询产品详细
export function liabilityDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/liability/' + id,
    method: 'get'
  })
}

// 新增产品
export function addLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/liability/add',
    method: 'post',
    data: data
  })
}

// 修改产品
export function editLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/liability/edit',
    method: 'post',
    data: data
  })
}

// 删除产品
export function delLiability(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/liability/' + id,
    method: 'delete'
  })
}
