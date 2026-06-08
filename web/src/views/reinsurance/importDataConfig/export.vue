<template>
  <div>
    <el-form ref="form" :model="queryParams" :rules="rules" style="padding: 0 20px 10px 20px;" label-width="110px">
      <el-form-item label="导出数据" required>
        <div v-html="exportTextEcho"></div>
      </el-form-item>
      <el-form-item label="数据起止日期" prop="seDate">
        <el-date-picker v-model="queryParams.seDate" type="daterange" range-separator="至" style="width: 100%;"
          start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="操作用户" prop="username">
        <el-select v-model="queryParams.username" placeholder="请选择操作用户" class="w-100" filterable clearable>
          <el-option v-for="item in dict.type.sys_user"
            :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
    </el-form>
    <div class="dialog-footer">
      <el-button @click="cancel">取 消</el-button>
      <el-button type="primary" @click="submit">确 定</el-button>
    </div>
  </div>
</template>
<script>

export default {
  name: "ExportDataConfig",
  dicts: ['sys_user'],
  props: {
    params: {
      type: Object,
      default: () => {}
    },
  },
  data() {
    return {
      //导出数据显示
      exportTextEcho: '',
      // 查询参数
      queryParams: {
        ids: null,
        seDate: null,
        username: null,
      },
      // 表单校验
      rules: {
        seDate: [
          { required: true, message: "数据起止日期不能为空", trigger: "blur" }
        ],
        username: [
          { required: true, message: "操作用户不能为空", trigger: "blur" }
        ]
      }
    }
  },
  created() {
    //导出数据回显
    this.exportEcho()
    //操作用户，默认当前用户
    this.queryParams.username = this.$store.getters.name
  },
  methods: {
    // 取消
    cancel() {
      this.$emit('cancel')
    },
    //导出数据回显
    exportEcho() {
      if (this.params && this.params.ids && this.params.ids.length > 0) {
        let data = this.params.data
        let text = ''
        for (const id of this.params.ids) {
          for (const d of data) {
            if (d.id === id) {
              text += `${d.tableName}(${d.tableEn})<br>`
            }
          }
        }
        this.exportTextEcho = text.slice(0, -4)
      } else {
        this.exportTextEcho = '全部数据'
      }
    },
    // 提交
    submit() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (!this.queryParams.seDate || this.queryParams.seDate.length <= 0) {
            this.$message.error('数据起止时间不能为空，请选择')
            return
          }

          let queryParams = {
            ids: this.params.ids,
            username: this.queryParams.username,
            beginTime: this.queryParams.seDate[0],
            endTime: this.queryParams.seDate[1]
          }
          this.download('/huida-reinsurance/reinsurance/importData/config/export', queryParams,
            `配置信息数据${queryParams.beginTime}-${queryParams.endTime}.xlsx`)

          this.$emit('cancel')
        }
      })
    }
  }
}
</script>
<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 10px 20px 0 0;
}
</style>
