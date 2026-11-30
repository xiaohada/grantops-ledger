package com.project.common.base;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

@Builder
@Data
public class ResultCode implements Serializable {
	private static final long serialVersionUID = -6269841958947880397L;
	public int code;
	private String msg;
	public static final ResultCode SUCCESS = dispose(ResultCodeEnum.SUCCESS);
	public static final ResultCode ERROR = dispose(ResultCodeEnum.ERROR);
	public static final ResultCode SERVER_ERROR = dispose(ResultCodeEnum.SERVER_ERROR);
	public static final ResultCode PARAM_ERROR = dispose(ResultCodeEnum.PARAM_ERROR);
	public static final ResultCode SYS_REDIRECT = dispose(ResultCodeEnum.REDIRECT);
	public static final ResultCode AUTH_PERMISSION = dispose(ResultCodeEnum.AUTH_PERMISSION);
	public static final ResultCode ACCOUNT_ERROR = dispose(ResultCodeEnum.ACCOUNT_ERROR);
	public static final ResultCode ACCOUNT_LOCKED = dispose(ResultCodeEnum.ACCOUNT_LOCKED);
	public static final ResultCode ACCOUNT_LOGINOUT = dispose(ResultCodeEnum.ACCOUNT_LOGINOUT);
	public static final ResultCode NOT_FOUND = dispose(ResultCodeEnum.NOT_FOUND);
	public static final ResultCode NETWORK_ERROR = dispose(ResultCodeEnum.NETWORK_ERROR);
	public static final ResultCode DATABASE_ERROR = dispose(ResultCodeEnum.DATABASE_ERROR);
	public static final ResultCode TIMEOUT_ERROR = dispose(ResultCodeEnum.TIMEOUT_ERROR);
	public static final ResultCode THIRD_PARTY_ERROR = dispose(ResultCodeEnum.THIRD_PARTY_ERROR);
	public static final ResultCode UNKNOWN_ERROR = dispose(ResultCodeEnum.UNKNOWN_ERROR);
	public static final ResultCode USER_NOT_FOUND = dispose(ResultCodeEnum.USER_NOT_FOUND);
	public static final ResultCode USER_EXISTS = dispose(ResultCodeEnum.USER_EXISTS);
	public static final ResultCode USER_REGISTER_FAILED = dispose(ResultCodeEnum.USER_REGISTER_FAILED);
	public static final ResultCode USER_UPDATE_FAILED = dispose(ResultCodeEnum.USER_UPDATE_FAILED);
	public static final ResultCode USER_DELETE_FAILED = dispose(ResultCodeEnum.USER_DELETE_FAILED);
	public static final ResultCode USER_PASSWORD_ERROR = dispose(ResultCodeEnum.USER_PASSWORD_ERROR);
	public static final ResultCode USER_PASSWORD_EXPIRED = dispose(ResultCodeEnum.USER_PASSWORD_EXPIRED);
	public static final ResultCode USER_SESSION_EXPIRED = dispose(ResultCodeEnum.USER_SESSION_EXPIRED);
	public static final ResultCode USER_TOKEN_INVALID = dispose(ResultCodeEnum.USER_TOKEN_INVALID);
	public static final ResultCode USER_TOKEN_EXPIRED = dispose(ResultCodeEnum.USER_TOKEN_EXPIRED);
	public static final ResultCode PERMISSION_DENIED = dispose(ResultCodeEnum.PERMISSION_DENIED);
	public static final ResultCode API_PERMISSION_UNCONFIGURED = dispose(ResultCodeEnum.API_PERMISSION_UNCONFIGURED);
	public static final ResultCode PERMISSION_CREATE_FAILED = dispose(ResultCodeEnum.PERMISSION_CREATE_FAILED);
	public static final ResultCode PERMISSION_UPDATE_FAILED = dispose(ResultCodeEnum.PERMISSION_UPDATE_FAILED);
	public static final ResultCode PERMISSION_DELETE_FAILED = dispose(ResultCodeEnum.PERMISSION_DELETE_FAILED);
	public static final ResultCode ROLE_NOT_FOUND = dispose(ResultCodeEnum.ROLE_NOT_FOUND);
	public static final ResultCode ROLE_EXISTS = dispose(ResultCodeEnum.ROLE_EXISTS);
	public static final ResultCode ROLE_CREATE_FAILED = dispose(ResultCodeEnum.ROLE_CREATE_FAILED);
	public static final ResultCode ROLE_UPDATE_FAILED = dispose(ResultCodeEnum.ROLE_UPDATE_FAILED);
	public static final ResultCode ROLE_DELETE_FAILED = dispose(ResultCodeEnum.ROLE_DELETE_FAILED);
	public static final ResultCode ROLE_PERMISSION_BIND_FAILED = dispose(ResultCodeEnum.ROLE_PERMISSION_BIND_FAILED);
	public static final ResultCode BUSINESS_OPERATION_FAILED = dispose(ResultCodeEnum.BUSINESS_OPERATION_FAILED);
	public static final ResultCode RESOURCE_NOT_FOUND = dispose(ResultCodeEnum.RESOURCE_NOT_FOUND);
	public static final ResultCode RESOURCE_EXISTS = dispose(ResultCodeEnum.RESOURCE_EXISTS);
	public static final ResultCode RESOURCE_CREATE_FAILED = dispose(ResultCodeEnum.RESOURCE_CREATE_FAILED);
	public static final ResultCode RESOURCE_UPDATE_FAILED = dispose(ResultCodeEnum.RESOURCE_UPDATE_FAILED);
	public static final ResultCode RESOURCE_DELETE_FAILED = dispose(ResultCodeEnum.RESOURCE_DELETE_FAILED);
	public static final ResultCode DATA_VALIDATION_FAILED = dispose(ResultCodeEnum.DATA_VALIDATION_FAILED);
	public static final ResultCode DATA_INTEGRITY_ERROR = dispose(ResultCodeEnum.DATA_INTEGRITY_ERROR);
	public static final ResultCode TRANSACTION_FAILED = dispose(ResultCodeEnum.TRANSACTION_FAILED);
	public static final ResultCode SERVICE_UNAVAILABLE = dispose(ResultCodeEnum.SERVICE_UNAVAILABLE);
	public static final ResultCode RATE_LIMIT_EXCEEDED = dispose(ResultCodeEnum.RATE_LIMIT_EXCEEDED);

	public static ResultCode dispose(ResultCodeEnum codeEnum) {
		return ResultCode.builder().code(codeEnum.getCode()).msg(codeEnum.getMessage()).build();
	}

	public ResultCode(int code, String msg) {
		this.code = code;
		this.msg = msg;
	}

	enum ResultCodeEnum {
		SUCCESS(200, "成功请求!"),
		REDIRECT(301, "重定向"),
		NOT_FOUND(404, "请求资源未找到"),
		PARAM_ERROR(405, "参数错误!"),
		ERROR(400, "请求失败!"),
		SERVER_ERROR(500, "服务器内部错误"),
		AUTH_PERMISSION(509, "需要权限验证许可"),
		ACCOUNT_LOGINOUT(1302, "登录令牌已注销,请重新登录"),
		ACCOUNT_ERROR(1304, "用户账号或密码错误"),
		ACCOUNT_LOCKED(1504, "用户账号已被禁用"),
		NETWORK_ERROR(408, "网络连接错误!"),
		DATABASE_ERROR(501, "数据库操作错误"),
		TIMEOUT_ERROR(408, "请求超时!"),
		THIRD_PARTY_ERROR(502, "第三方服务错误"),
		UNKNOWN_ERROR(599, "未知错误!"),
		USER_NOT_FOUND(1001, "用户不存在"),
		USER_EXISTS(1002, "用户已存在"),
		USER_REGISTER_FAILED(1003, "用户注册失败!"),
		USER_UPDATE_FAILED(1004, "用户更新失败!"),
		USER_DELETE_FAILED(1005, "用户删除失败!"),
		USER_PASSWORD_ERROR(1006, "密码错误!"),
		USER_PASSWORD_EXPIRED(1007, "密码已过期"),
		USER_SESSION_EXPIRED(1008, "会话已过期"),
		USER_TOKEN_INVALID(1009, "令牌无效!"),
		USER_TOKEN_EXPIRED(1010, "令牌已过期"),
		PERMISSION_DENIED(2001, "权限不足，请联系管理员开通对应功能"),
		PERMISSION_CREATE_FAILED(2002, "权限创建失败!"),
		PERMISSION_UPDATE_FAILED(2003, "权限更新失败!"),
		PERMISSION_DELETE_FAILED(2004, "权限删除失败!"),
		ROLE_NOT_FOUND(2005, "角色不存在"),
		ROLE_EXISTS(2006, "角色已存在"),
		ROLE_CREATE_FAILED(2007, "角色创建失败!"),
		ROLE_UPDATE_FAILED(2008, "角色更新失败!"),
		ROLE_DELETE_FAILED(2009, "角色删除失败!"),
		ROLE_PERMISSION_BIND_FAILED(2010, "角色权限绑定失败!"),
		API_PERMISSION_UNCONFIGURED(2011, "该功能暂未开通访问权限，请联系管理员处理"),
		BUSINESS_OPERATION_FAILED(3001, "业务操作失败!"),
		RESOURCE_NOT_FOUND(3002, "资源不存在"),
		RESOURCE_EXISTS(3003, "资源已存在"),
		RESOURCE_CREATE_FAILED(3004, "资源创建失败!"),
		RESOURCE_UPDATE_FAILED(3005, "资源更新失败!"),
		RESOURCE_DELETE_FAILED(3006, "资源删除失败!"),
		DATA_VALIDATION_FAILED(3007, "数据验证失败!"),
		DATA_INTEGRITY_ERROR(3008, "数据完整性错误"),
		TRANSACTION_FAILED(3009, "事务处理失败!"),
		SERVICE_UNAVAILABLE(3010, "服务暂时不可用"),
		RATE_LIMIT_EXCEEDED(429, "请求过于频繁，请稍后再试"),
		;

		private Integer code;
		private String message;

		ResultCodeEnum(Integer code, String msg) {
			this.code = code;
			this.message = msg;
		}

		public Integer getCode() {
			return code;
		}

		public String getMessage() {
			return message;
		}
	}

	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}
}