package com.project.common.base;

import com.project.common.util.StringUtils;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class DataCache {

	public static final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();
	public static final String DICT_MARKER = "启用字典:";

	private DataCache() {
	}

	private static String resolveCodeType(String codeTypeOrAlias) {
		if (StringUtils.isBlank(codeTypeOrAlias)) {
			return codeTypeOrAlias;
		}
		String s = codeTypeOrAlias.trim();
		int marker = s.indexOf(DICT_MARKER);
		if (marker < 0) {
			return s;
		}
		int start = marker + DICT_MARKER.length();
		int end = s.indexOf(')', start);
		if (end <= start) {
			return s.substring(start).trim();
		}
		return s.substring(start, end).trim();
	}

	@SuppressWarnings("unchecked")
	public static Map<String, Object> getTypeMap(String codeType) {
		codeType = resolveCodeType(codeType);
		if (StringUtils.isBlank(codeType)) {
			return Collections.emptyMap();
		}
		Object val = cache.get(codeType);
		if (val instanceof Map) {
			return (Map<String, Object>) val;
		}
		return Collections.emptyMap();
	}

	public static void putTypeMap(String codeType, Map<String, Object> map) {
		codeType = resolveCodeType(codeType);
		if (StringUtils.isBlank(codeType) || map == null) {
			return;
		}
		cache.put(codeType, new ConcurrentHashMap<>(map));
	}

	/** 清空进程内字典缓存（配合启动 flush Redis） */
	public static void clearAll() {
		cache.clear();
	}

	public static String getValue(String codeType, String code) {
		return getValue(codeType, code, code);
	}

	public static String getValue(String codeType, String code, String defaultValue) {
		if (StringUtils.isBlank(codeType) || StringUtils.isBlank(code)) {
			return defaultValue;
		}
		Object value = getTypeMap(codeType).get(code);
		if (value == null || StringUtils.isBlank(String.valueOf(value))) {
			return defaultValue;
		}
		return String.valueOf(value).trim();
	}

	public static String getCode(String codeType, String label) {
		return getCode(codeType, label, label);
	}

	public static String getCode(String codeType, String label, String defaultCode) {
		if (StringUtils.isBlank(codeType) || label == null) {
			return defaultCode;
		}
		for (Map.Entry<String, Object> entry : getTypeMap(codeType).entrySet()) {
			if (label.equals(String.valueOf(entry.getValue()))) {
				return entry.getKey();
			}
		}
		return defaultCode;
	}
}