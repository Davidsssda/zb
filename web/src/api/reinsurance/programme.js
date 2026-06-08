import request from '@/utils/request'

// 查询再保分出方案列表
export function listProgramme(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/programme/list',
    method: 'get',
    params: query
  })
}

// 查询再保分出方案详细
export function getProgramme(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/programme/' + id,
    method: 'get'
  })
}

// 新增再保分出方案
export function addProgramme(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/programme/add',
    method: 'post',
    data: data
  })
}

// 修改再保分出方案
export function updateProgramme(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/programme/edit',
    method: 'put',
    data: data
  })
}

// 删除再保分出方案
export function delProgramme(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/programme/' + id,
    method: 'delete'
  })
}
// 获取虚拟合同公司
export function VirtualCompanyList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/virtual/contract/getVirtualCompanyList/'+query,
    method: 'get',
  })
}
// 获取费率佣金相关
export function RateCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/getRateCodeListByType',
    method: 'get',
  })
}
