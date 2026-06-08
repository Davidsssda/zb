<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">

            <el-form-item label="再保合同编码" prop="contractCode">
                <el-input v-model="queryParams.contractCode" placeholder="请输入合同编码" clearable
                    @keyup.enter.native="handleQuery" />
            </el-form-item>

            <el-form-item label="险种编码" prop="riskCode" label-width="70px">
                <el-select v-model="queryParams.riskCode" placeholder="请选择险种编码" filterable clearable>
                    <el-option v-for="item in dict.type.core_insurance_type" :key="item.value" :label="item.value+'-'+item.label"
                        :value="item.value">
                    </el-option>
                </el-select>
            </el-form-item>

            <el-form-item label="责任编码" prop="liabilityCode">
                <el-select v-model="queryParams.liabilityCode" placeholder="请选择责任编码" clearable filterable
                    style="width: 200px;">
                    <el-option v-for="i in LiabilitySelectObj[queryParams.riskCode]" :label="i.dictValue+'-'+i.dictLabel" :value="i.dictValue" :key="i.dictLabel"></el-option>
                </el-select>
            </el-form-item>

            <el-form-item>
                <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
                <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
            </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
                    v-hasPermi="['reinsurance:contractLiability:add']">新增</el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
                    v-hasPermi="['reinsurance:contractLiability:export']">导出</el-button>
            </el-col>
            <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="contractLiabilityList">
            <el-table-column label="序号" align="center" prop="id" width="50"/>
            <el-table-column label="险种编码" align="center" prop="riskCode" width="80"/>
            <el-table-column label="责任编码" align="center" prop="liabilityCode" width="80"/>
            <el-table-column label="匹配开始日期" align="center" prop="startDate" width="120">
                <template slot-scope="scope">
                    <span>{{ parseTime(scope.row.startDate, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="匹配结束日期" align="center" prop="endDate" width="120">
                <template slot-scope="scope">
                    <span>{{ parseTime(scope.row.endDate, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
            <el-table-column label="分保方式" align="center" prop="cedeoutWay" width="200">
                <template slot-scope="scope">
                    <dict-tag :options="dict.type.contract_risk_cedeout_way" :value="scope.row.cedeoutWay" />
                </template>
            </el-table-column>
            <el-table-column label="接收份额" align="center" prop="selfAmount" width="100"/>
            <el-table-column label="自留比例" align="center" prop="selfRatio" width="100"/>
            <el-table-column label="分出比例" align="center" prop="cedeoutRatio" width="100"/>
            <el-table-column label="自留额线" align="center" prop="retentionLine" width="100"/>
            <el-table-column label="操作人" align="center" prop="updateBy" width="100"/>
            <el-table-column label="操作时间" align="center" prop="updateTime" width="160px" />
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width" fixed="right" width="120px">
                <template slot-scope="scope">
                    <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['reinsurance:contractLiability:edit']">修改</el-button>
                    <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
                        v-hasPermi="['reinsurance:contractLiability:remove']">删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
            @pagination="getList" />

        <!-- 添加或修改再保合同责任对话框 -->
        <el-dialog :title="title" :visible.sync="open" width="450px" append-to-body>
            <el-form ref="form" :model="form" :rules="rules" label-width="120px">
                <el-form-item label="险种编码" prop="riskCode">
                    <el-select v-model="form.riskCode" placeholder="请选择险种编码" filterable clearable style="width: 290px;">
                        <el-option v-for="item in dict.type.core_insurance_type" :key="item.value" :label="item.value+'-'+item.label"
                            :value="item.value">
                    </el-option>
                </el-select>
                </el-form-item>
                <el-form-item label="责任编码" prop="liabilityCode">
                    <el-select v-model="form.liabilityCode" placeholder="请选择责任编码" style="width: 290px;">
                        <el-option v-for="i in LiabilitySelectObj[form.riskCode]" :label="i.dictValue+'-'+i.dictLabel" :value="i.dictValue" :key="i.dictLabel"></el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="匹配开始日期" prop="startDate">
                    <el-date-picker clearable v-model="form.startDate" type="date" value-format="yyyy-MM-dd"
                        style="width: 290px;" placeholder="请选择匹配开始日期">
                    </el-date-picker>
                </el-form-item>
                <el-form-item label="匹配结束日期" prop="endDate">
                    <el-date-picker clearable v-model="form.endDate" type="date" value-format="yyyy-MM-dd"
                        style="width: 290px;" placeholder="请选择匹配结束日期">
                    </el-date-picker>
                </el-form-item>
                <el-form-item label="分保方式" prop="cedeoutWay">
                    <el-select v-model="form.cedeoutWay" placeholder="请选择分保方式" style="width: 290px;">
                        <el-option v-for="(item, index) in dict.type.contract_risk_cedeout_way" :label="item.label"
                            :value="+item.value" :key="index + 'a'" />
                    </el-select>
                </el-form-item>
                <el-form-item label="接受份额" prop="selfAmount">
                    <el-input v-model="form.selfAmount" placeholder="请输入接受份额" />
                </el-form-item>
                <el-form-item label="自留比例" prop="selfRatio">
                    <el-input v-model="form.selfRatio" placeholder="请输入自留比例" />
                </el-form-item>
                <el-form-item label="分出比例" prop="cedeoutRatio">
                    <el-input v-model="form.cedeoutRatio" placeholder="请输入分出比例" />
                </el-form-item>
                <el-form-item label="自留额线" prop="retentionLine">
                    <el-input v-model="form.retentionLine" placeholder="请输入自留额线" />
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="submitForm">确 定</el-button>
                <el-button @click="cancel">取 消</el-button>
            </div>
        </el-dialog>
    </div>
</template>

<script>
import { listContractLiability, getContractLiability, delContractLiability, addContractLiability, updateContractLiability } from "@/api/reinsurance/contractLiability";
import { getLiabilitySelect } from "@/api/reinsurance/riskLiability";
export default {
    name: "ContractLiability",
    dicts: [
        'contract_risk_cedeout_way',
        'risk_liability_reinsurance_duty',
        'core_insurance_type',
    ],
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
            // 再保合同责任表格数据
            contractLiabilityList: [],
            // 弹出层标题
            title: "",
            // 是否显示弹出层
            open: false,
            // 查询参数
            queryParams: {
                pageNum: 1,
                pageSize: 10,
                batchNo: null,
                version: null,
                contractId: null,
                contractCode: null,
                riskCode: null,
                liabilityCode: null,
                startDate: null,
                endDate: null,
                cedeoutWay: null,
                selfAmount: null,
                selfRatio: null,
                status: null,
                isDel: null,
            },
            // 表单参数
            form: {},
            LiabilitySelectObj:{},
            // 表单校验
            rules: {
                riskCode: [
                    { required: true, message: "险种编码不能为空", trigger: "blur" }
                ],
                liabilityCode: [
                    { required: true, message: "责任编码不能为空", trigger: "blur" }
                ],
                startDate: [
                    { required: true, message: "匹配开始日期不能为空", trigger: "blur" }
                ],
                endDate: [
                    { required: true, message: "匹配结束日期不能为空", trigger: "blur" }
                ],
                cedeoutWay: [
                    { required: true, message: "分保方式不能为空", trigger: "blur" }
                ],
            }
        };
    },
    created() {
        //this.init()
        this.LiabilitySelect()
    },
    methods: {
        onDictReady() {
            this.init()
        },
        init() {
            console.log("this.queryParams")
            this.queryParams.contractCode = this.$route.query.contractCode
            this.queryParams.contractId = this.$route.query.id
            console.log(this.queryParams)
            listContractLiability(this.queryParams).then(response => {
                this.contractLiabilityList = response.rows;
                this.total = response.total;
                this.loading = false;
            });
        },
        /** 查询再保合同责任列表 */
        getList() {
            this.loading = true;
            listContractLiability(this.queryParams).then(response => {
                this.contractLiabilityList = response.rows;
                this.total = response.total;
                this.loading = false;
            });
        },
        // 取消按钮
        cancel() {
            this.open = false;
            this.reset();
        },
        // 表单重置
        reset() {
            this.form = {
                id: null,
                batchNo: null,
                version: null,
                contractId: null,
                contractCode: null,
                riskCode: null,
                liabilityCode: null,
                startDate: null,
                endDate: null,
                cedeoutWay: null,
                selfAmount: null,
                selfRatio: null,
                status: 0,
                remark: null,
                isDel: null,
                createBy: null,
                createTime: null,
                updateBy: null,
                updateTime: null
            };
            this.resetForm("form");
        },
        /** 搜索按钮操作 */
        handleQuery() {
            this.queryParams.pageNum = 1;
            this.getList();
        },
        /** 重置按钮操作 */
        resetQuery() {
            this.resetForm("queryForm");
            this.handleQuery();
        },
        LiabilitySelect() {
            getLiabilitySelect([]).then(response => {
                this.LiabilitySelectObj = response.data;
            });
        },
        // // 多选框选中数据
        // handleSelectionChange(selection) {
        //     this.ids = selection.map(item => item.id)
        //     this.single = selection.length !== 1
        //     this.multiple = !selection.length
        // },
        /** 新增按钮操作 */
        handleAdd() {
            this.reset();
            this.open = true;
            this.title = "添加再保同险种责任关联";
        },
        /** 修改按钮操作 */
        handleUpdate(row) {
            this.reset();
            const id = row.id || this.ids
            getContractLiability(id).then(response => {
                this.form = response.data;
                this.open = true;
                this.title = "修改再保合同险种责任关联";
            });
        },
        /** 提交按钮 */
        submitForm() {
            this.$refs["form"].validate(valid => {
                if (valid) {
                    if (this.form.id != null) {
                        updateContractLiability(this.form).then(response => {
                            this.$modal.msgSuccess("修改成功");
                            this.open = false;
                            this.getList();
                        });
                    } else {
                        this.form.contractId = +this.queryParams.contractId
                        this.form.contractCode = this.queryParams.contractCode
                        addContractLiability(this.form).then(response => {
                            this.$modal.msgSuccess("新增成功");
                            this.open = false;
                            this.getList();
                        });
                    }
                }
            });
        },
        /** 删除按钮操作 */
        handleDelete(row) {
            const id = row.id;
            this.$modal.confirm('是否确认删除再保合同责任编号为"' + id + '"的数据项？').then(function () {
                return delContractLiability(id);
            }).then(() => {
                this.getList();
                this.$modal.msgSuccess("删除成功");
            }).catch(() => { });
        },
        /** 导出按钮操作 */
        handleExport() {
            this.download('/huida-reinsurance/reinsurance/contract/liability/export', {
                ...this.queryParams
            }, `contractLiability_${new Date().getTime()}.xlsx`)
        }
    }
};
</script>
