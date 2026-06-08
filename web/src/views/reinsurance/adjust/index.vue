<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="120px">
      <el-form-item label="被保人号" prop="insuredNo">
        <el-input v-model="queryParams.insuredNo" placeholder="请输入被保人号" clearable style="width: 220px;" />
      </el-form-item>
      <el-form-item label="被保人姓名" prop="insuredName">
        <el-input v-model="queryParams.insuredName" placeholder="请输入被保人姓名" clearable style="width: 220px;" />
      </el-form-item>
      <el-form-item label="保单号" prop="contNo">
        <el-input v-model="queryParams.contNo" placeholder="请输入保单号" clearable style="width: 220px;" />
      </el-form-item>
      <el-form-item label="账单确认状态" prop="billConfirmStatus">
        <el-select v-model="queryParams.billConfirmStatus" placeholder="请选择账单确认状态" clearable style="width: 220px;">
          <el-option label="已确认" :value="1"></el-option>
          <el-option label="未确认" :value="0"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="账单日期" prop="accountDate">
        <el-date-picker v-model="queryParams.accountDate"
          style="width: 220px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期" >
        </el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8" >
      <el-col :span="1.5" >
        <!-- <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" >导出</el-button> -->
        <el-button type="primary" plain size="mini" @click="handleImport">批量调整</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>
    <el-table ref="tables" v-loading="loading" :data="list" @selection-change="handleSelectionChange"  @sort-change="handleSortChange">
      <el-table-column label="再保公司" align="center" prop="companyName" min-width="200" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          {{scope.row.companyCode}}-{{scope.row.companyName}}
        </template>
      </el-table-column>
      <el-table-column label="账单所属月度" align="center" prop="accountPeriod" min-width="120"></el-table-column>
      <el-table-column label="保单号" align="center" prop="contNo" min-width="140" :show-overflow-tooltip="true"></el-table-column>
      <!-- <el-table-column label="业务号" align="center" prop="polNo"></el-table-column> -->
      <el-table-column label="险种" align="center" prop="riskCode" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          {{scope.row.riskCode}}-{{scope.row.riskName}}
        </template>
      </el-table-column>
      <el-table-column label="责任" align="center" prop="liabilityCode" :show-overflow-tooltip="true">
        <template slot-scope="scope">
          {{scope.row.liabilityCode}}-{{scope.row.liabilityName}}
        </template>
      </el-table-column>
      <el-table-column label="交易类型" align="center" prop="busiType">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.formula_reinsurance_project" :value="scope.row.busiType"/>
        </template>
      </el-table-column>
      <el-table-column label="分保方式" align="center" prop="cedeoutWay">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_cedeout_way" :value="scope.row.cedeoutWay"/>
        </template>
      </el-table-column>
      <el-table-column label="分保费(元)" align="center" prop="cedeoutPremium" />
      <el-table-column label="加费分保费(元)" align="center" prop="cedeoutAddPremium" min-width="120"/>
      <el-table-column label="分保佣金(元)" align="center" prop="cedeoutCommission" min-width="100"/>
      <el-table-column label="退回分保费(元)" align="center" prop="returnPremium" min-width="120"/>
      <el-table-column label="退回次标再保费(元)" align="center" prop="returnCbPremium" min-width="140"/>
      <el-table-column label="退回分保佣金(元)" align="center" prop="returnCommission" min-width="140"/>
      <!-- <el-table-column label="摊回退保金(元)" align="center" prop="returnPremium" min-width="120"/> -->
      <el-table-column label="摊回理赔款(元)" align="center" prop="returnClaimAmount" min-width="120"/>
      <el-table-column label="摊回满期金(元)" align="center" prop="returnExpiredGold" min-width="120"/>
      <el-table-column label="账单日期" align="center" prop="accountDate" min-width="120"/>
      <el-table-column label="账单状态" align="center" prop="billConfirmStatus">
        <template slot-scope="scope">
          {{scope.row.billConfirmStatus==0?'未确认':'已确认'}}
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" prop="adjuster" />
      <el-table-column label="操作日期" align="center" prop="adjustDate" min-width="120"/>
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true"/>
      <el-table-column label="操作" align="center">
        <template slot-scope="scope">
          <el-button type="text" size="small" @click="handleOpen(scope.row)">手工调整</el-button>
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
    <el-dialog title="批量调整账单" :visible.sync="dialogVisible" width="1000px">
      <el-form :model="queryParamsCopy" ref="queryForm" size="small" :inline="true">
        <el-row :gutter="10">
          <el-col :span="24">
            <el-divider content-position="left">账单查询</el-divider>
          </el-col>
          <el-col :span="8">
            <el-form-item label="被保人号" prop="insuredNo">
              <el-input v-model="queryParamsCopy.insuredNo" placeholder="请输入被保人号" clearable style="width: 200px;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="被保人姓名" prop="insuredName">
              <el-input v-model="queryParamsCopy.insuredName" placeholder="请输入被保人姓名" clearable style="width: 200px;" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="保单号" prop="contNo">
              <el-input v-model="queryParamsCopy.contNo" placeholder="请输入保单号" clearable style="width: 200px;" />
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <el-form-item label="账单日期" prop="accountDate">
              <el-date-picker v-model="queryParamsCopy.accountDate"
                style="width: 300px"
                value-format="yyyy-MM-dd"
                type="daterange"
                range-separator="-"
                start-placeholder="开始日期"
                end-placeholder="结束日期" >
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-button type="primary" size="small" @click="handleExport">下载账单</el-button>
          </el-col>
          <el-col :span="24">
            <el-divider content-position="left">批量调整</el-divider>
          </el-col>
          <el-col :span="24">
            <el-form-item label="附件上传" >
              <el-upload
                ref="upload"
                :limit="3"
                accept=".xlsx, .xls"
                :headers="headers"
                :action="uploadUrl"
                :on-success="handleFileSuccess"
                :on-error="handleFileError"
                :auto-upload="true"
                drag>
                <i class="el-icon-upload"></i>
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                <div class="el-upload__tip text-center" slot="tip">
                  <span>仅允许导入xls、xlsx格式文件。</span>
                </div>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer">
        <el-button type="primary" @click="dialogVisible = false">取消</el-button>
      </div>
    </el-dialog>
    <el-dialog title="手工调整账单" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="form" :model="form" label-width="150px" size="mini" inline>
        <el-row :gutter="10">
          <el-form-item label="再保公司" prop="companyName">
              <el-input v-model="form.companyName" disabled placeholder="请输入再保公司" />
            </el-form-item>
          <el-form-item label="账单月度" prop="accountPeriod">
              <el-input v-model="form.accountPeriod" disabled placeholder="请输入账单月度" />
            </el-form-item>
          <el-form-item label="险种编码" prop="riskCode">
              <el-input v-model="form.riskCode" disabled placeholder="请输入险种编码" />
            </el-form-item>
          <el-form-item label="险种名称" prop="riskName">
              <el-input v-model="form.riskName" disabled placeholder="请输入险种名称" />
            </el-form-item>
          <el-form-item label="责任编码" prop="liabilityCode">
              <el-input v-model="form.liabilityCode" disabled placeholder="请输入责任编码" />
            </el-form-item>
          <el-form-item label="责任名称" prop="liabilityName">
              <el-input v-model="form.liabilityName" disabled placeholder="请输入责任名称" />
            </el-form-item>
          <el-form-item label="交易类型" prop="busiType">
            <el-select v-model="form.busiType" disabled placeholder="请选择交易类型" style="width:157px">
              <el-option v-for="dict in dict.type.formula_reinsurance_project" :key="dict.value" :label="dict.label" :value="+dict.value"></el-option>
            </el-select>            
          </el-form-item>
          <el-form-item label="分保费(元)" prop="cedeoutPremium">
              <el-input v-model="form.cedeoutPremium" type="number" class="mo-input--number" placeholder="请输入分保费" />
            </el-form-item>
          <el-form-item label="加费分保费(元)" prop="cedeoutAddPremium">
              <el-input v-model="form.cedeoutAddPremium" type="number" class="mo-input--number" placeholder="加费分保费" />
            </el-form-item>
          <el-form-item label="分保佣金(元)" prop="cedeoutCommission">
              <el-input v-model="form.cedeoutCommission" type="number" class="mo-input--number"  placeholder="请输入分保佣金" />
            </el-form-item>
          <el-form-item label="退回分保费(元)" prop="returnPremium">
              <el-input v-model="form.returnPremium"  type="number" class="mo-input--number" placeholder="请输入退回分保费" />
            </el-form-item>
          <el-form-item label="退回次标再保费(元)" prop="returnCbPremium">
              <el-input v-model="form.returnCbPremium"  type="number" class="mo-input--number" placeholder="请输入退回分保费" />
            </el-form-item>
          <el-form-item label="退回分保佣金(元)" prop="returnCommission">
              <el-input v-model="form.returnCommission" type="number" class="mo-input--number" placeholder="请输入退回分保佣金" />
            </el-form-item>
          <!-- <el-form-item label="摊回退保金(元)" prop="returnPremium">
              <el-input v-model="form.returnPremium" type="number" class="mo-input--number" placeholder="请输入摊回退保金" />
            </el-form-item> -->
          <el-form-item label="摊回理赔款(元)" prop="returnClaimAmount">
              <el-input v-model="form.returnClaimAmount" type="number" class="mo-input--number" placeholder="请输入摊回理赔款" />
            </el-form-item>
          <el-form-item label="摊回满期金(元)" prop="returnExpiredGold">
              <el-input v-model="form.returnExpiredGold" type="number" class="mo-input--number" placeholder="请输入摊回满期金" />
            </el-form-item>
          <el-form-item label="调整原因" prop="adjustReason" >
              <el-input v-model="form.adjustReason" :rows="2" type="textarea" placeholder="请输入调整原因" style="width:450px"/>
            </el-form-item>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="confirm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { billList,billAdjust } from "@/api/reinsurance/adjust";
import { getToken } from "@/utils/auth";
export default {
  name: "Policy",
  dicts: ['formula_reinsurance_project','re_cedeout_way'],
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 表格数据
      list: [],
      // 日期范围
      dateRange: '',
      zhanfddnad: '',
      form:{},
      // 默认排序
      // 查询参数
      open:false,
      dialogVisible:false,
      uploadUrl:process.env.VUE_APP_BASE_API + '/huida-reinsurance' + '/reinsurance/policy/bill/batchAdjust',
      headers: { Authorization: "Bearer " + getToken() },
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        insuredNo: undefined,
        insuredName: undefined,
        status: undefined,
        contNo: '',
        accountDate:[],
      },
      queryParamsCopy:{},
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询登录日志列表 */
    getList() {
      this.loading = true;
      let data = JSON.parse(JSON.stringify(this.queryParams))
      if(!this.queryParams.accountDate)this.queryParams.accountDate=[]
      let params={
        startAccountDate:this.queryParams.accountDate[0],
        endAccountDate:this.queryParams.accountDate[1],
      }
      data.params = params
      delete data.accountDate
      billList(data).then(response => {
          this.list = response.rows;
          this.total = response.total;
          this.loading = false;
        }
      );
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.dateRange = [];
      this.queryParams= {
        pageNum: 1,
        pageSize: 10,
        insuredNo: undefined,
        insuredName: undefined,
        status: undefined,
        contNo: '',
        accountDate:[],
      },
      this.resetForm("queryForm");
      this.handleQuery();
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.infoId)
      this.multiple = !selection.length
    },
    handleImport(){
      this.queryParamsCopy = JSON.parse(JSON.stringify(this.queryParams))
      this.queryParamsCopy.pageSize = 9999
      this.dialogVisible = true
    },

    handleOpen(row){
      this.form = JSON.parse(JSON.stringify(row))
      this.open = true
    },
    confirm(){
      let data={
        "id": this.form.id,
        "cedeoutAmount": this.form.cedeoutAmount||'',
        "cedeoutPremium": this.form.cedeoutPremium||'',
        "cedeoutAddPremium": this.form.cedeoutAddPremium||'',
        "cedeoutCommission": this.form.cedeoutCommission||'',
        "returnPremium": this.form.returnPremium||'',
        "returnCbPremium": this.form.returnCbPremium||'',
        "returnCommission": this.form.returnCommission||'',
        "returnClaimAmount": this.form.returnClaimAmount||'',
        "returnExpiredGold": this.form.returnExpiredGold||'',
        "adjustReason": this.form.adjustReason||'',
        "billConfirmStatus": 0,
      }
      billAdjust(data).then(res=>{
        this.open = false
        console.log(res)
        this.getList()
        this.$message.success('手动调整成功')
      })
    },
    cancel(){
      this.open = false
    },
    // 表单重置
    reset() {
      this.form = {
        "companyName": "",
        "accountPeriod": "",
        "riskCode": "",
        "riskName": "",
        "liabilityCode": "",
        "liabilityName": "",
        "busiType": "",
        "returnCbPremium": "",
        "reinsurancePremium": "",
        "reinsuranceCommssion": "",
        "returnReinsurancePremium": "",
        "returnReinsuranceCommssion": "",
        "returnSurrenderPay": "",
        "returnClaimPay": "",
        "returnMaturity": "",
      };
      this.resetForm("form");
    },
    // 文件上传成功处理
    handleFileSuccess(res, file, fileList) {
      this.$message.success('上传成功')
      this.$refs.upload.clearFiles();
      this.dialogVisible = false
      this.getList()
    },
    handleFileError(err, file, fileList){
      this.$message.error(JSON.parse(JSON.stringify(err))?.status+'错误')
    },
    /** 排序触发事件 */
    handleSortChange(column, prop, order) {
      this.queryParams.orderByColumn = column.prop;
      this.queryParams.isAsc = column.order;
      this.getList();
    },

    /** 导出按钮操作 */
    handleExport() {
      this.download('/huida-reinsurance/reinsurance/policy/bill/export', {
        ...this.queryParamsCopy
      }, `billinfo_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>
<style>
  /* 去掉右侧上下箭头  */
  .mo-input--number input::-webkit-outer-spin-button{
    -webkit-appearance: none;
  }
  .mo-input--number input::-webkit-inner-spin-button{
    -webkit-appearance: none;
  }
  .mo-input--number input[type='number'] {
    -moz-appearance: textfield;
  }

</style>
