import axios from "axios";
import { getToken } from "./auth";
import { Message } from "element-ui";
import { saveAs } from 'file-saver'
export const exportsFile=function (url,data,name,){
  axios({
    method: 'post',
    responseType: 'blob',
    url:  process.env.VUE_APP_BASE_API+ url,
    headers: { Authorization: "Bearer " + getToken() },
    data: data,
  }).then((res) => {
    if(res.type=='application/json'){
      const reader = new FileReader();
      reader.readAsText(res, 'utf-8');
      reader.onload = () => {
        let result = JSON.parse(reader.result)
        Message.error(result.errorMsg)
      };
    }else {
      const blob = new Blob([res.data]) // 构造一个blob对象来处理数据
      if(blob.size==0){
        Message.error('导出文件为空')
        return
      }
      saveAs(blob, name)
    }
  })
}
