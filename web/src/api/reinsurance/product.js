import request from '@/utils/request'

// 查询列表
export function productList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/product/list',
    method: 'get',
    params: query
  })
}

// 查询产品详细
export function productDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/product/' + id,
    method: 'get'
  })
}

// 新增产品
export function addProduct(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/product/add',
    method: 'post',
    data: data
  })
}

// 修改产品
export function editProduct(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/product/edit',
    method: 'post',
    data: data
  })
}

// 删除产品
export function delProduct(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/product/' + id,
    method: 'delete'
  })
}
