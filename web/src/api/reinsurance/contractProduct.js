import request from '@/utils/request'

// 查询列表
export function contractProductList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractProduct/list',
    method: 'get',
    params: query
  })
}

// 查询产品详细
export function contractProductDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractProduct/' + id,
    method: 'get'
  })
}

// 新增产品
export function addContractProduct(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractProduct/add',
    method: 'post',
    data: data
  })
}

// 修改产品
export function editContractProduct(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractProduct/edit',
    method: 'post',
    data: data
  })
}

// 删除产品
export function delContractProduct(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractProduct/' + id,
    method: 'delete'
  })
}
