package com.project.common.util;

import cn.org.rapid_framework.beanutils.converter.StringConverter;
import cn.org.rapid_framework.page.PageRequest;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.project.common.base.BaseQuery;
import com.project.common.base.UserRequest;
import org.apache.commons.beanutils.BeanUtilsBean;
import org.apache.commons.beanutils.ConvertUtilsBean;
import org.apache.commons.beanutils.converters.BigDecimalConverter;
import org.apache.commons.beanutils.converters.BigIntegerConverter;
import org.apache.commons.beanutils.converters.BooleanConverter;
import org.apache.commons.beanutils.converters.DateConverter;
import org.apache.commons.beanutils.converters.DateTimeConverter;
import org.apache.commons.beanutils.converters.DoubleConverter;
import org.apache.commons.beanutils.converters.FloatConverter;
import org.apache.commons.beanutils.converters.IntegerConverter;
import org.apache.commons.beanutils.converters.LongConverter;
import org.apache.commons.beanutils.converters.ShortConverter;
import org.apache.commons.beanutils.converters.SqlDateConverter;
import org.apache.commons.beanutils.converters.SqlTimeConverter;
import org.apache.commons.beanutils.converters.SqlTimestampConverter;
import org.springframework.web.bind.ServletRequestUtils;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.WebUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

/**
 * 处理分页请求参数、请求体解析，并从 session 读取当前用户 ID。
 */
public final class PageRequertHelper {

	private PageRequertHelper() {
	}

	public static final int MAX_PAGE_SIZE = 1000;

	private static final BeanUtilsBean beanUtils = new BeanUtilsBean();

	static {
		String[] datePatterns = new String[]{"yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm:ss.SSS", "HH:mm:ss"};
		registerConverters(beanUtils.getConvertUtils(), datePatterns);
	}

	public static void registerConverters() {
		org.apache.commons.beanutils.ConvertUtils.register(new StringConverter(), String.class);
		org.apache.commons.beanutils.ConvertUtils.register(new DateConverter(null), Date.class);
		org.apache.commons.beanutils.ConvertUtils.register(new SqlDateConverter(null), java.sql.Date.class);
		org.apache.commons.beanutils.ConvertUtils.register(new SqlTimeConverter(null), Time.class);
		org.apache.commons.beanutils.ConvertUtils.register(new SqlTimestampConverter(null), Timestamp.class);
		org.apache.commons.beanutils.ConvertUtils.register(new BooleanConverter(null), Boolean.class);
		org.apache.commons.beanutils.ConvertUtils.register(new ShortConverter(null), Short.class);
		org.apache.commons.beanutils.ConvertUtils.register(new IntegerConverter(null), Integer.class);
		org.apache.commons.beanutils.ConvertUtils.register(new LongConverter(null), Long.class);
		org.apache.commons.beanutils.ConvertUtils.register(new FloatConverter(null), Float.class);
		org.apache.commons.beanutils.ConvertUtils.register(new DoubleConverter(null), Double.class);
		org.apache.commons.beanutils.ConvertUtils.register(new BigDecimalConverter(null), BigDecimal.class);
		org.apache.commons.beanutils.ConvertUtils.register(new BigIntegerConverter(null), BigInteger.class);
	}

	public static void registerConverters(ConvertUtilsBean convertUtils) {
		registerConverters(convertUtils,new String[]{"yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm:ss.SSS", "HH:mm:ss"});
	}

	public static void registerConverters(ConvertUtilsBean convertUtils, String[] datePatterns) {
		convertUtils.register(new StringConverter(), String.class);
		convertUtils.register(setPatterns(new DateConverter(null), datePatterns), Date.class);
		convertUtils.register(setPatterns(new SqlDateConverter(null), datePatterns), java.sql.Date.class);
		convertUtils.register(setPatterns(new SqlTimeConverter(null), datePatterns), Time.class);
		convertUtils.register(setPatterns(new SqlTimestampConverter(null), datePatterns), Timestamp.class);
		convertUtils.register(new BooleanConverter(null), Boolean.class);
		convertUtils.register(new ShortConverter(null), Short.class);
		convertUtils.register(new IntegerConverter(null), Integer.class);
		convertUtils.register(new LongConverter(null), Long.class);
		convertUtils.register(new FloatConverter(null), Float.class);
		convertUtils.register(new DoubleConverter(null), Double.class);
		convertUtils.register(new BigDecimalConverter(null), BigDecimal.class);
		convertUtils.register(new BigIntegerConverter(null), BigInteger.class);
	}

	public static <T extends DateTimeConverter> T setPatterns(T converter, String... patterns) {
		converter.setPatterns(patterns);
		return converter;
	}

	public static UserRequest<Map<String, Object>> createPageRequest(HttpServletRequest request,
			String defaultOrderBy) {
		UserRequest<Map<String, Object>> result = new UserRequest<>();
		result.setFilterParams(new HashMap<>());
		return bindPageRequestParameters(result, request, defaultOrderBy);
	}

	/** 分页/排序控制键，不进入 Xsql 过滤参数 */
	private static final java.util.Set<String> FILTER_NOISE = java.util.Set.of("start", "limit", "order", "ordername",
			"page", "pagesize", "sortcolumns", "_t", "timestamp", "accesstoken", "menuidlist", "filedname",
			"filedvalue");

	/** 最长前缀优先，避免 IN_ 误吃 NOTIN_ */
	public static final String[] QUERY_PREFIXES = { "NOTNULL_", "NOTIN_", "BETWEEN_", "REGEXP_", "GTE_", "LTE_",
			"NULL_", "LIKE_", "GT_", "LT_", "NE_", "IN_", "LK_", "S_" };

	public static UserRequest<Map<String, Object>> bindPageRequestParameters(
			UserRequest<Map<String, Object>> userRequest, HttpServletRequest request, String defaultOrderBy) {
		Map<String, String> params = getParameters(request);
		Map<String, String> paramsUp = getUpKeyMap(params);
		int start = getIntParameter(paramsUp, "start", 0);
		int limit = getIntParameter(paramsUp, "limit", 10);
		String sort = paramsUp.get("ORDERNAME");
		if (sort == null) {
			sort = request.getParameter("ordername");
		}

		String dir = paramsUp.get("ORDER");
		if (dir == null) {
			dir = request.getParameter("order");
		}

		String orderBy = defaultOrderBy;
		if (sort != null && dir != null) {
			orderBy = sort + " " + dir;
		}

		String field = paramsUp.get("FILEDNAME");
		String value = paramsUp.get("FILEDVALUE");
		if (StringUtils.isNotEmpty(value) && StringUtils.isNotEmpty(field)) {
			userRequest.getFilterParams().put(canonicalizeFilterKey("S_" + field), value);
		}

		Map<String, Object> filters = userRequest.getFilterParams();
		for (Map.Entry<String, String> entry : params.entrySet()) {
			String rawKey = entry.getKey();
			if (rawKey == null || isFilterNoise(rawKey)) {
				continue;
			}
			String rawVal = entry.getValue();
			if (StringUtils.isBlank(rawVal)) {
				continue;
			}
			filters.put(canonicalizeFilterKey(rawKey), rawVal);
		}
		canonicalizeFilterParams(filters);
		userRequest.setPageNumber(limit <= 0 ? 1 : start / limit + 1);
		userRequest.setPageSize(limit);
		userRequest.setSortColumns(orderBy);
		if (request.getSession().getAttribute("currentuser") != null) {
			userRequest.setUserId(request.getSession().getAttribute("currentuser").toString());
		}

		return userRequest;
	}

	private static boolean isFilterNoise(String key) {
		return FILTER_NOISE.contains(key.toLowerCase(java.util.Locale.ROOT));
	}

	/** 将过滤 Map 的键统一为 前缀大写 + 严格驼峰，in_id / IN_ID 都变成 IN_id。 */
	public static void canonicalizeFilterParams(Map<String, Object> filters) {
		if (filters == null || filters.isEmpty()) {
			return;
		}
		Map<String, Object> rewritten = new HashMap<>();
		for (Map.Entry<String, Object> entry : filters.entrySet()) {
			rewritten.put(canonicalizeFilterKey(entry.getKey()), entry.getValue());
		}
		filters.clear();
		filters.putAll(rewritten);
	}

	/**
	 * 先整体转小写，再按最长前缀切开，字段按严格驼峰：in_id、IN_ID → IN_id；lk_org_name → LK_orgName。
	 * 无前缀键保持原样，避免 {orgId} 被压成 orgid。
	 */
	public static String canonicalizeFilterKey(String key) {
		if (key == null) {
			return null;
		}
		String trimmed = key.trim();
		if (trimmed.isEmpty()) {
			return trimmed;
		}
		String lower = trimmed.toLowerCase(java.util.Locale.ROOT);
		for (String prefix : QUERY_PREFIXES) {
			String lowerPrefix = prefix.toLowerCase(java.util.Locale.ROOT);
			if (lower.startsWith(lowerPrefix) && lower.length() > lowerPrefix.length()) {
				String fieldOrig = trimmed.substring(prefix.length());
				String camelField = toCanonicalField(fieldOrig);
				if (camelField.isEmpty()) {
					continue;
				}
				return prefix + camelField;
			}
		}
		return trimmed;
	}

	/**
	 * 全大写 / 蛇形先转小写再严格驼峰；已是驼峰的保持，保证 IN_id、S_parentId 二次规范化幂等。
	 */
	private static String toCanonicalField(String fieldOrig) {
		if (fieldOrig == null || fieldOrig.isEmpty()) {
			return "";
		}
		boolean hasUnderscore = fieldOrig.indexOf('_') >= 0 || fieldOrig.indexOf('-') >= 0;
		boolean allUpper = fieldOrig.equals(fieldOrig.toUpperCase(java.util.Locale.ROOT));
		boolean allLower = fieldOrig.equals(fieldOrig.toLowerCase(java.util.Locale.ROOT));
		if (hasUnderscore || allUpper || allLower) {
			return toStrictCamel(fieldOrig.toLowerCase(java.util.Locale.ROOT));
		}
		return fieldOrig;
	}

	/** 小写蛇形 → 严格驼峰：org_name → orgName，id → id */
	public static String toStrictCamel(String lowerField) {
		if (lowerField == null || lowerField.isEmpty()) {
			return "";
		}
		String s = lowerField.replace('-', '_').replaceAll("_+", "_");
		if (s.startsWith("_")) {
			s = s.substring(1);
		}
		if (s.endsWith("_") && s.length() > 1) {
			s = s.substring(0, s.length() - 1);
		}
		if (s.isEmpty()) {
			return "";
		}
		String[] parts = s.split("_");
		StringBuilder camel = new StringBuilder(parts[0]);
		for (int i = 1; i < parts.length; i++) {
			String part = parts[i];
			if (part.isEmpty()) {
				continue;
			}
			camel.append(Character.toUpperCase(part.charAt(0)));
			if (part.length() > 1) {
				camel.append(part.substring(1));
			}
		}
		return camel.toString();
	}

	/** 规范化后的最长前缀，如 in_id / NOTIN_id → IN_ / NOTIN_ */
	public static String matchQueryPrefix(String key) {
		if (key == null) {
			return null;
		}
		String canon = canonicalizeFilterKey(key);
		for (String prefix : QUERY_PREFIXES) {
			if (canon.startsWith(prefix) && canon.length() > prefix.length()) {
				return prefix;
			}
		}
		return null;
	}

	public static void putFilter(Map<String, Object> filters, String key, Object value) {
		if (filters == null || key == null) {
			return;
		}
		filters.put(canonicalizeFilterKey(key), value);
	}

	/** 无前缀字段改为 LK_ 模糊查询，避免 buildQueryConditions 走等于 */
	public static void promoteToLike(Map<String, Object> filters, String... fields) {
		if (filters == null || fields == null) {
			return;
		}
		for (String field : fields) {
			if (field == null || !filters.containsKey(field)) {
				continue;
			}
			Object value = filters.get(field);
			if (value == null || StringUtils.isBlank(String.valueOf(value))) {
				continue;
			}
			putFilter(filters, "LK_" + field, value);
			filters.remove(field);
		}
	}

	public static String findRequestParam(HttpServletRequest request, String... keys) {
		return findStringParam(getParameters(request), keys);
	}

	public static String findStringParam(Map<String, String> params, String... keys) {
		if (params == null || keys == null) {
			return null;
		}
		for (String key : keys) {
			if (key == null) {
				continue;
			}
			String direct = params.get(key);
			if (StringUtils.isNotBlank(direct)) {
				return direct;
			}
		}
		for (String key : keys) {
			if (key == null) {
				continue;
			}
			String canon = canonicalizeFilterKey(key);
			for (Map.Entry<String, String> entry : params.entrySet()) {
				if (StringUtils.isBlank(entry.getValue())) {
					continue;
				}
				if (key.equalsIgnoreCase(entry.getKey())
						|| (canon != null && canon.equals(canonicalizeFilterKey(entry.getKey())))) {
					return entry.getValue();
				}
			}
		}
		return null;
	}

	public static Object getFilterValue(Map<String, Object> filters, String key) {
		if (filters == null || key == null) {
			return null;
		}
		if (filters.containsKey(key)) {
			return filters.get(key);
		}
		String canon = canonicalizeFilterKey(key);
		if (filters.containsKey(canon)) {
			return filters.get(canon);
		}
		for (Map.Entry<String, Object> entry : filters.entrySet()) {
			if (canon.equals(canonicalizeFilterKey(entry.getKey()))) {
				return entry.getValue();
			}
		}
		return null;
	}

	public static boolean containsFilter(Map<String, Object> filters, String key) {
		if (filters == null || key == null) {
			return false;
		}
		if (filters.containsKey(key) || filters.containsKey(canonicalizeFilterKey(key))) {
			return true;
		}
		String canon = canonicalizeFilterKey(key);
		for (String existing : filters.keySet()) {
			if (canon.equals(canonicalizeFilterKey(existing))) {
				return true;
			}
		}
		return false;
	}

	public static int getIntParameter(final Map<String, String> map, String name, int defaultValue) {
		String value = map.get(name.toUpperCase());
		if (StringUtils.isNotBlank(value)) {
			return Integer.valueOf(value);
		}
		return defaultValue;
	}

	public static Map<String, String> getRequestMap(HttpServletRequest req) {
		return getUpKeyMap(getOriginalParams(req));
	}

	public static Map<String, String> getUpKeyBody(HttpServletRequest req) {
		Map<String, String> returnMap = new HashMap<String, String>();
		try {
			BufferedReader streamReader = new BufferedReader(new InputStreamReader(req.getInputStream(), "UTF-8"));
			StringBuilder sb = new StringBuilder();
			String inputStr;
			while ((inputStr = streamReader.readLine()) != null) {
				sb.append(inputStr);
			}
			if (StringUtils.isNotEmpty(sb.toString())) {
				Map<String, String> data = JSON.parseObject(sb.toString(), Map.class);
				for (Map.Entry<String, String> entry : data.entrySet()) {
					returnMap.put(entry.getKey().toUpperCase(), entry.getValue());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return returnMap;
	}

	public static Map<String, String> getOriginalBody(HttpServletRequest req) {
		Map<String, String> data = new HashMap<String, String>();
		try {
			String body = readBodyContent(req);
			if (StringUtils.isNotEmpty(body) && body.trim().length() > 0) {
				String trimmed = body.trim();
				if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
					data = JSON.parseObject(trimmed, new TypeReference<Map<String, String>>() {
					});
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return data;
	}

	private static String readBodyContent(HttpServletRequest request) throws Exception {
		if (request instanceof ContentCachingRequestWrapper) {
			ContentCachingRequestWrapper cachedRequest = (ContentCachingRequestWrapper) request;
			byte[] content = cachedRequest.getContentAsByteArray();
			if (content != null && content.length > 0) {
				return new String(content, "UTF-8");
			}
		}
		BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream(), "UTF-8"));
		StringBuilder sb = new StringBuilder();
		char[] buffer = new char[4096];
		int len;
		while ((len = reader.read(buffer)) != -1) {
			sb.append(buffer, 0, len);
		}
		reader.close();
		return sb.toString();
	}

	private static String readRequestBody(HttpServletRequest request) throws Exception {
		StringBuilder sb = new StringBuilder();
		java.io.InputStream is = request.getInputStream();
		if (is == null) {
			return null;
		}
		java.io.BufferedInputStream bis = new java.io.BufferedInputStream(is);
		byte[] buffer = new byte[1024];
		int len;
		while ((len = bis.read(buffer)) != -1) {
			sb.append(new String(buffer, 0, len, "UTF-8"));
		}
		bis.close();
		return sb.toString();
	}

	public static Map<String, String> getOriginalParams(HttpServletRequest req) {
		Map<String, String> map = new HashMap<String, String>();
		Enumeration<?> paramNames = req.getParameterNames();
		while (paramNames.hasMoreElements()) {
			String paramName = (String) paramNames.nextElement();
			String[] paramValues = req.getParameterValues(paramName);
			if (paramValues.length > 0) {
				String paramValue = paramValues[0];
				if (paramValue != null && paramValue.trim().length() > 0) {
					map.put(paramName, paramValue);
				}
			}
		}
		return map;
	}

	public static Map<String, String> getParameters(HttpServletRequest req) {
		Map<String, String> map1 = getOriginalParams(req);
		Map<String, Object> map2 = getBodyObjectMap(req);
		for (Map.Entry<String, Object> entry : map2.entrySet()) {
			map1.put(entry.getKey(), String.valueOf(entry.getValue()));
		}
		return map1;
	}

	@SuppressWarnings("unchecked")
	public static Map<String, Object> getBodyObjectMap(HttpServletRequest request) {
		Map<String, Object> result = new HashMap<>();
		for (Map.Entry<String, String> entry : getOriginalParams(request).entrySet()) {
			result.put(entry.getKey(), entry.getValue());
		}
		try {
			String body = readBodyContent(request);
			if (StringUtils.isNotEmpty(body) && body.trim().length() > 0) {
				String trimmed = body.trim();
				if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
					Map<String, Object> bodyMap = JSON.parseObject(trimmed, Map.class);
					if (bodyMap != null) {
						result.putAll(bodyMap);
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}

	public static <T> T parseBody(HttpServletRequest request, Class<T> clazz) {
		Map<String, Object> map = getBodyObjectMap(request);
		if (map == null || map.isEmpty()) {
			return null;
		}
		return JSON.parseObject(JSON.toJSONString(map), clazz);
	}

	public static Map<String, String> getUpKeyMap(final Map<String, String> map) {
		Map<String, String> upMap = new HashMap<String, String>();
		for (String key : map.keySet()) {
			upMap.put(key.toUpperCase(), map.get(key));
		}
		return upMap;
	}

	public static Map<String, String> getOriginalHeader(HttpServletRequest req) {
		Map<String, String> map = new HashMap<>();
		Enumeration<String> headerNames = req.getHeaderNames();
		while (headerNames != null && headerNames.hasMoreElements()) {
			String name = headerNames.nextElement();
			if (name == null || !name.toUpperCase().contains("TOKEN")) {
				continue;
			}
			String value = req.getHeader(name);
			if (StringUtils.isNotBlank(value)) {
				map.put(name, value);
			}
		}
		return map;
	}

	public static Map<String, String> getUpKeyByPrefix(HttpServletRequest req, String prefix) {
		Map<String, String> map = new HashMap<>();
		if (prefix == null) {
			return map;
		}
		Enumeration<String> paramNames = req.getParameterNames();
		while (paramNames.hasMoreElements()) {
			String paramName = paramNames.nextElement();
			if (!paramName.contains(prefix)) {
				continue;
			}
			String[] paramValues = req.getParameterValues(paramName);
			if (paramValues == null || paramValues.length != 1) {
				continue;
			}
			String paramValue = paramValues[0];
			if (paramValue != null && paramValue.trim().length() > 0) {
				map.put(paramName.toUpperCase(), paramValue);
			}
		}
		return map;
	}

	public static Map<String, String> getParametersStartingWith(Map<String, String> map, String prefix) {
		Map<String, String> prefixMap = new HashMap<String, String>();
		for (String key : map.keySet()) {
			if (key.contains(prefix)) {
				prefixMap.put(key.replaceFirst(prefix, ""), map.get(key));
			}
		}
		return prefixMap;
	}

	public static String getIpAddress(HttpServletRequest request) {
		String ipAddress = null;
		ipAddress = request.getHeader("X-Forwarded-For");
		if (ipAddress != null && !ipAddress.isEmpty() && !"unknown".equalsIgnoreCase(ipAddress)) {
			String[] ips = ipAddress.split(",");
			ipAddress = ips[0].trim();
		}

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getHeader("Proxy-Client-IP");
		}

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getHeader("WL-Proxy-Client-IP");
		}

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getHeader("HTTP_CLIENT_IP");
		}

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getHeader("HTTP_X_FORWARDED_FOR");
		}

		if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
			ipAddress = request.getRemoteAddr();
		}

		if (ipAddress != null && !ipAddress.isEmpty() && ipAddress.contains(":")) {
			int index = ipAddress.indexOf("%");
			if (index > 0) {
				ipAddress = ipAddress.substring(0, index);
			}

			ipAddress = ipAddress.replace("::", ":0:").replace(":", ".");
		}

		return ipAddress;
	}

	public static PageRequest<?> bindPageRequest(PageRequest<?> pageRequest, HttpServletRequest request) {
		return bindPageRequest(pageRequest, request, null);
	}

	public static PageRequest<?> bindPageRequest(PageRequest<?> pageRequest, HttpServletRequest request,
			String defaultSortColumns) {
		return bindPageRequest(pageRequest, request, defaultSortColumns, BaseQuery.DEFAULT_PAGE_SIZE);
	}

	public static PageRequest<?> bindPageRequest(PageRequest<?> pageRequest, HttpServletRequest request,
			String defaultSortColumns, int defaultPageSize) {
		try {
			Map<String, Object> params = WebUtils.getParametersStartingWith(request, "");
			beanUtils.copyProperties(pageRequest, params);
		} catch (IllegalAccessException e) {
			throw new IllegalArgumentException("beanUtils.copyProperties() error", e);
		} catch (InvocationTargetException e) {
			throw new IllegalArgumentException("beanUtils.copyProperties() error", e.getTargetException());
		}

		pageRequest.setPageNumber(ServletRequestUtils.getIntParameter(request, "pageNumber", 1));
		pageRequest.setPageSize(ServletRequestUtils.getIntParameter(request, "pageSize", defaultPageSize));
		pageRequest.setSortColumns(ServletRequestUtils.getStringParameter(request, "sortColumns", defaultSortColumns));
		if (pageRequest.getPageSize() > MAX_PAGE_SIZE) {
			pageRequest.setPageSize(MAX_PAGE_SIZE);
		}
		return pageRequest;
	}

	@SuppressWarnings("unchecked")
	public static List<Map<String, Object>> parseAttachmentList(Map<String, Object> body) {
		List<Map<String, Object>> list = new ArrayList<>();
		if (body == null || body.get("attachments") == null) {
			return list;
		}
		Object raw = body.get("attachments");
		if (raw instanceof List) {
			for (Object item : (List<?>) raw) {
				if (item instanceof Map) {
					list.add((Map<String, Object>) item);
				}
			}
		}
		return list;
	}

}