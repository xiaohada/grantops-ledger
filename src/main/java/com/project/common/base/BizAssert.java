package com.project.common.base;

import com.project.common.util.StringUtils;

/**
 * 业务断言：条件不满足时抛出 {@link BusinessException}。
 */
public final class BizAssert {

	private BizAssert() {
	}

	public static void isTrue(boolean condition, BizErrorCode errorCode, Object... args) {
		if (!condition) {
			throw new BusinessException(errorCode, args);
		}
	}

	public static void notNull(Object value, BizErrorCode errorCode, Object... args) {
		if (value == null) {
			throw new BusinessException(errorCode, args);
		}
	}

	public static void notBlank(String value, BizErrorCode errorCode, Object... args) {
		if (StringUtils.isBlank(value)) {
			throw new BusinessException(errorCode, args);
		}
	}

	public static void fail(BizErrorCode errorCode, Object... args) {
		throw new BusinessException(errorCode, args);
	}

	public static void fieldRequired(String value, String fieldLabel) {
		if (StringUtils.isBlank(value)) {
			throw new BusinessException(BizErrorCode.INTAKE_FIELD_REQUIRED, fieldLabel);
		}
	}
}
