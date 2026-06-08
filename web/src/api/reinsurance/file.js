import request from "@/utils/request";

//上传文件
export function uploadApi(data) {
  let parameter = new FormData()
  parameter.append("file", data.file)
  parameter.append("fileType", data.fileType)
  parameter.append("businessCode", data.businessCode)
  return request({
    url: '/huida-reinsurance/file/upload',
    method: 'post',
    timeout: 5 * 60 * 1000,
    data: parameter
  })
}

//查询文件列表
export function getFileListApi(query) {
  return request({
    url: '/huida-reinsurance/file/list',
    method: 'get',
    params: query
  })
}

//删除文件
export function deleteFileApi(fileId) {
  return request({
    url: `/huida-reinsurance/file/delete/${fileId}`,
    method: 'delete'
  })
}

//下载文件
export function downloadFileApi(fileId) {
  return request({
    url: `/huida-reinsurance/file/download/${fileId}`,
    responseType: 'blob',
    timeout: 30 * 60 * 1000,
    method: 'post'
  })
}

//下载文件 - 根据path下载
export function downloadFileByPathApi(path) {
  return request({
    url: '/huida-reinsurance/file/downloadByPath',
    responseType: 'blob',
    timeout: 30 * 60 * 1000,
    method: 'post',
    data: path
  })
}
