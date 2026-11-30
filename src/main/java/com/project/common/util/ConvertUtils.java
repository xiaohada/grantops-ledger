package com.project.common.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;

/**
 * 通用类型与请求参数转换（Controller / Service 层共用）。
 */
public final class ConvertUtils {

	private static final Pattern DIGIT_PATTERN = Pattern.compile("(\\d+)");

	private ConvertUtils() {
	}

	public static String trimToNull(Object value) {
		if (value == null) {
			return null;
		}
		String text = String.valueOf(value).trim();
		return text.isEmpty() ? null : text;
	}

	public static Long toLongObject(String value) {
		String text = trimToNull(value);
		if (text == null) {
			return null;
		}
		try {
			return Long.valueOf(text);
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	public static long toLong(Object value, long defaultValue) {
		if (value == null) {
			return defaultValue;
		}
		if (value instanceof Number number) {
			return number.longValue();
		}
		try {
			return Long.parseLong(String.valueOf(value).trim());
		} catch (NumberFormatException ex) {
			return defaultValue;
		}
	}

	public static long toLong(Object value) {
		return toLong(value, 0L);
	}

	public static List<Long> parseIdList(HttpServletRequest request, List<Object> idsBody) {
		List<Long> ids = new ArrayList<>();
		if (idsBody != null) {
			idsBody.stream().map(item -> item == null ? null : String.valueOf(item)).map(ConvertUtils::toLongObject)
					.filter(Objects::nonNull).forEach(ids::add);
		}
		if (ids.isEmpty() && request != null) {
			String idstr = request.getParameter("ids");
			if (StringUtils.isNotBlank(idstr)) {
				Arrays.stream(idstr.split(",")).map(ConvertUtils::toLongObject).filter(Objects::nonNull)
						.forEach(ids::add);
			}
		}
		return ids;
	}

	public static long parseFirstDigit(String text) {
		if (StringUtils.isBlank(text)) {
			return 0L;
		}
		var matcher = DIGIT_PATTERN.matcher(text);
		return matcher.find() ? Long.parseLong(matcher.group(1)) : 0L;
	}

	public static long parseTariffAmount(String tariff) {
		return parseFirstDigit(tariff);
	}

	@SuppressWarnings("unchecked")
	public static List<Map<String, Object>> parseAttachmentList(Map<String, Object> body) {
		if (body == null || body.get("attachments") == null) {
			return List.of();
		}
		Object raw = body.get("attachments");
		if (!(raw instanceof List<?> list)) {
			return List.of();
		}
		return list.stream().filter(Map.class::isInstance).map(item -> (Map<String, Object>) item).toList();
	}
}
