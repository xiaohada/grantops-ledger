package com.project.common.util;

import com.project.common.base.BusinessException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Blob;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class StringUtils extends org.apache.commons.lang.StringUtils {

	private static final Pattern HUMP_PATTERN = Pattern.compile("[A-Z]");
	private static final Pattern LINE_PATTERN = Pattern.compile("_(\\w)");

	public static String humpToUnderline(String str) {
		if (str == null || str.isEmpty()) {
			return str;
		}
		Matcher matcher = HUMP_PATTERN.matcher(str);
		StringBuffer sb = new StringBuffer();
		while (matcher.find()) {
			matcher.appendReplacement(sb, "_" + matcher.group(0).toLowerCase());
		}
		matcher.appendTail(sb);
		return sb.toString();
	}

	public static String underlineToHump(String str) {
		if (str == null || str.length() < 2 || "_".equals(str.substring(0, 1))) {
			return str;
		}
		str = str.toLowerCase();
		Matcher matcher = LINE_PATTERN.matcher(str);
		StringBuffer sb = new StringBuffer();
		while (matcher.find()) {
			matcher.appendReplacement(sb, matcher.group(1).toUpperCase());
		}
		matcher.appendTail(sb);
		return sb.toString();
	}
	public static int GENT_NUM = 0;

	/** 按数据库 varchar 长度截断，避免 Data truncation SQL 异常 */
	public static String fitLength(String value, int maxLength) {
		if (value == null || maxLength <= 0) {
			return value;
		}
		return value.length() <= maxLength ? value : value.substring(0, maxLength);
	}

	// 密钥仅来自 application.yml 的 encryption 段（经 StringUtilsInitializer 注入），
	// 源码不留默认值——yml 缺失时加密直接失败（fail-fast），杜绝静默使用弱默认密钥
	private static String keywords;
	private static String encryptconf;
	private static String ALGORITHM = "AES";
	private static String TRANSFORMATION = "AES/CBC/PKCS5Padding";
	private static String fileUploadPath;

	public static void init(String keywordsVal, String encryptconfVal, String algorithmVal, String transformationVal,
			String uploadPathVal) {
		if (isNotBlank(keywordsVal)) {
			keywords = keywordsVal;
		}
		if (isNotBlank(encryptconfVal)) {
			encryptconf = encryptconfVal;
		}
		if (isNotBlank(algorithmVal)) {
			ALGORITHM = algorithmVal;
		}
		if (isNotBlank(transformationVal)) {
			TRANSFORMATION = transformationVal;
		}
		if (isNotBlank(uploadPathVal)) {
			fileUploadPath = uploadPathVal;
		}
	}

	/**
	 * 生成 AES 密钥算法
	 * 
	 * @return 密钥的Base64 编码字符串
	 * @throws Exception
	 *             异常
	 */
	public static String generateKey() throws Exception {
		KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
		keyGenerator.init(128);
		SecretKey secretKey = keyGenerator.generateKey();
		String AESkey = Base64.getEncoder().encodeToString(secretKey.getEncoded());
		return AESkey;
	}

	/**
	 * 生成初始化向量算法
	 * 
	 * @return 初始化向量的 Base64 编码字符串
	 */
	public static String generateIV() {
		byte[] iv = new byte[16];
		SecureRandom secureRandom = new SecureRandom();
		secureRandom.nextBytes(iv);
		String IVStr = Base64.getEncoder().encodeToString(iv);
		return IVStr;
	}

	/**
	 * 加密字符串
	 * 
	 * @param plainText
	 *            明文
	 * @param key
	 *            密钥的Base64 编码字符串
	 * @param iv
	 *            初始化向量的 Base64 编码字符串
	 * @return 加密后的 Base64 编码字符串
	 * @throws Exception
	 *             异常
	 */
	public static String encrypt(String plainText) throws Exception {
		byte[] keyBytes = Base64.getDecoder().decode(encryptconf.substring(0, 24));
		byte[] ivBytes = Base64.getDecoder().decode(encryptconf.substring(24));
		SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);
		IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
		Cipher cipher = Cipher.getInstance(TRANSFORMATION);
		cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
		byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
		return Base64.getEncoder().encodeToString(encryptedBytes);
	}

	/**
	 * 解密字符串
	 * 
	 * @param cipherText
	 *            密文（Base64 编码字符串
	 * @param key
	 *            密钥的Base64 编码字符串
	 * @param iv
	 *            初始化向量的 Base64 编码字符串
	 * @return 解密后的明文
	 * @throws Exception
	 *             异常
	 */
	public static String decrypt(String cipherText) throws Exception {
		byte[] keyBytes = Base64.getDecoder().decode(encryptconf.substring(0, 24));
		byte[] ivBytes = Base64.getDecoder().decode(encryptconf.substring(24));
		byte[] cipherBytes = Base64.getDecoder().decode(cipherText);
		SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);
		IvParameterSpec ivParameterSpec = new IvParameterSpec(ivBytes);
		Cipher cipher = Cipher.getInstance(TRANSFORMATION);
		cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
		byte[] decryptedBytes = cipher.doFinal(cipherBytes);
		return new String(decryptedBytes, StandardCharsets.UTF_8);
	}

	// 定义判别用户身份证号的是否正确（15位或18位，最后一位可以为字母）
	public static boolean isIDNumber(String IDNumber) {
		if (IDNumber == null || "".equals(IDNumber)) {
			return false;
		}
		String regularExpression = "(^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$)|"
				+ "(^[1-9]\\d{5}\\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\\d{3}$)";
		boolean matches = IDNumber.matches(regularExpression);
		if (!matches) {
			return false;
		}
		if (IDNumber.length() == 18) {
			try {
				char[] charArray = IDNumber.toCharArray();
				int[] idCardWi = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
				String[] idCardY = {"1", "0", "X", "9", "8", "7", "6", "5", "4", "3", "2"};
				int sum = 0;
				for (int i = 0; i < idCardWi.length; i++) {
					int current = Integer.parseInt(String.valueOf(charArray[i]));
					sum += current * idCardWi[i];
				}
				char idCardLast = charArray[17];
				int idCardMod = sum % 11;
				return idCardY[idCardMod].equalsIgnoreCase(String.valueOf(idCardLast));
			} catch (Exception e) {
				return false;
			}
		}
		return true;
	}

	/***
	 * MD5加密 生成大写32位md5键
	 */
	public static String string2MD5(String inStr) {
		try {
			MessageDigest md5 = MessageDigest.getInstance("MD5");
			char[] charArray = inStr.toCharArray();
			byte[] byteArray = new byte[charArray.length];
			for (int i = 0; i < charArray.length; i++) {
				byteArray[i] = (byte) charArray[i];
			}
			byte[] md5Bytes = md5.digest(byteArray);
			StringBuffer hexValue = new StringBuffer();
			for (int i = 0; i < md5Bytes.length; i++) {
				int val = ((int) md5Bytes[i]) & 0xff;
				if (val < 16) {
					hexValue.append("0");
				}
				hexValue.append(Integer.toHexString(val));
			}
			return hexValue.toString().toUpperCase();
		} catch (Exception e) {
			e.printStackTrace();
			return "";
		}
	}

	/**
	 * token混合加密
	 * 
	 * @param mixString
	 * @return
	 */
	public static final String antMixChar(String mixString) {
		StringBuffer sb_a = new StringBuffer(keywords);
		StringBuffer sb_b = new StringBuffer(keywords);
		StringBuffer sb_2 = new StringBuffer(keywords);
		char[] chars = mixString.toCharArray();
		sb_a.setLength(0);
		sb_2.setLength(0);
		for (int i = 0; i < chars.length; i++) {
			if (i % 3 == 0) {
				sb_a.append(chars[i]);
			} else {
				sb_2.append(chars[i]);
			}

		}
		sb_b.setLength(0);
		char[] chars_temp = sb_a.toString().toCharArray();
		for (int i = 0; i < chars_temp.length; i++) {
			if (i % 4 == 0) {
				continue;
			} else {
				sb_b.append(chars_temp[i]);
			}
		}
		return sb_2 + ":" + sb_b;
	}
	/**
	 * 数字加密混合,每隔三位添加一位随机数
	 *
	 * @param number
	 * @return mixChar
	 */
	public static String mixNumber() {
		long now = System.currentTimeMillis();
		Random r = new Random();
		StringBuffer sb = new StringBuffer("");
		char[] chars = String.valueOf(now).toCharArray();
		for (int i = 0; i < chars.length; i++) {
			if (i % 3 == 0) {
				sb.append(r.nextInt(10));
			}
			sb.append(chars[i]);
		}
		return sb.toString();
	}

	public static String mixString(String str, String mixTime) {
		char[] chars = String.valueOf(str).toCharArray();
		char[] t_chars = String.valueOf(mixTime).toCharArray();
		StringBuffer sb = new StringBuffer("");
		for (int i = 0; i < chars.length; i++) {
			if (i % 2 == 0) {
				sb.append(t_chars[i / 2]);
			}
			sb.append(chars[i]);
		}
		return sb.toString();
	}

	/**
	 * 生成用户名和IP地址混合加密字符串
	 * 
	 * @param name
	 * @param IP4
	 * @return
	 */
	public static final String getMixName(String name, String IP4) {
		return getIPAddressNumeric(IP4) + mixString(string2MD5(name), mixNumber());
	}

	/**
	 * @see 检查token时间有效键
	 * @param token
	 * @param validsecond
	 *            [600000:10分钟,1800000:30分钟,0:默认,-1:不验证]
	 * @return MD5(username)
	 */
	public static String checkValidTime(String token, long validsecond) {
		try {
			if (isBlank(token) || token.length() < 48) {
				return null;
			} else {
				token = token.substring(16);

				String[] strs = StringUtils.antMixChar(token).split(":");
				long now = System.currentTimeMillis();
				Pattern pattern = Pattern.compile("[^\\d]");
				String regstr = pattern.matcher(strs[1]).replaceAll("");
				if (strs[1].length() != regstr.length()) {
					return null;
				} else {
					long send = Long.parseLong(strs[1] + "0");
					// -1：跳过时间校验，仅验键token 格式
					if (validsecond == -1) {
						return strs[0];
					}
					if (validsecond == 0) {
						validsecond = 600000;
					}
					if ((now - send) / validsecond <= 0) {
						return strs[0];
					} else {
						return null;
					}
				}
			}

		} catch (Exception e) {
			throw new BusinessException("token analyses error...", e);
		}
	}

	/**
	 * 将IP4地址转换键6位的无符号整键
	 * 
	 * @param ip4
	 * @return
	 */
	public static String getIPAddressNumeric(String ip4) {
		try {
			InetAddress inetAddress = InetAddress.getByName(ip4);
			byte[] bytes = inetAddress.getAddress();
			long ipValue = 0;
			for (byte b : bytes) {
				ipValue = (ipValue << 8) | (b & 0xFF);
			}
			String ipString = String.format("%016d", ipValue);
			return ipString;
		} catch (UnknownHostException e) {
			e.printStackTrace();
			return null;
		}

	}

	/**
	 * @see 获得一键8字符的UUID(已去除其键 个连接符 -)
	 * @return String UUID
	 */
	public static String getUUID() {
		String s = UUID.randomUUID().toString();
		return s.substring(0, 8) + s.substring(9, 13) + s.substring(14, 18) + s.substring(19, 23) + s.substring(24);
	}

	/** 获取当前时间字符(yyyyMMddHHmmssSSS) */
	public static String getDateTimeMilStr() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmssSSS");
		return sdf.format(new Date());
	}

	/** 获取当前时间字符(HHmmssSSS) */
	public static int getTimeMilID() {
		SimpleDateFormat sdf = new SimpleDateFormat("HHmmssSSS");
		return Integer.valueOf(sdf.format(new Date()));
	}
	/** 获取当前时间字符(yyyyMMddHHmmss) */
	public static String getDateTimeStr() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
		return sdf.format(new Date());
	}

	/** 获取当前时间字符(yyyy-MM-dd HH:mm:ss) */
	public static String getDateTimeLocalStr() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return sdf.format(new Date());
	}

	/** 获取当前日期字符[yyyyMMdd] */
	public static String getDateStr() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		return sdf.format(new Date());
	}

	/** 获取当时时间前后几小时的时间[yyyyMMddHH] */
	public static String getDateStr(int increment) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		calendar.add(Calendar.HOUR_OF_DAY, increment);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHH");
		return sdf.format(calendar.getTime());
	}

	/**
	 * 获取未来 键past 天的日期
	 *
	 * @param past
	 * @return [yyyy-MM-dd]
	 */
	public static String getFetureDate(int past) {
		Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.DAY_OF_YEAR, calendar.get(Calendar.DAY_OF_YEAR) + past);
		Date today = calendar.getTime();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		String result = format.format(today);
		return result;
	}

	/** 获取当时时间前后几小时的时间 */
	public static Date getDate(int increment) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		calendar.add(Calendar.HOUR_OF_DAY, increment);
		return calendar.getTime();
	}

	/** 获取当时时间[yyyyMMddHH] */
	public static Date getDate(String datestr) {
		Date d = null;
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHH");
		try {
			d = sdf.parse(datestr);
		} catch (ParseException e) {
			System.out.println("时间转换异常" + e.getMessage());
		}
		return d;
	}

	/** Blob转换为byte[] */
	public static byte[] blobToBytes(Blob blob) {
		InputStream is = null;
		byte[] b = null;
		try {
			is = blob.getBinaryStream();
			b = new byte[(int) blob.length()];
			is.read(b);
			return b;
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				is.close();
				is = null;
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return b;
	}

	/** 获取当月 */
	public static String getMonth() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
		return sdf.format(new Date());
	}

	/** 获取月份 */
	public static String getMonth(int increment) {

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		calendar.add(Calendar.MONTH, increment);
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
		return sdf.format(calendar.getTime());
	}

	/** 当月的第一键 */
	public static String getMonthFirstDay(Date date) {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		Calendar c = Calendar.getInstance();
		c.setTime(date);
		c.add(Calendar.MONTH, 0);
		c.set(Calendar.DAY_OF_MONTH, 1);// 设置键键当前日期既为本月第一键
		return format.format(c.getTime());
	}

	/** 下个月的第一键 */
	public static String getNextMonthFirstDay(Date date) {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		Calendar c = Calendar.getInstance();
		c.setTime(date);
		c.add(Calendar.MONTH, 1);
		c.set(Calendar.DAY_OF_MONTH, 1);// 设置键键当前日期既为本月第一键
		return format.format(c.getTime());
	}

	/** 当月的最后一键 */
	public static String lastDayOfMonth(Date date) {
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		Calendar ca = Calendar.getInstance();
		ca.setTime(date);
		ca.set(Calendar.DAY_OF_MONTH, ca.getActualMaximum(Calendar.DAY_OF_MONTH));
		return format.format(ca.getTime());
	}

	private static final Map<String, String> readProperties() {
		ResourceBundle resource = ResourceBundle.getBundle("path");
		Map<String, String> map = new HashMap<String, String>();
		Set<String> keyset = resource.keySet();
		for (String string : keyset) {
			String value = resource.getString(string).toUpperCase();
			map.put(string.toUpperCase(), value);
		}
		return map;
	}

	public static Set<String> readTypeProperties(String key) {
		Map<String, String> map = readProperties();
		Set<String> set = new HashSet<String>();
		if (map.containsKey(key.toUpperCase())) {
			String[] strs = map.get(key.toUpperCase()).toString().split(",");
			for (String string : strs) {
				set.add(string);
			}
		}
		return set;
	}

	/**
	 * 文件重命键 *
	 * 
	 * @return saveAs
	 */
	public static String getFileName(String originalFilename) {
		String suffix = "";
		if (originalFilename != null) {
			suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
		}
		return getDateTimeMilStr() + StringUtils.getUUID().substring(0, 6).toLowerCase() + suffix;
	}

	/**
	 * 文件后缀键 *
	 * 
	 * @return filetype
	 */
	public static String getFileType(String originalFilename) {
		String suffix = "";
		if (originalFilename != null) {
			suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
		}
		return suffix;
	}

	/**
	 * 文件上传统一路径,当前工程路径上级目录下[uploadfile]文件键 *
	 * 
	 * @return filepath
	 */
	public static final String uploadPath() {
		String uploadPath = fileUploadPath != null
				? fileUploadPath
				: System.getProperty("user.dir").replace("\\", "/") + "/../uploadfile/";
		File dir = new File(uploadPath);
		if (!dir.exists()) {
			dir.mkdir();
		}
		return uploadPath;
	}
}
