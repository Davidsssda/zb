import request from '@/utils/request'

// 查询准备金因子列表
export function listReservesFactor(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/reservesFactor/list',
    method: 'get',
    params: query
  })
}

// 查询准备金因子详细
export function getReservesFactor(id) {
  return request({
    url: '/reinsurance/reservesFactor/' + id,
    method: 'get'
  })
}

// 新增准备金因子
export function addReservesFactor(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/reservesFactor',
    method: 'post',
    data: data
  })
}

// 修改准备金因子
export function updateReservesFactor(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/reservesFactor',
    method: 'put',
    data: data
  })
}

// 删除准备金因子
export function delReservesFactor(ids) {
  return request({
    url: `/huida-reinsurance/reinsurance/reservesFactor/${ids}`,
    method: 'delete'
  })
}

// 导入准备金因子
export function importReservesFactor(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/reservesFactor/importReservesFactor',
    method: 'post',
    timeout: 10 * 60 * 1000,
    data: data
  })
}
