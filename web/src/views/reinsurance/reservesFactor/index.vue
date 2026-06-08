<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="险种编码" prop="riskCode">
        <el-select v-model="queryParams.riskCode" placeholder="请选择险种编码" filterable clearable>
          <el-option v-for="item in dict.type.core_insurance_type"
            :key="item.value" :label="item.value + '/' + item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="因子类型" prop="factorType">
        <el-select v-model="queryParams.factorType" placeholder="请选择因子类型" filterable clearable>
          <el-option v-for="item in dict.type.reserves_factor_type"
            :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="保单年度" prop="policyYear">
        <el-input
          v-model="queryParams.policyYear"
          placeholder="请输入保单年度"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="保险期间" prop="insuYear">
        <el-input
          v-model="queryParams.insuYear"
          placeholder="请输入保险期间"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="交费期间" prop="payendYear">
        <el-input
          v-model="queryParams.payendYear"
          placeholder="请输入缴费期间"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="投保年龄" prop="insuredAge">
        <el-input
          v-model="queryParams.insuredAge"
          placeholder="请输入投保年龄"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="性别" prop="insuredSex">
        <el-select v-model="queryParams.insuredSex" placeholder="请选择性别" filterable clearable>
          <el-option v-for="item in dict.type.sys_user_sex"
            :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" filterable clearable>
          <el-option v-for="item in dict.type.reserves_factor_status"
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
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple"
          @click="handleDelete" v-hasPermi="['reinsurance:reservesFactor:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-upload2" size="mini" @click="handlerImportExcel"
          v-hasPermi="['reinsurance:reservesFactor:import']">导入</el-button>
      </el-col>
<!--      <el-col :span="1.5">-->
<!--        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport(false)"-->
<!--          v-hasPermi="['reinsurance:reservesFactor:export']">导出</el-button>-->
<!--      </el-col>-->
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport(true)"
          v-hasPermi="['reinsurance:reservesFactor:export']">下载因子</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"
        :table-name="'reservesFactorTable'" :columns="reservesFactorTableColumns"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="reservesFactorList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column width="100" align="center" label="序号">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column v-for="column in reservesFactorTableColumns" :label="column.label" :prop="column.prop"
        :key="column.prop" :align="column.align" :min-width="column.width" v-if="column.visible" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <!-- 自定义处理 -->
          <template v-if="column.custom">
            <!-- 险种编码 -->
            <template v-if="column.prop === 'riskCode'">
              <div style="display: flex;align-items: center;">
                {{row[column.prop]}}/<dict-tag :options="dict.type[column.dict]" :value="row[column.prop]"/>
              </div>
            </template>
          </template>
          <template v-else-if="column.dict">
            <dict-tag :options="dict.type[column.dict]" :value="row[column.prop]"/>
          </template>
          <template v-else>{{ row[column.prop] }}</template>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="150px" align="center" class-name="small-padding fixed-width" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['reinsurance:reservesFactor:update']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['reinsurance:reservesFactor:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :auto-scroll="false"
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
import { listReservesFactor, delReservesFactor } from "@/api/reinsurance/reservesFactor";
import ReservesFactorImport from '@/views/reinsurance/reservesFactor/import.vue'
import ReservesFactorEdit from '@/views/reinsurance/reservesFactor/edit.vue'
import {UPDATE} from "@/utils/systemUtil";

export default {
  name: "ReservesFactor",
  dicts: [
    'core_insurance_type',
    'reserves_factor_type',
    'sys_user_sex',
    'reserves_factor_status',
    'reserves_factor_inusred_mrtclst',
    'cont_pay_intv',
    'insu_payend_year_flag',
    'pol_risk_type'
  ],
  components: {
    ReservesFactorImport,
    ReservesFactorEdit
  },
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
      // 准备金因子表格数据
      reservesFactorList: [],
      // 表格列配置
      reservesFactorTableColumns: [
        { visible: true, align: 'center', width: '250px', key: 0,  dict: 'core_insurance_type', prop: 'riskCode', label: '险种编码', custom: true },
        { visible: true, align: 'center', width: '120px', key: 1,  dict: 'reserves_factor_type', prop: 'factorType', label: '因子类型' },
        { visible: true, align: 'center', width: '150px', key: 2,  prop: 'planCode', label: '保障计划' },
        { visible: true, align: 'center', width: '150px', key: 3,  dict: 'pol_risk_type', prop: 'riskType', label: '风险类型' },
        { visible: true, align: 'center', width: '100px', key: 4,  dict: 'sys_user_sex', prop: 'insuredSex', label: '性别' },
        { visible: true, align: 'center', width: '100px', key: 5,  prop: 'insuredAge', label: '投保年龄' },
        { visible: true, align: 'center', width: '100px', key: 6,  prop: 'insuYear', label: '保险期间'},
        { visible: true, align: 'center', width: '100px', key: 7,  dict: 'insu_payend_year_flag',  prop: 'insuYearFlag', label: '保险期间单位'},
        { visible: true, align: 'center', width: '100px', key: 8,  prop: 'payendYear', label: '交费期间'},
        { visible: true, align: 'center', width: '100px', key: 9,  dict: 'insu_payend_year_flag', prop: 'payendYearFlag', label: '交费期间单位'},
        { visible: true, align: 'center', width: '100px', key: 10,  prop: 'policyYear', label: '保单年度' },
        { visible: true, align: 'center', width: '100px', key: 11,  prop: 'premium', label: '年交保费(元)' },
        { visible: true, align: 'center', width: '100px', key: 12,  prop: 'amount', label: '保险金额(元)' },
        { visible: true, align: 'center', width: '120px', key: 13, prop: 'initReserve', label: '期初准备金(元)' },
        { visible: true, align: 'center', width: '100px', key: 14, dict: 'reserves_factor_status', prop: 'status', label: '状态' },
      ],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        riskCode: null,
        factorType: null,
        policyYear: null,
        insuYear: null,
        payendYear: null,
        insuredAge: null,
        insuredSex: null,
        status: 0
      },
    };
  },
  created() {
    //查询准备金因子列表
    this.getList();
  },
  methods: {
    /** 查询准备金因子列表 */
    getList() {
      this.loading = true;
      listReservesFactor(this.queryParams).then(response => {
        this.reservesFactorList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 导入
    handlerImportExcel() {
      this.dialog = {
        title: '准备金因子导入',
        width: '400px',
        visible: true,
        params: {},
        componentsName: 'ReservesFactorImport',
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
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除？').then(function() {
        return delReservesFactor(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport(isDownload) {
      //如果是下载因子，需要选择因子类型
      if (isDownload) {
        if (!this.queryParams.factorType) {
          this.$message.error('请先选择因子类型')
          return
        }
      }
      if (!this.queryParams.riskCode) {
        this.$message.error('请先选择一个险种')
        return
      }
      this.download('/huida-reinsurance/reinsurance/reservesFactor/export', {
        ...this.queryParams
      }, `准备金因子_${new Date().getTime()}.xlsx`)
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.dialog = {
        title: '修改准备金因子',
        visible: true,
        width: '500px',
        params: {...row, optionType: UPDATE},
        componentsName: 'ReservesFactorEdit',
      }
    },
  }
};
</script>
<style scoped>
::v-deep .el-dialog__body {
  padding: 0;
}
</style>
