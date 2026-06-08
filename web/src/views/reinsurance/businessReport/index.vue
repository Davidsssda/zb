<template>
  <div class="app-container">
    <el-card header="报表生成">
      <el-form :model="reportParams" ref="reportForm" size="small" :inline="true" v-show="showSearch" label-width="75px">
        <el-form-item label="报表类型" prop="reportType">
          <el-select v-model="reportParams.reportType" placeholder="请选择报表类型" filterable clearable>
            <el-option v-for="item in dict.type.report_type"
              :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="账单日期" prop="billingDate">
          <el-date-picker v-model="reportParams.billingDate" type="daterange" range-separator="至"
            start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" size="mini" @click="getList">查询</el-button>
          <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row :gutter="10" class="mb8">
        <el-col :span="1.5">
          <el-button type="primary" icon="el-icon-search" size="mini" @click="reportStatistics"
            v-has-permi="['reinsurance:businessReport:reportStatistics']" :loading="reportStatisticsLoading">报表统计</el-button>
        </el-col>
        <el-col :span="1.5">
          <el-button type="warning" plain icon="el-icon-download" size="mini"
            v-has-permi="['reinsurance:businessReport:export']" @click="exportReport">导出</el-button>
        </el-col>
        <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
      </el-row>

      <el-table v-loading="reportStatisticsQueryLoading" :data="tableList.data">
        <el-table-column align="center" label="序号" width="60">
          <template slot-scope="scope">
            {{ (reportParams.pageNum - 1) * reportParams.pageSize + scope.$index + 1 }}
          </template>
        </el-table-column>
        <el-table-column label="报表类型" align="center" prop="reportType" width="150">
          <template slot-scope="{row}">
            <dict-tag :options="dict.type.report_type" :value="row.reportType"/>
          </template>
        </el-table-column>
        <el-table-column label="报表名称" align="center" prop="reportName" min-width="260" show-overflow-tooltip />
        <el-table-column label="账单业务时间" align="center" prop="startDate" width="220">
          <template slot-scope="{row}">
            {{`${row.startDate} ~ ${row.endDate}`}}
          </template>
        </el-table-column>
        <el-table-column label="状态" align="center" prop="status" width="100">
          <template slot-scope="{row}">
            <dict-tag :options="dict.type.business_report_status" :value="row.status"/>
          </template>
        </el-table-column>
        <el-table-column label="操作人" align="center" prop="status" width="150">
          <template slot-scope="{row}">
            <dict-tag :options="dict.type.sys_user" :value="row.createBy"/>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" align="center" prop="createTime" width="160" />
        <el-table-column label="修改时间" align="center" prop="updateTime" width="160" />
        <el-table-column label="操作" align="center" width="180" fixed="right">
          <template slot-scope="{row}">
            <el-button size="mini" type="text" icon="el-icon-download" v-if="row.status === 0" @click="downloadReport(row)">下载</el-button>
            <el-button size="mini" type="text" icon="el-icon-delete" @click="deleteReport(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <pagination
        v-show="tableList.total > 0"
        :total="tableList.total"
        :page.sync="reportParams.pageNum"
        :limit.sync="reportParams.pageSize"
        @pagination="getList"
      />
    </el-card>
  </div>
</template>
<script>
import {
  businessReportDelete,
  businessReportList,
  businessReportStatistics
} from "@/api/reinsurance/businessReport";
import {downloadFileByPathApi} from "@/api/reinsurance/file";
import {downloadFileHandler} from "@/api/tool/file";

export default {
  dicts: ['report_type', 'business_report_status', 'sys_user'],
  data() {
    return {
      //显示搜索条件
      showSearch: true,
      //报表查询loading
      reportStatisticsQueryLoading: false,
      //报表统计参数
      reportParams: {
        pageNum: 1,
        pageSize: 10,
        reportType: null,
        billingDate: null
      },
      //报表统计loading
      reportStatisticsLoading: false,
      //表格数据
      tableList: {
        data: [],
        total: 0
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    //报表统计
    reportStatistics() {
      if (!this.reportParams.billingDate || this.reportParams.billingDate.length !== 2) {
        this.$message.error('请选择账单日期')
        return
      }
      if (!this.reportParams.reportType) {
        this.$message.error('请选择报表类型')
        return
      }
      this.reportStatisticsLoading = true
      this.reportParams.startDate = this.reportParams.billingDate[0]
      this.reportParams.endDate = this.reportParams.billingDate[1]
      businessReportStatistics(this.reportParams).then(res => {
        this.$message.success('操作成功，请耐心等待')
        //统计完成后，清空查询条件
        this.resetQuery()
      }).finally(() => {
        this.reportStatisticsLoading = false
      })
    },
    //报表记录查询
    getList() {
      this.reportStatisticsQueryLoading = true
      if (this.reportParams.billingDate && this.reportParams.billingDate.length === 2) {
        this.reportParams.startDate = this.reportParams.billingDate[0]
        this.reportParams.endDate = this.reportParams.billingDate[1]
      }
      businessReportList(this.reportParams).then(res => {
        console.info('报表：', res)
        this.tableList.data = res.rows
        this.tableList.total = res.total
      }).finally(() => {
        this.reportStatisticsQueryLoading = false
      })
    },
    //重置按钮操作
    resetQuery() {
      this.resetForm("reportForm");
      this.reportParams.billingDate = null
      this.reportParams.startDate = null
      this.reportParams.endDate = null
      this.handleQuery();
    },
    //搜索按钮操作
    handleQuery() {
      this.reportParams.pageNum = 1;
      this.getList();
    },
    //下载
    downloadReport(row) {
      if (!row.reportDataPath) {
        this.$message.error('文件路径失效')
        return
      }
      let paths = row.reportDataPath.split('/')
      downloadFileByPathApi(row.reportDataPath).then(res => {
        downloadFileHandler(res, paths[paths.length - 1])
      })
    },
    //删除
    deleteReport(row) {
      let $this = this
      this.$modal.confirm('是否确认删除？')
        .then(function() {
          businessReportDelete(row.id).then(res => {
            $this.$message.success('删除成功')
            $this.handleQuery()
          })
        }).catch(e => console.info(e))
    },
    //导出
    exportReport() {
      this.download('huida-reinsurance/reinsurance/businessReport/export', {
        ...this.queryParams
      }, `业务报表统计记录_${new Date().getTime()}.xlsx`)
    }
  }
}
</script>
<style scoped>
::v-deep .el-upload {
  width: 100%;
  padding-left: 20px;
  padding-right: 20px;
}
::v-deep .el-upload-dragger {
  width: 100%;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  padding: 20px 20px 0 0;
}
</style>
