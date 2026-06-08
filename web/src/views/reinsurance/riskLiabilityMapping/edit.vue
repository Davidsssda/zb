<template>
  <div>
    <el-form ref="form" :model="form" :rules="rules" style="padding: 0 20px 10px 20px;" label-width="120px">
      <el-form-item label="险种编码" prop="riskCode">
        <el-select v-model="form.riskCode" placeholder="请选择" class="w-100" @change="riskChange(true)"
          :disabled="params.optionType === UPDATE" filterable clearable>
          <el-option v-for="item in dict.type.core_insurance_type"
            :key="item.value" :label="item.value + '/' + item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="再保(目标系统)" prop="rsLiabilityCode">
        <el-select v-model="form.rsLiabilityCode" filterable clearable class="w-100" placeholder="请选择" :loading="lisLiabilityListLoading"
          @change="selectChange(lisLiabilityList, 'rsLiabilityCode', 'rsLiabilityName')">
          <el-option v-for="item in lisLiabilityList"
                     :key="item.value" :label="item.value + '/' + item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="核心(源系统)" prop="lisLiabilityCode">
        <el-select v-model="form.lisLiabilityCode" placeholder="请选择" class="w-100" filterable clearable :loading="coreLisLiabilityListLoading"
                   @change="selectChange(coreLisLiabilityList, 'lisLiabilityCode', 'lisLiabilityName')">
          <el-option v-for="item in coreLisLiabilityList"
                     :key="item.value" :label="item.value + '/' + item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="监管(源系统)" prop="supLiabilityCode">
        <el-select v-model="form.supLiabilityCode" placeholder="请选择" class="w-100" filterable clearable
                   @change="selectChange(dict.type.rlm_supervise_liability, 'supLiabilityCode', 'supLiabilityName')">
          <el-option v-for="item in dict.type.rlm_supervise_liability"
                     :key="item.value" :label="item.value + '/' + item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="form.status" placeholder="请选择" class="w-100" filterable clearable>
          <el-option v-for="item in dict.type.rlm_status"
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
import {addRiskLiabilityMapping, updateRiskLiabilityMapping} from "@/api/reinsurance/riskLiabilityMapping";
import {getCoreLiabilitySelect, getLiabilitySelect} from "@/api/reinsurance/riskLiability";

export default {
  name: "RiskLiabilityMappingEdit",
  dicts: [
    'core_insurance_type',
    'core_insurance_liability',
    'risk_liability_reinsurance_duty',
    'rlm_claim_liability',
    'rlm_supervise_liability',
    'rlm_status',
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
      //责任下拉数据
      lisLiabilityList: [],
      lisLiabilityListLoading: false,
      //核心责任下拉数据
      coreLisLiabilityList: [],
      coreLisLiabilityListLoading: false,
      // 表单参数
      form: {
        id: null,
        riskCode: null,
        lisLiabilityCode: null,
        lisLiabilityName: null,
        rsLiabilityCode: null,
        rsLiabilityName: null,
        supLiabilityCode: null,
        supLiabilityName: null,
        status: 0
      },
      // 表单校验
      rules: {
        riskCode: [
          { required: true, message: "险种编码不能为空", trigger: "change" }
        ],
        lisLiabilityCode: [
          { required: true, message: "核心责任编码不能为空", trigger: "change" }
        ],
        lisLiabilityName: [
          { required: true, message: "核心责任名称不能为空", trigger: "change" }
        ],
        rsLiabilityCode: [
          { required: true, message: "再保责任编码不能为空", trigger: "change" }
        ],
        rsLiabilityName: [
          { required: true, message: "再保责任名称不能为空", trigger: "change" }
        ],
        //supLiabilityCode: [
        //  { required: true, message: "监管责任编码不能为空", trigger: "change" }
        //],
        //supLiabilityName: [
        //  { required: true, message: "监管责任名称不能为空", trigger: "change" }
        //],
        status: [
          { required: true, message: "状态不能为空", trigger: "change" }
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
            addRiskLiabilityMapping(this.form).then(res => {
              this.$message.success('添加成功')
              this.$emit('ok')
            }).finally(() => {
              this.submitLoading = false
            })
          }
          //修改
          if (this.params && this.params.optionType === UPDATE) {
            updateRiskLiabilityMapping(this.form).then(res => {
              this.$message.success('修改成功')
              this.$emit('ok')
            }).finally(() => {
              this.submitLoading = false
            })
          }
        }
      })
    },
    /**
     * 选择变更
     * @param dictArr 字典数组
     * @param columnCode form表单字段编码
     * @param columnLabel form表单字段名称
     */
    selectChange(dictArr, columnCode, columnLabel) {
      const selectedOption = dictArr.find(option => option.value === this.form[columnCode]);
      if (selectedOption) {
        this.form[columnLabel] = selectedOption.label
      } else {
        this.form[columnLabel] = null
      }
    },
    // 修改数据回显
    updateEcho() {
      if (this.params && this.params.optionType === UPDATE) {
        for (const key in this.form) {
          if (this.params[key] !== undefined && this.params[key] !== null) {
            this.form[key] = this.params[key]
          }
        }
        //险种编码下拉联动回显
        this.riskChange(false)
      }
    },
    //险种编码下拉选项变更
    riskChange(clear) {
      if (!this.form.riskCode) {
        this.lisLiabilityList = []
        this.coreLisLiabilityList = []
        return
      }
      if (clear) {
        this.form.rsLiabilityCode = null
        this.form.rsLiabilityName = null
        this.form.lisLiabilityCode = null
        this.form.lisLiabilityName = null
      }
      //再保下拉框数据变更
      this.lisLiabilityListLoading = true
      getLiabilitySelect([this.form.riskCode]).then(res => {
        if (res.data) {
          this.lisLiabilityList = this.dictConversion(res.data[this.form.riskCode])
        } else {
          this.lisLiabilityList = []
        }
      }).finally(() => {
        this.lisLiabilityListLoading = false
      })
      //核心下拉框数据变更
      this.coreLisLiabilityListLoading = true
      getCoreLiabilitySelect([this.form.riskCode]).then(res => {
        if (res.data) {
          this.coreLisLiabilityList = this.dictConversion(res.data[this.form.riskCode])
        } else {
          this.coreLisLiabilityList = []
        }
      }).finally(() => {
        this.coreLisLiabilityListLoading = false
      })
    },
    //字典key转换
    dictConversion(arr) {
      let dictResult = []
      for (let item of arr) {
        dictResult.push({
          label: item.dictLabel,
          value: item.dictValue
        })
      }
      return dictResult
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
