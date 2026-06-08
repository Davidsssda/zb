<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="110px">
      <el-form-item label="账单编号" prop="accountId">
        <el-input
          v-model="queryParams.accountId"
          placeholder="请输入账单编号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="再保合同号" prop="reInsuranceContNo">
        <el-input
          v-model="queryParams.reInsuranceContNo"
          placeholder="请输入再保合同号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="批次号" prop="batchNo">
        <el-input
          v-model="queryParams.batchNo"
          placeholder="请输入批次号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合同号" prop="contNo">
        <el-input
          v-model="queryParams.contNo"
          placeholder="请输入合同号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="保单号" prop="polNo">
        <el-input
          v-model="queryParams.polNo"
          placeholder="请输入保单号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="险种编码" prop="riskCode">
        <el-input
          v-model="queryParams.riskCode"
          placeholder="请输入险种编码"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="险种名称" prop="riskNam">
        <el-input
          v-model="queryParams.riskNam"
          placeholder="请输入险种名称"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="被保人证件号码" prop="insuIdNo">
        <el-input
          v-model="queryParams.insuIdNo"
          placeholder="请输入被保人证件号码"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="合同状态" prop="contStatus">
        <el-select
          v-model="queryParams.contStatus"
          placeholder="合同状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_contract_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="险种状态" prop="riskStauts">
        <el-select
          v-model="queryParams.riskStauts"
          placeholder="险种状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_risk_types"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>

      <!--<el-form-item label="创建时间">-->
      <!--<el-date-picker-->
      <!--v-model="dateRange"-->
      <!--style="width: 240px"-->
      <!--value-format="yyyy-MM-dd"-->
      <!--type="daterange"-->
      <!--range-separator="-"-->
      <!--start-placeholder="开始日期"-->
      <!--end-placeholder="结束日期"-->
      <!--&gt;</el-date-picker>-->
      <!--</el-form-item>-->
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <!--<el-col :span="1.5">-->
        <!--<el-button-->
          <!--type="primary"-->
          <!--plain-->
          <!--icon="el-icon-plus"-->
          <!--size="mini"-->
          <!--@click="handleAdd"-->
        <!--&gt;新增</el-button>-->
      <!--</el-col>-->
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
        >修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
        >删除</el-button>
      </el-col>
      <!--<el-col :span="1.5">-->
      <!--<el-button-->
      <!--type="warning"-->
      <!--plain-->
      <!--icon="el-icon-download"-->
      <!--size="mini"-->
      <!--@click="handleExport"-->
      <!--&gt;导出</el-button>-->
      <!--</el-col>-->
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="typeList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="账单编号" align="center" prop="accountId" :show-overflow-tooltip="true" />
      <el-table-column label="再保合同号" align="center" prop="reInsuranceContNo" :show-overflow-tooltip="true" width="90"/>
      <el-table-column label="批次号" align="center" prop="batchNo" :show-overflow-tooltip="true" />
      <!--<el-table-column label="数据来源" align="center" prop="source" :show-overflow-tooltip="true" />-->
      <el-table-column label="合同号" align="center" prop="contNo" :show-overflow-tooltip="true" />
      <el-table-column label="保单号" align="center" prop="polNo" :show-overflow-tooltip="true" />
      <el-table-column label="险种编码" align="center" prop="riskCode" :show-overflow-tooltip="true" />
      <el-table-column label="险种名称" align="center" prop="riskName" :show-overflow-tooltip="true" />
      <el-table-column label="险种生效日期" align="center" prop="valiDate" width="180"></el-table-column>
      <el-table-column label="被保险人性别" align="center" prop="insuSex" :show-overflow-tooltip="true" width="100">
        <template slot-scope="scope">
          <span v-if="scope.row.insuSex == 1">女</span>
          <span v-if="scope.row.insuSex === 0||scope.row.insuSex === '0'">男</span>
        </template>
      </el-table-column>

      <el-table-column label="被保人出生日期" align="center" prop="insuBirthday" width="180"></el-table-column>

      <el-table-column label="被保人证件号码" align="center" prop="insuIdNo" :show-overflow-tooltip="true" width="120"/>
      <el-table-column label="投保年龄" align="center" prop="insuAge" :show-overflow-tooltip="true" />
      <el-table-column label="险种保额" align="center" prop="amount" :show-overflow-tooltip="true" />
      <el-table-column label="标准保费" align="center" prop="premium" :show-overflow-tooltip="true" />
      <el-table-column label="险种保费" align="center" prop="riskPremium" :show-overflow-tooltip="true" />
      <el-table-column label="累计总保费" align="center" prop="totalPremium" :show-overflow-tooltip="true" width="90"/>
      <el-table-column label="保险期间单位" align="center" prop="insuYearFlag" :show-overflow-tooltip="true" width="110"/>
      <el-table-column label="保险期间数量" align="center" prop="insuYear" :show-overflow-tooltip="true" width="110"/>
      <el-table-column label="缴费频率" align="center" prop="payIntv" :show-overflow-tooltip="true" />
      <el-table-column label="缴费期间单位" align="center" prop="payendYearFlag" :show-overflow-tooltip="true" width="110"/>
      <el-table-column label="合同状态代码" align="center" prop="contStatus" :show-overflow-tooltip="true" width="110"/>
      <el-table-column label="险种状态代码" align="center" prop="riskStatus" :show-overflow-tooltip="true" width="110"/>
      <el-table-column label="险种状态代码原因" align="center" prop="riskStatusReason" :show-overflow-tooltip="true" width="130"/>

      <el-table-column label="险种状态开始时间" align="center" prop="riskStartDate" width="180"></el-table-column>
      <el-table-column label="摊回分保费" align="center" prop="returnPremium" :show-overflow-tooltip="true" width="90"/>
      <el-table-column label="退回手续费" align="center" prop="returnFee" :show-overflow-tooltip="true" width="90"/>
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true" />
      <!--<el-table-column label="创建人" align="center" prop="createBy" />-->
      <el-table-column label="创建时间" align="center" prop="createTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <!--<el-table-column label="更新人" align="center" prop="updateBy" />-->
      <el-table-column label="更新时间" align="center" prop="updateTime" width="180">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.updateTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding" fixed="right"  width="120">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
          >删除</el-button>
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

    <!-- 添加或修改参数配置对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="125px">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="账单编号" prop="accountId">
              <el-select v-model="form.accountId" filterable placeholder="请选择合同号码" style="width: 100%">
                <el-option
                  v-for="dict in contractAccountList"
                  :key="dict.accountId"
                  :label="dict.accountId"
                  :value="dict.accountId"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保合同号" prop="reInsuranceContNo">
              <el-select v-model="form.reInsuranceContNo" filterable placeholder="请选择合同号码" style="width: 100%">
                <el-option
                  v-for="dict in contractList"
                  :key="dict.reinsuranceContNo"
                  :label="dict.reinsuranceContNo"
                  :value="dict.reinsuranceContNo"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批次号" prop="batchNo">
              <el-input v-model="form.batchNo" placeholder="请输入批次号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数据来源" prop="source">
              <el-input v-model="form.source" placeholder="请输入数据来源" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同号" prop="contNo">
              <el-input v-model="form.contNo" placeholder="请输入数据来源" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保单号" prop="contNo">
              <el-input v-model="form.contNo"
                        placeholder="请输入保单号"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种编码" prop="riskCode">
              <el-input v-model="form.riskCode" placeholder="请输入险种编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种名称" prop="riskName">
              <el-input v-model="form.riskName" placeholder="请输入险种名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种生效日期" prop="valiDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.valiDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择险种生效日期">
              </el-date-picker>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="被保险人性别" prop="insuSex">
              <el-select v-model="form.insuSex"  placeholder="请选择被保险人性别" style="width: 100%">
                <el-option value="0" label="男"></el-option>
                <el-option value="1" label="女"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="被保人出生日期" prop="insuBirthday">
              <el-date-picker
                style="width: 100%"
                v-model="form.insuBirthday"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择被保人出生日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="被保人证件号码" prop="insuIdNo">
              <el-input v-model="form.insuIdNo"
                        placeholder="请输入被保人证件号码" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="投保年龄" prop="insuAge">
              <el-input v-model="form.insuAge" type="number" class="mo-input--number"
                        placeholder="请输入投保年龄" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种保额" prop="amount">
              <el-input v-model="form.amount" type="number" class="mo-input--number"
                        placeholder="请输入险种保额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标准保费" prop="premium">
              <el-input v-model="form.premium" type="number" class="mo-input--number"
                        placeholder="请输入标准保费" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种保费" prop="riskPremium">
              <el-input v-model="form.riskPremium" type="number" class="mo-input--number"
                        placeholder="请输入险种保费" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保险期间单位" prop="insuYearFlag">
              <el-input v-model="form.insuYearFlag"
                        placeholder="请输入保险期间单位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保险期间数量" prop="insuYear">
              <el-input v-model="form.insuYear" type="number" class="mo-input--number"
                        placeholder="请输入保险期间数量" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="缴费频率" prop="payIntv">
              <el-input v-model="form.payIntv"
                        placeholder="请输入缴费频率" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="缴费期间单位" prop="payendYearFlag">
              <el-input v-model="form.payendYearFlag"
                        placeholder="请输入缴费期间单位" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="缴费期间数量" prop="payendYear">
              <el-input v-model="form.payendYear" type="number" class="mo-input--number"
                        placeholder="请输入缴费期间数量" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="合同状态代码" prop="contStatus">
              <el-input v-model="form.contStatus" type="number" class="mo-input--number"
                        placeholder="请输入合同状态代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种状态代码" prop="riskStatus">
              <el-input v-model="form.riskStatus" type="number" class="mo-input--number"
                        placeholder="请输入险种状态代码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种状态代码原因" prop="riskStatusReason">
              <el-input v-model="form.riskStatusReason"
                        placeholder="请输入险种状态代码原因" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种状态开始时间" prop="riskStartDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.riskStartDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择险种状态开始时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="AGE_AT_VALUE" prop="ageAtValue">
              <el-input v-model="form.ageAtValue" type="number" class="mo-input--number"
                        placeholder="请输入AGE_AT_VALUE" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保单年度" prop="policyYear">
              <el-input v-model="form.policyYear" type="number" class="mo-input--number"
                        placeholder="请输入保单年度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="MATH_RES_ANN" prop="mathResAnn">
              <el-input v-model="form.mathResAnn" type="number" class="mo-input--number"
                        placeholder="请输入MATH_RES_ANN" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="RPR_SA_REASS" prop="rprSaReass">
              <el-input v-model="form.rprSaReass" type="number" class="mo-input--number"
                        placeholder="请输入RPR_SA_REASS" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="RETENTION_AC" prop="retentionAc">
              <el-input v-model="form.retentionAc" type="number" class="mo-input--number"
                        placeholder="请输入RETENTION_AC" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="RPR_Q_PN" prop="rprQPn">
              <el-input v-model="form.rprQPn" type="number" class="mo-input--number"
                        placeholder="请输入RPR_Q_PN" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="DURATIONIF_M" prop="durationif">
              <el-input v-model="form.durationif" type="number" class="mo-input--number"
                        placeholder="请输入DURATIONIF_M" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="DATE_LAST" prop="dateLast">
              <el-date-picker
                style="width: 100%"
                v-model="form.dateLast"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择DATE_LAST">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="DATE_EFF" prop="dateEff">
              <el-input v-model="form.dateEff" type="number" class="mo-input--number"
                        placeholder="请输入DATE_EFF" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="摊回分保费" prop="returnPremium">
              <el-input v-model="form.returnPremium" type="number" class="mo-input--number"
                        placeholder="请输入摊回分保费" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="退回手续费" prop="returnFee">
              <el-input v-model="form.returnFee" type="number" class="mo-input--number"
                        placeholder="请输入退回手续费" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input type="textarea" :rows="3" v-model="form.remark"></el-input>
            </el-form-item>
          </el-col>

        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import { surrenderList, surrenderDetail,delSurrender, addSurrender, editSurrender } from "../../../api/reinsurance/surrender";
  import {contractList} from "../../../api/reinsurance/contract";
  import {contractAccountList} from "../../../api/reinsurance/contractAccount";

  export default {
    name: "Product",
    dicts: ['re_risk_types','re_contract_status'],
    data() {
      return {
        contractList:[],
        contractAccountList:[],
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
        // 字典表格数据
        typeList: [],
        // 弹出层标题
        title: "",
        // 是否显示弹出层
        open: false,
        // 日期范围
        dateRange: [],
        // 查询参数
        queryParams: {
          pageNum: 1,
          pageSize: 10,
          accountId: undefined,
          reInsuranceContNo: undefined,
          contStatus: undefined,
          riskStauts: undefined,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          accountId: [
            { required: true, message: "账单编号不能为空", trigger: "blur" }
          ],
          reInsuranceContNo: [
            { required: true, message: "再保合同号不能为空", trigger: "blur" }
          ],
          riskStauts: [
            { required: true, message: "请选择产品类型", trigger: "change" }
          ],
          contStatus: [
            { required: true, message: "请选择合同状态", trigger: "change" }
          ],

        }
      };
    },
    created() {
      this.getList();
      this.getcontractList()
      this.getcontractAccountList()
    },
    methods: {
      /** 查询字典类型列表 */
      getList() {
        this.loading = true;
        surrenderList(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
            this.typeList = response.rows;
            this.total = response.total;
            this.loading = false;
          }
        );
      },
      getcontractList() {
        contractList({pageNum: 1, pageSize: 9999}).then(response => {
            this.contractList = response.rows;
          }
        );
      },
      getcontractAccountList() {
        contractAccountList({pageNum: 1, pageSize: 9999}).then(response => {
            this.contractAccountList = response.rows;
          }
        );
      },
      // 取消按钮
      cancel() {
        this.open = false;
        this.reset();
      },
      // 表单重置
      reset() {
        this.form = {
          id: undefined,
          accountId: undefined,
          dictType: undefined,
          contStatus: "0",
          remark: undefined
        };
        this.resetForm("form");
      },
      /** 搜索按钮操作 */
      handleQuery() {
        this.queryParams.pageNum = 1;
        this.getList();
      },
      /** 重置按钮操作 */
      resetQuery() {
        this.dateRange = [];
        this.resetForm("queryForm");
        this.handleQuery();
      },
      /** 新增按钮操作 */
      handleAdd() {
        this.reset();
        this.open = true;
        this.title = "添加退保摊回";
      },
      // 多选框选中数据
      handleSelectionChange(selection) {
        this.ids = selection.map(item => item.id)
        this.single = selection.length!=1
        this.multiple = !selection.length
      },
      /** 修改按钮操作 */
      handleUpdate(row) {
        this.reset();
        const id = row.id || this.ids
        surrenderDetail(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改退保摊回信息";
        });
      },
      /** 提交按钮 */
      submitForm: function() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.id != undefined) {
              editSurrender(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addSurrender(this.form).then(response => {
                this.$modal.msgSuccess("新增成功");
                this.open = false;
                this.getList();
              });
            }
          }
        });
      },
      /** 删除按钮操作 */
      handleDelete(row) {
        const ids = row.id || this.ids;
        this.$modal.confirm('是否确认删除账单编号为"' + row.accountId + '"的数据项？').then(function() {
          return delSurrender(ids);
        }).then(() => {
          this.getList();
          this.$modal.msgSuccess("删除成功");
        }).catch(() => {});
      },
      /** 导出按钮操作 */
      handleExport() {
        this.download('huida-reinsurance/system/dict/type/export', {
          ...this.queryParams
        }, `type_${new Date().getTime()}.xlsx`)
      },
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
