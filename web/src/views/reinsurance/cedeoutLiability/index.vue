<template>
    <div class="app-container">
      <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px" >
        <el-form-item label="累计风险名称" prop="addupRiskCode">
                <el-select v-model="queryParams.addupRiskCode" placeholder="请选择累计风险名称" clearable filterable>
                    <el-option v-for="item in liabilityCodeList" :key="item.addupRiskCode" :label="item.addupRiskCode + ' ' + item.addupRiskName" :value="item.addupRiskCode" />
                </el-select>
            </el-form-item>

            <el-form-item label="状态:" prop="status" >
                <el-select clearable v-model="queryParams.status" placeholder="请选择状态">
                    <el-option v-for="(item, index) in dict.type.cedeout_liability_status" :label="item.label"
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
          <el-button
            type="primary"
            plain
            icon="el-icon-plus"
            size="mini"
            @click="handleAdd"
            v-hasPermi="['reinsurance:cedeoutLiability:add']"
          >新增</el-button>
        </el-col>

        <el-col :span="1.5">
          <el-button
            type="warning"
            plain
            icon="el-icon-download"
            size="mini"
            @click="handleExport"
            v-hasPermi="['reinsurance:cedeoutLiability:export']"
          >导出</el-button>
        </el-col>
        <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="loading" :data="cedeoutLiabilityList" >
        <!-- <el-table-column type="selection" width="55" align="center" /> -->
        <!-- <el-table-column label="序号" align="center" prop="id" /> -->
        <el-table-column label="累计风险编码" align="center" prop="addupRiskCode" width="200" />
        <el-table-column label="累计风险名称" align="center" prop="addupRiskName" />
        <el-table-column label="最大自留额标准" align="center" prop="maxSelfAmount" />
        <el-table-column label="累计风险状态" align="center" prop="status" >
            <template slot-scope="scope">
            <dict-tag :options="dict.type.cedeout_liability_status" :value="scope.row.status" />
          </template>
            <!-- <template slot-scope="scope">
                <span v-if="scope.row.status==0" style="color:green">• 有效</span>
                <span v-else style="color:red">• 无效</span>
            </template> -->
        </el-table-column>
        <el-table-column label="操作人" align="center" prop="updateBy" />
        <el-table-column label="操作时间" align="center" prop="updateTime" />
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="text"
              icon="el-icon-edit"
              @click="handleUpdate(scope.row)"
              v-hasPermi="['reinsurance:cedeoutLiability:edit']"
            >修改</el-button>
            <el-button
              size="mini"
              type="text"
              icon="el-icon-delete"
              @click="handleDelete(scope.row)"
              v-hasPermi="['reinsurance:cedeoutLiability:remove']"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <pagination
        v-show="total>0"
        :total="total"
        :page.sync="queryParams.pageNum"
        :limit.sync="queryParams.pageSize"
        @pagination="getList"
      />

      <!-- 添加或修改分保责任对话框 -->
      <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
        <el-form ref="form" :model="form" :rules="rules" label-width="140px">
          <!-- <el-form-item label="累计风险编码" prop="addupRiskCode" >
            <el-input v-model="form.addupRiskCode" placeholder="请输入累计风险编码" :disabled="form.id"/>
          </el-form-item> -->
          <el-form-item label="累计风险名称" prop="addupRiskName"  >
            <el-input v-model="form.addupRiskName" placeholder="请输入累计风险名称" />
          </el-form-item>
          <el-form-item label="最大自留额标准" prop="maxSelfAmount"  >
            <el-input v-model="form.maxSelfAmount" placeholder="请输入最大自留额标准" />
          </el-form-item>
          <el-form-item label="状态:" prop="status" >
                <el-select clearable v-model="form.status" placeholder="请选择">
                    <el-option v-for="(item, index) in dict.type.cedeout_liability_status" :label="item.label"
                            :value="+item.value" :key="index + 'a'" />
                </el-select>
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
  //import { dicts } from '@/api/reinsurance/cedeoutLiability'
  import { listCedeoutLiability, getCedeoutLiability, delCedeoutLiability, addCedeoutLiability, updateCedeoutLiability,exportCedeoutLiability,getLiabilityCodeList } from "@/api/reinsurance/cedeoutLiability";

  export default {
    name: "CedeoutLiability",
    dicts:['cedeout_liability_status'],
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
        // 分保责任表格数据
        cedeoutLiabilityList: [],
        liabilityCodeList: [],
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
          addupRiskCode: null,
          addupRiskName: null,
          status: 0,
          isDel: null,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          // addupRiskCode: [
          //   { required: true, message: "累计风险编码不能为空", trigger: "blur" }
          // ],
          maxSelfAmount: [
            { required: true, message: "最大自留额标准不能为空", trigger: "blur" }
          ],
          addupRiskName: [
            { required: true, message: "累计风险名称不能为空", trigger: "blur" }
          ],
          status: [
            { required: true, message: "状态不能为空", trigger: "change" }
          ],
        }
      };
    },
    created() {
      this.getList();
      this.getLiabilityCodeList();
    },
    methods: {

      getLiabilityCodeList() {
        getLiabilityCodeList().then(response => {
          this.liabilityCodeList = response.data;
        });
      },

      /** 查询分保责任列表 */
      getList() {
        this.loading = true;
        listCedeoutLiability(this.queryParams).then(response => {
          this.cedeoutLiabilityList = response.rows;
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
          addupRiskCode: null,
          addupRiskName: null,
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
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id)
        this.single = selection.length!==1
        this.multiple = !selection.length
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset();
        this.open = true;
        this.title = "添加分保责任";
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset();
        const id = row.id || this.ids
        getCedeoutLiability(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改分保责任";
        });
      },
      /** 提交按钮 */
      submitForm() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.id != null) {
              updateCedeoutLiability(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addCedeoutLiability(this.form).then(response => {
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
        const addupRiskCode = row.addupRiskCode
        this.$modal.confirm('是否确认删除累计风险保额编码为"' + addupRiskCode + '"的数据项？').then(function() {
          return delCedeoutLiability(ids);
        }).then(() => {
          this.getList();
          this.$modal.msgSuccess("删除成功");
        }).catch(() => {});
      },
      /** 导出按钮操作 */
      handleExport() {
        this.download('/huida-reinsurance/reinsurance/cedeoutLiability/export', {
          ...this.queryParams
        }, `cedeoutLiability_${new Date().getTime()}.xlsx`)
      }
    }
  };
  </script>
