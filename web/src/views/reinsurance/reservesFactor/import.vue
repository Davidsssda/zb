<template>
  <div style="padding: 20px;">
    <el-form ref="form" :model="form" :rules="rules" label-width="90px" style="padding: 0 20px 0 0;">
      <el-form-item label="险种编码" prop="riskCode">
        <el-select v-model="form.riskCode" placeholder="请选择险种编码" class="w-100" filterable clearable>
          <el-option v-for="item in dict.type.core_insurance_type"
            :key="item.value" :label="item.value + '/' + item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="因子类型" prop="factorType">
        <el-select v-model="form.factorType" placeholder="请选择因子类型" class="w-100" filterable clearable>
          <el-option v-for="item in dict.type.reserves_factor_type"
            :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-upload  ref="uploadRef" accept=".xlsx, .xls" action=""
        :limit="5" :auto-upload="false" :file-list="upload.fileList"
        :on-remove="uploadFileChange"
        :before-remove="uploadFileChange"
        :on-exceed="uploadFileExceed"
        :on-change="uploadFileChange"
        drag multiple>
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip" slot="tip" style="text-align: right;margin-top: 0;">
          <span>只能上传Excel文件，最多同时导入 {{upload.maxCount}}个文件。</span>
          <el-button size="mini" type="text" @click="downloadExcelTemplate">点击下载模板</el-button>
        </div>
      </el-upload>
    </el-form>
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
import {getToken} from "@/utils/auth";
import {importReservesFactor} from "@/api/reinsurance/reservesFactor";
export default  {
  name: 'ReservesFactorImport',
  dicts: [
    'core_insurance_type',
    'reserves_factor_type'
  ],
  data() {
    return {
      // 提交加载
      submitLoading: false,
      upload: {
        //最多可以上传多少个文件
        maxCount: 5,
        //文件列表
        fileList: [],
        //上传loading，true=不允许点击提交，false=允许点击提交
        uploading: true
      },
      form: {
        riskCode: null,
        factorType: null,
      },
      rules: {
        riskCode: [
          { required: true, message: "险种编码不能为空", trigger: "blur" }
        ],
        factorType: [
          { required: true, message: "因子类型不能为空", trigger: "blur" }
        ]
      }
    }
  },
  methods: {
    // 提交
    submit() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.submitLoading = true
          //创建formData，添加文件和参数
          let fd = new FormData();
          this.$refs.uploadRef.uploadFiles.forEach((element, i) =>{
            fd.append("files", element.raw)
          })
          //添加form参数
          for(let key in this.form) {
            fd.append(key, this.form[key])
          }
          this.$message.success('正在导入，请耐心等待')
          importReservesFactor(fd).then(res => {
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
      })
    },
    // 取消
    cancel() {
      this.$emit('cancel')
    },
    // 下载模板
    downloadExcelTemplate() {
      this.download('huida-reinsurance/reinsurance/reservesFactor/importTemplate', {
      }, '准备金因子导入模板.xlsx')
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
