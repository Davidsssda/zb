<template>
  <div style="padding-top: 10px;">
    <el-form ref="form" :model="form" :rules="rules" style="padding: 0 20px 10px 20px;" label-width="120px">
      <el-form-item label="再保方案编码" prop="programmeCode">
        <el-select v-model="form.programmeCode" placeholder="请选择再保方案" class="w-100" multiple filterable clearable>
          <el-option v-for="item in dict.type.insurance_programme"
                     :key="item.value" :label="item.value + '/' + item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
<!--      <el-form-item label="EM加点" prop="em">-->
<!--        <el-input v-model="form.em" placeholder="请输入EM加点" />-->
<!--      </el-form-item>-->
      <el-form-item label="再保临分结论" prop="reinsuranceConclusion">
        <el-input v-model="form.reinsuranceConclusion" placeholder="请输入再保临分结论" />
      </el-form-item>
    </el-form>
    <div class="dialog-footer">
      <el-button @click="cancel">取 消</el-button>
      <el-button type="primary" @click="submitForm">确 定</el-button>
    </div>
  </div>
</template>
<script>
import {updateFacultative} from "@/api/reinsurance/lightningFacultative";

export default {
  name: "LightningFacultativeEdit",
  dicts: ['insurance_programme'],
  props: {
    params: {
      type: Object,
      default: () => {}
    },
  },
  mounted() {
    //数据回显
    this.form.id = this.params.id
    this.form.em = this.params.em
    this.form.reinsuranceConclusion = this.params.reinsuranceConclusion
    //方案编码处理
    if (this.params.programmeCode) {
      this.form.programmeCode = this.params.programmeCode.split(',')
    } else {
      this.form.programmeCode = []
    }
  },
  data() {
    return {
      // 表单参数
      form: {
        id: null,
        //em加点
        //em: null,
        //再保临分结论
        reinsuranceConclusion: null,
        //再保方案编码
        programmeCode: [],
      },
      // 表单校验
      rules: {
        // em: [
        //   { required: true, message: "em加点不能为空", trigger: "blur" }
        // ],
        reinsuranceConclusion: [
          { required: true, message: "再保临分结论不能为空", trigger: "blur" }
        ],
        programmeCode: [
         { required: true, message: "再保方案不能为空", trigger: "blur" }
        ],
      }
    }
  },
  methods: {
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.form.programmeCode = this.form.programmeCode.join(',')
          updateFacultative(this.form).then(response => {
            this.$modal.msgSuccess("修改成功");
            this.$emit('ok')
          })
        }
      })
    },
    cancel() {
      this.$emit('cancel')
    }
  }
}
</script>
<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 0 20px 0 0;
}
</style>
