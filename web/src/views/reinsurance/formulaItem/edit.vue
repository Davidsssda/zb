<template>
  <div>
    <el-form ref="form" :model="form" :rules="rules" style="padding: 0 20px 10px 20px;" label-width="140px">
      <el-form-item label="计算项名称" prop="itemName">
        <el-input v-model="form.itemName" placeholder="请输入计算项名称" :disabled="params.optionType === UPDATE"  />
      </el-form-item>
      <el-form-item label="计算项英文名称" prop="itemEn">
        <el-input v-model="form.itemEn" placeholder="请输入计算项英文名称" :disabled="params.optionType === UPDATE"  />
      </el-form-item>
<!--      <el-form-item label="算法类型" prop="formulaType">-->
<!--        <el-select v-model="form.formulaType" placeholder="请选择" class="w-100"-->
<!--          :disabled="params.optionType === UPDATE" filterable clearable>-->
<!--          <el-option v-for="item in dict.type.formula_type"-->
<!--            :key="Number(item.value)" :label="item.label" :value="Number(item.value)">-->
<!--          </el-option>-->
<!--        </el-select>-->
<!--      </el-form-item>-->
      <el-form-item label="计算项释义" prop="itemExplain">
        <el-input type="textarea" :rows="2" v-model="form.itemExplain" placeholder="请输入计算项释义" :disabled="params.optionType === UPDATE" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="form.status" placeholder="请选择" class="w-100" filterable clearable>
          <el-option v-for="item in dict.type.formula_item_status"
            :key="Number(item.value)" :label="item.label" :value="Number(item.value)">
          </el-option>
        </el-select>
      </el-form-item>
    </el-form>
    <div class="dialog-footer">
      <el-button @click="cancel">取 消</el-button>
      <el-button type="primary" @click="submit" :loading="submitLoading">确 定</el-button>
    </div>
  </div>
</template>
<script>
import {ADD, UPDATE} from "@/utils/systemUtil";
import { addItem, updateItem } from "@/api/reinsurance/formulaItem";

export default {
  name: "FormulaItemEdit",
  dicts: [
    'formula_type',
    'formula_item_status',
  ],
  props: {
    params: {
      type: Object,
      default: () => {}
    },
  },
  data() {
    return {
      UPDATE,
      // 提交加载
      submitLoading: false,
      // 表单参数
      form: {
        id: null,
        itemName: null,
        itemEn: null,
        itemExplain: null,
        //formulaType: null,
        status: 0
      },
      // 表单校验
      rules: {
        itemName: [
          { required: true, message: "计算项名称不能为空", trigger: "blur" }
        ],
        itemEn: [
          { required: true, message: "计算项英文名称不能为空", trigger: "blur" }
        ],
        itemExplain: [
          { required: true, message: "计算项释义不能为空", trigger: "blur" }
        ],
        // formulaType: [
        //   { required: true, message: "算法类型不能为空", trigger: "change" }
        // ],
        status: [
          { required: true, message: "状态不能为空", trigger: "blur" }
        ],
      }
    }
  },
  created() {
    //修改时数据回显
    this.updateEcho()
  },
  methods: {
    // 取消
    cancel() {
      this.$emit('cancel')
    },
    // 提交
    submit() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          this.submitLoading = true
          //新增
          if (this.params && this.params.optionType === ADD) {
            addItem(this.form).then(res => {
              this.$message.success('添加成功')
              this.$emit('ok')
            }).finally(() => {
              this.submitLoading = false
            })
          }
          //修改
          if (this.params && this.params.optionType === UPDATE) {
            updateItem(this.form).then(res => {
              this.$message.success('修改成功')
              this.$emit('ok')
            }).finally(() => {
              this.submitLoading = false
            })
          }
        }
      })
    },
    // 修改数据回显
    updateEcho() {
      if (this.params && this.params.optionType === UPDATE) {
        for (const key in this.form) {
          if (this.params[key] !== undefined && this.params[key] !== null) {
            this.form[key] = this.params[key]
          }
        }
      }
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
