package com.project.common.base;

/**
 * 业务错误码（小程序 / 初筛 / 预约等），统一断言与异常文案。
 * <p>
 * {@link #clientKey} 非空时，{@link BusinessException#getMessage()} 返回该键供前端分支识别 （如
 * NEED_COUNSELOR_VERIFY）；否则返回 {@link #defaultMessage}。
 */
public enum BizErrorCode {

	// ---- 小程序通用 3100+ ----
	MP_LOGIN_REQUIRED(3100, null, "请先登录并完成资料绑定"), 
	MP_NOT_REGISTERED(3101, null, "请先完成注册"),
	MP_ALREADY_REGISTERED(3102, null, "您已完成注册，无需重复提交"), 
	MP_USER_NOT_FOUND(3103, null, "用户不存在，请重新登录"),
	MP_CLIENT_ONLY(3104, null, "仅咨询者可操作"), 
	MP_COUNSELOR_ONLY(3108, null, "仅咨询师可访问"),
	MP_PHONE_REQUIRED(3105, null, "手机号不能为空"), 
	MP_PHONE_CODE_REQUIRED(3106, null, "手机号 code 不能为空"),
	MP_REQUEST_INVALID(3107, null, "请求参数无效"), 
	MP_REGISTER_INCOMPLETE(3109, null, "姓名和手机号不能为空"),
	MP_PHONE_INVALID(3110, null, "未能获取有效手机号"),

	// ---- 微信 3400+ ----
	MP_WX_CODE_REQUIRED(3400, null, "微信登录 code 不能为空"), 
	MP_WX_NOT_CONFIGURED(3401, null, "服务端未配置小程序 AppSecret"),
	MP_WX_NOT_CONFIGURED_PHONE(3402, null, "服务端未配置小程序 AppSecret，无法解密手机号"), 
	MP_WX_LOGIN_FAILED(3403, null, "微信登录失败: %s"),
	MP_WX_TOKEN_FAILED(3404, null, "获取微信 access_token 失败: %s"), 
	MP_WX_NO_RESPONSE(3405, null, "微信手机号接口无响应"),
	MP_WX_PHONE_FAILED(3406, null, "手机号获取失败: %s"), 
	MP_WX_NO_PHONE(3407, null, "微信未返回手机号信息"),

	// ---- 预约 3200+ ----
	MP_COUNSELOR_REQUIRED(3200, null, "请选择咨询师"), 
	MP_DATE_REQUIRED(3201, null, "请选择预约日期"),
	MP_COUNSELOR_UNAVAILABLE(3202, null, "咨询师不可用"), 
	MP_BOOKING_INCOMPLETE(3203, null, "请选择咨询师、咨询室和时段"),
	MP_ROOM_SLOT_REQUIRED(3213, null, "请选择咨询室和时段"), 
	MP_SLOT_UNAVAILABLE(3204, null, "该时段不可预约，请重新选择"),
	MP_SLOT_CONFLICT(3205, null, "该时段已被预约，请选择其他时段"), 
	MP_RESERVATION_ID_INVALID(3206, null, "预约 ID 无效"),
	MP_RESERVATION_NOT_FOUND(3207, null, "预约不存在"), 
	MP_RESERVATION_FORBIDDEN(3208, null, "无权取消该预约"),
	MP_RESERVATION_STATUS_NOT_CANCELLABLE(3209, null, "仅「已预约」状态可取消"), 
	MP_RESERVATION_CANCELLED(3214, null, "预约已取消"),
	MP_RESERVATION_NOT_CANCELLABLE(3215, null, "当前状态不可取消"), 
	MP_RESERVATION_STARTED(3210, null, "咨询已开始，无法取消"),
	MP_CANCEL_TOO_LATE(3211, null, "需提前至少 %s 小时取消"),
	MP_COUNSELOR_NOT_FOUND(3212, null, "未找到与该手机号匹配的咨询师，请联系机构管理员先在后台录入"),

	// ---- 头像 3300+ ----
	MP_AVATAR_REQUIRED(3300, null, "请选择头像图片"), 
	MP_AVATAR_TOO_LARGE(3301, null, "头像不能超过 2MB"),
	MP_AVATAR_FORMAT(3302, null, "仅支持 jpg/png/gif/webp 格式"),

	// ---- 咨询师访问 3600+ ----
	MP_COUNSELOR_NEED_VERIFY(3600, "NEED_COUNSELOR_VERIFY", "请先完成身份确认"),
	MP_ACCESS_CLIENT_ONLY(3601, null, "仅咨询者可查看咨询师信息"), 
	MP_ACCESS_PHONE_REQUIRED(3602, null, "请先完善注册手机号"),
	MP_ACCESS_CODE_REQUIRED(3603, null, "请输入验证码"), 
	MP_ACCESS_CODE_EXPIRED(3604, null, "验证码已过期，请重新获取"),
	MP_ACCESS_CODE_WRONG(3605, null, "验证码不正确"), 
	MP_ACCESS_PRIVACY_REQUIRED(3606, null, "请先阅读并勾选保密说明"),
	MP_ACCESS_PHONE_VERIFY_FAILED(3607, null, "手机号校验失败"), 
	MP_ACCESS_PHONE_MISMATCH(3608, null, "授权手机号与注册手机号不一致"),

	// ---- 初筛 3500+ ----
	INTAKE_DOC_QUERY_INVALID(3500, null, "请指定 docType 或 keys"), 
	INTAKE_CLIENT_ONLY(3501, null, "仅咨询者可操作"),
	INTAKE_TAGS_REQUIRED(3502, null, "请至少选择一项困扰"), 
	INTAKE_TAGS_TOO_MANY(3503, null, "最多选择 %s 项，便于精准匹配"),
	INTAKE_TAG_INVALID(3504, null, "选项无效：%s"), 
	INTAKE_NOT_COMPLETED(3505, null, "请先完成困扰问卷"),
	INTAKE_NOT_CONFIGURED(3506, null, "未配置初筛问卷，请联系管理员"), 
	INTAKE_ADMIN_NOT_CONFIGURED(3507, null, "未配置初筛问卷"),

	// ---- 初筛管理 3700+ ----
	INTAKE_QUESTIONNAIRE_ID_INVALID(3700, null, "问卷 ID 无效"), 
	INTAKE_QUESTIONNAIRE_NOT_FOUND(3701, null, "问卷不存在"),
	INTAKE_QUESTION_ID_INVALID(3702, null, "题目 ID 无效"), 
	INTAKE_QUESTION_NOT_FOUND(3703, null, "题目不存在"),
	INTAKE_TAG_QUESTION_NOT_FOUND(3704, null, "未找到困扰标签题目"), 
	INTAKE_OPTION_ID_INVALID(3705, null, "选项 ID 无效"),
	INTAKE_DOCUMENT_ID_INVALID(3706, null, "文档 ID 无效"), 
	INTAKE_BODY_REQUIRED(3707, null, "请求体不能为空"),
	INTAKE_FIELD_REQUIRED(3708, null, "%s不能为空"),

	// ---- 系统管理 3800+ ----
	SYS_USER_ID_REQUIRED(3800, null, "用户ID不能为空"),
	SYS_ROLE_PARTIAL_MISSING(3801, null, "部分角色ID不存在或已删除"),
	SYS_ROLE_NOT_FOUND(3815, null, "角色不存在或已被删除"),
	SYS_FILE_TOO_LARGE(3802, null, "文件不能超过1G限制"), 
	SYS_UPLOAD_FAILED(3803, null, "上传失败"),
	SYS_SERVICE_BUSY(3804, null, "服务繁忙,请稍后重试"), 
	SYS_CAPTCHA_WRONG(3805, null, "验证码错误"),
	SYS_CAPTCHA_RECOGNIZE_FAILED(3806, null, "验证码识别失败或未启用"), 
	SYS_SCHEDULE_NOT_FOUND(3807, null, "任务不存在"),
	SYS_SCHEDULE_LOG_NOT_FOUND(3808, null, "日志不存在"), 
	SYS_ID_REQUIRED(3809, null, "ID不能为空"),
	SYS_QUERY_INVALID(3850, null, "查询条件无效，请修改后重试"),
	SYS_LOGIN_RATE_LIMITED(3816, null, "登录尝试过于频繁，请稍后再试"),
	SYS_LOGIN_LOCKED(3817, null, "密码错误次数过多，请稍后再试"),

	// ---- 机构咨询师 3810+ ----
	ORG_COUNSELOR_IDS_REQUIRED(3810, null, "机构ID和咨询师ID不能为空"), 
	ORG_JOB_TITLE_REQUIRED(3811, null, "职位不能为空"),
	ORG_JOIN_DATE_REQUIRED(3812, null, "加入日期不能为空"), 
	ORG_COUNSELOR_DUPLICATE(3813, null, "该机构已关联此咨询师"),
	ORG_RECORD_NOT_FOUND(3814, null, "记录不存在"),

	// ---- 咨询师入驻 3900+ ----
	COUNSELOR_APP_CONSULTANT_ONLY(3900, null, "仅咨询师身份可提交入驻申请"),
	COUNSELOR_APP_ALREADY_CERTIFIED(3901, null, "您已是认证咨询师，无需重复申请"),
	COUNSELOR_APP_PENDING(3902, null, "您已有审核中的申请，请耐心等待"), 
	COUNSELOR_APP_APPROVED(3903, null, "您的申请已通过"),
	COUNSELOR_APP_FILE_REQUIRED(3904, null, "请选择文件"), 
	COUNSELOR_APP_FILE_TOO_LARGE(3905, null, "文件不能超过 5MB"),
	COUNSELOR_APP_FILE_FORMAT(3906, null, "仅支持 jpg/png/gif/webp/pdf"),
	COUNSELOR_APP_APPROVE_INVALID(3907, null, "当前状态不可审核通过"), 
	COUNSELOR_APP_REJECT_INVALID(3908, null, "当前状态不可驳回"),
	COUNSELOR_APP_ID_INVALID(3909, null, "申请 ID 无效"), 
	COUNSELOR_APP_NOT_FOUND(3910, null, "申请不存在"),
	COUNSELOR_APP_ID_CARD_REQUIRED(3911, null, "请上传身份证"),
	COUNSELOR_APP_TRAINING_CERT_REQUIRED(3912, null, "请上传心理咨询培训证书"),
	COUNSELOR_APP_EDUCATION_CERT_REQUIRED(3913, null, "请上传学历证"), 
	COUNSELOR_APP_BIO_REQUIRED(3914, null, "请填写职业简介"),
	COUNSELOR_APP_SPECIALTIES_REQUIRED(3915, null, "请填写擅长领域"), 
	COUNSELOR_APP_TARIFF_REQUIRED(3916, null, "请填写咨询报价"),
	COUNSELOR_APP_COOPERATION_MODE_REQUIRED(3917, null, "请选择合作模式"),
	COUNSELOR_APP_AGREEMENT_REQUIRED(3918, null, "请阅读并确认心理咨询合作协议"),

	// ---- 定时任务 3920+ ----
	SCHEDULE_BEAN_NAME_REQUIRED(3920, null, "beanName不能为空"),
	SCHEDULE_BEAN_NOT_EXECUTABLE(3921, null, "Bean %s 未实现 IScheduleTask 或 Runnable"),

	// ---- 字段权限 3930+ ----
	FIELD_PERM_DUPLICATE(3930, null, "该表字段已存在权限定义"),
	FIELD_PERM_UPDATE_DENIED(3931, null, "无权修改字段：%s"),
	FIELD_PERM_TABLE_NOT_BUSINESS(3932, null, "字段权限仅支持业务表，不支持 sys_* / link_* 系统表"),
	FIELD_PERM_COMMON_FIELD(3933, null, "公共字段不可配置权限"),
	FIELD_PERM_CREATE_DENIED(3934, null, "无权填写字段：%s"),

	// ---- AI 辅助诊断 3940+ ----
	DIAGNOSIS_VISITOR_NOT_FOUND(3940, null, "来访者不存在"),
	DIAGNOSIS_SESSION_INVALID(3941, null, "会话ID或消息不能为空"),
	DIAGNOSIS_SESSION_EXPIRED(3942, null, "会话已过期，请重新选择来访者并开始分析"),
	DIAGNOSIS_SESSION_FORBIDDEN(3943, null, "无权访问该会话"),
	DIAGNOSIS_AI_UNAVAILABLE(3944, null, "AI 服务暂不可用，请稍后重试"),

	// ---- 预约时段 ----
	SLOT_TIME_DUPLICATE(3950, null, "该时段已存在，请更换时间");

	private final int code;
	private final String clientKey;
	private final String defaultMessage;

	BizErrorCode(int code, String clientKey, String defaultMessage) {
		this.code = code;
		this.clientKey = clientKey;
		this.defaultMessage = defaultMessage;
	}

	public int getCode() {
		return code;
	}

	public String getClientKey() {
		return clientKey;
	}

	public String getDefaultMessage() {
		return defaultMessage;
	}

	public String format(Object... args) {
		if (args == null || args.length == 0) {
			return defaultMessage;
		}
		return String.format(defaultMessage, args);
	}

	/** 对外 message：有 clientKey 则返回 clientKey（小程序分支识别），否则返回格式化文案 */
	public String resolveMessage(Object... args) {
		if (clientKey != null && !clientKey.isEmpty()) {
			return clientKey;
		}
		return format(args);
	}
}
