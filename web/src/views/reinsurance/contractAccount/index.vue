<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="83px">
      <el-form-item label="账单号" prop="accountId">
        <el-input
          v-model="queryParams.accountId"
          placeholder="请输入账单号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合同号码" prop="reInsuranceContNo">
        <el-input
          v-model="queryParams.reInsuranceContNo"
          placeholder="请输入合同号码"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="账单日期">
        <el-date-picker
          v-model="dateRange"
          style="width: 240px"
          value-format="yyyy-MM-dd"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
        ></el-date-picker>
      </el-form-item>
      <el-form-item label="货币代码" prop="currency">
        <el-select
          v-model="queryParams.currency"
          placeholder="货币代码"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.account_currency_abc_code"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="账单状态" prop="accountStatus">
        <el-select
          v-model="queryParams.accountStatus"
          placeholder="账单状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_account_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="结算状态" prop="pairingStatus">
        <el-select
          v-model="queryParams.pairingStatus"
          placeholder="结算状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_account_pairing_status"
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
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
        >新增</el-button>
      </el-col>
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
      <el-button
        type="info"
        plain
        icon="el-icon-upload2"
        size="mini"
        @click="handleImport"
      >导入</el-button>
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
      <el-table-column label="交易编码" align="center" prop="transactionNo" :show-overflow-tooltip="true" />
      <el-table-column label="保险机构代码" align="center" prop="companyCode" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="账单号" align="center" prop="accountId" :show-overflow-tooltip="true" />
      <el-table-column label="账单起期" align="center" prop="accountingPeriodfrom" width="180"></el-table-column>
      <el-table-column label="账单止期" align="center" prop="accountingPeriodto" width="180"></el-table-column>
      <el-table-column label="再保公司名称" align="center" prop="reinsurerName" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="合同号码" align="center" prop="reInsuranceContNo" :show-overflow-tooltip="true" />
      <el-table-column label="合同名称" align="center" prop="reInsuranceContName" :show-overflow-tooltip="true" />
      <el-table-column label="货币代码" align="center" prop="currency" ></el-table-column>
      <el-table-column label="分保费" align="center" prop="reinsurancePremium" :show-overflow-tooltip="true" />
      <el-table-column label="分保佣金率" align="center" prop="reinsuranceCommssionRate" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="分保佣金" align="center" prop="reinsuranceCommssionRate" :show-overflow-tooltip="true" />
      <el-table-column label="退回分保费" align="center" prop="returnReinsurancePremium" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="退回分保佣金" align="center" prop="returnReinsuranceCommssion" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="摊回退保金" align="center" prop="returnSurrenderPay" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="摊回理赔款" align="center" prop="returnClaimPay" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="摊回满期金" align="center" prop="returnMaturity" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="摊回年金" align="center" prop="returnAnnuity" :show-overflow-tooltip="true" />
      <el-table-column label="摊回生存金" align="center" prop="returnLivBene" :show-overflow-tooltip="true" width="100"/>
      <el-table-column label="账单状态" align="center" prop="accountStatus" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_account_status" :value="scope.row.accountStatus"/>
        </template>
      </el-table-column>
      <el-table-column label="结算状态" align="center" prop="pairingStatus" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_account_pairing_status" :value="scope.row.pairingStatus"/>
        </template>
      </el-table-column>
      <el-table-column label="结算日期" align="center" prop="pairingDate" width="180"></el-table-column>
      <el-table-column label="结算汇率" align="center" prop="currentRate" :show-overflow-tooltip="true" />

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
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true" />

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
      <el-form ref="form" :model="form" :rules="rules" label-width="100px" size="mini">
        <el-row :gutter="10">
          <!--<el-col :span="12">-->
            <!--<el-form-item label="账单号" prop="accountId">-->
              <!--<el-input v-model="form.accountId" placeholder="请输入账单号" />-->
            <!--</el-form-item>-->
          <!--</el-col>-->
          <el-col :span="12">
            <el-form-item label="合同号码" prop="reInsuranceContNo">
              <el-select v-model="form.reInsuranceContNo" filterable placeholder="请选择合同号码" style="width: 100%">
                <el-option
                  v-for="dict in contractList"
                  :key="dict.reinsuranceContNo"
                  :label="dict.reinsuranceContNo"
                  :value="dict.reinsuranceContNo"
                ></el-option>
              </el-select>
              <!--<el-input v-model="form.reInsuranceContNo" placeholder="请输入合同号码" />-->
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账单起期" prop="accountingPeriodfrom">
              <el-date-picker
                style="width: 100%"
                v-model="form.accountingPeriodfrom"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择账单起期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账单止期" prop="accountingPeriodto">
              <el-date-picker
                style="width: 100%"
                v-model="form.accountingPeriodto"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择账单止期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="货币代码" prop="currency">
              <el-select v-model="form.currency" placeholder="请选择公司属性" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.account_currency_abc_code"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分保费" prop="reinsurancePremium">
              <el-input v-model="form.reinsurancePremium" type="number" class="mo-input--number" placeholder="请输入分保费" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分保佣金率" prop="reinsuranceCommssionRate">
              <el-input v-model="form.reinsuranceCommssionRate" type="number" class="mo-input--number"   placeholder="请输入分保佣金率" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分保佣金" prop="reinsuranceCommssion">
              <el-input v-model="form.reinsuranceCommssion" type="number" class="mo-input--number"  placeholder="请输入分保佣金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="退回分保费" prop="returnReinsurancePremium">
              <el-input v-model="form.returnReinsurancePremium"  type="number" class="mo-input--number"
                        placeholder="请输入退回分保费" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="退回分保佣金" prop="returnReinsuranceCommssion">
              <el-input v-model="form.returnReinsuranceCommssion" type="number" class="mo-input--number"
                        placeholder="请输入退回分保佣金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="摊回退保金" prop="returnSurrenderPay">
              <el-input v-model="form.returnSurrenderPay" type="number" class="mo-input--number"
                        placeholder="请输入摊回退保金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="摊回理赔款" prop="returnClaimPay">
              <el-input v-model="form.returnClaimPay" type="number" class="mo-input--number"
                        placeholder="请输入摊回理赔款" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="摊回满期金" prop="returnMaturity">
              <el-input v-model="form.returnMaturity" type="number" class="mo-input--number"
                        placeholder="请输入摊回满期金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="摊回年金" prop="returnAnnuity">
              <el-input v-model="form.returnAnnuity" type="number" class="mo-input--number"
                        placeholder="请输入摊回年金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="摊回满期金" prop="returnLivBene">
              <el-input v-model="form.returnLivBene" type="number" class="mo-input--number"
                        placeholder="请输入摊回生存金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账单状态" prop="accountStatus">
              <el-select v-model="form.accountStatus" placeholder="请选择账单状态" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.re_account_status"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结算状态" prop="pairingStatus">
              <el-select v-model="form.pairingStatus" placeholder="请选择结算状态" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.re_account_pairing_status"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结算日期" prop="pairingDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.pairingDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择结算日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结算汇率" prop="currentRate">
              <el-input v-model="form.currentRate" type="number" class="mo-input--number"
                        placeholder="请输入结算汇率" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
    <!-- 添加或修改参数配置对话框 -->
    <el-dialog title="账单导入" :visible.sync="openUpload" width="750px" append-to-body>
      <el-form ref="form" :model="uploadData" label-width="115px" size="mini">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="操作类型" prop="type">
              <el-select v-model="uploadData.type" @change="typeChange" placeholder="请选择操作类型" style="width: 100%">
                <el-option :value="0" label="新建账单"></el-option>
                <el-option :value="1" label="在原账单追加"></el-option>
                <el-option :value="2" label="覆盖原账单"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账单编号" prop="accountId">
              <el-select v-model="uploadData.accountId" :disabled="accountIdDis" filterable placeholder="请选择账单" style="width: 100%">
                <el-option
                  v-for="dict in uploadList"
                  :key="dict.accountId"
                  :label="dict.accountId"
                  :value="dict.accountId"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="合同号码" prop="reInsuranceContNo" v-if="uploadData.type === 0">
              <el-select v-model="uploadData.reInsuranceContNo" filterable placeholder="请选择合同号码" style="width: 100%">
                <el-option
                  v-for="dict in contractList"
                  :key="dict.reinsuranceContNo"
                  :label="dict.reinsuranceContNo"
                  :value="dict.reinsuranceContNo"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="附件上传" >
              <el-upload ref="upload" action="#" :auto-upload="false" class="upload-demo"
                         :file-list="fileList" accept=".xls,.xlsx"
                         :multiple="false" :on-change="uploadChange" :on-remove="uploadRemove">
                <el-button size="small" type="text">点击上传</el-button>
              </el-upload>
            </el-form-item>
          </el-col>

        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitUpload">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import { contractAccountList, contractAccountDetail, delContractAccount, addContractAccount, editContractAccount, importData } from "../../../api/reinsurance/contractAccount";
  import { contractList } from "../../../api/reinsurance/contract";

  export default {
    name: "contractAccount",
    dicts: [
      're_account_status',
      're_account_pairing_status',
      'account_currency_abc_code'
    ],
    data() {
      return {
        openUpload:false,
        uploadData:{
          type:'',
          accountId:'',
          file:'',
          reinsuranceContNo:''
        },
        fileList:[],
        accountIdDis:true,
        uploadList:[],
        contractList:[],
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
          currency: undefined,
          accountStatus: undefined,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {

          reInsuranceContNo: [
            { required: true, message: "请选择合同号码", trigger: "change" }
          ],
          accountStatus: [
            { required: true, message: "请选择账单状态", trigger: "change" }
          ],
          currency: [
            { required: true, message: "请选择货币代码", trigger: "change" }
          ],
          pairingStatus: [
            { required: true, message: "请选择结算状态", trigger: "change" }
          ],
          accountingPeriodfrom: [
            { required: true, message: "请选择账单起期", trigger: "change" }
          ],
          accountingPeriodto: [
            { required: true, message: "请选择账单止期", trigger: "change" }
          ],

        }
      };
    },
    created() {
      this.getList();
      this.getcontractList();
    },
    methods: {
      /** 查询字典类型列表 */
      getList() {
        this.loading = true;
        contractAccountList(this.addDateRange(this.queryParams, this.dateRange,'accountingPeriodfrom','accountingPeriodto')).then(response => {
            this.typeList = response.rows;
            this.total = response.total;
            this.loading = false;
          }
        );
      },
      getcontractList() {
        this.loading = true;
        contractList({pageNum: 1, pageSize: 9999}).then(response => {
            this.contractList = response.rows;
          }
        );
      },

      // 取消按钮
      cancel() {
        this.open = false;
        this.openUpload = false;
        this.reset();
      },
      // 表单重置
      reset() {
        this.form = {
          "reInsuranceContNo": "",
          "accountingPeriodfrom": "",
          "accountingPeriodto": "",
          "currency": "",
          "reinsurancePremium": "",
          "reinsuranceCommssionRate": "",
          "reinsuranceCommssion": "",
          "returnReinsurancePremium": "",
          "returnReinsuranceCommssion": "",
          "returnSurrenderPay": "",
          "returnClaimPay": "",
          "returnMaturity": "",
          "returnAnnuity": "",
          "returnLivBene": "",
          "accountStatus": "",
          "pairingStatus": "",
          "pairingDate": "",
        };
        this.uploadData={
          type:'',
          accountId:'',
          file:''
        }
        this.fileList=[]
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
        this.title = "添加账单";
      },
      /** 导入按钮操作 */
      handleImport() {
        this.openUpload = true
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
        contractAccountDetail(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改账单信息";
        });
      },
      /** 提交按钮 */
      submitForm: function() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            let data = JSON.parse(JSON.stringify(this.form))
            let ary = [
              'reinsurancePremium',
              'reinsuranceCommssionRate',
              'reinsuranceCommssion',
              'returnReinsurancePremium',
              'returnReinsuranceCommssion',
              'returnSurrenderPay',
              'returnClaimPay',
              'returnMaturity',
              'returnAnnuity',
              'returnLivBene',
              'currentRate',
            ]
            ary.forEach(i=>{data[i] = +data[i]})
            if (this.form.id != undefined) {
              editContractAccount(data).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addContractAccount(data).then(response => {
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
        this.$modal.confirm('是否确认删除账单号为"' + row.accountId + '"的数据项？').then(function() {
          return delContractAccount(ids);
        }).then(() => {
          this.getList();
          this.$modal.msgSuccess("删除成功");
        }).catch(() => {});
      },
      submitUpload(){
        if(this.uploadData.type !== 0 && !this.uploadData.accountId){
          this.$message.error('请选择账单')
          return
        }
        if(this.uploadData.type === 0 && !this.uploadData.reinsuranceContNo){
          this.$message.error('请选择合同号码')
          return
        }
        if(!this.uploadData.file){
          this.$message.error('请上传附件')
          return
        }
        const formData = new FormData()
        formData.append('file', this.uploadData.file)
        formData.append('type', this.uploadData.type)
        formData.append('accountId', this.uploadData.accountId)
        importData(formData).then(response => {
          this.$modal.msgSuccess("导入成功");
          this.openUpload = false;
          this.getList();
        });
      },
      typeChange(val){
        if(val !== 0){
          this.accountIdDis = false
          contractAccountList({pageNum:1,pageSize:99999}).then(response => {this.uploadList = response.rows;});
        }else {
          this.uploadData.accountId = ''
          this.accountIdDis = true
        }
      },
      uploadChange(file, fileList) {
        this.uploadData.file = file.raw
        if (fileList.length > 1) {
          fileList.splice(0, 1)
        }
        this.fileList = fileList
      },
      uploadRemove() {
        this.uploadData.file = null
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
