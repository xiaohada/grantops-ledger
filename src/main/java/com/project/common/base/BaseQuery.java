package com.project.common.base;

import java.io.Serializable;

public class BaseQuery implements Serializable {
	private static final long serialVersionUID = 1L;
	public static final Integer DEFAULT_PAGE_SIZE = 10;
	private Integer page;
	private Integer limit;
	private String sortColumns;
	private String orderBy;
	public Integer getPage() {
		return page;
	}

	public void setPage(Integer page) {
		this.page = page;
	}

	public Integer getLimit() {
		return limit;
	}

	public void setLimit(Integer limit) {
		this.limit = limit;
	}

	public String getSortColumns() {
		return sortColumns;
	}

	public void setSortColumns(String sortColumns) {
		this.sortColumns = sortColumns;
	}

	public String getOrderBy() {
		return orderBy;
	}

	public void setOrderBy(String orderBy) {
		this.orderBy = orderBy;
	}

}