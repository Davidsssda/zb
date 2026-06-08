package com.reinsurance.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jd.lightning.common.annotation.Log;
import com.jd.lightning.common.core.controller.BaseController;
import com.jd.lightning.common.core.domain.Result;
import com.jd.lightning.common.core.domain.entity.SysPassword;
import com.jd.lightning.common.core.domain.model.LoginUser;
import com.jd.lightning.common.enums.BusinessType;
import com.jd.lightning.common.utils.SecurityUtils;
import com.jd.lightning.framework.web.service.TokenService;
import com.jd.lightning.system.service.ISysUserService;

@RestController
@RequestMapping("/system/loginUser")
public class LoginUserController extends BaseController{
	
	@Autowired
	private TokenService tokenService;
	
	@Autowired
	private ISysUserService userService;
	
	@Log(title = "个人信息", businessType = BusinessType.UPDATE)
	@PostMapping({"/updatePwd"})
	public Result updatePwd(@RequestBody SysPassword sysPassword) {
		LoginUser loginUser = this.getLoginUser();
		String userName = loginUser.getUsername();
		String password = loginUser.getPassword();
		String oldPassword = sysPassword.getOldPassword();
		String newPassword = sysPassword.getNewPassword();
		if (!SecurityUtils.matchesPassword(oldPassword, password)) {
			return Result.error("修改密码失败，旧密码错误。"); 
		}
		if (SecurityUtils.matchesPassword(newPassword, password)) {
			return Result.error("新密码不能与旧密码相同。"); 
		}
		if (userService.resetUserPwd(userName, SecurityUtils.encryptPassword(newPassword)) > 0) {
			loginUser.getUser().setPassword(SecurityUtils.encryptPassword(newPassword));
			tokenService.setLoginUser(loginUser);
			return Result.success();
		} 
		return Result.error("");
	}
}
