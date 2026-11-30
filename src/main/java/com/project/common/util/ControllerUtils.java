package com.project.common.util;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.servlet.http.HttpServletRequest;

public final class ControllerUtils {

	private ControllerUtils() {
	}

	public static Long parseLong(Object value) {
		if (value == null) {
			return null;
		}
		String text = String.valueOf(value).trim();
		if (text.isEmpty() || "null".equalsIgnoreCase(text)) {
			return null;
		}
		return Long.valueOf(text);
	}

	public static String stringParam(Object value) {
		return value == null ? null : String.valueOf(value).trim();
	}

	public static Long parseLong(String value) {
		if (StringUtils.isBlank(value)) {
			return null;
		}
		try {
			return Long.valueOf(value.trim());
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	public static long toLong(Object value) {
		if (value == null) {
			return 0L;
		}
		if (value instanceof Number) {
			return ((Number) value).longValue();
		}
		try {
			return Long.parseLong(String.valueOf(value));
		} catch (NumberFormatException ex) {
			return 0L;
		}
	}

	public static List<Long> parseIdList(HttpServletRequest request, List<Object> idsBody) {
		List<Long> ids = new ArrayList<>();
		if (idsBody != null) {
			for (Object item : idsBody) {
				if (item != null && StringUtils.isNotBlank(String.valueOf(item))) {
					ids.add(Long.valueOf(String.valueOf(item)));
				}
			}
		}
		if (ids.isEmpty() && request != null) {
			String idstr = request.getParameter("ids");
			if (StringUtils.isNotBlank(idstr)) {
				for (String id : idstr.split(",")) {
					if (StringUtils.isNotBlank(id)) {
						ids.add(Long.valueOf(id.trim()));
					}
				}
			}
		}
		return ids;
	}

	public static Date parseDate(String value) {
		return parseDateValue(value);
	}

	public static Date parseDateValue(Object value) {
		return DateTimeUtils.parse(value);
	}

	public static String buildPeriodLabel(Date begin, Date end) {
		return DateTimeUtils.buildPeriodLabel(begin, end);
	}

	private static final Pattern TARIFF_PATTERN = Pattern.compile("(\\d+)");

	public static long parseTariffAmount(String tariff) {
		if (StringUtils.isBlank(tariff)) {
			return 0L;
		}
		Matcher matcher = TARIFF_PATTERN.matcher(tariff);
		if (matcher.find()) {
			return Long.parseLong(matcher.group(1));
		}
		return 0L;
	}

	public static String safeCsv(String value) {
		if (value == null) {
			return "";
		}
		if (value.contains(",") || value.contains("\"")) {
			return "\"" + value.replace("\"", "\"\"") + "\"";
		}
		return value;
	}

	public static boolean isEmptyUserMenuTree(Object cached) {
		if (cached == null) {
			return true;
		}
		Object children = null;
		if (cached instanceof JSONObject) {
			children = ((JSONObject) cached).get("children");
		} else if (cached instanceof Map) {
			children = ((Map<?, ?>) cached).get("children");
		} else {
			return true;
		}
		return isEmptyMenuChildren(children);
	}

	/**
	 * 兼容 Fastjson2 writeClassName 形态：["com.alibaba.fastjson2.JSONArray", [...]]。
	 * 该形态下列表 size=2 但真实菜单为空，旧逻辑会误判为非空并一直命中坏缓存。
	 */
	private static boolean isEmptyMenuChildren(Object children) {
		if (children == null) {
			return true;
		}
		if (children instanceof JSONArray) {
			return ((JSONArray) children).isEmpty();
		}
		if (children instanceof List) {
			List<?> list = (List<?>) children;
			if (list.isEmpty()) {
				return true;
			}
			if (list.size() == 2 && list.get(0) instanceof String
					&& String.valueOf(list.get(0)).contains("JSONArray")) {
				return isEmptyMenuChildren(list.get(1));
			}
			for (Object item : list) {
				if (item instanceof Map || item instanceof JSONObject) {
					return false;
				}
			}
			return true;
		}
		return true;
	}

	/** 从请求参数中解析 id/ids（兼容 JSON body 与 query） */
	public static String resolveIdsParam(java.util.Map<String, String> params) {
		if (params == null || params.isEmpty()) {
			return null;
		}
		String ids = params.get("ids");
		if (com.project.common.util.StringUtils.isBlank(ids)) {
			ids = params.get("id");
		}
		return com.project.common.util.StringUtils.isBlank(ids) ? null : ids.trim();
	}
}