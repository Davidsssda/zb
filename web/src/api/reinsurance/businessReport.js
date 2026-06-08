import request from "@/utils/request";

//业务报表生成
export function businessReportStatistics(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/businessReport/reportStatistics',
    method: 'get',
    params: query
  })
}

//业务报表生成记录查询
export function businessReportList(query) {
  return request({
    url: '/huida-reinsurance/reinsurance/businessReport/reportList',
    method: 'get',
    params: query
  })
}

//删除
export function businessReportDelete(id) {
  return request({
    url: 'huida-reinsurance/reinsurance/businessReport/reportDelete/' + id,
    method: 'delete'
  })
}
