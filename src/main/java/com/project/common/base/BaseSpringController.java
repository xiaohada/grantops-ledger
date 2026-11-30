package com.project.common.base;

import cn.org.rapid_framework.beanutils.BeanUtils;
import cn.org.rapid_framework.page.Page;
import cn.org.rapid_framework.page.PageRequest;
import com.project.common.manager.BaseManager;

import com.project.common.util.ControllerUtils;
import com.project.common.util.PageRequertHelper;
import com.project.common.util.RedisUtils;
import com.project.common.util.StringUtils;
import com.project.company.model.SysUser;
import com.project.company.service.PermissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.ServletRequestDataBinder;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Controller
public class BaseSpringController {

	private static final Logger log = LoggerFactory.getLogger(BaseSpringController.class);

	private static volatile PermissionService permissionService;

	@Autowired
	private RedisUtils redisUtils;
	
	public static final String CREATED_SUCCESS = "创建成功";
	public static final String UPDATE_SUCCESS = "更新成功";
	public static final String DELETE_SUCCESS = "删除成功";
	public static final String DEFAULT_SORT = "create_time desc";
	private HttpServletRequest request;
	private HttpServletResponse response;
	private HttpSession session;

	@Autowired
	public void setPermissionService(PermissionService permissionService) {
		BaseSpringController.permissionService = permissionService;
	}

	protected void initNewEntity(BaseEntity entity) {
		if (entity == null) {
			return;
		}
		if (entity.getDelFlag() == null) {
			entity.setDelFlag(BaseEntity.DEL_FLAG_NORMAL);
		}
		if (entity.getCreateTime() == null) {
			entity.setCreateTime(new Date());
		}
		// 数据范围过滤锚点为 create_by（存用户名），新建路径必须补齐，否则"仅本人/本部门"范围看不到自己创建的数据
		if (entity.getCreateBy() == null && permissionService != null && request != null) {
			try {
				SysUser current = permissionService.resolveCurrentUser(request);
				if (current != null && StringUtils.isNotBlank(current.getUsername())) {
					entity.setCreateBy(current.getUsername());
				}
			} catch (Exception e) {
				log.warn("initNewEntity 填充 createBy 失败: {}", e.getMessage());
			}
		}
	}

	@ModelAttribute
	public void setReqAndResp(HttpServletRequest request, HttpServletResponse response) {
		this.request = request;
		this.response = response;
		this.session = request.getSession();
	}

	/**
	 * 输出信息到页键
	 * 
	 * @param msg：要输出的信息（可以是js脚本等）
	 */
	public void printOutMsg(String msg) {
		try {
			this.response.setCharacterEncoding("UTF-8");
			this.response.setContentType("text/html;charset=utf-8");
			PrintWriter out = this.response.getWriter();
			out.print(msg);
			out.flush();
			out.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 获取请求完整路径
	 * 
	 * @param request
	 * @return
	 */
	public String getUrl(HttpServletRequest request) {
		String url = request.getRequestURI();
		String params = "";
		if (request.getQueryString() != null) {
			params = request.getQueryString().toString();
		}
		if (!"".equals(params)) {
			url = url + "?" + params;
		}
		return url;
	}

	public SysUser getUserInfo() {
		if (session == null) {
			return null;
		}
		Object userId = session.getAttribute(RedisUtils.SESSION_USER_KEY);
		if (userId == null) {
			return null;
		}
		return redisUtils.hashGet(RedisUtils.SESSION_USER_KEY, userId.toString());
	}

	static {
		// 注册converters
		PageRequertHelper.registerConverters();
	}

	public static void copyProperties(Object target, Object source) {
		BeanUtils.copyProperties(target, source);
	}

	public static <T> T copyProperties(Class<T> destClass, Object orig) {
		return BeanUtils.copyProperties(destClass, orig);
	}

	public static final void bind(HttpServletRequest request, Object command) {
		bind(request, command, null);
	}

	public static final void bind(HttpServletRequest request, Object command, Map<String, Object> merged) {
		if (merged == null) {
			try {
				merged = PageRequertHelper.getBodyObjectMap(request);
			} catch (Exception e) {
				merged = new HashMap<>();
			}
		}
		Set<String> beanProperties = collectBeanPropertyNames(command);
		ServletRequestDataBinder binder = new ServletRequestDataBinder(command);
		registerBindEditors(binder);
		binder.setIgnoreUnknownFields(true);

		MutablePropertyValues bindValues = new MutablePropertyValues();
		Map<String, Object> entityParams = new HashMap<>();

		if (request != null) {
			java.util.Enumeration<String> paramNames = request.getParameterNames();
			while (paramNames.hasMoreElements()) {
				String key = paramNames.nextElement();
				if (shouldSkipBindParam(key)) {
					continue;
				}
				String prop = resolveBindPropertyName(key, beanProperties);
				if (prop == null) {
					continue;
				}
				bindValues.add(prop, request.getParameter(key));
				entityParams.put(key, request.getParameter(key));
			}
		}

		for (Map.Entry<String, Object> entry : merged.entrySet()) {
			String key = entry.getKey();
			if (shouldSkipBindParam(key)) {
				continue;
			}
			String prop = resolveBindPropertyName(key, beanProperties);
			if (prop == null) {
				continue;
			}
			Object value = entry.getValue();
			if (!isBindableValue(value)) {
				continue;
			}
			bindValues.add(prop, value);
			entityParams.put(key, value);
		}

		if (permissionService != null) {
			// 字段写权限：更新校验编辑权限，新增校验新增写入权限（未定义权限的字段放行）
			if (isUpdateRequest(request, command, merged)) {
				permissionService.assertUpdateFieldPermissions(request, command, entityParams);
			} else {
				permissionService.assertCreateFieldPermissions(request, command, entityParams);
			}
		}
		if (!bindValues.isEmpty()) {
			try {
				binder.bind(bindValues);
			} catch (Exception e) {
				log.error("bind error: {}", e.getMessage(), e);
				throw e;
			}
		}
	}

	/** 简单标量才参与 bind，跳过嵌套对象/数组污染实体 */
	private static boolean isBindableValue(Object value) {
		if (value == null) {
			return true;
		}
		return value instanceof String || value instanceof Number || value instanceof Boolean
				|| value instanceof Date || value instanceof java.time.temporal.Temporal;
	}

	private static Set<String> collectBeanPropertyNames(Object command) {
		Set<String> names = new HashSet<>();
		BeanWrapper wrapper = PropertyAccessorFactory.forBeanPropertyAccess(command);
		for (java.beans.PropertyDescriptor descriptor : wrapper.getPropertyDescriptors()) {
			if (descriptor.getName() != null && !"class".equals(descriptor.getName())) {
				names.add(descriptor.getName());
			}
		}
		return names;
	}

	private static String resolveBindPropertyName(String paramName, Set<String> beanProperties) {
		if (beanProperties.contains(paramName)) {
			return paramName;
		}
		String camel = underscoreToCamel(paramName);
		if (beanProperties.contains(camel)) {
			return camel;
		}
		for (String property : beanProperties) {
			if (paramName.equalsIgnoreCase(property) || camel.equalsIgnoreCase(property)) {
				return property;
			}
		}
		return null;
	}

	/** 分页/鉴权/非实体字段不参与 bind，避免污染 UPDATE SQL 触发 3850 */
	private static boolean shouldSkipBindParam(String paramName) {
		if (StringUtils.isBlank(paramName)) {
			return true;
		}
		String lower = paramName.toLowerCase();
		if (lower.startsWith("_") || lower.startsWith("s_")) {
			return true;
		}
		switch (lower) {
			case "method":
			case "accesstoken":
			case "token":
			case "start":
			case "limit":
			case "order":
			case "ordername":
			case "pagenum":
			case "pagesize":
			case "pagenumber":
			case "sortcolumns":
			case "page":
			case "rows":
			case "filedname":
			case "filedvalue":
			case "ids":
			case "timestamp":
			case "menuidlist":
			case "deptidlist":
			case "@class":
				return true;
			default:
				return lower.startsWith("@");
		}
	}

	private static String underscoreToCamel(String name) {
		if (StringUtils.isBlank(name) || !name.contains("_")) {
			return name;
		}
		StringBuilder sb = new StringBuilder();
		boolean upper = false;
		for (int i = 0; i < name.length(); i++) {
			char ch = name.charAt(i);
			if (ch == '_') {
				upper = true;
				continue;
			}
			sb.append(upper ? Character.toUpperCase(ch) : ch);
			upper = false;
		}
		return sb.toString();
	}

	protected Long resolveEntityId(HttpServletRequest request) {
		return resolveEntityId(request, null);
	}

	protected Long resolveEntityId(HttpServletRequest request, Map<String, Object> merged) {
		if (merged == null) {
			merged = PageRequertHelper.getBodyObjectMap(request);
		}
		Object id = merged.get("id");
		if (id == null && request != null) {
			id = request.getParameter("id");
		}
		return ControllerUtils.parseLong(id != null ? String.valueOf(id) : null);
	}

	protected String resolveSaveId(HttpServletRequest request) {
		return resolveSaveId(request, null);
	}

	protected String resolveSaveId(HttpServletRequest request, Map<String, Object> merged) {
		String id = request.getParameter("id");
		if (StringUtils.isNotBlank(id) && !"0".equals(id.trim())) {
			return id.trim();
		}
		Long bodyId = resolveEntityId(request, merged);
		return (bodyId != null && bodyId > 0) ? String.valueOf(bodyId) : null;
	}

	protected <E extends BaseEntity> Result<?> saveOrUpdate(HttpServletRequest request, BaseManager<E, Long> manager,
			E requestEntity) throws Exception {
		Map<String, Object> merged = PageRequertHelper.getBodyObjectMap(request);
		String id = resolveSaveId(request, merged);
		if (StringUtils.isBlank(id)) {
			@SuppressWarnings("unchecked")
			E entity = (E) requestEntity.getClass().getDeclaredConstructor().newInstance();
			bind(request, entity, merged);
			initNewEntity(entity);
			manager.save(entity);
			return Result.success(CREATED_SUCCESS);
		}
		E entity = manager.getById(Long.valueOf(id));
		if (entity == null) {
			return Result.failure(ResultCode.PARAM_ERROR);
		}
		bind(request, entity, merged);
		manager.update(entity);
		return Result.success(UPDATE_SUCCESS);
	}

	private static void registerBindEditors(ServletRequestDataBinder binder) {
		binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
		binder.registerCustomEditor(Short.class, new CustomNumberEditor(Short.class, true));
		binder.registerCustomEditor(Integer.class, new CustomNumberEditor(Integer.class, true));
		binder.registerCustomEditor(Long.class, new CustomNumberEditor(Long.class, true));
		binder.registerCustomEditor(Float.class, new CustomNumberEditor(Float.class, true));
		binder.registerCustomEditor(Double.class, new CustomNumberEditor(Double.class, true));
		binder.registerCustomEditor(BigDecimal.class, new CustomNumberEditor(BigDecimal.class, true));
		binder.registerCustomEditor(BigInteger.class, new CustomNumberEditor(BigInteger.class, true));
		binder.registerCustomEditor(Date.class, new CustomDateEditor(new SimpleDateFormat("yyyy-MM-dd"), true));
	}

	private static boolean isUpdateRequest(HttpServletRequest request, Object command, Map<String, Object> merged) {
		if (command instanceof BaseEntity) {
			Long id = ((BaseEntity) command).getId();
			if (id != null && id > 0L) {
				return true;
			}
		}
		Object id = merged != null ? merged.get("id") : null;
		if (id == null && request != null) {
			id = request.getParameter("id");
		}
		if (id == null) {
			return false;
		}
		String idText = String.valueOf(id).trim();
		return StringUtils.isNotBlank(idText) && !"0".equals(idText);
	}

	/**
	 * 初始化binder的回调函键
	 *
	 * @see MultiActionController#createBinder(HttpServletRequest,Object)
	 */
	@InitBinder
	public void initBinder(HttpServletRequest request, ServletRequestDataBinder binder) {
		binder.registerCustomEditor(Short.class, new CustomNumberEditor(Short.class, true));
		binder.registerCustomEditor(Integer.class, new CustomNumberEditor(Integer.class, true));
		binder.registerCustomEditor(Long.class, new CustomNumberEditor(Long.class, true));
		binder.registerCustomEditor(Float.class, new CustomNumberEditor(Float.class, true));
		binder.registerCustomEditor(Double.class, new CustomNumberEditor(Double.class, true));
		binder.registerCustomEditor(BigDecimal.class, new CustomNumberEditor(BigDecimal.class, true));
		binder.registerCustomEditor(BigInteger.class, new CustomNumberEditor(BigInteger.class, true));

		binder.registerCustomEditor(Date.class, new CustomDateEditor(new SimpleDateFormat("yyyy-MM-dd"), true));

	}


	public static ModelMap toModelMap(Page page, PageRequest pageRequest) {
		return toModelMap("", page, pageRequest);
	}


	public static ModelMap toModelMap(String tableId, Page page, PageRequest pageRequest) {
		ModelMap model = new ModelMap();
		saveIntoModelMap(tableId, page, pageRequest, model);
		return model;
	}

	/**
	 * 用于一个页面有多个extremeTable是使键
	 * 
	 * @param tableId 等于extremeTable的tableId属键
	 */
	public static void saveIntoModelMap(String tableId, Page page, PageRequest pageRequest, ModelMap model) {
		Assert.notNull(tableId, "tableId must be not null");
		Assert.notNull(page, "page must be not null");

		model.addAttribute(tableId + "page", page);
		model.addAttribute(tableId + "totalRows", page.getTotalCount());
		model.addAttribute(tableId + "pageRequest", pageRequest);
		model.addAttribute(tableId + "query", pageRequest);
	}


	public static PageRequest bindPageRequest(HttpServletRequest request, PageRequest pageRequest,
			String defaultSortColumns) {
		return PageRequertHelper.bindPageRequest(pageRequest, request, defaultSortColumns);
	}


	public static <T> T getOrCreateRequestAttribute(HttpServletRequest request, String key, Class<T> clazz) {
		Object value = request.getAttribute(key);
		if (value == null) {
			try {
				value = clazz.newInstance();
			} catch (Exception e) {
				ReflectionUtils.handleReflectionException(e);
			}
			request.setAttribute(key, value);
		}
		return (T) value;
	}

}
