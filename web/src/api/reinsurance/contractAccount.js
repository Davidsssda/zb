import request from '@/utils/request'

// 查询列表
export function contractAccountList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractAccount/list',
    method: 'get',
    params: query
  })
}

// 查询账单详细
export function contractAccountDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractAccount/' + id,
    method: 'get'
  })
}

// 新增账单
export function addContractAccount(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractAccount/add',
    method: 'post',
    data: data
  })
}

// 修改账单
export function editContractAccount(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractAccount/edit',
    method: 'post',
    data: data
  })
}

// 删除账单
export function delContractAccount(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractAccount/' + id,
    method: 'delete'
  })
}

// 导入账单
export function importData(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contractAccount/importData',
    method: 'post',
    contentType:'multipart/form-data',
    data: data
  })
}
