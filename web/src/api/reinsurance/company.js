import request from '@/utils/request'

// 查询列表
export function companyList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/list',
    method: 'get',
    params: query
  })
}

// 查询列表
export function getCompanyCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/company/getCompanyCodeList',
    method: 'get'
  })
}


// 查询公司详细
export function companyDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/' + id,
    method: 'get'
  })
}

// 新增公司
export function addCompany(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/add',
    method: 'post',
    data: data
  })
}

// 修改公司
export function editCompany(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/edit',
    method: 'put',
    data: data
  })
}

// 删除公司
export function delCompany(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/' + id,
    method: 'delete'
  })
}

export function getBankInfoByCompanyCode(companyCode) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/bank/' + companyCode,
    method: 'get'
  })
}

export function bankList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/bank/list',
    method: 'get',
    params: query
  })
}

export function bankListByCompanyCode(companyCode) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/bank/list/' + companyCode,
    method: 'get'
  })
}


export function getBankInfo(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/bankInfo/' + id,
    method: 'get'
  })
}

// 新增银行关联关系
export function addBank(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/bank/add',
    method: 'post',
    data: data
  })
}

// 修改银行关联关系
export function editBank(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/company/bank/edit',
    method: 'put',
    data: data
  })
}