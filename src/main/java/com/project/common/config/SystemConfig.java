package com.project.common.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * 系统中常量配置注册成bean使用
 *
 * @author Administrator
 *
 */
@Setter
@Getter
@Configuration
public class SystemConfig {

	@Value("${swagger.show}")
	private boolean swagger2show;

	@Value("${swagger.v3path}")
	private String[] exclude_url;

	@Value("${swagger.scanpackage}")
	private String scanpackage;

	@Value("${server.tokenValid}")
	private Long tokenValidTime;

	@Value("${server.servlet.session.timeout}")
	private Long sessionTimeout;

	/** 登录图形验证码 Redis TTL（秒），默认 60 */
	@Value("${server.captcha-expire-seconds:60}")
	private long captchaExpireSeconds;

	/** 同一 IP 每分钟最多登录尝试次数 */
	@Value("${server.login-rate-limit-per-minute:20}")
	private long loginRateLimitPerMinute;

	/** 连续密码错误达到该次数后锁定账号 */
	@Value("${server.login-max-fail-attempts:5}")
	private long loginMaxFailAttempts;

	/** 账号锁定时长（分钟） */
	@Value("${server.login-lock-minutes:15}")
	private long loginLockMinutes;

	@Value("${server.systemId}")
	private String systemId;

	// 主数据库方言配置
	@Value("${spring.datasource.primary.dialect}")
	private String dialect;

	// 主数据库链接表前缀配置
	@Value("${spring.datasource.primary.linkTablePrefix}")
	private String linkTablePrefix;

	// 级联额外数据库名键 @Value("${extDatabase.tableSchema}")
	private String extDBtableSchema;

	// 级联额外数据库表前缀
	@Value("${extDatabase.tablePrefix}")
	private String extDBtablePrefix;

	@Value("${redis.keys.cacheToken}")
	private String redisCacheTokenKey;
	@Value("${redis.keys.dictionary}")
	private String redisDictionaryKey;
	@Value("${redis.keys.sessionUser}")
	private String redisSessionUserKey;
	@Value("${redis.keys.userMenus}")
	private String redisUserMenusKey;
	@Value("${redis.keys.systemMenus}")
	private String redisSystemMenusKey;
	@Value("${redis.keys.deviceUuid}")
	private String redisDeviceUuidKey;
	@Value("${redis.keys.systemRole}")
	private String redisSystemRoleKey;

	@Value("${encryption.keywords}")
	private String encryptionKeywords;
	@Value("${encryption.encryptConf}")
	private String encryptionEncryptConf;
	@Value("${encryption.algorithm}")
	private String encryptionAlgorithm;
	@Value("${encryption.transformation}")
	private String encryptionTransformation;

	@Value("${file.upload.path}")
	private String fileUploadPath;

	public boolean isSwaggerShow() {
		return swagger2show;
	}

	public String getLinkTablePrefix() {
		return linkTablePrefix;
	}

	public void setLinkTablePrefix(String linkTablePrefix) {
		this.linkTablePrefix = linkTablePrefix;
	}

}