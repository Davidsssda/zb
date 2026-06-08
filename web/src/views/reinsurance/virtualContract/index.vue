<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="100px">

      <el-form-item label="虚拟合同名称" prop="virtualCode">
        <el-select v-model="queryParams.virtualCode" placeholder="请输入虚拟合同名称" clearable filterable>
          <el-option v-for="item in virtualCodeList" :key="item.virtualCode"
            :label="item.virtualCode + ' ' + item.virtualName" :value="item.virtualCode" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态:" prop="status">
        <el-select clearable v-model="queryParams.status" placeholder="请选择状态">
          <el-option v-for="(item, index) in dict.type.re_virtual_status" :label="item.label" :value="+item.value"
            :key="index + 'a'" />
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
          v-hasPermi="['reinsurance:virtualContract:add']">新增</el-button>
      </el-col>

      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport"
          v-hasPermi="['reinsurance:virtualContract:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="virtualContractList">
      <!-- <el-table-column label="序号" align="center" prop="id" /> -->
      <el-table-column label="合同编码" align="center" prop="virtualCode" />
      <el-table-column label="合同名称" align="center" prop="virtualName" width="200" />
      <el-table-column label="分保份额" align="center" prop="shareRatio" width="150" />
      <el-table-column label="合同生效日期" align="center" prop="effectiveDate" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.effectiveDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="合同终止日期" align="center" prop="expiredDate" width="150">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.expiredDate, '{y}-{m}-{d}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="合同状态" align="center" prop="status">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.re_virtual_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="操作人" align="center" prop="updateBy" width="100"/>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" fixed="right" width="200px">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)"
            v-hasPermi="['reinsurance:virtualContract:edit']">修改</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)"
            v-hasPermi="['reinsurance:virtualContract:remove']">删除</el-button>
          <el-button size="mini" type="text" icon="el-icon-view"  @click="navLiability(scope.row)" >
           方案查看
          </el-button>

        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize"
      @pagination="getList" />

    <!-- 添加或修改虚拟合同对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" inline label-width="100px">
        <el-form-item label="合同编码：" prop="virtualCode" v-if="form.id" >
          <el-input v-model="form.virtualCode" placeholder="请输入合同编码" style="width: 220px;" :disabled="form.id" />
        </el-form-item>
        <el-form-item label="合同名称：" prop="virtualName" >
          <el-input v-model="form.virtualName" placeholder="请输入合同名称" style="width: 220px;"/>
        </el-form-item>
        <el-form-item label="生效日期：" prop="effectiveDate" v-if="!form.id">
          <el-date-picker clearable v-model="form.effectiveDate" type="date" value-format="yyyy-MM-dd"
            placeholder="请选择生效日期">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="终止日期：" prop="expiredDate" v-if="!form.id">
          <el-date-picker clearable v-model="form.expiredDate" type="date" value-format="yyyy-MM-dd"
            placeholder="请选择终止日期">
          </el-date-picker>
        </el-form-item>

        <el-form-item label="合同状态：" prop="status">
          <el-select v-model="form.status" placeholder="请选择合同状态：" style="width: 220px;">
            <el-option v-for="(item, index) in dict.type.re_virtual_status" :label="item.label" :value="+item.value"
              :key="index + 'a'" />
          </el-select>

        </el-form-item>

        <el-row>
          <el-divider v-if="!form.id"></el-divider>
          <el-button @click="addField" plain icon="el-icon-plus" size="mini" v-if="!form.id">增加</el-button>
          <el-button @click="delField" plain icon="el-icon-delete" size="mini" v-if="!form.id">删除</el-button>
        </el-row>

        <el-table v-loading="loading" :data="form.virtualCompanyDTOList" border
          style="width: 100%;padding:10px;margin-top: 10px;" ref="multipleTable" :row-class-name="tableRowClassName">
          <el-table-column type="selection" width="55" align="center" v-if="!form.id"/>
          <el-table-column label="序号" width="100" align="center" type="index"  />
          <el-table-column label="再保公司" width="390" align="center" prop="companyId" >
            <template slot-scope="scope">
              <el-select v-model="scope.row.companyId" placeholder="请输入再保公司" clearable filterable style="width: 340px;" :disabled="form.id">
                <el-option v-for="item in companyCodeList" :key="item.companyCode"
                  :label="item.companyCode + ' ' + item.companyName" :value="item.id" />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="分保份额 (%)" width="150" align="center" prop="cedeoutScale">
            <template slot-scope="scope">
              <el-input-number v-model="scope.row.cedeoutScale" :max="100" :min="1" :controls="false"
                style="width: 100px;" :disabled="form.id"></el-input-number>
            </template>
          </el-table-column>

        </el-table>

      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listVirtualContract, getVirtualContract, delVirtualContract, getVirtualCodeList, addVirtualContract, updateVirtualContract, getCompanyCodeList } from "@/api/reinsurance/virtualContract";

export default {
  name: "VirtualContract",
  dicts: [
    're_virtual_status',
  ],
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      virtualCodeList: [],
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 虚拟合同表格数据
      virtualContractList: [],
      companyCodeList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        status: 0,
        virtualCode: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        // virtualCode: [
        //   { required: true, message: "虚拟合同编码不能为空", trigger: "blur" }
        // ],
        virtualName: [
          { required: true, message: "虚拟合同名称不能为空", trigger: "blur" }
        ],
        companyCode: [
          { required: true, message: "再保公司不能为空", trigger: "blur" }
        ],
        cedeoutScale: [
          { required: true, message: "分保份额不能为空", trigger: "blur" }
        ],
        effectiveDate: [
          { required: true, message: "生效日期不能为空", trigger: "blur" }
        ],
        expiredDate: [
          { required: true, message: "终止日期不能为空", trigger: "blur" }
        ],
        status: [
          { required: true, message: "合同状态不能为空", trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();
    this.getVirtualCodeList();
    this.getCompanyCodeList();
  },
  methods: {

    // 跳转
    navLiability(row) {
      this.$router.push({
        path: '/cedeoutInfo/programme',
        query: {
          virtualCode: row.virtualCode,
        }
      })
    },

    getCompanyCodeList() {
      getCompanyCodeList().then(response => {
        this.companyCodeList = response.data;
      });
    },

    /** 查询虚拟合同列表 */
    getList() {
      this.loading = true;
      listVirtualContract(this.queryParams).then(response => {
        this.virtualContractList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    getVirtualCodeList() {
      getVirtualCodeList().then(response => {
        this.virtualCodeList = response.data;
      });
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        id: null,
        batchNo: null,
        version: null,
        cedeoutScale: null,
        companyCode: null,
        virtualId: null,
        virtualCode: null,
        virtualName: null,
        shareRatio: null,
        signDate: null,
        effectiveDate: null,
        expiredDate: null,
        status: 0,
        remark: null,
        isDel: null,
        createBy: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        virtualCompanyDTOList: [],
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
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    // handleSelectionChange(selection) {
    //   this.ids = selection.map(item => item.id)
    //   this.single = selection.length!==1
    //   this.multiple = !selection.length
    // },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加虚拟合同";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getVirtualContract(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改虚拟合同";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateVirtualContract(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
              this.getVirtualCodeList();
              this.getCompanyCodeList();
            });
          } else {
            addVirtualContract(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
              this.getVirtualCodeList();
              this.getCompanyCodeList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$modal.confirm('是否确认删除虚拟合同编号为"' + row.virtualCode + '"的数据项？').then(function () {
        return delVirtualContract(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => { });
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('/huida-reinsurance/reinsurance/virtual/contract/export', {
        ...this.queryParams
      }, `virtualContract_${new Date().getTime()}.xlsx`)
    },
    //获取勾选上的行rowIndex下标
    tableRowClassName({ row, rowIndex }) {
      row.row_index = rowIndex + 1;
    },

    addField() {
      this.form.virtualCompanyDTOList.push({
        companyId: null,
        cedeoutScale: null
      })
    },
    delField() {
      var d = this.form.virtualCompanyDTOList
      this.$refs.multipleTable.selection.forEach((Ele, index) => {
        for (var i = 0; i < d.length; i++) {
          var t = d[i].row_index;
          if (t == Ele.row_index) {
            d.splice(i, 1);
          }
        }
      });
    }

  }
};
</script>
<style lang="scss" scoped>
.el-row {
  margin-bottom: 20px;

  &:last-child {
    margin-bottom: 0;
  }
}

.el-col {
  border-radius: 4px;
}

.bg-purple-dark {
  background: #99a9bf;
}

.bg-purple {
  background: #d3dce6;
}

.bg-purple-light {
  background: #e5e9f2;
}

.grid-content {
  border-radius: 4px;
  min-height: 36px;
}

.row-bg {
  padding: 10px 0;
  background-color: #f9fafc;
}
</style>
