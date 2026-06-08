<template>
    <div class="app-container">
        <el-form :model="queryParams" :rules="rules"  ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">
            <el-form-item label="日期" prop="calcDate" label-width="90px">
                <el-date-picker v-model="queryParams.calcDate" type="daterange" range-separator="至" start-placeholder="开始日期"
                    end-placeholder="结束日期" value-format="yyyy-MM-dd">
                </el-date-picker>
            </el-form-item>

            <el-form-item label="计算类型" prop="calcType" label-width="90px">
                <el-select clearable v-model="queryParams.calcType" placeholder="请选择计算类型">
                    <el-option v-for="(item, index) in dict.type.cedeout_data_calc_type" :label="item.label"
                        :value="+item.value" :key="index + 'a'" />
                </el-select>
            </el-form-item>
            <el-form-item label="缴费方式" prop="rsPayIntv" label-width="90px">
                <el-select v-model="queryParams.rsPayIntv" placeholder="请选择缴费方式" filterable clearable>
                    <el-option v-for="item in dict.type.re_pay_intv" :key="item.value"
                        :label="item.label" :value="item.value">
                    </el-option>
                </el-select>
            </el-form-item>

            <el-form-item label="产品选择" prop="riskCode" label-width="90px">
                <el-select v-model="queryParams.riskCode" placeholder="请选择险种编码" style="width:350px" filterable clearable>
                    <el-option v-for="item in dict.type.core_insurance_type" :key="item.value"
                        :label="item.value + '/' + item.label" :value="item.value">
                    </el-option>
                </el-select>
            </el-form-item>

            <el-form-item label="业务类型" prop="busiType" label-width="90px">
                <el-select clearable v-model="queryParams.busiType" placeholder="请选择业务类型">
                    <el-option v-for="(item, index) in dict.type.formula_reinsurance_project" :label="item.label"
                        :value="+item.value" :key="index + 'a'" />
                </el-select>
            </el-form-item>
                <el-button type="primary" icon="el-icon-search" size="mini" @click="handleCalc" style="margin-left:20px;">计算</el-button>
                <el-button icon="el-icon-refresh" size="mini" @click="resetQuery" style="margin-left:20px;">重置</el-button>
            </el-form-item>
        </el-form>
    </div>
</template>

<script>
import { dataCalc } from "@/api/reinsurance/dataCalc.js";

export default {
    name: "data",
    dicts: ['cedeout_data_calc_type', 'core_insurance_type','formula_reinsurance_project', 're_pay_intv'],
    data() {
        return {
            // 遮罩层
            loading: true,
            // 选中数组
            ids: [],
            // 非单个禁用
            single: true,
            // 非多个禁用
            multiple: true,
            // 显示搜索条件
            showSearch: true,
            // 总条数
            total: 0,
            dataCalcList: [],
            // 是否显示弹出层
            open: false,
            // 查询参数
            queryParams: {
                startDate: null,
                endDate: null,
                riskCode: null,
                calcType: null,
                rsPayIntv: null,
                busiType: null,
            },
            // 表单参数
            form: {},
            // 表单校验
            rules: {
                calcDate: [
                    { required: true, message: "日期不能为空", trigger: "blur" }
                ],
                calcType: [
                    { required: true, message: "计算类型不能为空", trigger: "blur" }
                ],
                busiType: [
                    { required: true, message: "业务类型不能为空", trigger: "blur" }
                ],
                rsPayIntv: [
                    { required: true, message: "缴费方式不能为空", trigger: "blur" }
                ],
                }
        };
    },
    created() {
    },
    methods: {
        handleCalc() {
            this.loading = true;
            if (this.queryParams.calcDate && this.queryParams.calcDate.length === 2) {
                this.queryParams.startDate = this.queryParams.calcDate[0]
                this.queryParams.endDate = this.queryParams.calcDate[1]
            } else {
                this.queryParams.startDate = null;
                this.queryParams.endDate = null;
            }
            dataCalc(this.queryParams).then(res => {
                this.loading = false;
                this.$modal.msgSuccess(res.msg);
            })


        },

        // 取消按钮
        cancel() {
            this.open = false;
            this.reset();
        },
        // 表单重置
        reset() {
            this.form = {
                startTime: null,
                endTime: null,
                riskCode: null,
                calcType: null,
            };
            this.resetForm("form");
        },
        /** 重置按钮操作 */
        resetQuery() {
            this.resetForm("queryForm");
        },

    }
};
</script>
