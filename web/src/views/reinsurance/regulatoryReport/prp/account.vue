<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      size="small"
      :inline="true"
      label-width="120px"
    >
      <el-form-item label="再保公司" prop="ReinsurerCode">
        <el-select
          v-model="queryParams.ReinsurerCode"
          placeholder="再保险公司"
          clearable
          filterable
          style="width: 240px"
        >
          <el-option
            v-for="i in companyData"
            :label="i.companyName"
            :value="i.companyCode"
            :key="i.companyCode"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="再保险合同号码" prop="ReInsuranceContNo">
        <el-input v-model="queryParams.ReInsuranceContNo"
         placeholder="请输入账单编号"
         clearable
         style="width: 240px;" />
      </el-form-item>

      <el-form-item label="账单编号" prop="AccountID">
        <el-input v-model="queryParams.AccountID"
         placeholder="请输入账单编号"
         clearable
         style="width: 240px;" />
      </el-form-item>
      <el-form-item label="结算状态" prop="PairingStatus">
        <el-select
          v-model="queryParams.PairingStatus"
          placeholder="请选择结算状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.prp_pairing_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="推送状态" prop="PushStatus">
        <el-select
          v-model="queryParams.PushStatus"
          placeholder="推送状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.regulator_report_push_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="推送日期" prop="PushDate">
        <el-date-picker
          v-model="queryParams.PushDate"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="推送日期"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="账单起期" prop="AccountingPeriodfrom">
        <el-date-picker
          v-model="queryParams.AccountingPeriodfrom"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="账单起期"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="账单止期" prop="AccountingPeriodto">
        <el-date-picker
          v-model="queryParams.AccountingPeriodto"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="账单止期"
        ></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="small"
          @click="handleQuery">搜索</el-button>
        <el-button
        icon="el-icon-refresh"
        size="small"
        @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <div style="margin-bottom: 10px">
      <el-button
        type="success"
        plain
        icon="el-icon-upload2"
        size="small"
        @click="handleImport">导入LRAccount表</el-button>
      <el-button
        type="warning"
        plain
        icon="el-icon-download"
        size="small"
        @click="handleExport">导出LRAccount表</el-button>
      <el-dropdown size="mini" @command="(command) => handleExportDetail(command)" style="margin-left: 10px; margin-right: 10px;">
        <el-button class="el-dropdown-link" type="warning" plain icon="el-icon-download" size="small" >导出明细表</el-button>
        <el-dropdown-menu slot="dropdown">
          <el-dropdown-item command="3" icon="el-icon-download">LRCont信息</el-dropdown-item>
          <el-dropdown-item command="4" icon="el-icon-download">LREdor信息</el-dropdown-item>
          <el-dropdown-item command="5" icon="el-icon-download">LRClaim信息</el-dropdown-item>
          <el-dropdown-item command="6" icon="el-icon-download">LRBenefit信息</el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
      <el-button
        type="primary"
        plain
        size="small"
        @click="handlePush"
        >推送</el-button>
    </div>
    <el-table
      v-loading="loading"
      :data="reportList"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" align="center" fixed="left" />
      <el-table-column label="序号" type="index" width="80" align="center">
        <template slot-scope="scope">
          <span>{{
            queryParams.pageSize * (queryParams.pageNum - 1) + scope.$index + 1
          }}</span>
        </template>
      </el-table-column>
      <el-table-column
        label="交易编码"
        align="center"
        prop="TransactionNo"
        width="260px"
        show-overflow-tooltip
      />
      <el-table-column
        label="保险机构代码"
        align="center"
        prop="CompanyCode"
        width="100px"
      />
      <el-table-column
        label="账单编号"
        align="center"
        prop="AccountID"
        width="150px"
        show-overflow-tooltip
      />
      <el-table-column
        label="账单起期"
        align="center"
        prop="AccountingPeriodfrom"
        width="110px"
        show-overflow-tooltip
      />
      <el-table-column
        label="账单止期"
        align="center"
        prop="AccountingPeriodto"
        width="110px"
        show-overflow-tooltip
      />
      <el-table-column
        label="再保险公司代码"
        align="center"
        prop="ReinsurerCode"
        width="120px"
      />
      <el-table-column
        label="再保险公司名称"
        align="center"
        prop="ReinsurerName"
        width="200px"
        show-overflow-tooltip
      />
      <el-table-column
        label="再保险合同号码"
        align="center"
        prop="ReInsuranceContNo"
        width="120px"
        show-overflow-tooltip
      />
      <el-table-column
        label="再保险合同名称"
        align="center"
        prop="ReInsuranceContName"
        width="200px"
        show-overflow-tooltip
      />
      <el-table-column
        label="分保费"
        align="center"
        prop="ReinsurancePremium"
        width="120px"
      />
      <el-table-column
        label="分保佣金率"
        align="center"
        prop="ReinsuranceCommssionRate"
        width="120px"
      />
      <el-table-column
        label="分保佣金"
        align="center"
        prop="ReinsuranceCommssion"
        width="120px"
      />
      <el-table-column
        label="退回分保费"
        align="center"
        prop="ReturnReinsurancePremium"
        width="120px"
      />
      <el-table-column
        label="退回分保佣金"
        align="center"
        prop="ReturnReinsuranceCommssion"
        width="120px"
      />
      <el-table-column
        label="摊回退保金"
        align="center"
        prop="ReturnSurrenderPay"
        width="120px"
      />
      <el-table-column
        label="摊回理赔款"
        align="center"
        prop="ReturnClaimPay"
        width="120px"
      />
      <el-table-column
        label="摊回满期金"
        align="center"
        prop="ReturnMaturity"
        width="120px"
      />
      <el-table-column
        label="摊回年金"
        align="center"
        prop="ReturnAnnuity"
        width="120px"
      />
      <el-table-column
        label="摊回生存金"
        align="center"
        prop="ReturnLivBene"
        width="120px"
      />
      <el-table-column
        label="账单状态"
        align="center"
        prop="AccountStatus"
        width="80px"
      >
        <template slot-scope="scope">
          <dict-tag
            :options="dict.type.prp_account_status"
            :value="scope.row.AccountStatus"
          />
        </template>
      </el-table-column>
      <el-table-column
        label="结算状态"
        align="center"
        prop="PairingStatus"
        width="80px"
      >
        <template slot-scope="scope">
          <dict-tag
            :options="dict.type.prp_pairing_status"
            :value="scope.row.PairingStatus"
          />
        </template>
      </el-table-column>
      <el-table-column
        label="结算日期"
        align="center"
        prop="PairingDate"
        width="110px"
      />
      <el-table-column
        label="货币代码"
        align="center"
        prop="Currency"
        width="80px"
      />
      <el-table-column
        label="结算汇率"
        align="center"
        prop="CurrentRate"
        width="80px"
      />
      <el-table-column
        label="所属年份"
        align="center"
        prop="ReportYear"
        width="80px"
      />
      <el-table-column
        label="所属月份"
        align="center"
        prop="ReportMonth"
        width="80px"
      />
      <el-table-column
        label="首续期明细"
        align="center"
        prop="ContImportStatus"
        width="100px"
      >
        <template slot-scope="scope">
          <el-popover placement="top-start" trigger="hover"
              :content="scope.row.ContImportRemark">
              <dict-tag slot="reference"
                :options="dict.type.bill_data_import_status"
                :value="scope.row.ContImportStatus"
              />
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column
        label="保全明细"
        align="center"
        prop="EdorImportStatus"
        width="100px"
      >
        <template slot-scope="scope">
          <el-popover placement="top-start" trigger="hover"
              :content="scope.row.EdorImportRemark">
              <dict-tag slot="reference"
                :options="dict.type.bill_data_import_status"
                :value="scope.row.EdorImportStatus"
              />
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column
        label="理赔明细"
        align="center"
        prop="ClaimImportStatus"
        width="100px"
      >
        <template slot-scope="scope">
          <el-popover placement="top-start" trigger="hover"
              :content="scope.row.ClaimImportRemark">
              <dict-tag slot="reference"
                :options="dict.type.bill_data_import_status"
                :value="scope.row.ClaimImportStatus"
              />
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column
        label="生存金明细"
        align="center"
        prop="BenefitImportStatus"
        width="100px"
      >
        <template slot-scope="scope">
          <el-popover placement="top-start" trigger="hover"
              :content="scope.row.BenefitImportRemark">
              <dict-tag slot="reference"
                :options="dict.type.bill_data_import_status"
                :value="scope.row.BenefitImportStatus"
              />
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column
        label="数据来源"
        align="center"
        prop="DataSource"
        width="80px"
      >
        <template slot-scope="scope">
          <dict-tag
            :options="dict.type.regulator_report_data_source"
            :value="scope.row.DataSource"
          />
        </template>
      </el-table-column>
      <el-table-column
        label="推送状态"
        align="center"
        prop="PushStatus"
        width="80px"
      >
        <template slot-scope="scope">
          <dict-tag
            :options="dict.type.regulator_report_push_status"
            :value="scope.row.PushStatus"
          />
        </template>
      </el-table-column>
      <el-table-column
        label="推送日期"
        align="center"
        prop="PushDate"
        width="110px"
      />
      <el-table-column
        label="推送人"
        align="center"
        prop="PushBy"
        width="80px"
      />
      <el-table-column
        label="操作"
        align="center"
        class-name="small-padding fixed-width"
        fixed="right"
        width="160"
      >
        <template slot-scope="scope">
          <el-dropdown size="mini" @command="(command) => handleImportDetail(command, scope.row.Id)">
            <span class="el-dropdown-link">
              <i class="el-icon-d-arrow-right el-icon--right"></i> 导入明细
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="3" icon="el-icon-upload2"> LRCont信息</el-dropdown-item>
              <el-dropdown-item command="4" icon="el-icon-upload2"> LREdor信息</el-dropdown-item>
              <el-dropdown-item command="5" icon="el-icon-upload2"> LRClaim信息</el-dropdown-item>
              <el-dropdown-item command="6" icon="el-icon-upload2"> LRBenefit信息</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
          <el-popconfirm title="确认删除该条数据？" @confirm="handleDelete(scope.row)" style="margin-left:15px;">
            <el-button :disabled="scope.row.PushStatus == 1" type="text" style="color: #f56c6c" size="small" icon="el-icon-delete" slot="reference">删除</el-button>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <pagination
      v-show="total > 0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />
    <ImportExcel
      :config="importConfig"
      @close="importConfig.visible = false"
      @uploadEnd="uploadEnd"
    />
  </div>
</template>

<script>
import {
  listPrpAccount,
  deletePrpData,
  pushPrpData,
} from "@/api/reinsurance/regulatoryReport.js";
import { companyList } from "@/api/reinsurance/company";
import ImportExcel from "@/components/ImportExcel";

export default {
  name: "prpAccount",
  dicts: [
    "regulator_report_push_status",
    "regulator_report_data_source",
    "prp_account_status",
    "prp_pairing_status",
    "bill_data_import_status",
  ],
  components: { ImportExcel },
  data() {
    return {
      // 遮罩层
      loading: true,
      // 总条数
      total: 0,
      // 字典表格数据
      reportList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        ReinsurerCode: undefined,
        ReInsuranceContNo: undefined,
        AccountID: undefined,
        PairingStatus: undefined,
        PushStatus: undefined,
        PushDate: undefined,
        AccountingPeriodfrom: undefined,
        AccountingPeriodto: undefined,
        ReportYear: undefined,
      },
      companyData: [],
      ids: [],
      importVisible: true,
      importConfig: {
        accept: ".xls, .xlsx",
        tips: "仅允许导入xls 、xlsx格式文件。",
        title: "",
        visible: false,
        importUrl: "",
      },
    };
  },
  created() {
    this.queryParams.reportYear = this.$route.query.reportYear;
    this.handleQuery();
    companyList({ pageNum: 1, pageSize: 99999 }).then((response) => {
      this.companyData = response.rows;
    });
  },
  activated() {
    if (this.$route.query.reportYear !== this.queryParams.reportYear) {
      this.queryParams.reportYear = this.$route.query.reportYear;
      this.handleQuery();
    }
  },
  methods: {
    handlePush() {
      if (this.ids.length === 0) {
        this.$message({
          message: "请选择要推送的数据",
          type: "error",
        });
        return;
      }
      let arr = [];
      for (let item of this.ids) {
        if (item.PushStatus === 1 || item.ContImportStatus === 0 || item.EdorImportStatus === 0 || item.ClaimImportStatus === 0 || item.BenefitImportStatus === 0) {
          this.$message({
            message: "存在已推送或未导入明细数据的账单，请重新选择！",
            type: "error",
          });
          return;
        } else {
          arr.push(item.Id);
        }
      }
      pushPrpData(2, arr.join(",")).then((res) => {
        this.$message({
          message: "推送成功",
          type: "success",
        });
        this.getList();
      });
    },
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item);
    },
    uploadEnd(res) {
      this.handleQuery();
      this.importConfig.visible = false;
    },
    handleExportDetail(reportCode) {
      if (this.ids.length === 0) {
        this.$message({
          message: "请选择要导出的数据",
          type: "error",
        });
        return;
      }
      let arr = [];
      for (let item of this.ids) {
        arr.push(item.Id);
      }
      let reportName = null;
      if(reportCode == 3){
        reportName = "LRCont";
      }else if(reportCode == 4){
        reportName = "LREdor";
      }else if(reportCode == 5){
        reportName = "LRClaim";
      }else if(reportCode == 6){
        reportName = "LRBenefit";
      }
      let fileName = "保单登记" + reportName + "表_" + new Date().getTime() + ".xlsx";
      this.download(
        "huida-reinsurance/regulatory/report/export/prp/details/" + reportCode + "/" + arr.join(","),
        {},
        fileName
      );
    },
    handleImport() {
      this.importConfig.title = "导入保单登记LRAccount信息";
      this.importConfig.importUrl = "/huida-reinsurance/regulatory/report/import/prp/2";
      this.importConfig.visible = true;
    },
    handleImportDetail(reportCode, id) {
      let reportName = null;
      if(reportCode == 3){
        reportName = "LRCont";
      }else if(reportCode == 4){
        reportName = "LREdor";
      }else if(reportCode == 5){
        reportName = "LRClaim";
      }else if(reportCode == 6){
        reportName = "LRBenefit";
      }
      this.importConfig.title = "导入" + reportName + "信息明细";
      this.importConfig.importUrl = "/huida-reinsurance/regulatory/report/import/prp/details/" + reportCode + "/" + id;
      this.importConfig.visible = true;
    },
    handleDelete(data) {
      deletePrpData(2, data.Id).then((response) => {
        this.$message({
          message: "删除成功",
          type: "success",
        });
        this.getList();
      });
    },
    /** 查询字典类型列表 */
    getList() {
      this.loading = true;
      listPrpAccount(this.queryParams).then((response) => {
        this.reportList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    handleExport() {
      this.download(
        "huida-reinsurance/regulatory/report/export/prp/2",
        {
          ...this.queryParams,
        },
        `保单登记LRAccount表_${new Date().getTime()}.xlsx`
      );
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
  },
};
</script>
