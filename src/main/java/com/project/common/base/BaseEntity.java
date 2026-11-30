package com.project.common.base;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Id;
import javax.persistence.Transient;

import com.project.common.util.DateTimeUtils;

/**
 * 子类可省略：id / createBy / createTime / updateBy / updateTime / delFlag 的 ALIAS
 * 统一在此定义
 */
public class BaseEntity implements Serializable {

	public static final String TABLE_ALIAS = "BaseEntity";

	public static final String ALIAS_ID = "主键";
	public static final String ALIAS_CREATE_BY = "创建者";
	public static final String ALIAS_CREATE_TIME = "创建时间";
	public static final String ALIAS_UPDATE_BY = "更新者";
	public static final String ALIAS_UPDATE_TIME = "更新时间";
	public static final String ALIAS_DEL_FLAG = "删除标识(0:未删除 2:已删除)";

	private static final long serialVersionUID = -6588342679904845504L;

	/** 正常 */
	public static final String DEL_FLAG_NORMAL = "0";

	/** 逻辑删除 */
	public static final String DEL_FLAG_DELETED = "2";

	protected static final String DATE_FORMAT = "yyyy-MM-dd";
	protected static final String TIME_FORMAT = "HH:mm:ss";
	protected static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
	protected static final String DATE_HOUR_FORMAT = "yyyy-MM-dd HH:mm";
	protected static final String TIMESTAMP_FORMAT = "yyyy-MM-dd HH:mm:ss.S";

	@Id
	private Long id;
	
	
	private String createBy;
	private Date createTime;
	private String updateBy;
	private Date updateTime;
	private String delFlag;
	
	
    public void setId(Long value) {
        this.id = value;
    }

    @Id
    public Long getId() {
        return this.id;
    }

    public String getDelFlag() {
        return this.delFlag;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }

    public String getCreateBy() {
        return this.createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getUpdateBy() {
        return this.updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
    

	@Transient
	public String getCreateTimeString() {
		return DateTimeUtils.formatDateTime(getCreateTime());
	}

	public void setCreateTimeString(String value) {
		setCreateTime(DateTimeUtils.parseDateTime(value) != null
				? DateTimeUtils.parseDateTime(value)
				: DateTimeUtils.parseDate(value));
	}

	@Transient
	public String getUpdateTimeString() {
		return DateTimeUtils.formatDateTime(getUpdateTime());
	}

	public void setUpdateTimeString(String value) {
		setUpdateTime(DateTimeUtils.parseDateTime(value) != null
				? DateTimeUtils.parseDateTime(value)
				: DateTimeUtils.parseDate(value));
	}


}
