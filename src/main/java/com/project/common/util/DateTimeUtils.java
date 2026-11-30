package com.project.common.util;

import com.project.company.model.Reservations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;

/**
 * 日期时间与预约时段解析/格式化（java.time，线程安全）。
 */
public final class DateTimeUtils {

	private static final ZoneId ZONE = ZoneId.systemDefault();
	private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private static final List<DateTimeFormatter> DATETIME_FORMATTERS = List.of(
			DATETIME_FMT,
			DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"),
			DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));

	private DateTimeUtils() {
	}

	public static Date parse(Object value) {
		if (value == null) {
			return null;
		}
		if (value instanceof Date date) {
			return date;
		}
		String text = ConvertUtils.trimToNull(value);
		if (text == null) {
			return null;
		}
		for (DateTimeFormatter fmt : DATETIME_FORMATTERS) {
			try {
				return toDate(LocalDateTime.parse(text, fmt));
			} catch (DateTimeParseException ignored) {
			}
		}
		try {
			return toDate(LocalDate.parse(text, DATE_FMT).atStartOfDay());
		} catch (DateTimeParseException ignored) {
		}
		return null;
	}

	public static String formatDate(Date date) {
		if (date == null) {
			return "";
		}
		return date.toInstant().atZone(ZONE).toLocalDate().format(DATE_FMT);
	}

	public static String formatDateTime(Date date) {
		if (date == null) {
			return "";
		}
		return date.toInstant().atZone(ZONE).toLocalDateTime().format(DATETIME_FMT);
	}

	public static Date parseDate(String dateStr) {
		if (StringUtils.isBlank(dateStr)) {
			return null;
		}
		try {
			return toDate(LocalDate.parse(dateStr, DATE_FMT).atStartOfDay());
		} catch (DateTimeParseException ignored) {
			return null;
		}
	}

	public static Date parseDateTime(String dateTimeStr) {
		if (StringUtils.isBlank(dateTimeStr)) {
			return null;
		}
		for (DateTimeFormatter fmt : DATETIME_FORMATTERS) {
			try {
				return toDate(LocalDateTime.parse(dateTimeStr, fmt));
			} catch (DateTimeParseException ignored) {
			}
		}
		return null;
	}

	public static String buildPeriodLabel(Date begin, Date end) {
		if (begin != null && end != null) {
			return formatDate(begin) + " ~ " + formatDate(end);
		}
		if (begin != null) {
			return formatDate(begin) + " 起";
		}
		if (end != null) {
			return "至 " + formatDate(end);
		}
		return "全部";
	}

	public static String extractHmTime(String timeStr) {
		if (StringUtils.isBlank(timeStr)) {
			return "";
		}
		String value = timeStr.trim();
		if (value.matches("\\d{2}:\\d{2}-\\d{2}:\\d{2}")) {
			return value.split("-", 2)[0];
		}
		if (value.contains(" ")) {
			value = value.substring(value.indexOf(' ') + 1).trim();
		}
		if (value.length() >= 5 && value.contains(":")) {
			return value.substring(0, 5);
		}
		return value;
	}

	public static String extractHmEndTime(String timeStr) {
		if (StringUtils.isBlank(timeStr)) {
			return "";
		}
		String value = timeStr.trim();
		if (value.matches("\\d{2}:\\d{2}-\\d{2}:\\d{2}")) {
			return value.split("-", 2)[1];
		}
		return extractHmTime(timeStr);
	}

	public static String buildAppointmentTimeDisplay(String appointmentDate, String startHm, String endHm) {
		if (StringUtils.isBlank(appointmentDate)) {
			return "";
		}
		var sb = new StringBuilder(appointmentDate);
		if (StringUtils.isNotBlank(startHm)) {
			sb.append(' ').append(startHm);
			if (StringUtils.isNotBlank(endHm)) {
				sb.append('-').append(endHm);
			}
		}
		return sb.toString();
	}

	public static String buildTimeSlotLabel(Reservations reservation) {
		String start = extractHmTime(reservation.getStartTimeString());
		String end = extractHmEndTime(reservation.getEndTimeString());
		if (StringUtils.isNotBlank(start) && StringUtils.isNotBlank(end)) {
			return start + "-" + end;
		}
		return start;
	}

	/** 支持时段格式 09:00-10:00 或完整日期时间 */
	/** {@link #applyReservationTimeSlot} 的别名，便于与旧 ReservationTimeUtils 对齐 */
	public static void applyTimeSlot(Reservations reservation, String reservationDate, String timeSlot) {
		applyReservationTimeSlot(reservation, reservationDate, timeSlot);
	}

	public static void applyReservationTimeSlot(Reservations reservation, String reservationDate, String timeSlot) {
		if (StringUtils.isBlank(timeSlot)) {
			return;
		}
		reservation.setReservationDateString(reservationDate);
		String trimmed = timeSlot.trim();
		if (trimmed.matches("\\d{2}:\\d{2}(-\\d{2}:\\d{2})?")) {
			int dash = trimmed.indexOf('-');
			String startHm = dash > 0 ? trimmed.substring(0, dash) : trimmed;
			if (StringUtils.isNotBlank(reservationDate)) {
				String date = reservationDate.trim();
				reservation.setStartTimeString(date + " " + startHm + ":00");
				if (dash > 0) {
					reservation.setEndTimeString(date + " " + trimmed.substring(dash + 1) + ":00");
				}
			} else {
				reservation.setStartTimeString(startHm);
			}
			return;
		}
		reservation.setStartTimeString(trimmed);
	}

	private static Date toDate(LocalDateTime dateTime) {
		return Date.from(dateTime.atZone(ZONE).toInstant());
	}
}
