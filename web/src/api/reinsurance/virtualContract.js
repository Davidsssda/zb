import request from '@/utils/request'

// 查询虚拟合同列表
export function listVirtualContract(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/virtual/contract/list',
    method: 'get',
    params: query
  })
}


export function getCompanyCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/company/getCompanyCodeList',
    method: 'get'
  })
}

export function getVirtualCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/virtual/contract/getVirtualCodeList',
    method: 'get'
  })
}

// 查询虚拟合同详细
export function getVirtualContract(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/virtual/contract/' + id,
    method: 'get'
  })
}

// 新增虚拟合同
export function addVirtualContract(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/virtual/contract/add',
    method: 'post',
    data: data
  })
}

// 修改虚拟合同
export function updateVirtualContract(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/virtual/contract/edit',
    method: 'put',
    data: data
  })
}

// 删除虚拟合同
export function delVirtualContract(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/virtual/contract/' + id,
    method: 'delete'
  })
}
