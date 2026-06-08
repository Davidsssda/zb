<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">

      <el-form-item label="再保公司名称" prop="companyCode">

        <el-select v-model="queryParams.companyCode" placeholder="请输入再保公司名称" clearable filterable>
          <el-option v-for="item in companyCodeList" :key="item.companyCode"
            :label="item.companyCode + ' ' + item.companyName" :value="item.companyCode" />
        </el-select>
      </el-form-item>

      <el-form-item label="状态:" prop="status">
        <el-select clearable v-model="queryParams.status" placeholder="请选择状态">
          <el-option v-for="(item, index) in dict.type.cedeout_company_status" :label="item.label" :value="+item.value"
            :key="index + 'a'" />
        </el-select>
      </el-form-item>


      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">查询</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"> 导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="typeList" >
      <!-- <el-table-column label="序号" align="center" prop="id" :show-overflow-tooltip="true" /> -->
      <el-table-column label="再保公司编码" align="center" prop="companyCode" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="再保公司简称" align="center" prop="companyAbbr" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="再保公司全称" align="center" prop="companyName" :show-overflow-tooltip="true" width="220" />
      <el-table-column label="中保信编码" align="center" prop="cbiCode" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="财务编码" align="center" prop="financeCode" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="信用评级" align="center" prop="ratingValue" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="评级机构" align="center" prop="ratingOrg" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.cedeout_company_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="评级时间" align="center" prop="ratingDate" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="是否境外" align="center" prop="overseas" :show-overflow-tooltip="true" width="100">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.is_overseas" :value="scope.row.overseas" />
        </template>
      </el-table-column>
      <el-table-column label="起始时间" align="center" prop="startDate" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="终止时间" align="center" prop="endDate" :show-overflow-tooltip="true" width="100" />
      <el-table-column label="操作" align="center" class-name="small-padding" fixed="right" width="220">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleBankInfoUnion(scope.row)">银行信息关联表</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改参数配置对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="800px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="150px">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="再保公司编码:" prop="companyCode">
              <el-input v-model="form.companyCode" placeholder="请输入再保公司编码" :disabled="form.id"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保公司简称:" prop="companyAbbr">
              <el-input v-model="form.companyAbbr" placeholder="请输入再保公司简称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保公司全称:" prop="companyName">
              <el-input v-model="form.companyName" placeholder="请输入再保公司全称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="中保信编码:" prop="cbiCode">
              <el-input v-model="form.cbiCode" placeholder="请输入中保信编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="财务编码:" prop="financeCode">
              <el-input v-model="form.financeCode" placeholder="请输入财务编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="信用评级:" prop="ratingValue">
              <el-input v-model="form.ratingValue" placeholder="请输入信用评级" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评级机构:" prop="ratingOrg">
              <el-input v-model="form.ratingOrg" placeholder="请输入评级机构" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评级时间:" prop="ratingDate">
              <el-date-picker v-model="form.ratingDate" type="date" format="yyyy-MM-dd" placeholder="请输入评级时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否境外:" prop="overseas">
              <el-select v-model="form.overseas" placeholder="请选择" style="width: 225px;">
                <el-option v-for="(item, index) in dict.type.is_overseas" :label="item.label" :value="+item.value"
                  :key="index + 'a'" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="起始时间:" prop="startDate">
              <el-date-picker v-model="form.startDate" type="date" format="yyyy-MM-dd" placeholder="请输入起始时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="终止时间:" prop="endDate">
              <el-date-picker v-model="form.endDate" type="date" format="yyyy-MM-dd" placeholder="请输入终止时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>


    <!-- <el-dialog :title="bankTitle" :visible.sync="dataOpen" width="1200px" >
      <el-table v-loading="loading" :data="dataInfo" @selection-change="handleSelectionChange">
        <el-table-column label="交易方名称" align="center" prop="tradeName" width="100" >
        </el-table-column>
        <el-table-column label="账户编码" align="center" prop="accountCode" width="100" />
        <el-table-column label="交易方区域编码" align="center" prop="tradeRegionCode" width="120" />
        <el-table-column label="交易方银行编码" align="center" prop="tradeBankCode" width="120" />
        <el-table-column label="交易方开户银行名称" align="center" prop="tradeBankName" width="150" />
        <el-table-column label="联行号编码" align="center" prop="interbankCode" width="100" />
        <el-table-column label="操作人" align="center" prop="updateBy" width="100" />
        <el-table-column label="创建时间" align="center" prop="createTime" width="100" />
        <el-table-column label="修改时间" align="center" prop="updateTime" width="100" />
        <el-table-column label="操作" align="center" class-name="small-padding" fixed="right" width="100">
          <template slot-scope="scope">
            <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdateBankInfo(scope.row)">修改</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog> -->

    <el-dialog :title="bankTitle" :visible.sync="dataOpen" width="1200px">
      <el-form ref="bankForm" :model="bankForm">
        <el-form-item>
          <el-table v-loading="loading" :data="dataInfo.list" @selection-change="handleSelectionChange">
            <el-table-column label="交易方名称" align="center" prop="tradeName" width="200">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.tradeName">
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="账户编码" align="center" prop="accountCode" width="200">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.accountCode">
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="交易方区域编码" align="center" prop="tradeRegionCode" width="200">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.tradeRegionCode">
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="交易方银行编码" align="center" prop="tradeBankCode" width="200">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.tradeBankCode">
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="交易方开户银行名称" align="center" prop="tradeBankName" width="200">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.tradeBankName">
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="联行号编码" align="center" prop="interbankCode" width="250">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.interbankCode">
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="操作人" align="center" prop="updateBy" width="100">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.updateBy" disabled>
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" align="center" prop="createTime" width="200">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.createTime" disabled>
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="修改时间" align="center" prop="updateTime" width="200">
              <template slot-scope="scope">
                <el-input type="input" autosize resize="none" v-model="scope.row.updateTime" disabled>
                </el-input>
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" class-name="small-padding" fixed="right" width="100">
              <template slot-scope="scope">

                <el-button type="text" size="mini" @click="handleUpdateBankInfo(scope.row)"
                  v-if="scope.row.id">修改</el-button>
                <el-button type="text" size="mini" @click="handleUpdateBankInfo(scope.row)" v-else>保存</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
    </el-dialog>


  </div>
</template>

<script>
import { companyList, companyDetail, delCompany, addCompany, editCompany, getCompanyCodeList, bankList, getBankInfo, getBankInfoByCompanyCode, addBank, editBank, bankListByCompanyCode } from "../../../api/reinsurance/company";

export default {
  name: "Company",
  dicts: ['is_overseas', 'cedeout_company_status'],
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
      // 字典表格数据
      typeList: [],
      companyCodeList: [],
      // 弹出层标题
      title: "",
      bankTitle: "",
      // 是否显示弹出层
      open: false,
      // dataInfo: [{
      //   id: null,
      //   tradeName: null,
      //   accountCode: null,
      //   tradeRegionCode: null,
      //   tradeBankCode: null,
      //   tradeBankName: null,
      //   interbankCode: null,
      //   updateBy: null,
      //   createTime: null,
      //   updateTime: null,
      // }],
      dataInfo: {
        companyCode: null,
        list: [{
          id: null,
          tradeName: null,
          accountCode: null,
          tradeRegionCode: null,
          tradeBankCode: null,
          tradeBankName: null,
          interbankCode: null,
          updateBy: null,
          createTime: null,
          updateTime: null,
        }]
      },
      dataOpen: false,
      //bankOpen: false,
      // 日期范围
      dateRange: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        companyCode: null,
        status: 0,
      },
      // 表单参数
      form: {},
      bankForm: {},
      // 表单校验
      rules: {
        companyCode: [
          { required: true, message: "再保公司编码不能为空", trigger: "blur" }
        ],
        companyAbbr: [
          { required: true, message: "再保公司简称不能为空", trigger: "blur" }
        ],
        companyName: [
          { required: true, message: "再保公司全称不能为空", trigger: "change" }
        ],
      }
    };
  },
  created() {
    this.getList();
    this.getCompanyCodeList();
  },
  methods: {

    getCompanyCodeList() {
      getCompanyCodeList().then(response => {
        this.companyCodeList = response.data;
      }
      );
    },

    /** 查询字典类型列表 */
    getList() {
      this.loading = true;
      companyList(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
        this.typeList = response.rows;
        this.total = response.total;
        this.loading = false;
      }
      );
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
        companyCode: null,
        companyAbbr: null,
        companyName: null,
        cbiCode: null,
        financeCode: null,
        ratingValue: null,
        ratingOrg: null,
        ratingDate: null,
        overseas: null,
        startDate: null,
        endDate: null,
        status: 0,
      };
      this.resetForm("form");
    },

    // 表单重置
    resetBank() {
      this.bankForm = {
        id: null,
        companyCode: null,
        tradeName: null,
        accountCode: null,
        tradeRegionCode: null,
        tradeBankCode: null,
        tradeBankName: null,
        interbankCode: null,
        updateBy: null,
        createTime: null,
        updateTime: null,
      };
      this.resetForm("bankForm");
    },

    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.dateRange = [];
      this.resetForm("queryForm");
      this.handleQuery();
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加再保公司";
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length != 1
      this.multiple = !selection.length
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      companyDetail(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改再保公司信息";
      });
    },
    /** 提交按钮 */
    submitForm: function () {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != undefined) {
            editCompany(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addCompany(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },

    /** 详情 */
    handleBankInfoUnion(row) {
      this.resetBank();
      this.loading = true;
      const companyCode = row.companyCode
      bankListByCompanyCode(companyCode).then(response => {
        this.dataInfo.companyCode = companyCode;

        this.dataInfo.list = response.data.length > 0 ? response.data : [{
          id: null,
          tradeName: null,
          accountCode: null,
          tradeRegionCode: null,
          tradeBankCode: null,
          tradeBankName: null,
          interbankCode: null,
          updateBy: null,
          createTime: null,
          updateTime: null,
        }]

        this.loading = false;
        this.bankTitle = "查看银行详情";
        this.dataOpen = true;
      }
      );
    },
    /** 取消银行信息 */
    handleReturnBank() {
      this.dataOpen = false;
    },

    handleUpdateBankInfo(data) {
      data.companyCode = this.dataInfo.companyCode;
      if (data.id) {
        this.$modal.confirm('是否确认修改交易方名称为"' + data.tradeName + '"的数据项？').then(function () {
          return editBank(data).then((res) => {
            this.$message({
              message: "修改成功",
              type: "success",
            });
            this.bankList(data);
          });
        }).then(() => {
          this.bankList(data);
          this.$modal.msgSuccess("修改成功");
        }).catch(() => { });
      } else {
        addBank(data).then(res => {
          this.$message({
            message: "新增成功",
            type: "success",
          });
          this.bankList(data);
        });
      }
    },
    bankList(data) {
      bankList(data).then(response => {
        this.dataInfo.companyCode = data.companyCode;
        this.$set(this.dataInfo, 'list', response.rows.length > 0 ? response.rows : [{
          id: null,
          tradeName: null,
          accountCode: null,
          tradeRegionCode: null,
          tradeBankCode: null,
          tradeBankName: null,
          interbankCode: null,
          updateBy: null,
          createTime: null,
          updateTime: null,
        }])
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      const companyCode = row.companyCode
      this.$modal.confirm('是否确认删除再保公司编码为"' + row.companyCode + '"的数据项？').then(function () {
        return delCompany(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => { });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('huida-reinsurance/reinsurance/company/export', {
        ...this.queryParams
      }, `company_${new Date().getTime()}.xlsx`)
    },
  }
};
</script>
