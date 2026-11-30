package com.project.common.base;

import cn.org.rapid_framework.page.PageRequest;

import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public class UserRequest<T> extends PageRequest<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	private String userId;

	public UserRequest() {
		super();
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getParamValue(String key) {
		AtomicReference<String> result = new AtomicReference<>();
		Map<String, Object> params = getFilterParams();
		if (params != null) {
			params.forEach((k, v) -> {
				if (k.equals(key)) {
					result.set(v != null ? v.toString() : null);
				}
			});
		}
		return result.get();

	}

	@SuppressWarnings({ "unchecked", "deprecation" })
	public Map<String, Object> getFilterParams() {
		return (Map<String, Object>) super.getFilters();
	}

	@SuppressWarnings({ "unchecked", "deprecation" })
	public void setFilterParams(Map<String, Object> filterParams) {
		super.setFilters((T) filterParams);
	}

}
