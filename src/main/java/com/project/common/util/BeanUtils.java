package com.project.common.util;

import java.beans.BeanInfo;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bean工具类，用于对象与Map之间的转换
 */
public final class BeanUtils {

	/**
	 * 将Map绑定到已有的Bean对象
	 * 
	 * @param map
	 *            数据源Map
	 * @param obj
	 *            目标Bean对象
	 * @return 绑定后的Bean对象
	 */
	public static Object BindMapToBean(Map<String, Object> map, Object obj) {
		if (map == null || obj == null) {
			return obj;
		}
		try {
			BeanInfo beanInfo = Introspector.getBeanInfo(obj.getClass());
			PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
			for (PropertyDescriptor property : propertyDescriptors) {
				String key = property.getName();
				if ("class".equals(key)) {
					continue;
				}
				// 尝试不同的键名匹配
				Object value = getValueFromMap(map, key);
				if (value != null) {
					Method setter = property.getWriteMethod();
					if (setter != null) {
						Class<?> paramType = setter.getParameterTypes()[0];
						Object convertedValue = convertValue(value, paramType);
						if (convertedValue != null) {
							setter.invoke(obj, convertedValue);
						}
					}
				}
			}
		} catch (Exception e) {
			System.err.println("BindMapToBean Error: " + e.getMessage());
			e.printStackTrace();
		}
		return obj;
	}

	/**
	 * 将Map转换为新的Bean对象
	 * 
	 * @param map
	 *            数据源Map
	 * @param clazz
	 *            目标Bean键
	 * @return 转换后的Bean对象
	 */
	public static Object transMapToBean(Map<String, Object> map, Class<?> clazz) {
		if (map == null || clazz == null) {
			return null;
		}
		Object newobj = null;
		try {
			newobj = clazz.getDeclaredConstructor().newInstance(); // 使用无参构造器创建对象
			BeanInfo beanInfo = Introspector.getBeanInfo(newobj.getClass());
			PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
			for (PropertyDescriptor property : propertyDescriptors) {
				String key = property.getName();
				if ("class".equals(key)) {
					continue;
				}
				// 尝试不同的键名匹配
				Object value = getValueFromMap(map, key);
				if (value != null) {
					Method setter = property.getWriteMethod();
					if (setter != null) {
						Class<?> paramType = setter.getParameterTypes()[0];
						Object convertedValue = convertValue(value, paramType);
						if (convertedValue != null) {
							setter.invoke(newobj, convertedValue);
						}
					}
				}
			}
		} catch (Exception e) {
			System.err.println("transMapToBean Error: " + e.getMessage());
			e.printStackTrace();
		}
		return newobj;
	}

	public static Map<String, Object> transBeanToMap(Object bean) {
		Map<String, Object> returnMap = new HashMap<String, Object>();
		if (bean == null) {
			return returnMap;
		}
		try {
			Class<?> type = bean.getClass();
			BeanInfo beanInfo = Introspector.getBeanInfo(type);
			PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
			for (PropertyDescriptor descriptor : propertyDescriptors) {
				String propertyName = descriptor.getName();
				if (!"class".equals(propertyName)) {
					Method readMethod = descriptor.getReadMethod();
					if (readMethod != null) {
						Object result = readMethod.invoke(bean);
						if (result != null) {
							returnMap.put(propertyName, result);
						} else {
							returnMap.put(propertyName, null);
						}
					}
				}
			}
		} catch (Exception e) {
			System.err.println("transBeanToMap Error: " + e.getMessage());
			e.printStackTrace();
		}
		return returnMap;
	}

	/** 实体转展示行 Map，可追加计算字段 */
	public static Map<String, Object> viewRow(Object bean, Map<String, Object> extras) {
		Map<String, Object> row = transBeanToMap(bean);
		if (extras != null && !extras.isEmpty()) {
			row.putAll(extras);
		}
		return row;
	}

	public static Map<String, Object> viewRow(Object bean, String extraKey, Object extraValue) {
		Map<String, Object> row = transBeanToMap(bean);
		if (extraKey != null) {
			row.put(extraKey, extraValue);
		}
		return row;
	}

	/**
	 * 将Map列表转换为Bean列表
	 * 
	 * @param list
	 *            Map列表
	 * @param clazz
	 *            目标Bean键
	 * @return Bean列表
	 */
	public static List<?> ListChange(List<Map<String, Object>> list, Class<?> clazz) {
		List<Object> objList = new ArrayList<Object>();
		if (list != null && !list.isEmpty()) {
			for (Map<String, Object> map : list) {
				Object bean = transMapToBean(map, clazz);
				if (bean != null) {
					objList.add(bean);
				}
			}
		}
		return objList;
	}

	/**
	 * 从Map中获取值，尝试不同的键名格键
	 * 
	 * @param map
	 *            数据源Map
	 * @param key
	 *            基础键名
	 * @return 获取到的键
	 */
	public static Object getValueFromMap(Map<String, Object> map, String key) {
		if (map.containsKey(key)) {
			return map.get(key);
		}
		String upkey = key.toUpperCase();
		if (map.containsKey(upkey)) {
			return map.get(upkey);
		}
		String lowkey = key.toLowerCase();
		if (map.containsKey(lowkey)) {
			return map.get(lowkey);
		}
		// 尝试驼峰和下划线转换
		String snakekey = StringUtils.underlineToHump(key);
		if (map.containsKey(snakekey)) {
			return map.get(snakekey);
		}
		String linekey = StringUtils.humpToUnderline(key);
		if (map.containsKey(linekey)) {
			return map.get(linekey);
		}
		return null;
	}

	/**
	 * 类型转换工具方法
	 * 
	 * @param value
	 *            原始键
	 * @param targetType
	 *            目标类型
	 * @return 转换后的键
	 */
	public static Object convertValue(Object value, Class<?> targetType) {
		if (value == null) {
			return null;
		}
		if (targetType.isAssignableFrom(value.getClass())) {
			return value;
		}
		String strValue = value.toString();
		try {
			if (targetType == String.class) {
				return strValue;
			} else if (targetType == Integer.class || targetType == int.class) {
				return Integer.valueOf(strValue);
			} else if (targetType == Long.class || targetType == long.class) {
				return Long.valueOf(strValue);
			} else if (targetType == Double.class || targetType == double.class) {
				return Double.valueOf(strValue);
			} else if (targetType == Float.class || targetType == float.class) {
				return Float.valueOf(strValue);
			} else if (targetType == Boolean.class || targetType == boolean.class) {
				return Boolean.valueOf(strValue);
			} else if (targetType == Short.class || targetType == short.class) {
				return Short.valueOf(strValue);
			} else if (targetType == Byte.class || targetType == byte.class) {
				return Byte.valueOf(strValue);
			} else if (targetType == Character.class || targetType == char.class) {
				return strValue.length() > 0 ? strValue.charAt(0) : null;
			}
		} catch (Exception e) {
			System.err.println("Type conversion error: " + e.getMessage());
		}
		return null;
	}

	public static void copyProperties(Object source, Object target) {
		if (source == null || target == null) {
			return;
		}
		try {
			BeanInfo beanInfo = Introspector.getBeanInfo(source.getClass());
			PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
			for (PropertyDescriptor property : propertyDescriptors) {
				String key = property.getName();
				if ("class".equals(key)) {
					continue;
				}
				Method getter = property.getReadMethod();
				Method setter = property.getWriteMethod();
				if (getter == null || setter == null) {
					continue;
				}
				Object value = getter.invoke(source);
				if (value != null) {
					Class<?> paramType = setter.getParameterTypes()[0];
					Object convertedValue = convertValue(value, paramType);
					if (convertedValue != null) {
						setter.invoke(target, convertedValue);
					}
				}
			}
		} catch (Exception e) {
			System.err.println("copyProperties Error: " + e.getMessage());
		}
	}
}
