import request from '@/utils/request'

// 查询缓存详细
export function getCache() {
  return request({
    url: '/huida-reinsurance/monitor/cache',
    method: 'get'
  })
}
