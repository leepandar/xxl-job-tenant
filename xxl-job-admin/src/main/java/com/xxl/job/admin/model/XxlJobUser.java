package com.xxl.job.admin.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * @author xuxueli 2019-05-04 16:43:12
 */
@TableName("xxl_job_user")
public class XxlJobUser {
	@TableId(type = IdType.AUTO)
	private int id;
	@TableField("tenant_id")
	private Integer tenantId;
	@TableField("username")
	private String username;		// 账号
	@TableField("password")
	private String password;		// 密码
	@TableField("token")
	private String token;			// 登录token
	@TableField("role")
	private int role;				// 角色：0-普通用户、1-管理员
	@TableField("permission")
	private String permission;		// 权限：执行器ID列表，多个逗号分割

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Integer getTenantId() {
		return tenantId;
	}

	public void setTenantId(Integer tenantId) {
		this.tenantId = tenantId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public int getRole() {
		return role;
	}

	public void setRole(int role) {
		this.role = role;
	}

	public String getPermission() {
		return permission;
	}

	public void setPermission(String permission) {
		this.permission = permission;
	}

}
