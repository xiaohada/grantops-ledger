package com.project.common.base;

import java.util.List;

public class ListRange<T> {
	private boolean success;
	private String message;
	private long total;
	private List<T> rows;

	public ListRange() {
	}

	public ListRange(List<T> rows, long total) {
		this.rows = rows;
		this.total = total;
		this.success = true;
		this.message = "OK";
	}

	public boolean isSuccess() {
		return this.success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public long getTotal() {
		return total;
	}

	public void setTotal(long total) {
		this.total = total;
	}

	public List<T> getRows() {
		return rows;
	}

	public void setRows(List<T> rows) {
		this.rows = rows;
	}
}
