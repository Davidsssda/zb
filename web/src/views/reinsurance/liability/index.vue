<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="83px">
      <el-form-item label="产品编码" prop="productCode">
        <el-input
          v-model="queryParams.productCode"
          placeholder="请输入产品编码"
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
      <el-form-item label="责任编码" prop="liabilityCode">
        <el-input
          v-model="queryParams.liabilityCode"
          placeholder="请输入责任编码"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>

      <el-form-item label="责任状态" prop="liabilityStatus">
        <el-select
          v-model="queryParams.liabilityStatus"
          placeholder="责任状态"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.sys_public_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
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
      <el-table-column label="产品编码" align="center" prop="productCode" :show-overflow-tooltip="true" />
      <el-table-column label="责任名称" align="center" prop="liabilityName" :show-overflow-tooltip="true" />
      <el-table-column label="责任编码" align="center" prop="liabilityCode" :show-overflow-tooltip="true" />
      <el-table-column label="责任状态" align="center" prop="liabilityStatus" >
        <template slot-scope="scope">
          <dict-tag :options="dict.type.sys_public_status" :value="scope.row.liabilityStatus"/>
        </template>
      </el-table-column>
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
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="产品编码" prop="productCode">
              <el-select v-model="form.productCode" filterable placeholder="请选择产品编码" style="width: 100%">
                <el-option
                  v-for="dict in productList"
                  :key="dict.productCode"
                  :label="dict.productCode"
                  :value="dict.productCode"
                ></el-option>
              </el-select>
              <!--<el-input v-model="form.productCode" placeholder="请输入产品编码" />-->
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="责任名称" prop="liabilityName">
              <el-input v-model="form.liabilityName" placeholder="请输入责任名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="责任编码" prop="liabilityCode">
              <el-input v-model="form.liabilityCode" placeholder="请输入责任编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="责任状态" prop="liabilityStatus">
              <el-select v-model="form.liabilityStatus" placeholder="请选择公司属性" style="width: 100%">
                <el-option
                  v-for="dict in dict.type.sys_public_status"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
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
  import { liabilityList, liabilityDetail, delLiability, addLiability, editLiability } from "../../../api/reinsurance/liability";
  import { productList} from "../../../api/reinsurance/product";

  export default {
    name: "Product",
    dicts: ['re_risk_types','sys_public_status'],
    data() {
      return {
        productList:[],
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
          liabilityName: undefined,
          productCode: undefined,
          liabilityCode: undefined,
          liabilityStatus: undefined,
          productType: undefined,
        },
        // 表单参数
        form: {},
        // 表单校验
        rules: {
          liabilityName: [
            { required: true, message: "责任名称不能为空", trigger: "blur" }
          ],
          productCode: [
            { required: true, message: "请选择产品编码", trigger: "change" }
          ],
          liabilityCode: [
            { required: true, message: "责任编码不能为空", trigger: "blur" }
          ],
          liabilityStatus: [
            { required: true, message: "请选择责任状态", trigger: "change" }
          ],

        }
      };
    },
    created() {
      this.getList();
      this.getProductList();
    },
    methods: {
      /** 查询字典类型列表 */
      getList() {
        this.loading = true;
        liabilityList(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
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
      // 取消按钮
      cancel() {
        this.open = false;
        this.reset();
      },
      // 表单重置
      reset() {
        this.form = {
          id: undefined,
          liabilityName: undefined,
          dictType: undefined,
          liabilityStatus: "0",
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
        this.getProductList()
        this.reset();
        this.open = true;
        this.title = "添加责任";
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
        liabilityDetail(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改责任信息";
        });
      },
      /** 提交按钮 */
      submitForm: function() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.id != undefined) {
              editLiability(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addLiability(this.form).then(response => {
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
        this.$modal.confirm('是否确认删除责任名称为"' + row.liabilityName + '"的数据项？').then(function() {
          return delLiability(ids);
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
