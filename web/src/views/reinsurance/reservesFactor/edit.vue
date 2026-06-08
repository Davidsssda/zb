<template>
  <div>
    <el-scrollbar style="height: 70vh">
      <el-form ref="form" :model="form" :rules="rules" label-width="150px" style="padding: 20px 40px 10px 20px;">
        <el-form-item label="险种编码" prop="riskCode">
          <el-select v-model="form.riskCode" placeholder="请选择" class="w-100"
            :disabled="params.optionType === UPDATE" filterable clearable>
            <el-option v-for="item in dict.type.core_insurance_type"
              :key="item.value" :label="item.value + '/' + item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="因子类型" prop="factorType">
          <el-select v-model="form.factorType" placeholder="请选择" class="w-100" filterable clearable>
            <el-option v-for="item in dict.type.reserves_factor_type"
              :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="优选体标识" prop="inusredMrtclst">
          <el-select v-model="form.inusredMrtclst" placeholder="请选择" class="w-100" filterable clearable>
            <el-option v-for="item in dict.type.reserves_factor_inusred_mrtclst"
              :key="Number(item.value)" :label="item.label" :value="Number(item.value)">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="性别" prop="insuredSex">
          <el-select v-model="form.insuredSex" placeholder="请选择" class="w-100" filterable clearable>
            <el-option v-for="item in dict.type.sys_user_sex"
              :key="Number(item.value)" :label="item.label" :value="Number(item.value)">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="投保年龄" prop="insuredAge">
          <el-input v-model="form.insuredAge" placeholder="请输入投保年龄" />
        </el-form-item>
        <el-form-item label="保险期间" prop="insuYear">
          <el-input v-model="form.insuYear" placeholder="请输入保险期间">
            <el-select v-model="form.insuYearFlag" slot="append" placeholder="请选择" style="width: 80px;">
              <el-option v-for="item in dict.type.insu_payend_year_flag"
                :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-input>
        </el-form-item>
        <el-form-item label="交费频率" prop="payIntv">
          <el-select v-model="form.payIntv" placeholder="请选择" class="w-100" filterable clearable>
            <el-option v-for="item in dict.type.cont_pay_intv"
              :key="Number(item.value)" :label="item.label" :value="Number(item.value)">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="交费期间" prop="payendYear">
          <el-input v-model="form.payendYear" placeholder="请输入交费期间">
            <el-select v-model="form.payendYearFlag" slot="append" placeholder="请选择" style="width: 80px;">
              <el-option v-for="item in dict.type.insu_payend_year_flag"
                :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>
          </el-input>
        </el-form-item>
        <el-form-item label="保单年度" prop="policyYear">
          <el-input v-model="form.policyYear" placeholder="请输入保单年度" />
        </el-form-item>
        <el-form-item label="年交保费" prop="premium">
          <el-input v-model="form.premium" placeholder="请输入年交保费" />
        </el-form-item>
        <el-form-item label="保险金额" prop="amount">
          <el-input v-model="form.amount" placeholder="请输入保险金额" />
        </el-form-item>
        <el-form-item label="期初准备金" prop="initReserve">
          <el-input v-model="form.initReserve" placeholder="请输入期初准备金" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择" class="w-100" filterable clearable>
            <el-option v-for="item in dict.type.reserves_factor_status"
              :key="Number(item.value)" :label="item.label" :value="Number(item.value)">
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
    </el-scrollbar>
    <div class="dialog-footer">
      <el-button @click="cancel">取 消</el-button>
      <el-button type="primary" @click="submit" :loading="submitLoading">确 定</el-button>
    </div>
  </div>
</template>
<script>
import { addReservesFactor, updateReservesFactor } from "@/api/reinsurance/reservesFactor";
import {ADD, UPDATE} from "@/utils/systemUtil";

export default {
  name: "ReservesFactorEditEdit",
  dicts: [
    'core_insurance_type',
    'reserves_factor_type',
    'sys_user_sex',
    'reserves_factor_status',
    'reserves_factor_inusred_mrtclst',
    'cont_pay_intv',
    'insu_payend_year_flag',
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
        riskCode: null,
        factorType: null,
        inusredMrtclst: null,
        insuredSex: null,
        insuredAge: null,
        insuYear: null,
        insuYearFlag: null,
        payIntv: null,
        payendYear: null,
        payendYearFlag: null,
        policyYear: null,
        premium: null,
        amount: null,
        initReserve: null,
        status: null,
      },
      // 表单校验
      rules: {
        riskCode: [
          { required: true, message: "险种编码不能为空", trigger: "blur" }
        ],
        factorType: [
          { required: true, message: "因子类型不能为空", trigger: "blur" }
        ],
        inusredMrtclst: [
          { required: true, message: "优选体标识不能为空", trigger: "blur" }
        ],
        insuredSex: [
          { required: true, message: "性别不能为空", trigger: "change" }
        ],
        insuredAge: [
          { required: true, message: "投保年龄不能为空", trigger: "blur" }
        ],
        insuYear: [
          { required: true, message: "保险期间不能为空", trigger: "blur" }
        ],
        insuYearFlag: [
          { required: true, message: "保险期间单位不能为空", trigger: "blur" }
        ],
        payIntv: [
          { required: true, message: "交费频率不能为空", trigger: "blur" }
        ],
        payendYear: [
          { required: true, message: "交费期间不能为空", trigger: "blur" }
        ],
        payendYearFlag: [
          { required: true, message: "交费期间单位不能为空", trigger: "blur" }
        ],
        policyYear: [
          { required: true, message: "保单年度不能为空", trigger: "blur" }
        ],
        premium: [
          { required: true, message: "年交保费不能为空", trigger: "blur" }
        ],
        amount: [
          { required: true, message: "保险金额不能为空", trigger: "blur" }
        ],
        initReserve: [
          { required: true, message: "期初准备金不能为空", trigger: "blur" }
        ],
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
            addReservesFactor(this.form).then(res => {
              this.$message.success('添加成功')
              this.$emit('ok')
            }).finally(() => {
              this.submitLoading = false
            })
          }
          //修改
          if (this.params && this.params.optionType === UPDATE) {
            updateReservesFactor(this.form).then(res => {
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
::v-deep .el-scrollbar__wrap {
  overflow-x: hidden !important
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 10px 40px 10px 0;
  box-shadow: 0 -1px 5px rgba(0, 0, 0, 0.2);
}
</style>
