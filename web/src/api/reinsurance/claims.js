import request from '@/utils/request'

// 查询列表
export function claimsList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnClaims/list',
    method: 'get',
    params: query
  })
}

// 查询账单佣金详细
export function claimsDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnClaims/' + id,
    method: 'get'
  })
}

// 新增账单佣金
export function addClaims(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnClaims/add',
    method: 'post',
    data: data
  })
}

// 修改账单佣金
export function editClaims(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnClaims/edit',
    method: 'post',
    data: data
  })
}

// 删除账单佣金
export function delClaims(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnClaims/' + id,
    method: 'delete'
  })
}
