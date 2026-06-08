<template>
  <el-dialog
    :title="config.title"
    :visible.sync="config.visible"
    width="400px"
    append-to-body
    @close="$emit('close')"
  >
    <el-upload
      ref="upload"
      :limit="1"
      :accept="config.accept"
      :headers="headers"
      :action="uploadUrl"
      :disabled="isUploading"
      :on-progress="handleFileUploadProgress"
      :on-success="handleFileSuccess"
      :on-error="handleFileError"
      :auto-upload="false"
      drag
    >
      <i class="el-icon-upload"></i>
      <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
      <div class="el-upload__tip text-center" slot="tip">
        <span>{{ config.tips }}</span>
        <!-- <el-link
            type="primary"
            :underline="false"
            style="font-size: 12px; vertical-align: baseline"
            @click="importTemplate">下载模板
          </el-link> -->
      </div>
    </el-upload>
    <div slot="footer" class="dialog-footer">
      <el-button class="confirmBtn" type="primary" @click="submitFileForm"
        >确 定</el-button
      >
      <el-button class="cancelBtn" @click="$emit('close')">取 消</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { getToken } from "@/utils/auth";

export default {
  props: {
    config: {
      type: Object,
      default: () => {
        return {
          visible: false,
          url: "",
          name: "",
          importUrl: "",
          title: "导入",
          accept: "",
          tips: "",
        };
      },
    },
  },
  data() {
    return {
      // 是否禁用上传
      isUploading: false,
      // 设置上传的请求头部
      headers: { Authorization: "Bearer " + getToken() },
    };
  },
  computed: {
    uploadUrl() {
      return process.env.VUE_APP_BASE_API + this.config.importUrl;
    },
  },
  methods: {
    // 下载模板操作
    importTemplate() {
      const { name, url } = this.config;
      this.download(url, { excelName: name }, `${name}.xlsx`, false);
    },
    // 文件上传中处理
    handleFileUploadProgress(event, file, fileList) {
      this.isUploading = true;
    },
    // 文件上传成功处理
    handleFileSuccess(res, file, fileList) {
      this.isUploading = false;
      this.$refs.upload.clearFiles();
      if (res.code === 200) {
        this.$message.success("导入成功");
        this.$emit("uploadEnd", res.data);
      } else {
        this.$alert(
          "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
            res.msg +
            "</div>",
          "导入结果",
          {
            dangerouslyUseHTMLString: true,
          }
        );
      }
    },
    handleFileError(err, file, fileList) {
      console.log(err);
      this.$message.error(JSON.parse(JSON.stringify(err))?.status + "错误");
    },
    // 提交上传文件
    submitFileForm() {
      this.$refs.upload.submit();
    },
  },
};
</script>
