import request from '@/utils/request'

// 修改公式配置
export function updateFormula(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/formula',
    method: 'put',
    data: data
  })
}
// 新增公式配置
export function addFormula(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/formula',
    method: 'post',
    data: data
  })
}
// 获取公式配置详细信息
export function detailFormula(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/formula/'+id,
    method: 'get',
  })
}
// 删除公式配置（批量删除）
export function deleteFormula(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/formula/'+id,
    method: 'delete',
  })
}
//公式列表
export function listFormula(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/formula/list',
    method: 'get',
    params: query
  })
}