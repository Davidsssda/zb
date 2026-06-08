import request from '@/utils/request'

// 查询列表
export function surrenderList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnSurrender/list',
    method: 'get',
    params: query
  })
}

// 查询退保详细
export function surrenderDetail(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnSurrender/' + id,
    method: 'get'
  })
}

// 新增退保
export function addSurrender(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnSurrender/add',
    method: 'post',
    data: data
  })
}

// 修改退保
export function editSurrender(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnSurrender/edit',
    method: 'post',
    data: data
  })
}

// 删除退保
export function delSurrender(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/accountReturnSurrender/' + id,
    method: 'delete'
  })
}
