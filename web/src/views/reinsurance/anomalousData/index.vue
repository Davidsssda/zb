<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">

      <el-form-item label="日期" prop="calcDate">
        <el-date-picker v-model="queryParams.calcDate" type="daterange" range-separator="至" start-placeholder="开始日期"
          end-placeholder="结束日期" value-format="yyyy-MM-dd">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="被保人号" prop="insuredNo">
        <el-input v-model="queryParams.insuredNo" placeholder="请输入被保人号" />
      </el-form-item>
      <el-form-item label="批次号" prop="batchNo">
        <el-input v-model="queryParams.batchNo" placeholder="请输入批次号" />
      </el-form-item>
      <el-form-item>

        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['reinsurance:cedeoutLiability:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="anomalousCalcList">
      <el-table-column label="序号" align="center" prop="id" min-width="100" />
      <el-table-column label="批次号" align="center" prop="batchNo" min-width="150" />
      <el-table-column label="被保人号" align="center" prop="insuredNo" min-width="120" />
      <el-table-column label="合同号" align="center" prop="contNo" min-width="180" />
      <el-table-column label="保单险种号" align="center" prop="polNo" min-width="150" />
      <el-table-column label="险种编码" align="center" prop="riskCode" min-width="80" />
      <el-table-column label="责任编码" align="center" prop="liabilityCode" min-width="80" />
      <el-table-column label="再保方案编码" align="center" prop="programmeCode" min-width="100" />
      <el-table-column label="累计风险保额" align="center" prop="addupRiskCode" min-width="100" />
      <el-table-column label="费率表编号" align="center" prop="rateCode" min-width="100" />
      <el-table-column label="提数时间" align="center" prop="getDate" min-width="160" />
      <el-table-column label="计算时间" align="center" prop="createTime" min-width="160" />
      <el-table-column label="异常提示" align="center" prop="calcFailCode" min-width="200">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.calc_fail_msg" :value="scope.row.calcFailCode" />
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

  </div>
</template>

<script>
import { anomalousDataCalcList } from "@/api/reinsurance/cedeoutPolicyDws.js";

export default {
  name: "AnomalousData",
  dicts: ['progress_status', 'calc_type', 'calc_fail_msg'],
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
      anomalousCalcList: [],
      liabilityCodeList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        calcStartTime: null,
        calcEndTime: null,
        insuredNo: null,
        batchNo: null,
      },
    };
  },
  created() {
    //this.getList();
  },
  methods: {
    onDictReady() {
      this.init()
    },
    init() {
      this.queryParams.batchNo = this.$route.query.batchNo
      console.log(this.queryParams.batchNo)
      anomalousDataCalcList(this.queryParams).then(response => {
        this.anomalousCalcList = this.formatData(response.rows);
        this.total = response.total;
        this.loading = false;
      });
    },
    getList() {
      this.loading = true;
      if (this.queryParams.calcDate && this.queryParams.calcDate.length === 2) {
        this.queryParams.calcStartTime = this.queryParams.calcDate[0]
        this.queryParams.calcEndTime = this.queryParams.calcDate[1]
      }else{
        this.queryParams.calcStartTime = null;
        this.queryParams.calcEndTime = null;
      }
      anomalousDataCalcList(this.queryParams).then(response => {
        this.anomalousCalcList = this.formatData(response.rows);
        this.total = response.total;
        this.loading = false;
      });
    },
    formatData(data) {
      data.forEach(item => {
        item.getDate = item.getDate + ' ' + item.getTime
      })
      return data
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.queryForm = {
        calcStartTime: null,
        calcEndTime: null,
        insuredNo: null,
        batchNo: null,
        pageNum: 1,
        pageSize: 10,
      };
      this.resetForm("queryForm");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.reset();
      this.handleQuery();
    },

    /** 导出按钮操作 */
    handleExport() {
      this.download('/huida-reinsurance/reinsurance/data/anomalousDataCalcExport', {
        ...this.queryParams
      }, `anomalousDataCalcExport_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
