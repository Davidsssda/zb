<template>
  <div class="app-container">
    <el-form
      :model="queryParams"
      ref="queryForm"
      size="small"
      :inline="true"
      label-width="110px"
    >
      <el-form-item label="业务发生起期" prop="accountStartDate">
        <el-date-picker
          v-model="queryParams.accountStartDate"
          style="width: 220px"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="业务发生起期"
        >
        </el-date-picker>
      </el-form-item>
      <el-form-item label="业务发生止期" prop="accountEndDate">
        <el-date-picker
          v-model="queryParams.accountEndDate"
          style="width: 220px"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="业务发生止期"
        >
        </el-date-picker>
      </el-form-item>
      <el-form-item label="账单确认状态" prop="confirmStatus">
        <el-select
          v-model="queryParams.confirmStatus"
          placeholder="账单确认状态"
          clearable
          style="width: 220px"
        >
          <el-option
            :label="item.label"
            :value="Number(item.value)"
            v-for="item in dict.type.bill_confirm_status"
          ></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="结算日期" prop="settleDate">
        <el-date-picker
          v-model="queryParams.settleDate"
          style="width: 220px"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="结算日期"
        >
        </el-date-picker>
      </el-form-item>
      <el-form-item label="记账日期" prop="accVoucherDate">
        <el-date-picker
          v-model="queryParams.accVoucherDate"
          style="width: 220px"
          value-format="yyyy-MM-dd"
          type="date"
          placeholder="记账日期"
        >
        </el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button
          type="primary"
          icon="el-icon-search"
          size="mini"
          @click="handleQuery"
          >搜索</el-button
        >
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery"
          >重置</el-button
        >
      </el-form-item>
    </el-form>
    <div style="margin-bottom: 10px">
      <el-button type="primary" plain @click="multipleConfirm" size="small"
        >账单批量确认</el-button
      >
      <el-button
        type="success"
        plain
        @click="exportList"
        size="small"
        :disabled="ids.length === 0"
        >导出账单明细</el-button
      >
    </div>
    <el-table
      ref="tables"
      v-loading="loading"
      :data="list"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection"></el-table-column>
      <el-table-column
        label="再保公司"
        align="center"
        prop="companyName"
        min-width="300"
        show-overflow-tooltip
      >
        <template slot-scope="scope">
          {{ scope.row.companyCode }}-{{ scope.row.companyName }}
        </template>
      </el-table-column>
      <el-table-column
        label="业务发生起期"
        align="center"
        prop="accountStartDate"
        width="120"
      />
      <el-table-column
        label="业务发生止期"
        align="center"
        prop="accountEndDate"
        width="120"
      />
      <el-table-column
        label="再保原始合同名称"
        align="center"
        prop="contractName"
        min-width="200"
        show-overflow-tooltip
      />
      <el-table-column
        label="账单确认状态"
        align="center"
        prop="confirmStatus"
        width="120"
      >
        <template slot-scope="scope">
          <dict-tag
            :options="dict.type.bill_confirm_status"
            :value="scope.row.confirmStatus"
          />
        </template>
      </el-table-column>
      <el-table-column
        label="交易流水号"
        align="center"
        prop="settleTradeNo"
        show-overflow-tooltip
        min-width="180"
      />
      <el-table-column
        label="结算日期"
        align="center"
        prop="settleDate"
        width="120"
      />
      <el-table-column
        label="记账凭证号"
        align="center"
        prop="accVoucherNo"
        show-overflow-tooltip
        min-width="180"
      />
      <el-table-column
        label="记账日期"
        align="center"
        prop="accVoucherDate"
        width="120"
      />
      <el-table-column
        label="结算汇率"
        align="center"
        prop="exchangeRate"
        width="100"
      />
      <el-table-column
        label="货币代码"
        align="center"
        prop="currency"
        width="100"
      />
      <el-table-column label="操作" align="center" fixed="right" width="80">
        <template slot-scope="scope">
          <el-button type="text" @click="handleEdit(scope.row)">修改</el-button>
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
    <el-dialog title="账单批量确认" :visible.sync="open" width="450px">
      <el-form ref="confirmForm" :model="form" label-width="110px" v-if="form">
        <el-form-item
          label="业务发生起期"
          prop="accountStartDate"
          :rules="[
            { required: true, message: '请选择业务发生起期', trigger: 'blur' },
          ]"
        >
          <el-date-picker
            v-model="form.accountStartDate"
            style="width: 100%"
            value-format="yyyy-MM-dd"
            type="date"
            placeholder="请选择业务发生起期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item
          label="业务发生止期"
          prop="accountEndDate"
          :rules="[
            { required: true, message: '请选择业务发生止期', trigger: 'blur' },
          ]"
        >
          <el-date-picker
            v-model="form.accountEndDate"
            style="width: 100%"
            value-format="yyyy-MM-dd"
            type="date"
            placeholder="请选择业务发生止期"
          >
          </el-date-picker>
        </el-form-item>

        <el-form-item
          label="再保公司"
          prop="companyCode"
          :rules="[
            { required: true, message: '请选择再保公司', trigger: 'blur' },
          ]"
        >
          <el-select
            v-model="form.companyCode"
            placeholder="请选择再保公司"
            clearable
            filterable
            style="width: 100%"
            @change="companyCodeChange"
          >
            <el-option
              v-for="i in companyData"
              :label="i.companyName"
              :value="i.companyCode"
              :key="i.companyCode"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="confirm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
    <el-dialog title="修改账单" :visible.sync="editOpen" width="500px">
      <el-form
        ref="editForm"
        :model="editForm"
        label-width="120px"
        v-if="editForm"
      >
        <el-form-item
          label="交易流水号"
          prop="settleTradeNo"
          :rules="[
            {
              required: true,
              message: '请输入交易流水号',
              trigger: 'blur',
            },
          ]"
        >
          <el-input
            v-model="editForm.settleTradeNo"
            placeholder="交易流水号"
          ></el-input>
        </el-form-item>
        <el-form-item
          label="资金流水号"
          prop="fundTradeNo"
          :rules="[
            {
              required: true,
              message: '请输入资金流水号',
              trigger: 'blur',
            },
          ]"
        >
          <el-input
            v-model="editForm.fundTradeNo"
            placeholder="请输入资金流水号"
          ></el-input>
        </el-form-item>
        <el-form-item
          label="结算日期"
          prop="settleDate"
          :rules="[
            { required: true, message: '请选择结算日期', trigger: 'blur' },
          ]"
        >
          <el-date-picker
            v-model="editForm.settleDate"
            style="width: 100%"
            value-format="yyyy-MM-dd"
            type="date"
            placeholder="请选择结算日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item
          label="记账凭证号"
          prop="accVoucherNo"
          :rules="[
            {
              required: true,
              message: '请输入记账凭证号',
              trigger: 'blur',
            },
          ]"
        >
          <el-input
            v-model="editForm.accVoucherNo"
            placeholder="请输入记账凭证号"
          ></el-input>
        </el-form-item>
        <el-form-item
          label="记账日期"
          prop="accVoucherDate"
          :rules="[
            { required: true, message: '请选择记账日期', trigger: 'blur' },
          ]"
        >
          <el-date-picker
            v-model="editForm.accVoucherDate"
            style="width: 100%"
            value-format="yyyy-MM-dd"
            type="date"
            placeholder="请选择记账日期"
          >
          </el-date-picker>
        </el-form-item>
        <el-form-item
          label="账单确认状态"
          prop="confirmStatus"
          :rules="[
            { required: true, message: '请选择账单确认状态', trigger: 'blur' },
          ]"
        >
          <el-select
            v-model="editForm.confirmStatus"
            placeholder="请选择账单确认状态"
            clearable
            style="width: 100%"
          >
            <el-option
              :label="item.label"
              :value="Number(item.value)"
              v-for="item in dict.type.bill_confirm_status"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="editConfirm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  billList,
  billAdd,
  billEdit,
  billExport,
} from "@/api/reinsurance/confirm";
import { getToken } from "@/utils/auth";
import { companyList } from "@/api/reinsurance/company";
import { Loading } from "element-ui";

export default {
  name: "Confirm",
  dicts: ["bill_confirm_status"],
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 总条数
      total: 0,
      // 表格数据
      list: [],
      form: null,
      editForm: null,
      open: false,
      editOpen: false,
      companyData: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        accountStartDate: undefined,
        accountEndDate: undefined,
        confirmStatus: undefined,
        settleDate: undefined,
        accVoucherDate: undefined,
      },
    };
  },
  created() {
    this.getList();
    companyList({ pageNum: 1, pageSize: 99999 }).then((response) => {
      this.companyData = response.rows;
    });
  },
  methods: {
    /** 查询登录日志列表 */
    getList() {
      this.loading = true;
      billList(this.queryParams)
        .then((response) => {
          this.list = response.rows;
          this.total = response.total;
          this.loading = false;
        })
        .catch(() => {
          this.loading = false;
        });
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.queryParams = {
        pageNum: 1,
        pageSize: 10,
        accountStartDate: undefined,
        accountEndDate: undefined,
        confirmStatus: undefined,
        settleDate: undefined,
        accVoucherDate: undefined,
      };
      this.resetForm("queryForm");
      this.handleQuery();
    },
    multipleConfirm() {
      this.form = {
        accountStartDate: "",
        accountEndDate: "",
        companyCode: "",
        companyName: "",
      };
      this.open = true;
    },
    companyCodeChange(val) {
      this.form.companyName = this.companyData.find(
        (i) => i.companyCode == val
      ).companyName;
    },
    handleEdit(row) {
      this.editForm = JSON.parse(JSON.stringify(row));
      this.editOpen = true;
    },
    cancel() {
      this.open = false;
      this.form = null;
      this.editOpen = false;
      this.editForm = null;
    },
    confirm() {
      this.$refs.confirmForm.validate((valid) => {
        if (valid) {
          billAdd(this.form).then((response) => {
            this.$message.success("确认成功！");
            this.cancel();
            this.handleQuery();
          });
        }
      });
    },
    editConfirm() {
      this.$refs.editForm.validate((valid) => {
        if (valid) {
          billEdit(this.editForm).then((response) => {
            this.$message.success("修改成功！");
            this.cancel();
            this.handleQuery();
          });
        }
      });
    },
    exportList() {
      let downloadLoadingInstance = Loading.service({
        text: "正在下载数据，请稍候",
        spinner: "el-icon-loading",
        background: "rgba(0, 0, 0, 0.7)",
      });
      billExport(this.ids)
        .then((res) => {
          downloadLoadingInstance.close();
          let blob = new Blob([res], { type: res.type });
          let link = document.createElement("a");
          link.download = "账单明细_" + new Date().getTime() + ".xlsx";
          link.href = window.URL.createObjectURL(blob);
          link.click();
          window.URL.revokeObjectURL(link.href);
        })
        .catch((err) => {
          downloadLoadingInstance.close();
        });
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map((item) => item.id);
    },
  },
};
</script>
<style>
/* 去掉右侧上下箭头  */
.mo-input--number input::-webkit-outer-spin-button {
  -webkit-appearance: none;
}
.mo-input--number input::-webkit-inner-spin-button {
  -webkit-appearance: none;
}
.mo-input--number input[type="number"] {
  -moz-appearance: textfield;
}
</style>
