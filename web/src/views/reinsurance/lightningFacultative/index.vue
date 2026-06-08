<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="120px">
      <el-form-item label="被保险人客户号" prop="insuredNo">
        <el-input v-model="queryParams.insuredNo" placeholder="请输入" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="被保人姓名" prop="insuredName">
        <el-input v-model="queryParams.insuredName" placeholder="请输入" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
<!--      <el-form-item label="保单号" prop="contNo">-->
<!--        <el-input v-model="queryParams.contNo" placeholder="请输入" clearable @keyup.enter.native="handleQuery" />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="险种编码" prop="riskCode">-->
<!--        <el-input v-model="queryParams.riskCode" placeholder="请输入险种编码" clearable @keyup.enter.native="handleQuery" />-->
<!--      </el-form-item>-->
<!--      <el-form-item label="再保责任编码" prop="liabilityCode">-->
<!--        <el-input v-model="queryParams.liabilityCode" placeholder="请输入" clearable @keyup.enter.native="handleQuery" />-->
<!--      </el-form-item>-->
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain size="mini" @click="cedeoutTypeHandler(1, null)" :disabled="multiple">自留分保</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain size="mini" @click="cedeoutTypeHandler(2, null)" :disabled="multiple">合同分保</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain size="mini" @click="customProgrammeHandler" :disabled="multiple">自定义方案</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini"
          @click="handleExport" v-has-permi="['lightning:facultative:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="facultativeList" @selection-change="handleSelectionChange"
      :row-class-name="({row, rowIndex}) => row.dataStatus === 1 ? 'due-data' : ''">
      <el-table-column type="selection" width="55" align="center" :selectable="selectable" />
      <el-table-column width="60" align="center" label="序号">
        <template slot-scope="scope">
          {{ (queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1 }}
        </template>
      </el-table-column>
      <el-table-column label="被保险人客户号" min-width="120" align="center" prop="insuredNo" />
      <el-table-column label="被保人姓名" min-width="120" align="center" prop="insuredName" />
      <el-table-column label="保单号" min-width="180" align="center" prop="contNo" />
      <el-table-column label="分保方式" min-width="120" align="center" prop="cedeoutType">
        <template slot-scope="{ row }">
          <dict-tag :options="dict.type.cedeout_facultative_type" :value="row.cedeoutType"/>
        </template>
      </el-table-column>
      <el-table-column label="险种编码" min-width="220" align="center" prop="riskCode" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <span style="display: flex;align-items: center;">
            {{`${row.riskCode}/`}}
          <dict-tag :options="dict.type.core_insurance_type" :value="row.riskCode"/>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="给付责任编码" min-width="250" align="center" prop="getDutyCode" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <span style="display: flex;align-items: center;" v-if="row.getDutyCode">
            <span style="display: flex;align-items: center;" v-for="(code, index) in row.getDutyCode.split(',')">
              <span style="display: flex;align-items: center;">
                {{`${code}/`}}
                <dict-tag :options="dict.type.core_insurance_liability" :value="code"/>
                <span v-if="index !== row.getDutyCode.split(',').length - 1">，</span>
              </span>
            </span>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="再保责任编码" min-width="180" align="center" prop="liabilityCode" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <span style="display: flex;align-items: center;justify-content: start;">
            {{`${row.liabilityCode}/`}}
            <dict-tag :options="dict.type.risk_liability_reinsurance_duty" :value="row.liabilityCode"/>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="再保方案编码" min-width="200" align="center" prop="programmeCode" show-overflow-tooltip>
        <template slot-scope="{ row }">
          <span style="display: flex;align-items: center;" v-if="row.programmeCode">
            <span style="display: flex;align-items: center;" v-for="(code, index) in row.programmeCode.split(',')">
              <span style="display: flex;align-items: center;">
                {{`${code}/`}}
                <dict-tag :options="dict.type.insurance_programme" :value="code"/>
                <span v-if="index !== row.programmeCode.split(',').length - 1">，</span>
              </span>
            </span>
          </span>
        </template>
      </el-table-column>
      <el-table-column label="核心临分结论" min-width="200" align="center" prop="coreConclusion" />
      <el-table-column label="再保临分结论" min-width="200" align="center" prop="reinsuranceConclusion" />
      <el-table-column label="数据标记" min-width="100" align="center" prop="dataStatus">
        <template slot-scope="{ row }">
          <dict-tag :options="dict.type.cedeout_facultative_data_status" :value="row.dataStatus"/>
        </template>
      </el-table-column>
      <el-table-column label="EM加点" align="center" prop="em" />
<!--      <el-table-column label="计算标记" align="center" prop="calcStatus" />-->
<!--      <el-table-column label="临分确认书" align="center" prop="confirmingOrder" />-->
      <el-table-column label="操作" width="200" fixed="right" align="center" class-name="small-padding fixed-width">
        <template slot-scope="{ row }">
          <el-button size="mini" type="text" @click="showConfirmation(row)">临分确认书查看</el-button>
          <el-button size="mini" type="text" v-has-permi="['lightning:facultative:edit']" @click="handleUpdate(row)" v-if="row.dataStatus !== 2">修改</el-button>
          <el-button size="mini" type="text" v-has-permi="['lightning:facultative:edit']" @click="handleAdjustment(row)" v-if="row.dataStatus === 2">调整</el-button>
          <el-button size="mini" type="text" @click="handlerInputCompleted(row.id)" v-if="row.dataStatus !== 2">录入完毕</el-button>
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

    <!-- 自定义方案对话框 -->
    <el-dialog :title="dialog.title" :visible.sync="dialog.visible" :close-on-click-modal="false" :width="dialog.width">
      <component :is="dialog.componentsName" v-if="dialog.visible" :params="dialog.params" @ok="dialogOk" @cancel="dialogCancel" />
    </el-dialog>

  </div>
</template>
<script>
import {
  listFacultative, cedeoutTypeApi, inputCompleted, adjustmentFacultative
} from "@/api/reinsurance/lightningFacultative";
import ProgrammeEdit from "@/views/reinsurance/programme/programmeEdit.vue";
import LightningFacultativeEdit from '@/views/reinsurance/lightningFacultative/edit.vue'
import {UPDATE} from "@/utils/systemUtil";
import FileList from "@/components/FileList/index.vue";

export default {
  dicts: [
    'core_insurance_type',
    'risk_liability_reinsurance_duty',
    'cedeout_facultative_data_status',
    'insurance_programme',
    'cedeout_facultative_type',
    'core_insurance_liability'
  ],
  components: {
    ProgrammeEdit,
    LightningFacultativeEdit,
    FileList
  },
  data() {
    return {
      dialog: {
        title: '',
        visible: false,
        componentsName: null,
        width: '1300px',
        params: {}
      },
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
      // 临分数据表格数据
      facultativeList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        insuredNo: null,
        insuredName: null,
        contNo: null,
        riskCode: null,
        liabilityCode: null
      },
    };
  },
  created() {
    this.getList();
  },
  methods: {
    //表格中的勾选是否可用
    selectable(row, rowIndex) {
      return row.dataStatus !== 2
    },
    //模态框确定
    dialogOk(programmeCode) {
      this.dialogCancel()
      //有方案编码，是自定义方案操作需要绑定
      if (programmeCode) {
        //刷新字典
        this.dict.reloadDict('insurance_programme')
        //自定义方案操作
        this.cedeoutType(3, programmeCode)
      } else {
        //刷新列表
        this.getList()
      }
    },
    //模态框取消
    dialogCancel() {
      this.dialog = {
        title: '',
        visible: false,
        params: null,
        componentsName: null,
      }
    },
    /** 查询临分数据列表 */
    getList() {
      this.loading = true;
      listFacultative(this.queryParams).then(response => {
        this.facultativeList = response.rows;
        this.total = response.total;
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
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.dialog = {
        title: '修改临分数据',
        visible: true,
        width: '500px',
        params: {...row, optionType: UPDATE},
        componentsName: 'LightningFacultativeEdit',
      }
    },
    //调整
    handleAdjustment(row) {
      let $this = this
      this.$modal.confirm('是否确认调整，确认后数据状态将变更为待处理？')
        .then(function() {
          adjustmentFacultative(row).then(res => {
            $this.$message.success('调整成功')
            $this.getList()
          })
        }).catch(e => console.info(e))
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('/huida-reinsurance/lightning/facultative/export', {
        ...this.queryParams
      }, `facultative_${new Date().getTime()}.xlsx`)
    },
    //自定义方案模态框
    customProgrammeHandler() {
      this.dialog.title = '自定义再保方案'
      this.dialog.visible = true
      this.dialog.width = '1300px'
      this.dialog.params = {optionType: 'add'}
      this.dialog.componentsName = 'ProgrammeEdit'
    },
    cedeoutTypeHandler(type, programmeCode) {
      let _this = this
      this.$modal.confirm('是否确认？').then(function() {
        _this.cedeoutType(type, programmeCode)
      }).catch(() => {});
    },
    //自留分保/合同分保
    cedeoutType(type, programmeCode) {
      let data = {
        type: type,
        ids: this.ids,
        programmeCode: programmeCode
      }
      this.loading = true
      cedeoutTypeApi(data).then(res => {
        this.$message.success('操作成功')
        //刷新
        this.handleQuery()
      }).finally(() => {
        this.loading = false
      })
    },
    //录入完毕
    handlerInputCompleted(id) {
      this.$modal.confirm('是否确认？').then(function() {
        return inputCompleted([id]);
      }).then(() => {
        this.$modal.msgSuccess("操作成功");
        this.getList();
      }).catch(() => {})
    },
    //临分确认书查看
    showConfirmation(row) {
      this.dialog = {
        title: '查看临分确认书',
        visible: true,
        width: '650px',
        params: {fileType: 'CFC', businessCode: `${row.contNo}_${row.riskCode}`},
        componentsName: 'FileList',
      }
    }
  },
}
</script>
<style scoped>
::v-deep .due-data {
  color: darkred !important;
}
</style>
