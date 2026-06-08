package com.reinsurance.controller;

import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.constant.Constants;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.exception.job.TaskException;
import com.jd.lightning.common.utils.StringUtils;
import com.jd.lightning.quartz.domain.SysJob;
import com.jd.lightning.quartz.service.ISysJobService;
import com.jd.lightning.quartz.util.CronUtils;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping({"/reinsurance/job"})
public class JobController extends BaseController {
    @Autowired
    private ISysJobService jobService;

    public JobController() {
    }
    @PreAuthorize("@ss.hasPermi('monitor:job:add')")
    @Log(
            title = "定时任务",
            businessType = BusinessType.INSERT
    )
    @PostMapping
    public Result add(@RequestBody SysJob job) throws SchedulerException, TaskException {
        if (!CronUtils.isValid(job.getCronExpression())) {
            return this.error("新增任务'" + job.getJobName() + "'失败，Cron表达式不正确");
        } else if (StringUtils.containsIgnoreCase(job.getInvokeTarget(), "rmi:")) {
            return this.error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'rmi'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[]{"ldap:", "ldaps:"})) {
            return this.error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'ldap(s)'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[]{"http://", "https://"})) {
            return this.error("新增任务'" + job.getJobName() + "'失败，目标字符串不允许'http(s)'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), Constants.JOB_ERROR_STR)) {
            return this.error("新增任务'" + job.getJobName() + "'失败，目标字符串存在违规");
        } else {
            job.setCreateBy(this.getUsername());
            return this.toAjax(this.jobService.insertJob(job));
        }
    }

    @PreAuthorize("@ss.hasPermi('monitor:job:edit')")
    @Log(
            title = "定时任务",
            businessType = BusinessType.UPDATE
    )
    @PutMapping
    public Result edit(@RequestBody SysJob job) throws SchedulerException, TaskException {
        if (!CronUtils.isValid(job.getCronExpression())) {
            return this.error("修改任务'" + job.getJobName() + "'失败，Cron表达式不正确");
        } else if (StringUtils.containsIgnoreCase(job.getInvokeTarget(), "rmi:")) {
            return this.error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'rmi'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[]{"ldap:", "ldaps:"})) {
            return this.error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'ldap(s)'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), new String[]{"http://", "https://"})) {
            return this.error("修改任务'" + job.getJobName() + "'失败，目标字符串不允许'http(s)'调用");
        } else if (StringUtils.containsAnyIgnoreCase(job.getInvokeTarget(), Constants.JOB_ERROR_STR)) {
            return this.error("修改任务'" + job.getJobName() + "'失败，目标字符串存在违规");
        } else {
            job.setUpdateBy(this.getUsername());
            return this.toAjax(this.jobService.updateJob(job));
        }
    }
}