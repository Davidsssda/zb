<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="98px">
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
      <el-form-item label="赔案号" prop="claimNo">
        <el-input
          v-model="queryParams.claimNo"
          placeholder="请输入赔案号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="实付号码" prop="payNo">
        <el-input
          v-model="queryParams.payNo"
          placeholder="请输入实付号码"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="出险人客户号" prop="insuredNo">
        <el-input
          v-model="queryParams.insuredNo"
          placeholder="请输入出险人客户号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="保单号" prop="contNo">
        <el-input
          v-model="queryParams.contNo"
          placeholder="请输入保单号"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="业务类型" prop="bussType">
        <el-input
          v-model="queryParams.bussType"
          placeholder="请输入业务类型"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="财务类型" prop="financeType">
        <el-input
          v-model="queryParams.financeType"
          placeholder="请输入财务类型"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="给付责任类型" prop="giveLiabilityType">
        <el-input
          v-model="queryParams.giveLiabilityType"
          placeholder="请输入给付责任类型"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="给付责任" prop="giveLiability">
        <el-input
          v-model="queryParams.giveLiability"
          placeholder="请输入给付责任"
          clearable
          style="width: 240px"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="赔付结论" prop="giveConclusion">
        <el-input
          v-model="queryParams.giveConclusion"
          placeholder="请输入赔付结论"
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
      <el-table-column label="赔案号" align="center" prop="claimNo" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="批次号" align="center" prop="batchNo" :show-overflow-tooltip="true" ></el-table-column>
      <!--<el-table-column label="数据来源" align="center" prop="source" :show-overflow-tooltip="true" ></el-table-column>-->
      <el-table-column label="实付号码" align="center" prop="payNo" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="业务类型" align="center" prop="bussType" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="子业务类型名称" align="center" prop="subBussName" :show-overflow-tooltip="true" width="120"></el-table-column>
      <el-table-column label="财务类型" align="center" prop="financeType" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="责任编码" align="center" prop="liabilityCode" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="给付责任类型" align="center" prop="giveLiabilityType" :show-overflow-tooltip="true" width="110"></el-table-column>
      <!--<el-table-column label="给付责任编码" align="center" prop="giveLiabilityCode" ></el-table-column>-->
      <el-table-column label="给付责任" align="center" prop="giveLiability" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="给付日期" align="center" prop="giveDate" width="180"></el-table-column>
      <el-table-column label="财务到帐日期" align="center" prop="financeReceiptDate" width="180"></el-table-column>
      <el-table-column label="财务确认日期" align="center" prop="financeConfirmDate" width="180"></el-table-column>
      <el-table-column label="赔付金额" align="center" prop="giveAmount" ></el-table-column>
      <!--<el-table-column label="赔付结论编码" align="center" prop="giveConclusionCode" ></el-table-column>-->
      <el-table-column label="赔付结论" align="center" prop="giveConclusion" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="保项结论" align="center" prop="insuConclusion" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="出险人客户号" align="center" prop="insuredNo" :show-overflow-tooltip="true"  width="110"></el-table-column>
      <el-table-column label="审批日期" align="center" prop="approveDate" width="180"></el-table-column>
      <el-table-column label="审核结论" align="center" prop="examineConclusion" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="审核时间" align="center" prop="examineDate" width="180"></el-table-column>
      <!--<el-table-column label="审批结论编码" align="center" prop="approveConclusionCode" ></el-table-column>-->
      <el-table-column label="审批结论" align="center" prop="approveConclusion" :show-overflow-tooltip="true" ></el-table-column>
      <el-table-column label="赔付状态" align="center" prop="giveStatus" ></el-table-column>
      <el-table-column label="结案日期" align="center" prop="endCaseDate" width="180"></el-table-column>
      <el-table-column label="案件给付类型" align="center" prop="giveType" width="110"></el-table-column>
      <el-table-column label="报案人与被保人关系" align="center" prop="reportRela" width="140"></el-table-column>
      <el-table-column label="报案人姓名" align="center" prop="reportName" width="110"></el-table-column>
      <el-table-column label="报案日期" align="center" prop="reportDate" width="180"></el-table-column>
      <el-table-column label="客户申请日期" align="center" prop="applyDate" width="180"></el-table-column>
      <el-table-column label="事故登记日期" align="center" prop="registerDate" width="180"></el-table-column>
      <el-table-column label="立案通过日期" align="center" prop="rgtPassDate" width="180"></el-table-column>
      <el-table-column label="立案日期" align="center" prop="rgtDate" width="180"></el-table-column>
      <el-table-column label="事故发生日" align="center" prop="accidentDate" width="180"></el-table-column>
      <el-table-column label="生效日期" align="center" prop="valiDate" width="180"></el-table-column>
      <el-table-column label="签单日期" align="center" prop="signDate" width="180"></el-table-column>


      <el-table-column label="销售渠道" align="center" prop="saleChnl" :show-overflow-tooltip="true" />
      <el-table-column label="管理机构" align="center" prop="manageCom" :show-overflow-tooltip="true" />
      <el-table-column label="代理机构" align="center" prop="agentCom" :show-overflow-tooltip="true" />
      <el-table-column label="险种名称" align="center" prop="riskName" :show-overflow-tooltip="true" />
      <el-table-column label="险种编号" align="center" prop="riskCode" />
      <el-table-column label="保单号" align="center" prop="polNo" :show-overflow-tooltip="true" />
      <el-table-column label="保单险种号码" align="center" prop="contNo" :show-overflow-tooltip="true" width="120"/>
      <el-table-column label="出险地点" align="center" prop="accidentSite" :show-overflow-tooltip="true" />
      <el-table-column label="被保险人姓名" align="center" prop="insuName" width="110"/>
      <el-table-column label="被保人证件类型" align="center" prop="insuIdType" width="120"/>
      <el-table-column label="被保人证件号码" align="center" prop="insuIdNo" :show-overflow-tooltip="true" width="120"/>
      <el-table-column label="etl_datatime" align="center" prop="etlDate" width="140"/>
      <el-table-column label="出险原因编码" align="center" prop="accidentReasonCode" width="110"/>
      <el-table-column label="出险原因名称" align="center" prop="accidentReasonName" width="110"/>
      <el-table-column label="账户价值" align="center" prop="insuaccValue" />
      <el-table-column label="比例" align="center" prop="scale" />
      <el-table-column label="每单分出保额" align="center" prop="reinsuranceAmount"  width="160"/>
      <el-table-column label="险种保额" align="center" prop="riskAmount" />
      <el-table-column label="摊回赔款" align="center" prop="returnClaimsAmount" width="160"/>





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
    <el-dialog :title="title" :visible.sync="open" width="750px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="120px">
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
            <el-form-item label="赔案号" prop="claimNo">
              <el-input v-model="form.claimNo" placeholder="请输入赔案号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="实付号码" prop="payNo">
              <el-input v-model="form.payNo" placeholder="请输入实付号码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="业务类型" prop="bussType">
              <el-input v-model="form.bussType" placeholder="请输入业务类型" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="子业务类型名称" prop="subBussName">
              <el-input v-model="form.subBussName" placeholder="请输入子业务类型名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="财务类型" prop="financeType">
              <el-input v-model="form.financeType" placeholder="请输入财务类型" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="责任编码" prop="liabilityCode">
              <el-input v-model="form.liabilityCode" placeholder="请输入责任编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="给付责任类型" prop="giveLiabilityType">
              <el-input v-model="form.giveLiabilityType" placeholder="请输入给付责任类型" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="给付责任编码" prop="giveLiabilityCode">
              <el-input v-model="form.giveLiabilityCode" placeholder="请输入给付责任编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="给付责任" prop="giveLiability">
              <el-input v-model="form.giveLiability" placeholder="请输入给付责任" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="给付日期" prop="giveDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.giveDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择给付日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="财务到帐日期" prop="financeReceiptDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.financeReceiptDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择财务到帐日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="财务确认日期" prop="financeConfirmDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.financeConfirmDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择财务确认日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="赔付金额" prop="giveAmount">
              <el-input v-model="form.giveAmount" type="number" class="mo-input--number"
                        placeholder="请输入赔付金额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="赔付结论编码" prop="giveConclusionCode">
              <el-input v-model="form.giveConclusionCode" placeholder="请输入赔付结论编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="赔付结论" prop="giveConclusion">
              <el-input v-model="form.giveConclusion"
                        placeholder="请输入赔付结论"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保项结论" prop="insuConclusion">
              <el-input v-model="form.insuConclusion"
                        placeholder="请输入保项结论"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出险人客户号" prop="insuredNo">
              <el-input v-model="form.insuredNo"
                        placeholder="请输入出险人客户号"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批日期" prop="approveDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.approveDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择审批日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审核结论" prop="examineConclusion">
              <el-input v-model="form.examineConclusion"
                        placeholder="请输入审核结论"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审核时间" prop="examineDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.examineDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择审核时间">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批结论编码" prop="approveConclusionCode">
              <el-input v-model="form.approveConclusionCode"
                        placeholder="请输入审批结论编码"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="审批结论" prop="approveConclusion">
              <el-input v-model="form.approveConclusion"
                        placeholder="请输入审批结论"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="赔付状态" prop="giveStatus">
              <el-input v-model="form.giveStatus"
                        placeholder="请输入赔付状态"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结案日期" prop="endCaseDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.endCaseDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择结案日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="案件给付类型" prop="giveType">
              <el-input v-model="form.giveType"
                        placeholder="请输入案件给付类型"/>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="报案人姓名" prop="reportName">
              <el-input v-model="form.reportName"
                        placeholder="请输入报案人姓名"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报案日期" prop="reportDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.reportDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择报案日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="客户申请日期" prop="applyDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.applyDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择客户申请日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="事故登记日期" prop="registerDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.registerDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择事故登记日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="立案通过日期" prop="rgtPassDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.rgtPassDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择立案通过日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="立案日期" prop="rgtDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.rgtDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择立案日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出险地点" prop="accidentSite">
              <el-input v-model="form.accidentSite"
                        placeholder="请输入出险地点"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="事故发生日期" prop="accidentDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.accidentDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择事故发生日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保单号" prop="contNo">
              <el-input v-model="form.contNo"
                        placeholder="请输入保单号"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="签单日期" prop="signDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.signDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择签单日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生效日期" prop="valiDate">
              <el-date-picker
                style="width: 100%"
                v-model="form.valiDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择生效日期">
              </el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="保单险种号码" prop="polNo">
              <el-input v-model="form.polNo"
                        placeholder="请输入保单险种号码"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种名称" prop="riskName">
              <el-input v-model="form.riskName"
                        placeholder="请输入险种名称"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种编号" prop="riskCode">
              <el-input v-model="form.riskCode"
                        placeholder="请输入险种编号"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="销售渠道" prop="saleChnl">
              <el-input v-model="form.saleChnl"
                        placeholder="请输入销售渠道"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="管理机构" prop="manageCom">
              <el-input v-model="form.manageCom"
                        placeholder="请输入管理机构"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="代理机构" prop="agentCom">
              <el-input v-model="form.agentCom"
                        placeholder="请输入代理机构"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="被保险人姓名" prop="insuName">
              <el-input v-model="form.insuName"
                        placeholder="请输入被保险人姓名"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="被保人证件类型" prop="insuIdType">
              <el-input v-model="form.insuIdType"
                        placeholder="请输入被保人证件类型"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="被保人证件类型" prop="insuIdType">
              <el-input v-model="form.insuIdType"
                        placeholder="请输入被保人证件类型"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="被保人证件号码" prop="insuIdNo">
              <el-input v-model="form.insuIdNo"
                        placeholder="请输入被保人证件号码"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="etl_datatime" prop="etlDate">
              <el-input v-model="form.etlDate"
                        placeholder="请输入etl_datatime"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出险原因编码" prop="accidentReasonCode">
              <el-input v-model="form.accidentReasonCode"
                        placeholder="请输入出险原因编码"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出险原因名称" prop="accidentReasonName">
              <el-input v-model="form.accidentReasonName"
                        placeholder="请输入出险原因名称"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark"
                        placeholder="备注"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="账户价值" prop="insuaccValue">
              <el-input v-model="form.insuaccValue" type="number" class="mo-input--number"
                        placeholder="请输入账户价值" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="比例" prop="scale">
              <el-input v-model="form.scale" type="number" class="mo-input--number"
                        placeholder="请输入比例" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="每单分出保额" prop="reinsuranceAmount">
              <el-input v-model="form.reinsuranceAmount" type="number" class="mo-input--number"
                        placeholder="请输入每单分出保额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="险种保额" prop="riskAmount">
              <el-input v-model="form.riskAmount" type="number" class="mo-input--number"
                        placeholder="请输入险种保额" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="摊回赔款" prop="returnClaimsAmount">
              <el-input v-model="form.returnClaimsAmount" type="number" class="mo-input--number"
                        placeholder="请输入摊回赔款" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报案人与被保人关系" prop="reportRela">
              <el-input v-model="form.reportRela"
                        placeholder="请输入报案人与被保人关系"/>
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
  import {addClaims, claimsDetail, claimsList, delClaims, editClaims} from "../../../api/reinsurance/claims";
  import {contractList} from "../../../api/reinsurance/contract";
  import {contractAccountList} from "../../../api/reinsurance/contractAccount";

  export default {
    name: "Product",
    dicts: ['re_risk_types','sys_public_status'],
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
          claimNo: undefined,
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
          claimNo: [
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
      this.getcontractList()
      this.getcontractAccountList()
    },
    methods: {
      /** 查询字典类型列表 */
      getList() {
        this.loading = true;
        claimsList(this.addDateRange(this.queryParams, this.dateRange)).then(response => {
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
          batchNo: "0",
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
        this.title = "添加理赔摊回信息";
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
        claimsDetail(id).then(response => {
          this.form = response.data;
          this.open = true;
          this.title = "修改理赔摊回信息";
        });
      },
      /** 提交按钮 */
      submitForm: function() {
        this.$refs["form"].validate(valid => {
          if (valid) {
            if (this.form.id != undefined) {
              editClaims(this.form).then(response => {
                this.$modal.msgSuccess("修改成功");
                this.open = false;
                this.getList();
              });
            } else {
              addClaims(this.form).then(response => {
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
        this.$modal.confirm('是否确认删除赔案号为"' + row.claimNo + '"的数据项？').then(function() {
          return delClaims(ids);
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
