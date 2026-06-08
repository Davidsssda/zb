<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="130px">

      <el-form-item label="再保虚拟合同编码" prop="virtualCode">
        <el-select v-model="queryParams.virtualCode" placeholder="请选择再保虚拟合同编码"  clearable filterable style="width:200px">
          <el-option v-for="item in virtualCodeList" :key="item.virtualCode"
            :label="item.virtualCode + ' ' + item.virtualName" :value="item.virtualCode" />
        </el-select>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd"
          v-hasPermi="['reinsurance:programme:add']">录入新方案</el-button>
      </el-col>

      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="programmeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="再保虚拟合同编码" min-width="250" align="left" prop="virtualName" />
      <el-table-column label="再保方案编码" min-width="120" align="center" prop="programmeCode" />
      <el-table-column label="再保方案名称" min-width="200" align="left" prop="programmeName" show-overflow-tooltip />
      <el-table-column label="分保方案类型" min-width="120" align="center" prop="cedeoutType">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_cedeout_type" :value="scope.row.cedeoutType" />
        </template>
      </el-table-column>
      <el-table-column label="累计风险编码" min-width="220" align="left" prop="addupRiskCodeStr" />
      <el-table-column label="分出模式" min-width="110" align="center" prop="cedeoutMode">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_cedeout_mode" :value="scope.row.cedeoutMode" />
        </template>
      </el-table-column>
      <el-table-column label="分保公司数" min-width="100" align="center" prop="cedeoutCompanyNum" />
      <el-table-column label="分保方式" min-width="100" align="center" prop="cedeoutWay">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_cedeout_way" :value="scope.row.cedeoutWay" />
        </template>
      </el-table-column>
      <el-table-column label="方案状态" min-width="100" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_programme_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="自留比例(%)" min-width="100" align="center" prop="selfScale">
        <template slot-scope="scope">
          {{ scope.row.selfScale ? scope.row.selfScale * 100 : '' }}
        </template>
      </el-table-column>
      <el-table-column label="分保份额" min-width="100" align="center" prop="shareRatio" />
      <el-table-column label="操作员" min-width="150" align="center" prop="updateBy" show-overflow-tooltip />
      <el-table-column label="操作时间" min-width="170" align="center" prop="updateTime" />
      <el-table-column label="是否为回溯方案" min-width="170" align="center" prop="backTrackStatus" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.back_track_status" :value="scope.row.backTrackStatus" />
        </template>
      </el-table-column>
      <el-table-column label="操作" fixed="right" width="120" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row, true)"
            v-hasPermi="['reinsurance:programme:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleUpdate(scope.row, false)"
            v-hasPermi="['reinsurance:programme:remove']">查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <el-dialog :title="dialog.title" :visible.sync="dialog.visible" :close-on-click-modal="false" width="1300px">
      <component :is="dialog.componentsName" v-if="dialog.visible" :params="dialog.params" @ok="dialogOk"
        @cancel="dialogCancel" />
    </el-dialog>

  </div>
</template>
<script>
import ProgrammeEdit from "@/views/reinsurance/programme/programmeEdit.vue";
import {
  listProgramme,
  getProgramme,
  delProgramme,
  addProgramme,
  updateProgramme,
  VirtualCompanyList,
  RateCodeList,
} from "@/api/reinsurance/programme";
import {  getVirtualCodeList } from "@/api/reinsurance/virtualContract";

export default {
  name: "Programme",
  dicts: [
    're_cedeout_type',
    're_addup_amount_type',
    're_excess_level',
    're_programme_status',
    're_cedeout_mode',
    're_cedeout_way',
    're_pay_intv',
    're_excess_type',
    'core_insurance_type',
    're_mate_date_column',
    'rate_status',
    'back_track_status',
  ],
  components: {
    ProgrammeEdit
  },
  data() {
    return {
      dialog: {
        title: '',
        visible: false,
        componentsName: null,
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
      // 再保方案表格数据
      programmeList: [],
      virtualCodeList:[],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        batchNo: null,
        version: null,
        virtualName:null,
        virtualCode: null,
        programmeCode: null,
        programmeName: null,
        cedeoutType: null,
        addupRiskCode: null,
        addupRiskName: null,
        cedeoutMode: null,
        cedeoutWay: null,
        cedeoutCompanyNum: null,
        excessLevel: null,
        addupAmountType: null,
        payIntv: null,
        firstExcessType: null,
        firstExcessValue: null,
        secondExcessType: null,
        secondExcessValue: null,
        selfScale: null,
        status: null,
        backTrackStatus:null,
        isDel: null,
      },
      // 表单校验
      rules: {
        virtualCode: [
          { required: true, message: "虚拟合同编码不能为空", trigger: "change" }
        ],
        programmeName: [
          { required: true, message: "方案名称不能为空", trigger: "change" }
        ],
        cedeoutType: [
          { required: true, message: "分保方案类型不能为空", trigger: "change" }
        ],
        addupRiskCode: [
          { required: true, message: "累计风险编码不能为空", trigger: "change" }
        ],
        cedeoutMode: [
          { required: true, message: "分出模式不能为空", trigger: "change" }
        ],
        cedeoutWay: [
          { required: true, message: "分出方式不能为空", trigger: "change" }
        ],
        cedeoutCompanyNum: [
          { required: true, message: "分保公司数不能为空", trigger: "change" }
        ],
        excessLevel: [
          { required: true, message: "溢额层数不能为空", trigger: "change" }
        ],
        addupAmountType: [
          { required: true, message: "累计风险保额方式不能为空", trigger: "change" }
        ],
        payIntv: [
          { required: true, message: "缴费方式不能为空", trigger: "change" }
        ],
        selfScale: [
          { required: true, message: "自留比例不能为空", trigger: "blur" }
        ],
      },
    };
  },
  created() {
    this.init();
    this.getList();
    this.getVirtualCodeList();
  },
  methods: {

    // onDictReady() {
    //   this.init()
    // },
    init() {
      console.log("------------> ",this.$route.query.virtualCode)
      this.queryParams.virtualCode = this.$route.query.virtualCode
      listProgramme(this.queryParams).then(response => {
        this.programmeList = this.formatData(response.rows);
        this.total = response.total;
        this.loading = false;
      });
    },

    formatData(data) {
            data.forEach(item => {
              if(item.addupRiskCode == null){
                item.addupRiskCode = ''
                item.addupRiskName = ''
              }
              item.addupRiskCodeStr =  item.addupRiskCode + ' ' + item.addupRiskName
            })
            return data
    },

    getVirtualCodeList() {
      getVirtualCodeList().then(response => {
        this.virtualCodeList = response.data;
      });
    },
    //模态框确定
    dialogOk() {
      this.dialogCancel()
      this.getList()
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
    /** 查询再保方案列表 */
    getList() {
      this.loading = true;
      listProgramme(this.queryParams).then(response => {
        this.programmeList = this.formatData(response.rows);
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
      this.single = selection.length !== 1
      this.multiple = !selection.length
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.dialog.title = '添加再保方案'
      this.dialog.visible = true
      this.dialog.params = { optionType: 'add' }
      this.dialog.componentsName = 'ProgrammeEdit'
    },
    /** 修改按钮操作 */
    handleUpdate(row, bol) {
      this.dialog = {
        title: bol ? '修改再保方案' : '查看再保方案',
        visible: true,
        params: { id: row.id, optionType: bol ? 'update' : 'detail' },
        componentsName: 'ProgrammeEdit'
      }
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除再保方案编号为"' + ids + '"的数据项？').then(function () {
        return delProgramme(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => { });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('reinsurance/programme/export', {
        ...this.queryParams
      }, `programme_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
<style lang="scss" scoped>
::v-deep .el-form-item {
  margin-bottom: 15px;
}

::v-deep .el-form-item__error {
  margin-top: 1px;
}

.el-divider--horizontal {
  margin: 22px 0 15px
}
</style>
