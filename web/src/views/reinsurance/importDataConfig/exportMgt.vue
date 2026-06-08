<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch">
      <el-form-item label="配置表" prop="tableEn" label-width="70px">
        <el-input v-model="queryParams.tableEn" placeholder="请输入配置表" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="配置表名称" prop="tableName" label-width="90px">
        <el-input v-model="queryParams.tableName" placeholder="配置表名称" clearable
          @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini"
          @click="handleExport" v-hasPermi="['reinsurance:config:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="configList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column v-for="column in configTableColumns" :label="column.label" :prop="column.prop"
        :key="column.prop" :align="column.align" :min-width="column.width" v-if="column.visible" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <template v-if="column.dict">
            <dict-tag :options="dict.type[column.dict]" :value="row[column.prop]"/>
          </template>
          <template v-else>{{ row[column.prop] }}</template>
        </template>
      </el-table-column>
<!--      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" v-has-role="['admin']">-->
<!--        <template slot-scope="scope">-->
<!--          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)">修改</el-button>-->
<!--          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>-->
<!--        </template>-->
<!--      </el-table-column>-->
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
import { listConfig } from "@/api/reinsurance/importDataConfig";
import ExportDataConfig from '@/views/reinsurance/importDataConfig/export.vue';

export default {
  name: "ExportDataConfigMgt",
  components: {
    ExportDataConfig
  },
  dicts: [
    'import_data_config_status',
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
      // 导入导出数据配置表格数据
      configList: [],
      // 表格列配置
      configTableColumns: [
        { visible: true, align: 'center', width: '200px', key: 0, prop: 'tableEn', label: '配置表' },
        { visible: true, align: 'center', width: '200px', key: 1, prop: 'tableName', label: '配置表名称' },
      ],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        tableEn: null,
        tableName: null,
      },
    };
  },
  created() {
    this.getList();
  },
  methods: {
    //查询导入导出数据配置列表
    getList() {
      this.loading = true;
      listConfig(this.queryParams).then(response => {
        this.configList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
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
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 导出按钮操作 */
    handleExport() {
      this.dialog = {
        title: '导出配置信息数据',
        visible: true,
        width: '450px',
        params: {ids: this.ids, data: this.configList},
        componentsName: 'ExportDataConfig',
      }
    }
  }
};
</script>
