<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="130px">
      <el-form-item label="算法类型" prop="formulaType">
        <el-select v-model="queryParams.formulaType" placeholder="请选择算法类型" clearable filterable size="small">
          <el-option v-for="i in dict.type.formula_type" :label="i.label" :value="i.value" :key="i.value"></el-option>
          <template v-if="formulaBigType == 3">
            <el-option v-for="i in dict.type.formula_type_other" :label="i.label" :value="i.value" :key="i.value"></el-option>
          </template>
        </el-select>
      </el-form-item>
      <el-form-item label="公式名称" prop="formulaName">
        <el-input v-model="queryParams.formulaName" placeholder="请输入公式名称" clearable size="small"></el-input>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd">新增公式</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" >导出</el-button>
      </el-col>
    </el-row>
    <!-- <el-tabs v-model="formulaBigType" @tab-click="handleClick"> -->
      <!-- <el-tab-pane label="风险保额计算公式" name="1"></el-tab-pane> -->
     <!-- <el-tab-pane label="非风险保额计算公式" name="2"></el-tab-pane> -->
    <!-- </el-tabs> -->
    <el-table v-loading="loading" v-if="showtable" :data="formulaList" @selection-change="handleSelectionChange">
      <!-- <el-table-column type="selection" width="55" align="center" /> -->
      <el-table-column label="序号" align="center" width="55">
        <template slot-scope="scope">
          {{(queryParams.pageNum - 1) * queryParams.pageSize + scope.$index + 1}}
        </template>
      </el-table-column>
      <el-table-column label="公式编码" align="center" prop="formulaCode" min-width="150"/>
      <el-table-column label="公式名称" align="center" prop="formulaName" min-width="250"/>
      <el-table-column label="算法类型" align="center" prop="formulaType" min-width="100">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.formula_type" :value="scope.row.formulaType"/>
          <dict-tag :options="dict.type.formula_type_other" :value="scope.row.formulaType"/>
        </template>
      </el-table-column>
      <el-table-column label="分出方式" v-if="formulaBigType == 3" align="center" prop="cedeoutWay">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_cedeout_way" :value="scope.row.cedeoutWay"/>
        </template>
      </el-table-column>
      <el-table-column label="分出模式" v-if="formulaBigType == 3" align="center" prop="cedeoutMode" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_cedeout_mode" :value="scope.row.cedeoutMode"/>
        </template>
      </el-table-column>
      <el-table-column label="交费方式" v-if="formulaBigType == 3" align="center" prop="payIntv">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.cont_pay_intv" :value="scope.row.payIntv"/>
        </template>
      </el-table-column>
      <el-table-column label="再保项目" v-if="formulaBigType == 3" lign="center" prop="reinsuranceProject">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.formula_reinsurance_project" :value="scope.row.reinsuranceProject"/>
        </template>
      </el-table-column>

      <el-table-column label="公式" align="center" prop="formulaText" min-width="250px" show-overflow-tooltip/>
      <el-table-column label="公式描述" align="center" prop="formulaDesc" min-width="300px"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="150">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row,true)"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleUpdate(scope.row,false)"
          >查看</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="deleteItem(scope.row)"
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
    <tinymce
      ref="editor"
      v-model="msg"
      :title="title"
      :tinymceDia="tinymceDia"
      :isShowRule="isShowRule"
      :disabled="!isAdd"
      @close="tinymceDia = false"
      @onClick="onClick"
      @confirm="tingConfirm"
      :paramsList="paramsList"
    >
    <h3 style="margin-top: 0">基础配置：</h3>
      <el-form ref="form" :model="form" :rules="rules" inline size="mini">
        <el-form-item label="公式名称"  prop="formulaName" >
          <el-input v-model="form.formulaName" :disabled="!isAdd" placeholder="请输入公式名称" clearable sizi="small" style="width:182.5px"/>
        </el-form-item>
        <!-- <el-form-item label="公式英文" prop="formulaCode">
          <el-input v-model="form.formulaCode" :disabled="!isAdd" placeholder="请输入备注" clearable size="small" style="width:182.5px"/>
        </el-form-item> -->
        <el-form-item label="算法类型" prop="formulaType" v-if="this.formulaBigType == 3">
          <el-select v-model="form.formulaType" :disabled="!isAdd" placeholder="请选择算法类型" clearable filterable size="small" style="width:182.5px">
            <el-option v-for="i in dict.type.formula_type" :label="i.label" :value="i.value" :key="i.value"></el-option>
            <el-option v-for="i in dict.type.formula_type_other" :label="i.label" :value="i.value" :key="i.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="算法类型" prop="formulaType" v-else>
          <el-select v-model="form.formulaType" :disabled="!isAdd" placeholder="请选择算法类型" clearable filterable size="small" style="width:182.5px">
            <el-option v-for="i in dict.type.formula_type" :label="i.label" :value="i.value" :key="i.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="业务类型" prop="busiType">
          <el-select v-model="form.busiType" :disabled="!isAdd" placeholder="请选择业务类型" clearable filterable size="small" style="width:182.5px">
            <el-option v-for="i in dict.type.risk_liability_business_type" :label="i.label" :value="+i.value" :key="i.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分出方式" prop="cedeoutWay" v-if="this.formulaBigType == 3">
          <el-select v-model="form.cedeoutWay" :disabled="!isAdd" placeholder="请选择分出方式" clearable filterable size="small" style="width:182.5px">
            <el-option v-for="i in dict.type.re_cedeout_way" :label="i.label" :value="+i.value" :key="i.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="交费方式" prop="payIntv" v-if="this.formulaBigType == 3">
          <el-select v-model="form.payIntv" :disabled="!isAdd" placeholder="请选择交费方式" clearable filterable size="small" style="width:182.5px">
            <el-option v-for="i in dict.type.cont_pay_intv" :label="i.label" :value="i.value" :key="i.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="分出模式" prop="cedeoutMode" v-if="this.formulaBigType == 3">
          <el-select v-model="form.cedeoutMode" :disabled="!isAdd" placeholder="请选择分出模式" clearable filterable size="small" style="width:182.5px">
            <el-option v-for="i in dict.type.re_cedeout_mode" :label="i.label" :value="+i.value" :key="i.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="再保项目" prop="reinsuranceProject" v-if="this.formulaBigType == 3">
          <el-select v-model="form.reinsuranceProject" :disabled="!isAdd" placeholder="请选择再保项目" clearable filterable size="small" style="width:182.5px">
            <el-option v-for="i in dict.type.formula_reinsurance_project" :label="i.label" :value="+i.value" :key="i.value"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="释义" prop="formulaDesc" label-width="78px" >
          <el-input v-model="form.formulaDesc" :disabled="!isAdd" placeholder="请输入释义" clearable size="small" style="width:182.5px"/>
        </el-form-item>
      </el-form>
      <h3 v-show="isShowRule" style="margin-top: 0">公式配置：</h3>
    </tinymce>
  </div>
</template>

<script>
import { updateFormula, addFormula, detailFormula,  deleteFormula, listFormula,} from "@/api/reinsurance/formula";
import { listItem } from "@/api/reinsurance/formulaItem";
import tinymce from "@/components/Formula/editTiny.vue";

export default {
  name:"Formula",
  components: {
    tinymce,
  },
  dicts: [
    'formula_type',
    'formula_type_other',
    're_cedeout_mode',
    'cont_pay_intv',
    'risk_liability_business_type',
    'formula_reinsurance_project',
    're_cedeout_mode',
    're_cedeout_way',
  ],
  data(){
    return{
      formulaList:[],
      showtable: true,
      isAdd: false,
      title: '',
      loading: false,
      showSearch: true,
      msg: "",
      isShowRule: true,
      tinymceDia: false,
      total:0,
      queryParams:{
        formulaType:null,
        formulaName:null,
        pageNum:1,
        pageSize:10
      },
      form:{
      },
      rules:{
        formulaName: [{ required: true, trigger: "blur", message: "请输入公式名称" }],
        formulaCode: [{ required: true, trigger: "blur", message: "请输入公式英文" }],
        formulaDesc: [{ required: true, trigger: "blur", message: "请输入释义" }],
        formulaType: [{ required: true, trigger: "change", message: "请选择算法类型" }],
        busiType: [{ required: true, trigger: "change", message: "请选择业务类型" }],
        cedeoutWay: [{ required: true, trigger: "change", message: "请选择分出方式" }],
        payIntv: [{ required: true, trigger: "change", message: "请选择交费方式" }],
        cedeoutMode: [{ required: true, trigger: "change", message: "请选择分出模式" }],
        reinsuranceProject: [{ required: true, trigger: "change", message: "请选择再保项目" }],
      },
      formulaBigType:null,
      paramsList: [
        {
          type: "SUBJECT",
          name: "计算项",
          props: {
            label: "itemName",
            value: "itemCode",
            id: "", //非树形结构数据不传id
            parentId: "",
          },
          treeDataSource: [],
          nodeDiyContent: {
            type: "",
          },
        },
      ],
    }
  },
  created(){
    this.getList()
    this.getItemList()
  },
  methods:{
    /** 查询公式列表 */
    getItemList() {
      listItem({pageNum:1,pageSize:9999}).then(response => {
        this.paramsList[0].treeDataSource = response.rows;
      });
    },
    /** 查询公式列表 */
    getList() {
      this.loading = true;
      listFormula({...this.queryParams,formulaBigType:this.formulaBigType}).then(response => {
        this.formulaList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    handleClick(){
      this.showtable = false
      setTimeout(() => {
        this.showtable = true
      }, 1);
      this.queryParams.formulaType = ''
      this.queryParams.formulaName= ''
      this.resetQuery()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    handleAdd(){
      this.title ="新增公式"
      this.tinymceDia = true
      this.isAdd =true
      this.reset();
    },
    handleUpdate(row,bol){
      this.title =bol?"修改公式":"查看公式"
      this.isAdd =bol
      this.reset();
      this.msg =''
      detailFormula(row.id).then(res=>{
        this.tinymceDia = true
        this.form = res.data
        setTimeout(() => {
          this.msg = this.form.formulaRichText;
        }, 1);
        console.log(res)
      })
    },
    // 表单重置
    reset() {
      this.$refs.editor.clear()
      this.form = {
        formulaName: null,
        formulaCode: null,
        formulaType: null,
        busiType: null,
        cedeoutWay: null,
        payIntv: null,
        cedeoutMode: null,
        reinsuranceProject: null,
        formulaDesc: null,
        status: 0,
      };
      this.resetForm("form");
    },
    deleteItem(row,bol){
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除公式编码为"' + row.formulaCode + '"的数据项？').then(function () {
        return deleteFormula(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => { });
    },
    handleSelectionChange(){},
    onClick() {},
    tingConfirm(data) {
      if (
        !data.calculationFormula ||
        !data.calculationUser ||
        !data.calculationFormulaText
      ) {
        this.$message.error("请先完公式配置！");
        return;
      }
      console.log(data)
      this.$refs["form"].validate((valid) => {
        if (valid) {
          this.form.formulaValue = data.calculationFormula;
          this.form.formulaText = data.calculationUser;
          this.form.formulaRichText = data.calculationFormulaText;
          if(this.form.id){
            updateFormula(this.form).then((response) => {
              this.tinymceDia = false;
              this.$message.success('已修改公式')
              this.getList()
            });
          }else{
            addFormula({...this.form,formulaBigType:this.formulaBigType}).then((response) => {
              this.$message.success('新增公式成功')
              this.getList()
              this.tinymceDia = false;
            });
          }

        }
      });
    },
     /** 导出按钮操作 */
      handleExport() {
        this.download('huida-reinsurance/reinsurance/formula/export', {
          ...this.queryParams,formulaBigType:this.formulaBigType
        }, `formula_${new Date().getTime()}.xlsx`)
      }
  }
}
</script>

<style lang="scss" scoped>
  .right-button{
    margin-bottom: -39px;
    padding-top: 5px;
    float: right;
    position: relative;
    z-index: 1;
  }
</style>>
