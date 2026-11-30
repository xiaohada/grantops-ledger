package com.project.common.base;

import cn.org.rapid_framework.page.Page;

import java.io.Serializable;

public class Result<T> implements Serializable {
	private static final long serialVersionUID = -3960261604608758516L;
	private Boolean success;
	private Integer code;
	private T data;
	private String message;
	/** 前端分支键（如 NEED_COUNSELOR_VERIFY），与用户可读 message 分离 */
	private String bizKey;

	public Result() {
		this.code = 200;
		this.success = true;
	}

	public Result(String message, T obj) {
		this.code = 200;
		this.data = obj;
		this.success = true;
		this.message = message;
	}

	public Result(boolean success, String message) {
		this.success = success;
		if (success) {
			this.code = 200;
		} else {
			this.code = 500;
		}
		this.message = message;
	}

	public Result(ResultCode resultCode) {
		this.success = false;
		this.code = resultCode.getCode();
		this.message = resultCode.getMsg();
	}

	public static <T> Result<T> success() {
		return new Result<>();
	}

	public static <T> Result<T> success(T data) {
		return new Result<T>("OK", data);
	}

	public static <T> Result<T> success(String message, T data) {
		return new Result<T>(message, data);
	}

	public static <T> Result<ListRange<T>> page(Page<T> data) {
		ListRange<T> result = new ListRange<T>();
		result.setRows(data.getResult());
		result.setTotal(data.getTotalCount());
		result.setSuccess(true);
		result.setMessage("OK");
		return new Result<>("OK", result);
	}

	public static <T> Result<T> failure(ResultCode resultCode) {
		return new Result<T>(resultCode);
	}

	public static <T> Result<T> failure(BizErrorCode errorCode, Object... args) {
		Result<T> result = new Result<>(false, errorCode.format(args));
		result.setCode(errorCode.getCode());
		if (errorCode.getClientKey() != null && !errorCode.getClientKey().isEmpty()) {
			result.setBizKey(errorCode.getClientKey());
		}
		return result;
	}

	public static Result<String> failure(String message) {
		return new Result<String>(false, message);
	}

	public static Result<String> success(String message) {
		return new Result<String>(true, message);
	}

	public Boolean getSuccess() {
		return success;
	}

	public void setSuccess(Boolean success) {
		this.success = success;
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getBizKey() {
		return bizKey;
	}

	public void setBizKey(String bizKey) {
		this.bizKey = bizKey;
	}

	@Override
	public String toString() {
		return "HttpResult{" + "success=" + success + ", code=" + code + ", data=" + data + ", message='" + message
				+ "', bizKey='" + bizKey + '\'' + '}';
	}

}