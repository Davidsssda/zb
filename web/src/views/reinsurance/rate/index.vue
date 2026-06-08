<template>
    <div class="app-container">
        <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">

            <el-form-item label="费率表类型" prop="rateType">
                <el-select v-model="queryParams.rateType" placeholder="请输入费率表类型">
                    <el-option v-for="(item, index) in dict.type.rate_type" :label="item.label" :value="+item.value"
                        :key="index + 'a'" />
                </el-select>
            </el-form-item>
            <el-form-item label="费率表名称" prop="rateCode">
                <el-select v-model="queryParams.rateCode" placeholder="请输入费率表名称" clearable filterable>
                    <el-option v-for="item in rateCodeList" :key="item.rateCode"
                        :label="item.rateCode + ' ' + item.rateName" :value="item.rateCode" />
                </el-select>
            </el-form-item>
            <el-form-item label="状态:" prop="status" >
                <el-select clearable v-model="queryParams.status" placeholder="请选择状态">
                    <el-option v-for="(item, index) in dict.type.rate_status" :label="item.label"
                            :value="+item.value" :key="index + 'a'" />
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
                    v-hasPermi="['reinsurance:rate:add']">新增</el-button>
            </el-col>

            <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="rateList" @selection-change="handleSelectionChange">
            <el-table-column label="费率表编码" align="center" prop="rateCode" min-width="100" />
            <el-table-column label="费率表名称" align="center" prop="rateName" min-width="300"/>
            <el-table-column label="费率表类型" align="center" prop="rateType" min-width="100">
                <template slot-scope="scope">
                    <dict-tag :options="dict.type.rate_type" :value="scope.row.rateType" />
                </template>
            </el-table-column>
            <el-table-column label="状态" align="center" prop="status" :show-overflow-tooltip="true">
                <template slot-scope="scope">
                <dict-tag :options="dict.type.rate_status" :value="scope.row.status" />
                </template>
            </el-table-column>

            <el-table-column label="导入状态" align="center" prop="importStatus">
                <template slot-scope="scope">
                    <span v-if="scope.row.importStatus == 0">未导入</span>
                    <span v-else>已导入</span>
                </template>
            </el-table-column>
            <el-table-column label="操作人" align="center" prop="updateBy" min-width="100"/>
            <el-table-column label="操作时间" align="center" prop="updateTime" min-width="150"/>
            <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="170">
                <template slot-scope="scope">
                    <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
                        v-hasPermi="['reinsurance:rate:edit']">修改</el-button>
                    <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
                        v-hasPermi="['reinsurance:rate:remove']">删除</el-button>
                    <el-button size="mini" type="text" icon="el-icon-upload2" @click="handleImport(scope.row)"
                        v-hasPermi="['reinsurance:rate:import']" v-if="scope.row.importStatus == 0">
                        导入
                    </el-button>
                    <el-button size="mini" type="text" icon="el-icon-view" @click="navRateData(scope.row)"
                        v-hasPermi="['reinsurance:rate:query']">查看</el-button>
                </template>
            </el-table-column>
        </el-table>

        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
            @pagination="getList" />

        <!-- 添加或修改费率信息对话框 -->
        <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
            <el-form ref="form" :model="form" :rules="rules" label-width="120px">
                <!-- <el-form-item label="费率表编码" prop="rateCode" v-if="form.id">
                    <el-input v-model="form.rateCode" disabled="true" placeholder="" />
                </el-form-item> -->
                <el-form-item label="费率表名称" prop="rateName">
                    <el-input v-model="form.rateName" placeholder="请输入" />
                </el-form-item>
                <el-form-item label="费率表类型" prop="rateType">
                    <el-select v-model="form.rateType" placeholder="请选择" style="width: 340px;">
                        <el-option v-for="(item, index) in dict.type.rate_type" :label="item.label" :value="+item.value"
                            :key="index + 'a'" />
                    </el-select>
                </el-form-item>
                <el-form-item label="费率表状态" prop="status" v-if="form.id">
                    <el-select v-model="form.status" placeholder="请选择" style="width: 340px;">
                        <el-option v-for="(item, index) in dict.type.rate_status" :label="item.label" :value="+item.value"
                            :key="index + 'a'" />
                    </el-select>
                </el-form-item>
            </el-form>
            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="submitForm">确 定</el-button>
                <el-button @click="cancel">取 消</el-button>
            </div>
        </el-dialog>



        <el-dialog :title="dataTitle" :visible.sync="dataOpen" width="800px" append-to-body>
            <el-row :gutter="10" class="mb8">
                <el-col :span="1.5">
                    <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
                        v-hasPermi="['reinsurance:data:export']">导出</el-button>
                </el-col>
            </el-row>

            <el-table v-loading="loading" :data="dataList" @selection-change="handleSelectionChange">
                <el-table-column label="费率表类型" align="center" prop="rateType" />
                <el-table-column label="被保险人年龄" align="center" prop="insuredAge" />
                <el-table-column label="被保险人性别" align="center" prop="insuredSex">
                    <template slot-scope="scope">
                        <dict-tag :options="dict.type.sys_user_sex" :value="scope.row.insuredSex + ''" />
                    </template>
                </el-table-column>
                <el-table-column label="保单年度" align="center" prop="policyYear" />
                <el-table-column label="费率值" align="center" prop="rateValue" />
                <el-table-column label="销售方式" align="center" prop="sellType" />
                <el-table-column label="预留字段1" align="center" prop="extends1" />
                <el-table-column label="预留字段2" align="center" prop="extends2" />
            </el-table>

            <pagination v-show="total > 0" :total="total" :page.sync="dataParams.pageNum" :limit.sync="dataParams.pageSize"
                @pagination="getInfoList" />
        </el-dialog>

        <el-dialog :title="upload.title" :visible.sync="upload.open" width="400px" append-to-body>
            <el-upload ref="upload" :limit="1" accept=".xml,.xls,.xlsx" :headers="upload.headers" :data="rateCode"
                :action="upload.url + '?name=' + upload.name + '&category=' + upload.category"
                :disabled="upload.isUploading" :on-progress="handleFileUploadProgress" :on-success="handleFileSuccess"
                :auto-upload="false" drag>
                <i class="el-icon-upload"></i>
                <div class="el-upload__text">
                    将文件拖到此处，或
                    <em>点击上传</em>
                </div>
                <div class="el-upload__tip" style="color:red" slot="tip">提示：仅允许导入“费率模板.xls”格式文件！</div>

            </el-upload>
            <el-link type="primary" :underline="false" style="font-size:12px;vertical-align: baseline;"
                @click="importTemplate">下载模板</el-link>
            <div slot="footer" class="dialog-footer">
                <el-button type="primary" @click="submitFileForm">确 定</el-button>
                <el-button @click="upload.open = false">取 消</el-button>
            </div>
        </el-dialog>

    </div>
</template>

<script>
import { listRate, getRate, delRate, addRate, updateRate, getData, addData, updateData, delData, getRateCodeList, updateRateStatus } from "@/api/reinsurance/rate";
import { getToken } from "@/utils/auth";

export default {
    name: "Rate",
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
            rateId: {},
            rateCode: {},
            rateCodeList: [],
            // 费率信息表格数据
            rateList: [],
            // 弹出层标题
            title: "",
            dataTitle: "",
            // 是否显示弹出层
            open: false,
            dataOpen: false,
            dataList: [],
            // 查询参数
            queryParams: {
                pageNum: 1,
                pageSize: 10,
                batchNo: null,
                version: null,
                rateCode: null,
                rateName: null,
                rateType: null,
                importStatus: null,
                sellType:null,
                status: 0,
                isDel: null,
            },
            dataParams: {
                rateCode: null,
                pageNum: 1,
                pageSize: 10,
            },
            upload: {
                // 是否显示弹出层（xml导入）
                open: false,
                // 弹出层标题（xml导入）
                title: "",
                // 是否禁用上传
                isUploading: false,
                name: null,
                category: null,
                // 设置上传的请求头部
                headers: { Authorization: "Bearer " + getToken() },
                // 上传的地址
                url: process.env.VUE_APP_BASE_API + "/huida-reinsurance/reinsurance/rate/data/import"
            },
            // 表单参数
            form: {},
            // 表单校验
            rules: {
                rateName: [
                    { required: true, message: "费率表名称不能为空", trigger: "blur" }
                ],
                rateType: [
                    { required: true, message: "费率表类型不能为空", trigger: "change" }
                ],
                status: [
                    { required: true, message: "状态不能为空", trigger: "blur" }
                ],
            }
        };
    },
    created() {
        this.getList();
        this.getRateCodeList();
    },
    methods: {

        // 跳转
        navRateData(row) {
            this.$router.push({
                path: '/cedeoutInfo/rateData',
                query: {
                    rateCode: row.rateCode,
                }
            })
        },


        getRateCodeList() {
            getRateCodeList().then(response => {
                this.rateCodeList = response.data;
            });
        },

        /** 查询费率信息列表 */
        getList() {
            this.loading = true;
            listRate(this.queryParams).then(response => {
                this.rateList = response.rows;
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
                rateName: null,
                rateType: null,
                importStatus: null,
                sellType:null,
                status: null,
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
            this.title = "添加费率信息";
        },
        /** 修改按钮操作 */
        handleUpdate(row) {
            this.reset();
            const id = row.id || this.ids
            getRate(id).then(response => {
                this.form = response.data;
                this.open = true;
                this.title = "修改费率信息";
            });
        },
        /** 提交按钮 */
        submitForm() {
            this.$refs["form"].validate(valid => {
                if (valid) {
                    if (this.form.id != null) {
                        updateRate(this.form).then(response => {
                            this.$modal.msgSuccess("修改成功");
                            this.open = false;
                            this.getList();
                        });
                    } else {
                        addRate(this.form).then(response => {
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
            const code = row.rateCode;
            this.$modal.confirm('是否确认删除费率编码为"' + code + '"的数据项？').then(function () {
                return delRate(ids);
            }).then(() => {
                this.getList();
                this.$modal.msgSuccess("删除成功");
            }).catch(() => { });
        },
        /** 详情 */
        handleInfo(row) {
            this.dataParams.rateCode = row.rateCode;
            this.getInfoList()
        },
        getInfoList() {
            getData(this.dataParams).then(res => {
                this.dataList = res.rows;
                this.dataTitle = "查看费率详情";
                this.dataOpen = true;
            });
        },
        /** 导出按钮操作 */
        handleExport() {
            this.download('huida-reinsurance/reinsurance/rate/data/export', {
                ...this.dataParams
            }, `rate_${new Date().getTime()}.xlsx`)
        },
        /** 下载模板操作 */
        importTemplate() {
            this.download('huida-reinsurance/reinsurance/rate/data/importTemplate', {
            }, `费率模板.xlsx`)
        },
        /** 导入文件 */
        handleImport(row) {
            this.rateCode = { rateCode: row.rateCode };
            this.rateId = row.id ;
            this.upload.title = "费率模板.xls文件导入";
            this.upload.open = true;
        },
        // 文件上传中处理
        handleFileUploadProgress(event, file, fileList) {
            this.upload.isUploading = true;
        },
        // 文件上传成功处理
        handleFileSuccess(response, file, fileList) {
            this.upload.open = false;
            this.upload.isUploading = false;
            this.$refs.upload.clearFiles();
            // this.$message(response.msg);

            this.$confirm('文件已导入，是否立即生效？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                //获取id 修改状态
                console.log('this.rateId == > ',this.rateId)
                updateRateStatus(this.rateId)
                this.getList()
            }).catch(() => {
                this.getList()
            });
        },
        // 提交上传文件
        submitFileForm() {
            this.$refs.upload.submit();
        }

    }
};
</script>
