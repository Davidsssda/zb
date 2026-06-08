import request from '@/utils/request'

// 查询列表
export function dataCalcStatusList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/data/dataCalcStatusList',
    method: 'get',
    params: query
  })
}