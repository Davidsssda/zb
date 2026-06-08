import request from '@/utils/request'

// 查询公式项列表
export function listItem(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/formula/item/list',
    method: 'get',
    params: query
  })
}

// 新增公式项
export function addItem(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/formula/item',
    method: 'post',
    data: data
  })
}

// 修改公式项
export function updateItem(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/formula/item',
    method: 'put',
    data: data
  })
}

// 删除公式项
export function delItem(ids) {
  return request({
    url: `/huida-reinsurance/reinsurance/formula/item/${ids}`,
    method: 'delete'
  })
}
