import request from '@/utils/request'

// 获取路由
export const getRouters = () => {
  return request({
    url: '/huida-reinsurance/getRouters',
    method: 'get'
  })
}
