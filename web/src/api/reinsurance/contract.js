import request from '@/utils/request'
 
 
export function getContractCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/getContractCodeList',
    method: 'get'
    })
}

export function getCompanyCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/company/getCompanyCodeList',
    method: 'get'
    })
}

// 查询列表
export function getMainContractCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/mainContractCodelist',
    method: 'get'
    })
}

// 查询列表
export function contractList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/list',
    method: 'get',
    params: query
  })
}

// 查询合同详细
export function contractDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/' + id,
    method: 'get'
  })
}

// 新增合同
export function addContract(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/add',
    method: 'post',
    data: data
  })
}

// 修改合同
export function editContract(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/edit',
    method: 'put',
    data: data
  })
}

// 删除合同
export function delContract(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/' + id,
    method: 'delete'
  })
}

// 查询列表
export function contractLiabilityList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/list',
    method: 'get',
    params: query
  })
}

// 查询合同详细
export function contractLiabilityDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/' + id,
    method: 'get'
  })
}

// 新增合同
export function addContractLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/add',
    method: 'post',
    contentType:'multipart/form-data',
    data: data
  })
}

// 修改合同
export function editContractLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability/edit',
    method: 'post',
    data: data
  })
}

// 删除合同
export function delContractLiability(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/contract/liability' + id,
    method: 'delete'
  })
}
