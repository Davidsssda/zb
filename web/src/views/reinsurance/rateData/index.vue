<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">

        </el-form>

        <el-row :gutter="10" class="mb8">
            <el-col :span="0.5">
                <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
                    v-hasPermi="['reinsurance:data:export']">导出</el-button>
            </el-col>
            <el-col :span="0.5"><font color='red' size="2">被保人性别：1=男，2=女；承保类型：0=一般体，1=标准体，2=优选体，3=优选+体</font></el-col>
            <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="dataList">
            <el-table-column label="费率表编码" align="center" prop="rateCode" min-width="100" />
            <el-table-column label="费率表类型" align="center" prop="rateType" min-width="100" >
                <template slot-scope="scope">
                    <dict-tag :options="dict.type.rate_type" :value="scope.row.rateType" />
                </template>
            </el-table-column>
            <el-table-column label="被保人年龄" align="center" prop="insuredAge" min-width="100" />
            <el-table-column label="被保人性别" align="center" prop="insuredSex" min-width="100" />
            <el-table-column label="保单年度" align="center" prop="policyYear" min-width="80" />
            <el-table-column label="费率值" align="center" prop="rateValue" min-width="100" />
            <el-table-column label="费率单位" align="center" prop="rateUnit" min-width="100" />
            <el-table-column label="承保类型" align="center" prop="riskType" min-width="100" />
            <el-table-column label="投保年龄" align="center" prop="insuredAppAge" min-width="80" />
            <el-table-column label="被保险人职业类别" align="center" prop="insuredOccType" min-width="130" />
            <el-table-column label="被保险人数量" align="center" prop="insuredPeoples" min-width="100" />
            <el-table-column label="销售方式" align="center" prop="sellType" min-width="100" />
        </el-table>

        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
            @pagination="getList" />

        <!-- 添加或修改费率数据对话框 -->
        <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
            <el-form ref="form" :model="form" :rules="rules" label-width="80px">
                <el-form-item label="费率表编码" prop="rateCode">
                    <el-input v-model="form.rateCode" placeholder="请输入费率表编码" />
                </el-form-item>
                <el-form-item label="被保险人年龄" prop="insuredAge">
                    <el-input v-model="form.insuredAge" placeholder="请输入被保险人年龄" />
                </el-form-item>
                <el-form-item label="保单年度" prop="policyYear">
                    <el-input v-model="form.policyYear" placeholder="请输入保单年度" />
                </el-form-item>
                <el-form-item label="费率值" prop="rateValue">
                    <el-input v-model="form.rateValue" placeholder="请输入费率值" />
                </el-form-item>
                <el-form-item label="预留字段1" prop="extends1">
                    <el-input v-model="form.extends1" placeholder="请输入预留字段1" />
                </el-form-item>
                <el-form-item label="预留字段2" prop="extends2">
                    <el-input v-model="form.extends2" placeholder="请输入预留字段2" />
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
import { listData, getData, delData, addData, updateData } from "@/api/reinsurance/rateData";

export default {
    name: "RateData",
    dicts: ['rate_status', 'rate_type', 'sys_user_sex'],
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
            // 费率数据表格数据
            dataList: [],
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
                rateCode: null,
                rateType: null,
                insuredAge: null,
                insuredSex: null,
                policyYear: null,
                rateValue: null,
                rateUnit:null,
                riskType:null,
                insuredAppAge:null,
                insuredPeoples:null,
                extends1: null,
                extends2: null,
                extends3: null,
                extends4: null,
                extends5: null,
                isDel: null,
            },
            // 表单参数
            form: {},
            // 表单校验
            rules: {
                rateType: [
                    { required: true, message: "费率表类型不能为空", trigger: "change" }
                ],
            }
        };
    },
    created() {
        //this.getList();
    },
    activated(){
        this.init()
    },
    methods: {
        onDictReady() {
            this.init()
        },
        init() {
            console.log("this.queryParams")

            this.queryParams.rateCode = this.$route.query.rateCode
            console.log(this.queryParams)
            listData(this.queryParams).then(response => {
                this.dataList = response.rows;
                this.total = response.total;
                this.loading = false;
            });
        },
        /** 查询费率数据列表 */
        getList() {
            this.loading = true;
            listData(this.queryParams).then(response => {
                this.dataList = response.rows;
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
                rateCode: null,
                rateType: null,
                insuredAge: null,
                insuredSex: null,
                policyYear: null,
                rateValue: null,
                rateUnit:null,
                riskType:null,
                insuredAppAge:null,
                insuredPeoples:null,
                extends1: null,
                extends2: null,
                extends3: null,
                extends4: null,
                extends5: null,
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
        // 多选框选中数据
        handleSelectionChange(selection) {
            this.ids = selection.map(item => item.id)
            this.single = selection.length !== 1
            this.multiple = !selection.length
        },
        /** 新增按钮操作 */
        handleAdd() {
            this.reset();
            this.open = true;
            this.title = "添加费率数据";
        },
        /** 修改按钮操作 */
        handleUpdate(row) {
            this.reset();
            const id = row.id || this.ids
            getData(id).then(response => {
                this.form = response.data;
                this.open = true;
                this.title = "修改费率数据";
            });
        },
        /** 提交按钮 */
        submitForm() {
            this.$refs["form"].validate(valid => {
                if (valid) {
                    if (this.form.id != null) {
                        updateData(this.form).then(response => {
                            this.$modal.msgSuccess("修改成功");
                            this.open = false;
                            this.getList();
                        });
                    } else {
                        addData(this.form).then(response => {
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
            const ids = row.id || this.ids;
            this.$modal.confirm('是否确认删除费率数据编号为"' + ids + '"的数据项？').then(function () {
                return delData(ids);
            }).then(() => {
                this.getList();
                this.$modal.msgSuccess("删除成功");
            }).catch(() => { });
        },
        /** 导出按钮操作 */
        handleExport() {
            this.download('/huida-reinsurance/reinsurance/rate/data/export', {
                ...this.queryParams
            }, `data_${new Date().getTime()}.xlsx`)
        }
    }
};
</script>
