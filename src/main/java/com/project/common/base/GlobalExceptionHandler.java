package com.project.common.base;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final String GENERIC_ERROR_MESSAGE = "系统处理失败，请稍后重试";

	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<Map<String, Object>> handleBusinessException(HttpServletRequest request,
			BusinessException exception) {
		log.warn("url:{}|bizCode:{}|msg:{}", request.getRequestURI(),
				exception.getErrorCode() != null ? exception.getErrorCode().name() : "-",
				exception.getDisplayMessage());

		Map<String, Object> result = new HashMap<>(4);
		result.put("success", false);
		result.put("code", exception.getCode());
		result.put("message", exception.getMessage());
		result.put("displayMessage", exception.getDisplayMessage());
		result.put("url", request.getRequestURL().toString());
		if (exception.getErrorCode() != null && exception.getErrorCode().getClientKey() != null) {
			result.put("bizKey", exception.getErrorCode().getClientKey());
		}
		return ResponseEntity.status(HttpStatus.OK).body(result);
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	public ResponseEntity<Map<String, Object>> handleMissingServletRequestParameterException(HttpServletRequest request,
			MissingServletRequestParameterException ex) {
		log.error("url:{}|errorMsg:{}", request.getRequestURI(), ex.getMessage(), ex);

		Map<String, Object> errorResponse = new HashMap<>();
		errorResponse.put("message", "request params is required:[" + ex.getParameterName() + "]");
		errorResponse.put("url", request.getRequestURL().toString());
		errorResponse.put("success", false);
		errorResponse.put("code", 400);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}

	@ExceptionHandler(DuplicateKeyException.class)
	public Map<String, Object> handleDuplicateKeyException(HttpServletRequest request, DuplicateKeyException exception) {
		log.warn("url:{}|duplicate key: {}", request.getRequestURI(), exception.getMessage());
		BizErrorCode errorCode = BizErrorCode.SYS_QUERY_INVALID;
		String message = exception.getMessage();
		if (message != null && message.contains("idx_time_range")) {
			errorCode = BizErrorCode.SLOT_TIME_DUPLICATE;
		}
		return buildSafeFailure(request, errorCode);
	}

	@ExceptionHandler(DataAccessException.class)
	public Map<String, Object> handleDataAccessException(HttpServletRequest request, DataAccessException exception) {
		log.error("url:{}|data access error: {}", request.getRequestURI(), exception.getMessage(), exception);
		return buildSafeFailure(request, BizErrorCode.SYS_QUERY_INVALID);
	}

	@ExceptionHandler(Exception.class)
	public Map<String, Object> exceptionHandler(HttpServletRequest request, Exception exception) {
		log.error("url:{}|errorMsg:{}", request.getRequestURI(), exception.getMessage(), exception);

		if (ExceptionMessageUtils.hasSensitiveCause(exception)) {
			return buildSafeFailure(request, BizErrorCode.SYS_QUERY_INVALID);
		}

		Map<String, Object> result = new HashMap<>(4);
		result.put("success", false);
		result.put("code", 500);
		result.put("message",
				ExceptionMessageUtils.sanitizeClientMessage(exception.getMessage(), GENERIC_ERROR_MESSAGE));
		result.put("url", request.getRequestURL().toString());
		return result;
	}

	private Map<String, Object> buildSafeFailure(HttpServletRequest request, BizErrorCode errorCode) {
		Result<String> result = Result.failure(errorCode);
		Map<String, Object> body = new HashMap<>(4);
		body.put("success", false);
		body.put("code", result.getCode());
		body.put("message", result.getMessage());
		body.put("url", request.getRequestURL().toString());
		return body;
	}
}
