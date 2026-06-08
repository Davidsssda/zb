<template>
  <div>
    <el-upload  ref="uploadRef" accept=".xlsx, .xls" action=""
      :limit="params.limit||1" :auto-upload="false" :file-list="upload.fileList"
      style="padding: 0 20px 0 0;"
      :on-remove="uploadFileChange"
      :before-remove="uploadFileChange"
      :on-exceed="uploadFileExceed"
      :on-change="uploadFileChange"
      drag>
      <i class="el-icon-upload"></i>
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
      <div class="el-upload__tip" slot="tip" style="text-align: right;margin-top: 0;">
        <span>只能上传Excel文件，每次上传 1个文件</span>
      </div>
    </el-upload>
    <div class="dialog-footer">
      <el-button @click="cancel">取 消</el-button>
      <el-tooltip effect="dark" :disabled="!upload.uploading" content="请先上传文件" placement="top">
        <div>
          <el-button class="ml10" type="primary" @click="submit" :loading="submitLoading" :disabled="upload.uploading">提 交</el-button>
        </div>
      </el-tooltip>
    </div>
  </div>
</template>
<script>
import {importDataConfig} from "@/api/reinsurance/importDataConfig";
import {importHistoryData} from "@/api/reinsurance/policy";

export default  {
  name: 'ImportDataConfig',
  props: {
    params: {
      type: Object,
      default: () => {
      }
    }
  },
  data() {
    return {
      // 提交加载
      submitLoading: false,
      upload: {
        //最多可以上传多少个文件
        maxCount: 1,
        //文件列表
        fileList: [],
        //上传loading，true=不允许点击提交，false=允许点击提交
        uploading: true
      }
    }
  },
  methods: {
    // 提交
    submit() {
      this.submitLoading = true
      //创建formData，添加文件和参数
      let fd = new FormData();
      this.$refs.uploadRef.uploadFiles.forEach((element, i) =>{
        fd.append(`${this.params.limit?'files':'file'}`, element.raw)
      })
      console.log(this.params)
      if(this.params.url == 'importHistoryData'){
        importHistoryData(fd).then(res => {
          //清空文件
          this.$refs.uploadRef.clearFiles()
          //锁定提交按钮
          this.upload.uploading = true
          this.$message.success(res.msg || '导入成功')
          //导入成功
          this.$emit('ok')
        }).finally(() => {
          this.submitLoading = false
        })
      }else{
        importDataConfig(fd).then(res => {
          //清空文件
          this.$refs.uploadRef.clearFiles()
          //锁定提交按钮
          this.upload.uploading = true
          this.$message.success(res.msg || '导入成功')
          //导入成功
          this.$emit('ok')
        }).finally(() => {
          this.submitLoading = false
        })
      }
    },
    // 取消
    cancel() {
      this.$emit('cancel')
    },
    // 上传数量超限时触发
    uploadFileExceed(){
      this.$message.error(`最多上传 ${this.upload.maxCount}个文件`)
    },
    // 文件列表变化时触发
    uploadFileChange(file, fileList) {
      // 当文件选择变化时，判断是否有需要上传的文件，无文件不允许点击提交
      this.upload.uploading = fileList.length <= 0;
    },
  }
}
</script>
<style scoped>
::v-deep .el-upload {
  width: 100%;
  padding-left: 20px;
}
::v-deep .el-upload-dragger {
  width: 100%;
}
::v-deep .el-upload-list--text {
  padding-left: 20px;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 20px 20px 0 0;
}
</style>
