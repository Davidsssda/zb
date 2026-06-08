<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch">
      <el-form-item label="版本号" prop="batchNo">
        <el-input v-model="queryParams.batchNo" placeholder="请输入版本号" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="录入数据上传起止时间" prop="seDate">
        <el-date-picker v-model="queryParams.seDate" type="daterange" range-separator="至" style="width: 260px;"
          start-placeholder="开始日期" end-placeholder="结束日期" value-format="yyyy-MM-dd" @change="dateChange">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="状态" prop="dataStatus" label-width="50px">
        <el-select v-model="queryParams.dataStatus" placeholder="请选择状态" filterable clearable>
          <el-option v-for="item in dict.type.import_data_config_data_status"
            :key="Number(item.value)" :label="item.label" :value="Number(item.value)">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-upload2" size="mini"
          @click="handleImport" v-hasPermi="['reinsurance:reservesFactor:import']">导入</el-button>
        <el-button type="warning" plain icon="el-icon-download" size="mini"
          @click="handleExport" v-hasPermi="['reinsurance:reservesFactor:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="configImportLogList" @selection-change="handleSelectionChange">
      <el-table-column v-for="column in configImportLogTableColumns" :label="column.label" :prop="column.prop"
        :key="column.prop" :align="column.align" :min-width="column.width" v-if="column.visible" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <template v-if="column.dict">
            <dict-tag :options="dict.type[column.dict]" :value="row[column.prop]"/>
          </template>
          <template v-else>{{ row[column.prop] }}</template>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" v-has-role="['admin']" min-width="250px">
        <template slot-scope="{row}">
          <el-button size="mini" type="text" icon="el-icon-document" @click="handleDetail(row)">涉表明细</el-button>
          <el-button size="mini" type="text" icon="el-icon-check" @click="handleSuccess(row)" :loading="validateLoading" v-if="row.dataStatus === 0">验证成功</el-button>
          <el-button size="mini" type="text" icon="el-icon-back" @click="handleBack(row)" :loading="validateLoading" v-if="row.dataStatus === 1">版本回退</el-button>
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

    <el-dialog :title="dialog.title" :visible.sync="dialog.visible"
      :close-on-click-modal="false" :width="dialog.width">
      <component :is="dialog.componentsName" v-if="dialog.visible"
        :params="dialog.params" @ok="dialogOk" @cancel="dialogCancel" />
    </el-dialog>

  </div>
</template>

<script>
import {listConfigLog, validateBack, validateSuccess} from "@/api/reinsurance/importDataConfig";
import ImportDataConfig from '@/views/reinsurance/importDataConfig/import.vue';
import ImportDataConfigDetail from '@/views/reinsurance/importDataConfig/importDetail.vue';
import {delReservesFactor} from "@/api/reinsurance/reservesFactor";

export default {
  name: "ImportDataConfigMgt",
  components: {
    ImportDataConfig,
    ImportDataConfigDetail
  },
  dicts: [
    'import_data_config_data_status',
    'sys_user'
  ],
  data() {
    return {
      // 遮罩层
      loading: true,
      // 公共模态框
      dialog: {
        title: '',
        visible: false,
        width: '400px',
        params: null,
        componentsName: null,
      },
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
      // 导入导出日志数据配置表格数据
      configImportLogList: [],
      // 表格列配置
      configImportLogTableColumns: [
        { visible: true, align: 'center', width: '150px', key: 0, prop: 'batchNo', label: '版本号' },
        { visible: true, align: 'center', width: '150px', key: 1, prop: 'createTime', label: '导入时间' },
        { visible: true, align: 'center', width: '100px', key: 2, dict: 'import_data_config_data_status', prop: 'dataStatus', label: '状态' },
        { visible: true, align: 'center', width: '150px', key: 3, prop: 'effectiveDate', label: '生效日期' },
        { visible: true, align: 'center', width: '150px', key: 4, prop: 'importName', label: '操作人' },
      ],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        dataStatus: null,
        batchNo: null,
        seDate: [],
      },
      //验证或回退loading
      validateLoading: false,
    };
  },
  created() {
    this.getList();
  },
  methods: {
    //查询导入导出数据配置列表
    getList() {
      this.loading = true;
      if (this.queryParams.seDate && this.queryParams.seDate.length > 0) {
        this.queryParams.beginTime = this.queryParams.seDate[0]
        this.queryParams.endTime = this.queryParams.seDate[1]
      }
      listConfigLog(this.queryParams).then(response => {
        this.configImportLogList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    //导入
    handleImport() {
      this.dialog = {
        title: '导入配置信息数据',
        visible: true,
        width: '450px',
        params: {},
        componentsName: 'ImportDataConfig',
      }
    },
    //涉表明细
    handleDetail(row) {
      this.dialog = {
        title: '涉表明细数据',
        visible: true,
        width: '650px',
        params: {batchNo: row.batchNo},
        componentsName: 'ImportDataConfigDetail',
      }
    },
    // 模态框确定
    dialogOk() {
      this.dialogCancel()
      this.getList()
    },
    // 模态框取消
    dialogCancel() {
      this.dialog = {
        title: '',
        visible: false,
        width: '400px',
        params: null,
        componentsName: null,
      }
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.queryParams.beginTime = null
      this.queryParams.endTime = null
      this.handleQuery();
    },
    dateChange(val) {
      if (!val) {
        this.queryParams.beginTime = null
        this.queryParams.endTime = null
      }
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('/huida-reinsurance/reinsurance/importData/log/export', {
        ...this.queryParams
      }, `配置信息导入管理数据_${new Date().getTime()}.xlsx`)
    },
    //验证成功
    handleSuccess(row) {
      this.$modal.confirm('是否确认？').then(() => {
        this.validateLoading = true
        validateSuccess(row.id).then(res => {
          this.$message.success(res.msg || '验证成功')
          this.getList()
        }).finally(() => {
          this.validateLoading = false
        })
      }).catch(e => console.info(e));
    },
    handleBack(row) {
      this.$modal.confirm('是否确认？').then(() => {
        this.validateLoading = true
        validateBack(row.id).then(res => {
          this.$message.success(res.msg || '版本回退成功')
          this.getList()
        }).finally(() => {
          this.validateLoading = false
        })
      }).catch(e => console.info(e));
    }
  }
};
</script>
