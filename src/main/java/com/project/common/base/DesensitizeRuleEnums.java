package com.project.common.base;

import cn.hutool.core.util.DesensitizedUtil;
import lombok.AllArgsConstructor;

import java.util.function.Function;

@AllArgsConstructor
public enum DesensitizeRuleEnums {

	CHINESE_NAME("中文姓名", DesensitizedUtil::chineseName), 
	ID_CARD("身份证号", s -> DesensitizedUtil.idCardNum(s, 3, 4)),
	FIXED_PHONE("固定电话", DesensitizedUtil::fixedPhone), 
	MOBILE_PHONE("手机号", DesensitizedUtil::mobilePhone),
	ADDRESS("地址", s -> DesensitizedUtil.address(s, 8)), 
	EMAIL("电子邮箱", DesensitizedUtil::email),
	PASSWORD("密码", DesensitizedUtil::password), 
	CAR_LICENSE("车牌号", DesensitizedUtil::carLicense),
	BANK_CARD("银行卡", DesensitizedUtil::bankCard);

	public final String label;
	public final Function<String, String> desensitize;

	public String getLabel() {
		return label;
	}

	public Function<String, String> desensitize() {
		return desensitize;
	}

	public static DesensitizeRuleEnums fromName(String name) {
		if (name == null || name.isEmpty()) {
			return null;
		}
		try {
			return DesensitizeRuleEnums.valueOf(name.trim());
		} catch (IllegalArgumentException ex) {
			return null;
		}
	}

	public static String mask(String ruleName, String value) {
		if (value == null || value.isEmpty()) {
			return value;
		}
		DesensitizeRuleEnums rule = fromName(ruleName);
		if (rule == null) {
			return value;
		}
		return rule.desensitize().apply(value);
	}
}
