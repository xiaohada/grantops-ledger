package com.project.common.base;

/**
 * 统一业务异常，配合 {@link BizErrorCode} 使用。
 */
public class BusinessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final BizErrorCode errorCode;
	private final String displayMessage;

	public BusinessException(BizErrorCode errorCode, Object... args) {
		super(errorCode.resolveMessage(args));
		this.errorCode = errorCode;
		this.displayMessage = errorCode.format(args);
	}

	public BusinessException(BizErrorCode errorCode, Throwable cause, Object... args) {
		super(errorCode.resolveMessage(args), cause);
		this.errorCode = errorCode;
		this.displayMessage = errorCode.format(args);
	}

	/** 兼容旧代码：纯字符串消息 */
	public BusinessException(String message) {
		super(message);
		this.errorCode = null;
		this.displayMessage = message;
	}

	public BusinessException(String message, Throwable cause) {
		super(message, cause);
		this.errorCode = null;
		this.displayMessage = message;
	}

	public BizErrorCode getErrorCode() {
		return errorCode;
	}

	public int getCode() {
		return errorCode != null ? errorCode.getCode() : 500;
	}

	/** 用户可读文案（toast 展示） */
	public String getDisplayMessage() {
		return displayMessage != null ? displayMessage : getMessage();
	}

	@Override
	public String getMessage() {
		return super.getMessage();
	}
}
