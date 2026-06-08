import request from '@/utils/request'

// 进度
export function listSchedule(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/riskConfigSchedule/list',
    method: 'get',
    params: query
  })
}
