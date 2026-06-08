import request from '@/utils/request'

// 查询费率信息列表
export function listRate(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/list',
    method: 'get',
    params: query
  })
}

export function getRateCodeList() {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/getRateCodeList',
    method: 'get'
  })
}


// 查询费率信息详细
export function getRate(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/' + id,
    method: 'get'
  })
}

export function updateRateStatus(id) {
  console.log('this.222222222222 == > ',id) 
  return request({
    url: '/huida-reinsurance/reinsurance/rate/updateRateStatus/' + id,
    method: 'get'
   })
}

// 新增费率信息
export function addRate(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/add',
    method: 'post',
    data: data
  })
}

// 修改费率信息
export function updateRate(data) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/edit',
    method: 'put',
    data: data
  })
}

// 删除费率信息
export function delRate(id) {
  return request({
    url: '/huida-reinsurance/reinsurance/rate/' + id,
    method: 'delete'
  })
}
  
  // 查询费率数据详细
  export function getData(params) {
    return request({
      url: '/huida-reinsurance/reinsurance/rate/data/list',
      method: 'get',
      params
    })
  }
  
  // 新增费率数据
  export function addData(data) {
    return request({
      url: '/huida-reinsurance/reinsurance/rate/data/add',
      method: 'post',
      data: data
    })
  }
  
  // 修改费率数据
  export function updateData(data) {
    return request({
      url: '/huida-reinsurance/reinsurance/rate/data/edit',
      method: 'put',
      data: data
    })
  }
  
  // 删除费率数据
  export function delData(id) {
    return request({
      url: '/huida-reinsurance/reinsurance/rate/data/' + id,
      method: 'delete'
    })
  }
  
