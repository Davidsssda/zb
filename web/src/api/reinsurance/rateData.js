import request from '@/utils/request'

// 查询费率数据列表
export function listData(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/data/list',
    method: 'get',
    params: query
  })
}

// 查询费率数据详细
export function getData(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/data/' + id,
    method: 'get'
  })
}

// 新增费率数据
export function addData(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/data/add',
    method: 'post',
    data: data
  })
}

// 修改费率数据
export function updateData(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/data/edit',
    method: 'put',
    data: data
  })
}

// 删除费率数据
export function delData(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/data/' + id,
    method: 'delete'
  })
}
