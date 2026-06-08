import request from '@/utils/request'

// 查询再保合同责任列表
export function listContractLiability(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/list',
    method: 'get',
    params: query
  })
}

export function getLiabilityContractlist(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/getLiabilityContractlist',
    method: 'get',
    params: query
  })
}

// 查询再保合同责任详细
export function getContractLiability(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/' + id,
    method: 'get'
  })
}

// 新增再保合同责任
export function addContractLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/add',
    method: 'post',
    data: data
  })
}

// 修改再保合同责任
export function updateContractLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/edit',
    method: 'put',
    data: data
  })
}

// 删除再保合同责任
export function delContractLiability(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/' + id,
    method: 'delete'
  })
}
