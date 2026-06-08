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
      <el-form-item label="险种名称" prop="riskName">
        <el-input
          v-model="queryParams.riskName"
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
      <!--<el-table-column label="数据来源" align="center" prop="source" :show-overflow-tooltip="true" >-->
        <!--<template slot-scope="scope">-->
          <!--<dict-tag :options="dict.type.re_account_data_source" :value="scope.row.source"/>-->
        <!--</template>-->
      <!--</el-table-column>-->
      <el-table-column label="合同号" align="center" prop="contNo" :show-overflow-tooltip="true" />
      <el-table-column label="保单号" align="center" prop="polNo" :show-overflow-tooltip="true" />
      <el-table-column label="险种编码" align="center" prop="riskCode" :show-overflow-tooltip="true" />
      <el-table-column label="险种名称" align="center" prop="riskName" :show-overflow-tooltip="true" />
      <el-table-column label="险种生效日期" align="center" prop="valiDate" width="180"></el-table-column>
      <el-table-column label="被保险人性别" align="center" prop="insuSex" width="100">
        <template slot-scope="scope">
          <span v-if="scope.row.insuSex == 1">女</span>
          <span v-if="scope.row.insuSex === 0||scope.row.insuSex === '0'">男</span>
        </template>
      </el-table-column>
      <el-table-column label="被保人出生日期" align="center" prop="insuBirthday" width="180"></el-table-column>
      <el-table-column label="被保人证件号码" align="center" prop="insuIdNo" :show-overflow-tooltip="true" width="120"/>
      <el-table-column label="投保年龄" align="center" prop="insuAge" />
      <el-table-column label="险种保额" align="center" prop="amount" />
      <el-table-column label="标准保费" align="center" prop="premium" />
      <el-table-column label="险种保费" align="center" prop="riskPremium" />
      <el-table-column label="累计总保费" align="center" prop="totalPremium" width="90"/>
      <el-table-column label="保险期间单位" align="center" prop="insuYearFlag" width="110"/>
      <el-table-column label="保险期间数量" align="center" prop="insuYear" width="110"/>
      <el-table-column label="缴费频率" align="center" prop="payIntv" />
      <el-table-column label="缴费期间单位" align="center" prop="payendYearFlag" width="110"/>
      <el-table-column label="缴费期间数量" align="center" prop="payendYear" width="110"/>
      <el-table-column label="合同状态代码" align="center" prop="contStatus" width="110"/>
      <el-table-column label="险种状态代码" align="center" prop="riskStatus" width="110"/>
      <el-table-column label="险种状态代码原因" align="center" prop="riskStatusReason" width="125"/>
      <el-table-column label="险种状态开始时间" align="center" prop="riskStartDate" width="125"/>
      <el-table-column label="实际销售渠道" align="center" prop="saleChnl" width="110"/>
      <el-table-column label="销售方式" align="center" prop="sellType" />
      <el-table-column label="职业类别" align="center" prop="occupationType" />
      <el-table-column label="加费金额" align="center" prop="addMoney" />
      <el-table-column label="保单年度" align="center" prop="policyYear" />
      <el-table-column label="期初准备金" align="center" prop="initReserve" width="90"/>
      <el-table-column label="风险保额" align="center" prop="riskAmount" />
      <el-table-column label="自留额" align="center" prop="retentionAmount" />
      <el-table-column label="当前年龄" align="center" prop="currentAge" />
      <el-table-column label="再保公司" align="center" prop="reinsurerName" />
      <el-table-column label="是否免增值税1" align="center" prop="exemptVatFlag" width="110"/>
      <el-table-column label="每单分出保额" align="center" prop="reinsuranceAmount" width="110"/>
      <el-table-column label="再保费率" align="center" prop="reinsuranceRate" />
      <el-table-column label="账单期判断" align="center" prop="periodFlag" width="90"/>
      <el-table-column label="再保费" align="center" prop="reinsurancePremium" width="150"/>
      <el-table-column label="再保佣金" align="center" prop="reinsuranceCommssion" />
      <el-table-column label="分保费比例" align="center" prop="reinsuranceScale"  width="90"/>
      <el-table-column label="实际再保费" align="center" prop="actualReinsurancePremium"  width="90"/>
      <el-table-column label="实际再保佣金" align="center" prop="actualReinsuranceCommssion"  width="110"/>
      <el-table-column label="再保费率死亡" align="center" prop="reinsuranceMortality" width="150"/>
      <el-table-column label="再保费率二三次重疾，轻症" align="center" prop="reinsuranceSecondMortality" width="190"/>
      <el-table-column label="风险保额二三次重疾，轻症" align="center" prop="riskAmountSecond" width="190"/>
      <el-table-column label="备注" align="center" prop="remark" />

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
    <el-dialog :title="title" :visible.sync="open" width="800px" append-to-body>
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
            <el-form-item label="合同号" prop="contNo">
              <el-input v-model="form.contNo" placeholder="请输入合同号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="批次号" prop="batchNo">
              <el-input v-model="form.batchNo" placeholder="请输入批次号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保单号" prop="polNo">
              <el-input v-model="form.polNo" placeholder="请输入保单号" />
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
            <el-form-item label="实际销售渠道" prop="saleChnl">
              <el-input v-model="form.saleChnl"
                        placeholder="请输入实际销售渠道" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销售方式" prop="sellType">
              <el-input v-model="form.sellType"
                        placeholder="请输入销售方式" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职业类别" prop="sellType">
              <el-input v-model="form.sellType"
                        placeholder="请输入职业类别" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="加费金额" prop="addMoney">
              <el-input v-model="form.addMoney" type="number" class="mo-input--number"
                        placeholder="请输入加费金额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保单年度" prop="policyYear">
              <el-input v-model="form.policyYear" type="number" class="mo-input--number"
                        placeholder="请输入保单年度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="期初准备金" prop="initReserve">
              <el-input v-model="form.initReserve" type="number" class="mo-input--number"
                        placeholder="请输入期初准备金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="风险保额" prop="riskAmount">
              <el-input v-model="form.riskAmount" type="number" class="mo-input--number"
                        placeholder="请输入风险保额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="自留额" prop="retentionAmount">
              <el-input v-model="form.retentionAmount" type="number" class="mo-input--number"
                        placeholder="请输入自留额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="当前年龄" prop="currentAge">
              <el-input v-model="form.currentAge" type="number" class="mo-input--number"
                        placeholder="请输入当前年龄" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="再保公司" prop="reinsurerName">
              <el-input v-model="form.reinsurerName"
                        placeholder="请输入再保公司" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否免增值税1" prop="exemptVatFlag">
              <el-input v-model="form.exemptVatFlag"
                        placeholder="请输入是否免增值税1" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="每单分出保额" prop="reinsuranceAmount">
              <el-input v-model="form.reinsuranceAmount" type="number" class="mo-input--number"
                        placeholder="请输入每单分出保额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保费率" prop="reinsuranceRate">
              <el-input v-model="form.reinsuranceRate" type="number" class="mo-input--number"
                        placeholder="请输入再保费率" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账单期判断" prop="periodFlag">
              <el-input v-model="form.periodFlag"
                        placeholder="请输入账单期判断" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保费" prop="reinsurancePremium">
              <el-input v-model="form.reinsurancePremium" type="number" class="mo-input--number"
                        placeholder="请输入再保费" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保佣金" prop="reinsuranceCommssion">
              <el-input v-model="form.reinsuranceCommssion" type="number" class="mo-input--number"
                        placeholder="请输入再保佣金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分保费比例" prop="reinsuranceScale">
              <el-input v-model="form.reinsuranceScale" type="number" class="mo-input--number"
                        placeholder="请输入分保费比例" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际再保费" prop="actualReinsurancePremium">
              <el-input v-model="form.actualReinsurancePremium" type="number" class="mo-input--number"
                        placeholder="请输入实际再保费" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实际再保佣金" prop="actualReinsuranceCommssion">
              <el-input v-model="form.actualReinsuranceCommssion" type="number" class="mo-input--number"
                        placeholder="请输入实际再保佣金" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保费率死亡" prop="reinsuranceMortality">
              <el-input v-model="form.reinsuranceMortality" type="number" class="mo-input--number"
                        placeholder="请输入再保费率死亡" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="再保费率二三次重疾，轻症" prop="reinsuranceSecondMortality">
              <el-input v-model="form.reinsuranceSecondMortality" type="number" class="mo-input--number"
                        placeholder="请输入再保费率二三次重疾，轻症" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="风险保额二三次重疾，轻症" prop="riskAmountSecond">
              <el-input v-model="form.riskAmountSecond" type="number" class="mo-input--number"
                        placeholder="风险保额二三次重疾，轻症" />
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
  import { accountCommissionList, accountCommissionDetail, delAcountCommission, addAcountCommission, editAcountCommission } from "../../../api/reinsurance/commission";
  import { contractList } from "../../../api/reinsurance/contract";
  import { contractAccountList } from "../../../api/reinsurance/contractAccount";

  export default {
    name: "Product",
    dicts: [
      're_account_data_source',
    ],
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
          batchNo: undefined,
          contNo: undefined,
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
          contNo: [
            { required: true, message: "请选择产品类型", trigger: "change" }
          ],
          batchNo: [
            { required: true, message: "请选择批次号", trigger: "change" }
          ],

        }
      };
    },
    created() {
      this.getList();
      this.getcontractList();
      this.getcontractAccountList();
    },
    methods: {
      /** 查询字典类型列表 */
      getList() {
        this.loading = true;
        accountCommissionList(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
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
        this.title = "添加佣金明细";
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
        accountCommissionDetail(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改佣金明细";
        });
      },
      /** 提交按钮 */
      submitForm: function() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.id != undefined) {
              editAcountCommission(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addAcountCommission(this.form).then(response => {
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
          return delAcountCommission(ids);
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
