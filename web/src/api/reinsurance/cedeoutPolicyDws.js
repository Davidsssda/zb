import request from '@/utils/request'

// 查询列表
export function anomalousDataCalcList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/data/anomalousDataCalcList',
    method: 'get',
    params: query
  })
}