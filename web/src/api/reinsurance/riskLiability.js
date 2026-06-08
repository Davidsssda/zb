import request from '@/utils/request'

// 查询险种责任列表
export function listRiskLiability(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/riskLiability/list',
    method: 'get',
    params: query
  })
}

// 新增险种责任
export function addRiskLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/riskLiability',
    method: 'post',
    data: data
  })
}

// 修改险种责任
export function updateRiskLiability(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/riskLiability',
    method: 'put',
    data: data
  })
}

// 删除险种责任
export function delRiskLiability(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/riskLiability/' + id,
    method: 'delete'
  })
}

// 根据险种编码查询责任
export function getLiabilitySelect(riskCodes) {
  return request({
    url: `/huida-reinsurance/reinsurance/riskLiability/getLiabilityByRiskCode/${riskCodes && riskCodes.length > 0 ? riskCodes : ''}`,
    method: 'get'
  })
}

// 根据险种编码查询核心责任
export function getCoreLiabilitySelect(riskCodes) {
  return request({
    url: `/huida-reinsurance/reinsurance/riskLiability/getCoreLiabilityByRiskCode/${riskCodes && riskCodes.length > 0 ? riskCodes : ''}`,
    method: 'get'
  })
}
