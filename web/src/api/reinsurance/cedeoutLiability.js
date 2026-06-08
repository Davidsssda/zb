import request from '@/utils/request'
export const dicts = [
    'cedeout_status'
  ]
// 查询分保责任列表
export function listCedeoutLiability(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/cedeoutLiability/list',
    method: 'get',
    params: query
  })
}

export function getLiabilityCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/cedeoutLiability/getLiabilityCodeList',
    method: 'get',
  })
}


// 查询分保责任详细
export function getCedeoutLiability(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/cedeoutLiability/' + id,
    method: 'get'
  })
}

// 新增分保责任
export function addCedeoutLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/cedeoutLiability',
    method: 'post',
    data: data
  })
}

// 修改分保责任
export function updateCedeoutLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/cedeoutLiability',
    method: 'put',
    data: data
  })
}

// 删除分保责任
export function delCedeoutLiability(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/cedeoutLiability/' + id,
    method: 'delete'
  })
}

// 导出
// export function exportCedeoutLiability(data) {
//     return request({
//         url: '/huida-reinsurance/reinsurance/cedeoutLiability/export',
//         method: 'post',
//         data: data
//     })
// }