package com.project.common.base;

import java.util.Locale;

/**
 * 统一屏蔽异常信息中的 SQL / JDBC 细节，避免泄露表结构或语句。
 */
public final class ExceptionMessageUtils {

	private ExceptionMessageUtils() {
	}

	public static boolean isSensitiveTechnicalMessage(String message) {
		if (message == null || message.isEmpty()) {
			return false;
		}
		String lower = message.toLowerCase(Locale.ROOT);
		return lower.contains("sql") || lower.contains("jdbc") || lower.contains("preparedstatement")
				|| lower.contains("bad grammar") || lower.contains("syntax error") || lower.contains("mysql")
				|| lower.contains("oracle") || lower.contains("postgresql") || lower.contains("nested exception")
				|| lower.contains("from ") || lower.contains("select ") || lower.contains("insert ")
				|| lower.contains("update ") || lower.contains("delete ");
	}

	public static boolean hasSensitiveCause(Throwable throwable) {
		Throwable current = throwable;
		while (current != null) {
			if (isSensitiveTechnicalMessage(current.getMessage())) {
				return true;
			}
			current = current.getCause();
		}
		return false;
	}

	public static String sanitizeClientMessage(String message, String fallback) {
		if (isSensitiveTechnicalMessage(message) || message == null || message.isEmpty()) {
			return fallback;
		}
		return message;
	}
}
