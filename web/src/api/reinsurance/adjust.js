import request from '@/utils/request'

// 账单列表
export function billList(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/policy/bill/list',
    method: 'get',
    params: data
  })
}
// 账单调整
export function billAdjust(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/policy/bill/adjust',
    method: 'post',
    data: data
  })
}
// 账单调整
export function billAdjustBatch(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/policy/bill/confirmer/'+data,
    method: 'get',
  })
}