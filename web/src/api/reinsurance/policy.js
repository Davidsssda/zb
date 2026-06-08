import request from '@/utils/request'

// 查询再保分出方案列表
export function listPolicy(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/policy/insuredList',
    method: 'get',
    params: query
  })
}
// 查询未分出保单列表
export function listUnCedeoutPolicy(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/policy/insuredUnCedeoutList',
    method: 'get',
    params: query
  })
}
//  导入
export function importHistoryData(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/policy/importHistoryData',
    method: 'post',
    timeout: 15 * 60 * 1000,
    data
  })
}
