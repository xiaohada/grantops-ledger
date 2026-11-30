package com.project.company.model;

import com.project.common.util.DateTimeUtils;
import com.project.common.base.BaseEntity;
import com.project.common.base.DataCache;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

@Entity
@Table(name = "reservations")
@Data
public class Reservations extends BaseEntity implements Serializable {
	private static final long serialVersionUID = 5454155825314635342L;

	public static final String TABLE_ALIAS = "预约记录";
	public static final String ALIAS_ROOM_ID = "房间ID";
	public static final String ALIAS_RESERVATION_DATE = "预约日期";
	public static final String ALIAS_SLOT_ID = "时段ID";
	public static final String ALIAS_COUNSELOR_ID = "咨询师ID";
	public static final String ALIAS_USERNAME = "预约人姓";
	public static final String ALIAS_PHONE = "联系电话";
	public static final String ALIAS_TYPE = "咨询类型(启用字典:咨询类型)---personal-个人咨询,family-家庭咨询,group-团体咨询,sandplay-沙盘游戏";
	public static final String ALIAS_STATUS = "状态(启用字典:小程序预约状态)---1-已预约,2-进行中,3-已完成,4-已取消,5-未到场";
	public static final String ALIAS_REMARK = "备注";
	public static final String ALIAS_ORG_ID = "机构ID";
	public static final String ALIAS_ORDER_ID = "订单ID";
	public static final String ALIAS_NUM = "编号";
	public static final String ALIAS_REAL_START_TIME = "实际开始时间";
	public static final String ALIAS_REAL_END_TIME = "实际结束时间";

	public static final String FORMAT_RESERVATION_DATE = "yyyy-MM-dd";
	public static final String FORMAT_REAL_START_TIME = "yyyy-MM-dd HH:mm:ss";
	public static final String FORMAT_REAL_END_TIME = "yyyy-MM-dd HH:mm:ss";
	public static final String FORMAT_START_TIME = "yyyy-MM-dd HH:mm:ss";
	public static final String FORMAT_END_TIME = "yyyy-MM-dd HH:mm:ss";

	private Long roomId;
	private Date reservationDate;
	private Long slotId;
	private Long counselorId;
	private String username;
	private String phone;
	private String type;
	private Integer status;
	private String remark;
	private String openId;
	private Date startTime;
	private Date endTime;
	private String orgId;
	private String orderId;
	private String num;
	private Date realStartTime;
	private Date realEndTime;

	public Reservations() {
	}

	public Reservations(Long id) {
		setId(id);
	}

	@Transient
	public String getReservationDateString() {
		return DateTimeUtils.formatDate(getReservationDate());
	}

	public void setReservationDateString(String value) {
		setReservationDate(DateTimeUtils.parseDate(value));
	}

	@Transient
	public String getStartTimeString() {
		return DateTimeUtils.formatDateTime(getStartTime());
	}

	public void setStartTimeString(String value) {
		setStartTime(DateTimeUtils.parseDateTime(value));
	}

	@Transient
	public String getEndTimeString() {
		return DateTimeUtils.formatDateTime(getEndTime());
	}

	public void setEndTimeString(String value) {
		setEndTime(DateTimeUtils.parseDateTime(value));
	}

	@Transient
	public String getStatusString() {
		return DataCache.getValue(ALIAS_STATUS, String.valueOf(getStatus()));
	}

	@Transient
	public String getTypeString() {
		return DataCache.getValue(ALIAS_TYPE, getType());
	}

	public void setTypeString(String value) {
		setType(DataCache.getCode(ALIAS_TYPE, value));
	}

	@Transient
	public String getRealStartTimeString() {
		return DateTimeUtils.formatDateTime(getRealStartTime());
	}

	public void setRealStartTimeString(String value) {
		setRealStartTime(DateTimeUtils.parseDateTime(value));
	}

	@Transient
	public String getRealEndTimeString() {
		return DateTimeUtils.formatDateTime(getRealEndTime());
	}

	public void setRealEndTimeString(String value) {
		setRealEndTime(DateTimeUtils.parseDateTime(value));
	}
}
