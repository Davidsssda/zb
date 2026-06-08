<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">
      <el-form-item label="合同号码" prop="reInsuranceContNo">
        <el-input
          v-model="queryParams.reInsuranceContNo"
          placeholder="请输入合同号码"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合同名称" prop="reInsuranceContName">
        <el-input
          v-model="queryParams.reInsuranceContName"
          placeholder="请输入合同名称"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="合同简称" prop="reInsuranceContTitle">
        <el-input
          v-model="queryParams.reInsuranceContTitle"
          placeholder="请输入合同简称"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="产品名称" prop="productName">
        <el-input
          v-model="queryParams.productName"
          placeholder="请输入产品名称"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="产品编码" prop="productCode">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入产品编码"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="团个性质" prop="gpFlag">
        <el-select
          v-model="queryParams.gpFlag"
          placeholder="团个性质代码"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_contract_product_gpflag"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="险类代码" prop="productType">
        <el-select
          v-model="queryParams.productType"
          placeholder="险类代码"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_product_types"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="责任代码" prop="liabilityCode">
        <el-input
          v-model="queryParams.liabilityCode"
          placeholder="请输入责任代码"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="责任名称" prop="liabilityName">
        <el-input
          v-model="queryParams.liabilityName"
          placeholder="请输入责任名称"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="分保方式" prop="reinsurMode">
        <el-select
          v-model="queryParams.reinsurMode"
          placeholder="分保方式"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_contract_product_reinsur_mode"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="再保类型" prop="reInsuranceType">
        <el-select
          v-model="queryParams.reInsuranceType"
          placeholder="再保类型"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_insurance_types"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="保险期限类型" prop="termType">
        <el-select
          v-model="queryParams.termType"
          placeholder="保险期限类型"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.re_term_types"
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
      <el-table-column label="合同号码" align="center" prop="reInsuranceContNo" :show-overflow-tooltip="true" />
      <el-table-column label="合同名称" align="center" prop="reInsuranceContName" :show-overflow-tooltip="true" />
      <el-table-column label="合同简称" align="center" prop="reInsuranceContTitle" :show-overflow-tooltip="true" />
      <el-table-column label="附约主合同号" align="center" prop="mainReInsuranceContNo" width="110px" :show-overflow-tooltip="true" />
      <el-table-column label="合同附约类型" align="center" prop="contOrAmendmentType" width="110px" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.cont_or_amendment_type" :value="scope.row.contOrAmendmentType"/>
        </template>
      </el-table-column>
      <el-table-column label="产品名称" align="center" prop="productName" :show-overflow-tooltip="true" />
      <el-table-column label="产品编码" align="center" prop="productCode" :show-overflow-tooltip="true" />
      <el-table-column label="团个性质代码" align="center" prop="gpFlag" width="110px" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_contract_product_gpflag" :value="scope.row.gpFlag"/>
        </template>
      </el-table-column>
      <el-table-column label="险类类型" align="center" prop="productType" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_risk_types" :value="scope.row.productType"/>
        </template>
      </el-table-column>
      <el-table-column label="责任名称" align="center" prop="liabilityName" :show-overflow-tooltip="true" />
      <el-table-column label="再保公司名称" align="center" prop="reinsurerName" width="110px" :show-overflow-tooltip="true" />
      <el-table-column label="再保人参与份额比例" align="center" prop="reinsuranceShare" width="140px" :show-overflow-tooltip="true" />
      <el-table-column label="分保方式" align="center" prop="reinsurMode" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_contract_product_reinsur_mode" :value="scope.row.reinsurMode"/>
        </template>
      </el-table-column>
      <el-table-column label="再保类型" align="center" prop="reInsuranceType" width="120px">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_insurance_types" :value="scope.row.reInsuranceType"/>
        </template>
      </el-table-column>
      <el-table-column label="保险期限类型" align="center" prop="termType" width="110px" :show-overflow-tooltip="true" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_term_types" :value="scope.row.termType"/>
        </template>
      </el-table-column>
      <el-table-column label="自留额" align="center" prop="retentionAmount" />
      <el-table-column label="自留比例" align="center" prop="retentionPercentage" />
      <el-table-column label="分保比例" align="center" prop="quotaSharePercentage" />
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
      <el-form ref="form" :model="form" :rules="rules" label-width="110px"  size="mini">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="合同号" prop="reInsuranceContNo">
              <!--<el-input v-model="form.reInsuranceContNo" placeholder="请输入合同号" />-->
              <el-select v-model="form.reInsuranceContNo" filterable placeholder="请选择合同" style="width: 100%">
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
            <el-form-item label="产品名称" prop="productCode">
              <el-select v-model="form.productCode" disabled @change="productCodeChange" filterable placeholder="请选择产品" style="width: 100%">
                <el-option
                  v-for="dict in productList"
                  :key="dict.productCode"
                  :label="dict.productName"
                  :value="dict.productCode"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险类代码" prop="productType">
              <el-select v-model="form.productType" placeholder="请选择险类代码" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.re_risk_types"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="责任名称" prop="liabilityCode">
              <el-select v-model="form.liabilityCode" @change="liabilityCodeChange" filterable placeholder="请选择责任" style="width: 100%">
                <el-option
                  v-for="dict in liabilityList"
                  :key="dict.liabilityCode"
                  :label="dict.liabilityName"
                  :value="dict.liabilityCode"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保类型" prop="reInsuranceType">
              <el-select v-model="form.reInsuranceType" placeholder="请选择再保类型" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.re_insurance_types"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="份额比例" prop="reinsuranceShare">
              <el-input v-model="form.reinsuranceShare" placeholder="请输入再保人参与份额比例" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分保方式" prop="reinsurMode">
              <el-select v-model="form.reinsurMode" placeholder="请选择分保方式" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.re_contract_product_reinsur_mode"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="自留比例" prop="retentionPercentage">
              <el-input v-model="form.retentionPercentage" placeholder="请输入自留比例" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分保比例" prop="quotaSharePercentage">
              <el-input v-model="form.quotaSharePercentage" placeholder="请输入分保比例" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="自留额" prop="retentionAmount">
              <el-input v-model="form.retentionAmount" placeholder="请输入自留额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保险期限类型" prop="termType">
              <el-select v-model="form.termType" placeholder="请选择保险期限类型" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.re_term_types"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="团个性质代码" prop="gpFlag">
              <el-select v-model="form.gpFlag" placeholder="请选择团个性质代码" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.re_contract_product_gpflag"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" placeholder="请输入内容"></el-input>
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
  import { contractProductList, contractProductDetail, delContractProduct, addContractProduct, editContractProduct } from "../../../api/reinsurance/contractProduct";
  import { productList, } from "../../../api/reinsurance/product";
  import { liabilityList, } from "../../../api/reinsurance/liability";
  import { contractList, } from "../../../api/reinsurance/contract";

  export default {
    name: "contractProduct",
    dicts: [
      're_risk_types',
      're_contract_product_gpflag',
      're_contract_product_reinsur_mode',
      're_insurance_types',
      're_term_types',
      'cont_or_amendment_type',
    ],
    data() {
      return {
        productList:[],
        liabilityList:[],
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
          productName: undefined,
          productCode: undefined,
          productType: undefined,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          reInsuranceContNo: [{ required: true, message: "请选择合同号", trigger: "change" }],
          reinsuranceShare: [{ required: true, message: "再保人参与份额比例不能为空", trigger: "blur" }],
          retentionPercentage: [{ required: true, message: "自留比例不能为空", trigger: "blur" }],
          quotaSharePercentage: [{ required: true, message: "分保比例不能为空", trigger: "blur" }],
          retentionAmount: [{ required: true, message: "自留额不能为空", trigger: "blur" }],

          productCode: [{ required: true, message: "请选择产品名称", trigger: "change" }],
          liabilityCode: [{ required: true, message: "请选择责任名称", trigger: "change" }],
          productType: [{ required: true, message: "请选择险类代码", trigger: "change" }],
          gpFlag: [{ required: true, message: "请选择团个性质代码", trigger: "change" }],
          reInsuranceType: [{ required: true, message: "请选择再保类型", trigger: "change" }],
          reinsurMode: [{ required: true, message: "请选择分保方式", trigger: "change" }],
          termType: [{ required: true, message: "请选择保险期限类型", trigger: "change" }],

        }
      };
    },
    created() {
      this.getList();
      this.getProductList();
      this.getLiabilityList();
      this.getContractList();
    },
    methods: {
      /** 查询字典类型列表 */
      getList() {
        this.loading = true;
        contractProductList(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
            this.typeList = response.rows;
            this.total = response.total;
            this.loading = false;
          }
        );
      },
      getProductList(){
        productList({pageNum: 1, pageSize: 9999}).then(response => {
            this.productList = response.rows;
          }
        );
      },
      getLiabilityList(){
        liabilityList({pageNum: 1, pageSize: 9999}).then(response => {
            this.liabilityList = response.rows;
          }
        );
      },
      getContractList(){
        contractList({pageNum: 1, pageSize: 9999}).then(response => {
            this.contractList = response.rows;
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
          "reInsuranceContNo": "",
          "productCode": "",
          "productName": "",
          "gpFlag": "",
          "productType": "",
          "liabilityCode": "",
          "liabilityName": "",
          "reinsuranceShare": '',
          "reinsurMode": "",
          "reInsuranceType": "",
          "termType": "",
          "retentionAmount": '',
          "retentionPercentage": '',
          "quotaSharePercentage": '',
          "remark": ""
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
        this.title = "添加产品";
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
        contractProductDetail(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改产品信息";
        });
      },
      productCodeChange(val){
        this.form.productName = this.productList.find(i=>{ return val = i.productCode}).productName
      },
      contractCodeChange(val){
        this.form.reinsuranceContName = this.contractList.find(i=>{ return val = i.reinsuranceContNo}).reinsuranceContName
      },

      liabilityCodeChange(val){
        let data = this.liabilityList.find(i=>{ return val = i.liabilityCode})
        this.form.productCode = data.productCode
        this.form.liabilityName = data.liabilityName
        this.productCodeChange(data.productCode)
      },

      /** 提交按钮 */
      submitForm: function() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            let data = JSON.parse(JSON.stringify(this.form))
            data.retentionPercentage = +data.retentionPercentage
            data.quotaSharePercentage = +data.quotaSharePercentage
            data.retentionAmount = +data.retentionAmount
            if (this.form.id != undefined) {
              editContractProduct(data).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addContractProduct(data).then(response => {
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
        this.$modal.confirm('是否确认删除产品名称为"' + row.productName + '"的数据项？').then(function() {
          return delContractProduct(ids);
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
