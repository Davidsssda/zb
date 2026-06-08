import request from '@/utils/request'

// 查询列表
export function dataCalc(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/data/dataCalc',
    method: 'Post',
    data: data
  })
}