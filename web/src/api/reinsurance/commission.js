import request from '@/utils/request'

// 查询列表
export function accountCommissionList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountCommission/list',
    method: 'get',
    params: query
  })
}

// 查询账单佣金详细
export function accountCommissionDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountCommission/' + id,
    method: 'get'
  })
}

// 新增账单佣金
export function addAcountCommission(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountCommission/add',
    method: 'post',
    data: data
  })
}

// 修改账单佣金
export function editAcountCommission(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountCommission/edit',
    method: 'post',
    data: data
  })
}

// 删除账单佣金
export function delAcountCommission(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountCommission/' + id,
    method: 'delete'
  })
}
