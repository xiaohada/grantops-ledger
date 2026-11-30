
package com.project.common.util;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.persistence.Transient;
import com.project.common.base.UserRequest;

/**
 * 
 * @title SqlBuildUtils
 * @description 原生SQL查询组装工具类，支持MySQL、Oracle、SQL Server多数据库适配
 * @author xiaohada
 * @date 2025-6-7
 * @version 2.0.0
 */
public final class SqlBuildUtils {

	private static final Pattern SORT_COLUMN_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*$");

	private static final Map<String, String> SORT_COLUMN_ALIASES;

	/** 实体字段列名索引：{列名去下划线全小写 → 标准列名}，用于反推被大写化的查询字段 */
	private static final Map<Class<?>, Map<String, String>> ENTITY_FIELD_INDEX = new ConcurrentHashMap<>();

	/** S_/LK_ 等查询键去掉前缀后，全大写拼接字段名 → 数据库列名 */
	private static final Map<String, String> QUERY_FIELD_OVERRIDES;

	static {
		Map<String, String> aliases = new HashMap<>();
		aliases.put("create_date", "create_time");
		aliases.put("update_date", "update_time");
		SORT_COLUMN_ALIASES = Collections.unmodifiableMap(aliases);

		Map<String, String> queryOverrides = new HashMap<>();
		QUERY_FIELD_OVERRIDES = Collections.unmodifiableMap(queryOverrides);
	}

	/**
	 * 数据库类型枚举
	 */
	public enum DatabaseType {
		MySQL, Oracle, SQLServer
	}

	// MySQL关键字列表
	private static final Set<String> MYSQL_KEYWORDS = new HashSet<>(Arrays.asList("ADD", "ALL", "ALTER", "ANALYZE",
			"AND", "AS", "ASC", "ASENSITIVE", "BEFORE", "BETWEEN", "BIGINT", "BINARY", "BLOB", "BOTH", "BY", "CALL",
			"CASCADE", "CASE", "CHANGE", "CHAR", "CHARACTER", "CHECK", "COLLATE", "COLUMN", "CONDITION", "CONNECTION",
			"CONSTRAINT", "CONTINUE", "CONVERT", "CREATE", "CROSS", "CURRENT_DATE", "CURRENT_TIME", "CURRENT_TIMESTAMP",
			"CURRENT_USER", "CURSOR", "DATABASE", "DATABASES", "DAY_HOUR", "DAY_MICROSECOND", "DAY_MINUTE",
			"DAY_SECOND", "DEC", "DECIMAL", "DECLARE", "DEFAULT", "DELAYED", "DELETE", "DESC", "DESCRIBE",
			"DETERMINISTIC", "DISTINCT", "DISTINCTROW", "DIV", "DOUBLE", "DROP", "DUAL", "EACH", "ELSE", "ELSEIF",
			"EMPTY", "ENCLOSED", "ESCAPED", "EXISTS", "EXIT", "EXPLAIN", "FALSE", "FETCH", "FLOAT", "FLOAT4", "FLOAT8",
			"FOR", "FORCE", "FOREIGN", "FROM", "FULLTEXT", "FUNCTION", "GRANT", "GROUP", "HAVING", "HIGH_PRIORITY",
			"HOUR_MICROSECOND", "HOUR_MINUTE", "HOUR_SECOND", "IF", "IGNORE", "IN", "INDEX", "INFILE", "INNER", "INOUT",
			"INSENSITIVE", "INSERT", "INT", "INT1", "INT2", "INT3", "INT4", "INT8", "INTEGER", "INTERVAL", "INTO", "IS",
			"ITERATE", "JOIN", "KEY", "KEYS", "KILL", "LABEL", "LEADING", "LEAVE", "LEFT", "LIKE", "LIMIT", "LINEAR",
			"LINES", "LOAD", "LOCALTIME", "LOCALTIMESTAMP", "LOCK", "LONG", "LONGBLOB", "LONGTEXT", "LOOP",
			"LOW_PRIORITY", "MATCH", "MAXVALUE", "MEDIUMBLOB", "MEDIUMINT", "MEDIUMTEXT", "MIDDLEINT",
			"MINUTE_MICROSECOND", "MINUTE_SECOND", "MOD", "MODIFIES", "NATURAL", "NOT", "NO_WRITE_TO_BINLOG", "NULL",
			"NUMERIC", "ON", "OPTIMIZE", "OPTION", "OPTIONAL", "OR", "ORDER", "OUT", "OUTER", "OUTFILE", "PRECISION",
			"PRIMARY", "PRIVILEGES", "PROCEDURE", "PURGE", "RANGE", "READ", "READS", "REAL", "RECURSIVE", "REFERENCES",
			"REGEXP", "RELEASE", "RENAME", "REPEAT", "REPLACE", "REQUIRE", "RESTRICT", "RETURN", "REVOKE", "RIGHT",
			"RLIKE", "SCHEMA", "SCHEMAS", "SECOND_MICROSECOND", "SELECT", "SENSITIVE", "SEPARATOR", "SET", "SHOW",
			"SMALLINT", "SMALLINT UNSIGNED", "SPATIAL", "SPECIFIC", "SQL", "SQL_BIG_RESULT", "SQL_CALC_FOUND_ROWS",
			"SQL_SMALL_RESULT", "SSL", "STARTING", "STRAIGHT_JOIN", "TABLE", "TABLES", "TERMINATED", "THEN", "TINYBLOB",
			"TINYINT", "TINYINT UNSIGNED", "TINYTEXT", "TO", "TRAILING", "TRIGGER", "TRUE", "UNDO", "UNION", "UNIQUE",
			"UNLOCK", "UNSIGNED", "UPDATE", "USAGE", "USE", "USING", "UTC_DATE", "UTC_TIME", "UTC_TIMESTAMP", "VALUES",
			"VARBINARY", "VARCHAR", "VARCHARACTER", "VARYING", "WHEN", "WHERE", "WHILE", "WITH", "WRITE", "XOR",
			"YEAR_MONTH"));

	// Oracle关键字列表
	private static final Set<String> ORACLE_KEYWORDS = new HashSet<>(Arrays.asList("ACCESS", "ADD", "ALL", "ALTER",
			"AND", "ANY", "ARRAY", "AS", "ASC", "AT", "AUTHID", "AVG", "BETWEEN", "BINARY_INTEGER", "BLOB", "BOOLEAN",
			"BOTH", "BY", "CASE", "CHAR", "CHAR_BASE", "CHECK", "CLOB", "CLOSE", "COALESCE", "COLLECT", "COMMIT",
			"CONNECT", "CONSTANT", "CREATE", "CURRENT", "CURSOR", "DATABASE", "DATE", "DAY", "DECLARE", "DEFAULT",
			"DELETE", "DESC", "DISTINCT", "DO", "DROP", "ELSE", "ELSIF", "END", "EXCEPTION", "EXISTS", "EXIT", "FALSE",
			"FETCH", "FLOAT", "FOR", "FROM", "FUNCTION", "GET", "GOTO", "GRANT", "GROUP", "HAVING", "HOUR",
			"IDENTIFIED", "IF", "IN", "INDEX", "INDICATOR", "INSERT", "INTEGER", "INTERFACE", "INTERSECT", "INTO", "IS",
			"ISOLATION", "JAVA", "LANGUAGE", "LIKE", "LONG", "LOOP", "MAX", "MIN", "MINUTE", "MLSLABEL", "MOD", "MODE",
			"MONTH", "NATIONAL", "NATURAL", "NATURALN", "NEW", "NEXTVAL", "NOCOPY", "NOT", "NOWAIT", "NULL", "NUMBER",
			"OBJECT", "OF", "ON", "OPEN", "OPERATOR", "OR", "ORDER", "ORACLE", "OTHERS", "OUT", "OVERLAPS", "PACKAGE",
			"PARTITION", "PCTFREE", "PLS_INTEGER", "POSITIVE", "POSITIVEN", "PRAGMA", "PRIOR", "PRIVATE", "PROCEDURE",
			"PUBLIC", "RAISE", "RANGE", "RAW", "REAL", "RECORD", "REF", "REMAINDER", "RENAME", "RESOURCE", "RETURN",
			"REVOKE", "ROLLBACK", "ROW", "ROWID", "ROWNUM", "SAVEPOINT", "SECOND", "SELECT", "SEPARATE", "SET", "SHARE",
			"SIZE", "SMALLINT", "SPACE", "SQL", "SQLCODE", "SQLERRM", "START", "STDDEV", "SUBTYPE", "SUM", "SYNONYM",
			"SYSDATE", "TABLE", "THEN", "TIME", "TIMESTAMP", "TO", "TRANSACTION", "TRIGGER", "TRUE", "TYPE", "UNION",
			"UNIQUE", "UPDATE", "USE", "VALUE", "VALUES", "VARRAY", "VARCHAR", "VARCHAR2", "VARYING", "VIEW", "WHEN",
			"WHENEVER", "WHERE", "WHILE", "WITH", "WORK", "WRITE", "YEAR", "ZONE"));

	// SQL Server关键字列表
	private static final Set<String> SQLSERVER_KEYWORDS = new HashSet<>(Arrays.asList("ADD", "ALL", "ALTER", "AND",
			"ANY", "AS", "ASC", "AUTHORIZATION", "BACKUP", "BEGIN", "BETWEEN", "BREAK", "BROWSE", "BULK", "BY",
			"CASCADE", "CASE", "CHECK", "CLOSE", "CLUSTERED", "COALESCE", "COLLATE", "COLUMN", "COMMIT", "COMPUTE",
			"CONSTRAINT", "CONTAINS", "CONTAINSTABLE", "CONTINUE", "CONVERT", "CREATE", "CROSS", "CURRENT",
			"CURRENT_DATE", "CURRENT_TIME", "CURRENT_TIMESTAMP", "CURRENT_USER", "CURSOR", "DATABASE", "DBCC",
			"DEALLOCATE", "DECLARE", "DEFAULT", "DELETE", "DENY", "DESC", "DISK", "DISTINCT", "DISTRIBUTED", "DOUBLE",
			"DROP", "DUMMY", "DUMP", "ELSE", "END", "ERRLVL", "ESCAPE", "EXCEPT", "EXEC", "EXECUTE", "EXISTS", "EXIT",
			"FETCH", "FILE", "FILLFACTOR", "FOR", "FOREIGN", "FREETEXT", "FREETEXTTABLE", "FROM", "FULL", "FUNCTION",
			"GOTO", "GRANT", "GROUP", "HAVING", "HOLDLOCK", "IDENTITY", "IDENTITY_INSERT", "IDENTITYCOL", "IF", "IN",
			"INDEX", "INNER", "INSERT", "INTERSECT", "INTO", "IS", "JOIN", "KEY", "KILL", "LEFT", "LIKE", "LINENO",
			"LOAD", "MERGE", "NATIONAL", "NOCHECK", "NONCLUSTERED", "NOT", "NULL", "NULLIF", "OF", "OFF", "OFFSETS",
			"ON", "OPEN", "OPENDATASOURCE", "OPENQUERY", "OPENROWSET", "OPENSXML", "OPTION", "OR", "ORDER", "OUTER",
			"OVER", "PERCENT", "PIVOT", "PLAN", "PRECISION", "PRIMARY", "PRINT", "PROC", "PROCEDURE", "PUBLIC",
			"RAISERROR", "READ", "READTEXT", "RECONFIGURE", "REFERENCES", "REPLICATION", "RESTORE", "RESTRICT",
			"RETURN", "REVERT", "REVOKE", "RIGHT", "ROLLBACK", "ROWCOUNT", "ROWGUIDCOL", "RULE", "SAVE", "SCHEMA",
			"SECURITYAUDIT", "SELECT", "SESSION_USER", "SET", "SETUSER", "SHUTDOWN", "SOME", "STATISTICS",
			"SYSTEM_USER", "TABLE", "TEXTSIZE", "THEN", "TO", "TOP", "TRAN", "TRANSACTION", "TRIGGER", "TRUNCATE",
			"TRY_CONVERT", "UNION", "UNIQUE", "UNPIVOT", "UPDATE", "UPDATETEXT", "USE", "USER", "VALUES", "VARYING",
			"VIEW", "WAITFOR", "WHEN", "WHERE", "WHILE", "WITH", "WRITETEXT"));

	/**
	 * 根据数据库类型处理关键字
	 * 
	 * @param field  字段名
	 * @param dbType 数据库类型
	 * @return 处理后的字段名
	 */
	public static String handleKeyword(String field, DatabaseType dbType) {
		switch (dbType) {
		case MySQL:
			return handleMySqlKeyword(field);
		case Oracle:
			return handleOracleKeyword(field);
		case SQLServer:
			return handleSqlServerKeyword(field);
		default:
			return handleMySqlKeyword(field);
		}
	}

	/**
	 * 处理MySQL关键字，给关键字加上反引号
	 * 
	 * @param field 字段名
	 * @return 处理后的字段名
	 */
	public static String handleMySqlKeyword(String field) {
		if (MYSQL_KEYWORDS.contains(field.toUpperCase())) {
			return "`" + field + "`";
		}
		return field;
	}

	/**
	 * 处理Oracle关键字，给关键字加上双引号
	 * 
	 * @param field 字段名
	 * @return 处理后的字段名
	 */
	public static String handleOracleKeyword(String field) {
		if (ORACLE_KEYWORDS.contains(field.toUpperCase())) {
			return "\"" + field + "\"";
		}
		return field;
	}

	/**
	 * 处理SQL Server关键字，给关键字加上方括号
	 * 
	 * @param field 字段名
	 * @return 处理后的字段名
	 */
	public static String handleSqlServerKeyword(String field) {
		if (SQLSERVER_KEYWORDS.contains(field.toUpperCase())) {
			return "[" + field + "]";
		}
		return field;
	}

	/**
	 * 生成SQL查询条件（默认MySQL）
	 * 
	 * @param map 查询参数映射
	 * @return 生成的SQL条件字符串
	 */
	public static String NPJTQuerySql(Map<String, Object> map) {
		return NPJTQuerySql(map, DatabaseType.MySQL, null);
	}

	/**
	 * 生成SQL查询条件（支持多数据库）
	 *
	 * @param map    查询参数映射
	 * @param dbType 数据库类型
	 * @return 生成的SQL条件字符串
	 * @example 输入: { "S_id": 1, "LK_name": "张三", "GT_age": 18, "ORDERNAME":
	 *          "created_time", "ORDER": "desc" } 输出: " and id=:S_id and name like
	 *          :LK_name and age>:GT_age order by created_time desc"
	 */
	public static String NPJTQuerySql(Map<String, Object> map, DatabaseType dbType) {
		return NPJTQuerySql(map, dbType, null);
	}

	/**
	 * 生成SQL查询条件（支持多数据库 + 实体字段反推）
	 *
	 * @param map         查询参数映射
	 * @param dbType      数据库类型
	 * @param entityClass 实体类（用于把被大写化的驼峰字段如 NICKNAME 反推为 nick_name，可为 null）
	 * @return 生成的SQL条件字符串
	 */
	public static String NPJTQuerySql(Map<String, Object> map, DatabaseType dbType, Class<?> entityClass) {
		Map<String, Object> params = new HashMap<>(map);
		StringBuffer apsql = new StringBuffer("");
		StringBuffer ordersql = new StringBuffer("");

		// 控制键统一大小写不敏感提取（兼容 ORDERNAME/ordername、START/start 等写法），
		// 防止小写控制键残留后被误当成查询列拼进 SQL
		Object orderNameObj = takeParam(params, "ORDERNAME");
		Object orderObj = takeParam(params, "ORDER");
		takeParam(params, "START");
		takeParam(params, "LIMIT");

		if (orderNameObj != null) {
			String orderName = buildSafeOrderColumn(orderNameObj.toString(), dbType, entityClass);
			if (!orderName.isEmpty()) {
				String order = (orderObj != null && "desc".equalsIgnoreCase(String.valueOf(orderObj))
						? "desc" : "asc");
				ordersql.append(" order by ").append(orderName).append(" ").append(order).append(" ");
			}
		}

		PageRequertHelper.canonicalizeFilterParams(params);
		if (!params.isEmpty()) {
			// 快照遍历：buildCondition 会向 params 写入派生参数（BETWEEN 拆分等），避免并发修改
			for (String key : new ArrayList<>(params.keySet())) {
				String trimmed = key.trim();
				if ("ORDERNAME".equalsIgnoreCase(trimmed) || "ORDER".equalsIgnoreCase(trimmed)
						|| "START".equalsIgnoreCase(trimmed) || "LIMIT".equalsIgnoreCase(trimmed)) {
					continue;
				}
				apsql.append(buildCondition(trimmed, params, dbType, entityClass));
			}
			// 把派生/变换后的绑定参数（BETWEEN_start/end、IN 拆分、LIKE 包 %）同步回原 map，
			// 保证调用方用原 map 绑定参数时不会缺参；写回操作幂等
			map.putAll(params);
		}
		return apsql.toString() + ordersql.toString();
	}

	/**
	 * 根据参数键名构建SQL条件片段（会向 params 补充派生绑定参数）
	 *
	 * @param key         参数键名（带前缀标识）
	 * @param params      参数映射（BETWEEN 拆分、IN 拆分、LIKE 包 % 时会写回此映射）
	 * @param dbType      数据库类型
	 * @param entityClass 实体类（可 null，用于字段名反推）
	 * @return SQL条件片段
	 */
	private static String buildCondition(String key, Map<String, Object> params, DatabaseType dbType,
			Class<?> entityClass) {
		String prefix = PageRequertHelper.matchQueryPrefix(key);
		String fieldPart = prefix != null ? PageRequertHelper.canonicalizeFilterKey(key).substring(prefix.length())
				: key;
		String bindKey = prefix != null ? prefix + fieldPart : key;
		if (!bindKey.equals(key) && params.containsKey(key)) {
			Object moved = params.remove(key);
			if (!params.containsKey(bindKey)) {
				params.put(bindKey, moved);
			}
		}
		String field = handleKeyword(normalizeConditionField(fieldPart, entityClass), dbType);
		Object value = params.get(bindKey);

		if ("S_".equals(prefix)) {
			return " and " + field + "=:" + bindKey;
		} else if ("LK_".equals(prefix) || "LIKE_".equals(prefix)) {
			if (value instanceof String && !((String) value).contains("%")) {
				params.put(bindKey, "%" + value + "%");
			}
			return " and " + field + " like :" + bindKey;
		} else if ("GT_".equals(prefix)) {
			return " and " + field + ">:" + bindKey;
		} else if ("LT_".equals(prefix)) {
			return " and " + field + "<:" + bindKey;
		} else if ("GTE_".equals(prefix)) {
			return " and " + field + ">=:" + bindKey;
		} else if ("LTE_".equals(prefix)) {
			return " and " + field + "<=:" + bindKey;
		} else if ("NE_".equals(prefix)) {
			return " and " + field + "<>:" + bindKey;
		} else if ("IN_".equals(prefix) || "NOTIN_".equals(prefix)) {
			if (value instanceof String && ((String) value).contains(",")) {
				List<Object> list = new ArrayList<>();
				for (String s : ((String) value).split(",")) {
					if (!s.trim().isEmpty()) {
						list.add(s.trim());
					}
				}
				params.put(bindKey, list);
			}
			return "IN_".equals(prefix) ? " and " + field + " in (:" + bindKey + ")"
					: " and " + field + " not in (:" + bindKey + ")";
		} else if ("NULL_".equals(prefix)) {
			return " and " + field + " is null";
		} else if ("NOTNULL_".equals(prefix)) {
			return " and " + field + " is not null";
		} else if ("BETWEEN_".equals(prefix)) {
			if (value instanceof String) {
				String[] values = ((String) value).split(",");
				if (values.length == 2) {
					params.put(bindKey + "_start", values[0].trim());
					params.put(bindKey + "_end", values[1].trim());
					return " and " + field + " between :" + bindKey + "_start and :" + bindKey + "_end";
				}
			} else if (value instanceof List && ((List<?>) value).size() == 2) {
				List<?> list = (List<?>) value;
				params.put(bindKey + "_start", list.get(0));
				params.put(bindKey + "_end", list.get(1));
				return " and " + field + " between :" + bindKey + "_start and :" + bindKey + "_end";
			}
			return "";
		} else if ("REGEXP_".equals(prefix)) {
			if (dbType == DatabaseType.MySQL) {
				return " and " + field + " regexp :" + bindKey;
			} else if (dbType == DatabaseType.Oracle) {
				return " and REGEXP_LIKE(" + field + ", :" + bindKey + ")";
			} else {
				return " and PATINDEX('%' + :" + bindKey + " + '%', " + field + ") > 0";
			}
		} else {
			String column = handleKeyword(normalizeConditionField(key, entityClass), dbType);
			return " and " + column + "=:" + key;
		}
	}

	/**
	 * 将查询键名规范为数据库列名（snake_case）。
	 * 兼容 S_visitorId、visitorId、S_CODETYPE、user_id 等写法。
	 */
	private static String normalizeConditionField(String rawField) {
		return normalizeConditionField(rawField, null);
	}

	/**
	 * 将查询键名规范为数据库列名（snake_case），规则：
	 * 1) 已含下划线（含 NICK_NAME 大写下划线）→ 直接小写；
	 * 2) 全小写 → 原样；
	 * 3) 混合大小写（驼峰/PascalCase/连续大写缩写）→ 严格驼峰转换 humpToLine2；
	 * 4) 全大写无下划线（如被大写化的 NICKNAME）→ 有实体时按实体字段反推，否则小写。
	 */
	private static String normalizeConditionField(String rawField, Class<?> entityClass) {
		if (StringUtils.isBlank(rawField)) {
			return rawField;
		}
		String field = rawField.trim();
		String overrideKey = field.replace("_", "").toUpperCase(Locale.ROOT);
		String override = QUERY_FIELD_OVERRIDES.get(overrideKey);
		if (override != null) {
			return override;
		}
		if (field.indexOf('_') >= 0) {
			return field.toLowerCase(Locale.ROOT);
		}
		if (!field.equals(field.toUpperCase(Locale.ROOT))) {
			return humpToLine2(field);
		}
		if (entityClass != null) {
			String resolved = resolveCollapsedField(field.toLowerCase(Locale.ROOT), entityClass);
			if (resolved != null) {
				return resolved;
			}
		}
		return field.toLowerCase(Locale.ROOT);
	}

	/** 在实体字段中反推被大写化丢失驼峰结构的字段名（nickname → nick_name） */
	private static String resolveCollapsedField(String collapsed, Class<?> entityClass) {
		Map<String, String> index = ENTITY_FIELD_INDEX.computeIfAbsent(entityClass, clazz -> {
			Map<String, String> map = new HashMap<>();
			for (Field f : getAllDeclaredFields(clazz)) {
				if (Modifier.isStatic(f.getModifiers()) || f.isAnnotationPresent(Transient.class)) {
					continue;
				}
				String column = humpToLine2(f.getName());
				map.put(column.replace("_", ""), column);
			}
			return map;
		});
		return index.get(collapsed);
	}

	/**
	 * 构建安全的 ORDER BY 列名：规范化 + 去表别名 + 合法性校验（防注入），非法返回空串。
	 */
	private static String buildSafeOrderColumn(String orderName, DatabaseType dbType, Class<?> entityClass) {
		if (StringUtils.isBlank(orderName)) {
			return "";
		}
		String normalized = normalizeConditionField(orderName, entityClass);
		// 排序列别名（create_date → create_time），与 XSQL sanitizeSortColumns 路径行为一致
		String alias = SORT_COLUMN_ALIASES.get(normalized);
		if (alias != null) {
			normalized = alias;
		}
		int dotIndex = normalized.lastIndexOf('.');
		if (dotIndex >= 0) {
			normalized = normalized.substring(dotIndex + 1);
		}
		if (!SORT_COLUMN_PATTERN.matcher(normalized).matches()) {
			return "";
		}
		return handleKeyword(normalized, dbType);
	}

	/**
	 * 生成分页查询SQL（默认MySQL）
	 * 
	 * @param map       查询参数映射
	 * @param tablename 表名或子查询
	 * @return 分页查询SQL
	 */
	public static String NPJTPageQuerySql(Map<String, Object> map, String tablename) {
		return NPJTPageQuerySql(map, tablename, DatabaseType.MySQL, null);
	}

	/**
	 * 生成分页查询SQL（支持多数据库）
	 *
	 * @param map       查询参数映射，包含START(起始位置), LIMIT(每页条数), ORDERNAME(排序字段),
	 *                  ORDER(排序方向)等
	 * @param tablename 表名或子查询
	 * @param dbType    数据库类型
	 * @return 生成的分页查询SQL
	 * @example MySQL: 输入: {"START": 0, "LIMIT": 10, "S_status": 1}, "users" 输出:
	 *          "select * from users where 1=1 and status=:S_status LIMIT 0,10"
	 * @example Oracle: 输出: "select * from (select row_.*, rownum rownum_ from
	 *          (select * from users where 1=1) row_ where rownum <= 10) where
	 *          rownum_ > 0"
	 * @example SQL Server: 输出: "select * from (select *, row_number() over(order by
	 *          id) as row_num from users where 1=1) t where row_num between 1 and
	 *          10"
	 */
	public static String NPJTPageQuerySql(Map<String, Object> map, String tablename, DatabaseType dbType) {
		return NPJTPageQuerySql(map, tablename, dbType, null);
	}

	/**
	 * 生成分页查询SQL（支持多数据库 + 实体字段反推）
	 */
	public static String NPJTPageQuerySql(Map<String, Object> map, String tablename, DatabaseType dbType,
			Class<?> entityClass) {
		Map<String, Object> params = new HashMap<>(map);

		int start = getIntParam(params, "START", 0);
		int limit = getIntParam(params, "LIMIT", 10);
		int offset = start;
		int end = start + limit;

		String orderClause = buildOrderClause(params, dbType, entityClass);
		String conditionSql = buildConditionSql(params, dbType, entityClass);
		// 派生绑定参数（BETWEEN_start/end、IN 拆分、LIKE 包 %）同步回原 map，保证调用方绑定时不会缺参；写回操作幂等
		map.putAll(params);

		String baseFromClause = tablename + " where 1=1" + conditionSql;

		switch (dbType) {
		case Oracle:
			return buildOraclePaginationSql(baseFromClause, orderClause, offset, end);
		case SQLServer:
			return buildSqlServerPaginationSql(baseFromClause, orderClause, offset + 1, end);
		case MySQL:
		default:
			return "select * from " + baseFromClause + orderClause + " LIMIT " + offset + "," + limit;
		}
	}

	/**
	 * 大小写不敏感地提取并移除参数（用于 START/LIMIT/ORDERNAME/ORDER 等控制键），
	 * 防止小写控制键残留后被误当成查询列拼进 SQL。
	 */
	private static Object takeParam(Map<String, Object> params, String key) {
		for (Map.Entry<String, Object> entry : params.entrySet()) {
			if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(key)) {
				return params.remove(entry.getKey());
			}
		}
		return null;
	}

	/**
	 * 安全获取整数参数
	 * 
	 * @param params       参数映射
	 * @param key          参数键
	 * @param defaultValue 默认值
	 * @return 解析后的整数值
	 */
	private static int getIntParam(Map<String, Object> params, String key, int defaultValue) {
		Object value = takeParam(params, key);
		if (value == null) {
			return defaultValue;
		}
		if (value instanceof Number) {
			return ((Number) value).intValue();
		}
		if (value instanceof String) {
			try {
				return Integer.parseInt((String) value);
			} catch (NumberFormatException e) {
				return defaultValue;
			}
		}
		return defaultValue;
	}

	/**
	 * 构建排序子句（安全校验，非法排序字段直接忽略）
	 *
	 * @param params      参数映射
	 * @param dbType      数据库类型
	 * @param entityClass 实体类（可 null，用于字段名反推）
	 * @return 排序子句
	 */
	private static String buildOrderClause(Map<String, Object> params, DatabaseType dbType, Class<?> entityClass) {
		StringBuffer orderSql = new StringBuffer();
		Object orderNameObj = takeParam(params, "ORDERNAME");
		Object orderObj = takeParam(params, "ORDER");
		if (orderNameObj != null) {
			String orderName = buildSafeOrderColumn(String.valueOf(orderNameObj), dbType, entityClass);
			if (!orderName.isEmpty()) {
				String order = (orderObj != null && "desc".equalsIgnoreCase(String.valueOf(orderObj)) ? "desc" : "asc");
				orderSql.append(" order by ").append(orderName).append(" ").append(order).append(" ");
			}
		}
		return orderSql.toString();
	}

	/**
	 * 构建条件SQL
	 *
	 * @param params      参数映射
	 * @param dbType      数据库类型
	 * @param entityClass 实体类（可 null，用于字段名反推）
	 * @return 条件SQL
	 */
	private static String buildConditionSql(Map<String, Object> params, DatabaseType dbType, Class<?> entityClass) {
		// 快照遍历：buildCondition 会向 params 写入派生参数（BETWEEN 拆分等），避免并发修改
		List<String> keys = new ArrayList<>(params.keySet());
		return keys.stream().map(key -> buildCondition(key, params, dbType, entityClass))
				.filter(s -> !s.isEmpty()).collect(Collectors.joining());
	}

	/**
	 * 构建Oracle分页SQL
	 * 
	 * @param fromClause  FROM子句及WHERE条件
	 * @param orderClause ORDER BY子句
	 * @param offset      起始偏移量
	 * @param end         结束位置
	 * @return Oracle分页SQL
	 */
	private static String buildOraclePaginationSql(String fromClause, String orderClause, int offset, int end) {
		String innerSql = "select row_.*, rownum rownum_ from (select * from " + fromClause + orderClause
				+ ") row_ where rownum <= " + end;
		return "select * from (" + innerSql + ") where rownum_ > " + offset;
	}

	/**
	 * 构建SQL Server分页SQL
	 * 
	 * @param fromClause  FROM子句及WHERE条件
	 * @param orderClause ORDER BY子句
	 * @param start       起始行号（从1开始）
	 * @param end         结束行号
	 * @return SQL Server分页SQL
	 */
	private static String buildSqlServerPaginationSql(String fromClause, String orderClause, int start, int end) {
		String orderByClause = orderClause.isEmpty() ? " order by (select 0)" : orderClause;
		return "select * from (select *, row_number() over(" + orderByClause + ") as row_num from " + fromClause
				+ ") t where row_num between " + start + " and " + end;
	}

	/**
	 * 生成分页查询的总数SQL（默认MySQL）
	 * 
	 * @param map       查询参数映射
	 * @param tablename 表名或子查询
	 * @return 生成的总数查询SQL
	 */
	public static String pageAllCountQuerySql(Map<String, Object> map, String tablename) {
		return pageAllCountQuerySql(map, tablename, DatabaseType.MySQL, null);
	}

	/**
	 * 生成分页查询的总数SQL（支持多数据库）
	 *
	 * @param map       查询参数映射
	 * @param tablename 表名或子查询
	 * @param dbType    数据库类型
	 * @return 生成的总数查询SQL
	 */
	public static String pageAllCountQuerySql(Map<String, Object> map, String tablename, DatabaseType dbType) {
		return pageAllCountQuerySql(map, tablename, dbType, null);
	}

	/**
	 * 生成分页查询的总数SQL（支持多数据库 + 实体字段反推）
	 */
	public static String pageAllCountQuerySql(Map<String, Object> map, String tablename, DatabaseType dbType,
			Class<?> entityClass) {
		Map<String, Object> params = new HashMap<>(map);
		takeParam(params, "START");
		takeParam(params, "LIMIT");
		takeParam(params, "ORDERNAME");
		takeParam(params, "ORDER");

		// 快照遍历：buildCondition 会向 params 写入派生参数（BETWEEN 拆分等），避免并发修改
		List<String> keys = new ArrayList<>(params.keySet());
		String conditionSql = keys.stream().map(key -> buildCondition(key, params, dbType, entityClass))
				.filter(s -> !s.isEmpty()).collect(Collectors.joining());
		// 派生绑定参数（BETWEEN_start/end、IN 拆分、LIKE 包 %）同步回原 map，保证调用方绑定时不会缺参
		map.putAll(params);

		return "select count(*) from " + tablename + " where 1=1 " + conditionSql;
	}

	/**
	 * 生成插入SQL的列名部分
	 * 
	 * @param map 要插入的数据
	 * @return 生成的列名字符串
	 */
	public static String insertKey(Map<String, Object> map) {
		return insertKey(map, DatabaseType.MySQL);
	}

	/**
	 * 生成插入SQL的列名部分（支持多数据库）
	 * 
	 * @param map    要插入的数据
	 * @param dbType 数据库类型
	 * @return 生成的列名字符串
	 */
	public static String insertKey(Map<String, Object> map, DatabaseType dbType) {
		StringBuffer key = new StringBuffer("");
		if (map != null) {
			Set<String> keys = map.keySet();
			for (String str : keys)
				key.append(handleKeyword(str, dbType) + ",");
		}
		return key.length() > 0 ? key.substring(0, key.length() - 1) : "";
	}

	/**
	 * 生成用于插入数据的 SQL 语句（默认MySQL）
	 * 
	 * @param map       要插入的数据
	 * @param tablename 要插入数据的表名
	 * @return 生成的INSERT SQL
	 */
	public static String saveObjectSql(Map<String, Object> map, String tablename) {
		return saveObjectSql(map, tablename, DatabaseType.MySQL);
	}

	/**
	 * 生成用于插入数据的 SQL 语句（支持多数据库）
	 * 
	 * @param map       要插入的数据
	 * @param tablename 要插入数据的表名
	 * @param dbType    数据库类型
	 * @return 生成的INSERT SQL
	 */
	public static String saveObjectSql(Map<String, Object> map, String tablename, DatabaseType dbType) {
		String columns = map.keySet().stream().map(key -> handleKeyword(humpToLine2(key), dbType))
				.collect(Collectors.joining(", "));

		String values = map.keySet().stream().map(key -> ":" + key).collect(Collectors.joining(", "));

		return "INSERT INTO " + handleKeyword(tablename, dbType) + "(" + columns + ") VALUES(" + values + ")";
	}

	/**
	 * 生成用于更新数据的 SQL 语句（默认MySQL）
	 * 
	 * @param params    要更新的数据
	 * @param tablename 表名
	 * @param idcolumn  主键列名
	 * @return 更新数据的 SQL 语句
	 */
	public static String updateObjectSql(Map<String, Object> params, String tablename, String idcolumn) {
		return updateObjectSql(params, tablename, idcolumn, DatabaseType.MySQL);
	}

	/**
	 * 生成用于更新数据的 SQL 语句（支持多数据库）
	 * 
	 * @param params    要更新的数据
	 * @param tablename 表名
	 * @param idcolumn  主键列名
	 * @param dbType    数据库类型
	 * @return 更新数据的 SQL 语句
	 */
	public static String updateObjectSql(Map<String, Object> params, String tablename, String idcolumn,
			DatabaseType dbType) {
		StringJoiner val = new StringJoiner(", ", "UPDATE " + handleKeyword(tablename, dbType) + " SET ",
				" WHERE 1=2 OR " + handleKeyword(idcolumn, dbType) + "=:" + idcolumn);

		if (params != null) {
			params.keySet().stream().filter(key -> !humpToLine2(key).equalsIgnoreCase(idcolumn))
					.forEach(key -> val.add(handleKeyword(humpToLine2(key), dbType) + "=:" + key));
		}

		return val.toString();
	}

	/** 最长前缀优先，与 PageRequertHelper 一致 */
	private static final String[] XSQL_QUERY_PREFIXES = PageRequertHelper.QUERY_PREFIXES;

	private static boolean startsWithPrefix(String key, String prefix) {
		return key != null && key.length() > prefix.length()
				&& key.regionMatches(true, 0, prefix, 0, prefix.length());
	}

	/** 最长前缀优先，避免 GT_ 误匹配 GTE_、IN_ 误匹配 NOTIN_ */
	private static String matchQueryPrefix(String key) {
		if (key == null) {
			return null;
		}
		for (String prefix : XSQL_QUERY_PREFIXES) {
			if (startsWithPrefix(key, prefix)) {
				return prefix;
			}
		}
		return null;
	}

	private static Field findEntityField(Class<?> type, String fieldPart) {
		if (type == null || StringUtils.isBlank(fieldPart)) {
			return null;
		}
		for (Field field : getAllDeclaredFields(type)) {
			if (Modifier.isStatic(field.getModifiers()) || field.isAnnotationPresent(Transient.class)) {
				continue;
			}
			if (field.getName().equals(fieldPart) || field.getName().equalsIgnoreCase(fieldPart)) {
				return field;
			}
			if (humpToLine2(field.getName()).equalsIgnoreCase(humpToLine2(fieldPart))) {
				return field;
			}
		}
		return null;
	}

	private static List<Object> splitInValues(Object value) {
		List<Object> list = new ArrayList<>();
		if (value == null) {
			return list;
		}
		if (value instanceof List) {
			list.addAll((List<?>) value);
			return list;
		}
		String text = String.valueOf(value);
		for (String part : text.split(",")) {
			if (StringUtils.isNotBlank(part)) {
				list.add(part.trim());
			}
		}
		return list;
	}

	/**
	 * 按前缀生成 Xsql：/~ and t.column op {LK_name} ~/
	 * 前缀只表示比较类型，字段名取前缀后的驼峰，列名 snake_case。
	 */
	private static String buildPrefixedXsql(Class<?> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType, String onlyPrefix) {
		if (userRequest == null || userRequest.getFilterParams() == null || type == null) {
			return "";
		}
		Map<String, Object> filters = userRequest.getFilterParams();
		PageRequertHelper.canonicalizeFilterParams(filters);
		StringBuilder sql = new StringBuilder();
		Set<String> used = new HashSet<>();
		for (String prefix : XSQL_QUERY_PREFIXES) {
			if (onlyPrefix != null && !onlyPrefix.equals(prefix)) {
				continue;
			}
			for (String key : new ArrayList<>(filters.keySet())) {
				String matched = matchQueryPrefix(key);
				if (used.contains(key) || matched == null || !matched.equals(prefix)) {
					continue;
				}
				String fieldPart = key.substring(prefix.length());
				Field field = findEntityField(type, fieldPart);
				if (field == null) {
					continue;
				}
				String xsqlKey = prefix + field.getName();
				if (!xsqlKey.equals(key)) {
					Object value = filters.remove(key);
					if (!filters.containsKey(xsqlKey)) {
						filters.put(xsqlKey, value);
					}
				}
				used.add(key);
				used.add(xsqlKey);
				String column = "t." + handleKeyword(humpToLine2(field.getName()), dbType);
				sql.append(toXsqlClause(prefix, xsqlKey, column, filters));
			}
		}
		return sql.toString();
	}

	private static String toXsqlClause(String prefix, String key, String column, Map<String, Object> filters) {
		Object value = filters.get(key);
		switch (prefix) {
		case "S_":
			return "/~ and " + column + " = {" + key + "} ~/";
		case "LK_":
		case "LIKE_":
			if (value instanceof String && !((String) value).contains("%")) {
				filters.put(key, "%" + value + "%");
			}
			return "/~ and " + column + " like {" + key + "} ~/";
		case "GT_":
			return "/~ and " + column + " > {" + key + "} ~/";
		case "LT_":
			return "/~ and " + column + " < {" + key + "} ~/";
		case "GTE_":
			return "/~ and " + column + " >= {" + key + "} ~/";
		case "LTE_":
			return "/~ and " + column + " <= {" + key + "} ~/";
		case "NE_":
			return "/~ and " + column + " <> {" + key + "} ~/";
		case "IN_": {
			List<Object> vals = splitInValues(value);
			if (vals.isEmpty()) {
				return "";
			}
			filters.put(key, vals);
			return "/~ and " + column + " in ({" + key + "}) ~/";
		}
		case "NOTIN_": {
			List<Object> vals = splitInValues(value);
			if (vals.isEmpty()) {
				return "";
			}
			filters.put(key, vals);
			return "/~ and " + column + " not in ({" + key + "}) ~/";
		}
		case "NULL_":
			return "/~ and " + column + " is null ~/";
		case "NOTNULL_":
			return "/~ and " + column + " is not null ~/";
		case "BETWEEN_":
			if (value instanceof String) {
				String[] parts = ((String) value).split(",");
				if (parts.length == 2) {
					filters.put(key + "_start", parts[0].trim());
					filters.put(key + "_end", parts[1].trim());
					return "/~ and " + column + " between {" + key + "_start} and {" + key + "_end} ~/";
				}
			} else if (value instanceof List && ((List<?>) value).size() == 2) {
				List<?> list = (List<?>) value;
				filters.put(key + "_start", list.get(0));
				filters.put(key + "_end", list.get(1));
				return "/~ and " + column + " between {" + key + "_start} and {" + key + "_end} ~/";
			}
			return "";
		case "REGEXP_":
			return "/~ and " + column + " regexp {" + key + "} ~/";
		default:
			return "";
		}
	}

	/**
	 * 组装模糊查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryLkSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryLkSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装模糊查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryLkSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "LK_")
				+ buildPrefixedXsql(type, userRequest, dbType, "LIKE_");
	}

	/**
	 * 组装IN子查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryInSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryInSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装IN子查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryInSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "IN_");
	}

	/**
	 * 组装NOT IN子查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryNotInSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryNotInSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装NOT IN子查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryNotInSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "NOTIN_");
	}

	/**
	 * 组装BETWEEN范围查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryBetweenSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryBetweenSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装BETWEEN范围查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryBetweenSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "BETWEEN_");
	}

	/**
	 * 组装大于查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryGTSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryGTSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装大于查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryGTSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "GT_");
	}

	/**
	 * 组装小于查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryLTSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryLTSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装小于查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryLTSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "LT_");
	}

	/**
	 * 组装大于等于查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryGTESql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryGTESql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装大于等于查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryGTESql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "GTE_");
	}

	/**
	 * 组装小于等于查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryLTESql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryLTESql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装小于等于查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryLTESql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "LTE_");
	}

	/**
	 * 组装精确匹配查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryEqualsSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryEqualsSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装精确匹配查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryEqualsSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "S_");
	}

	/**
	 * 组装不等于查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryNESql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryNESql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装不等于查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryNESql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "NE_");
	}

	/**
	 * 组装IS NULL查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryIsNullSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryIsNullSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装IS NULL查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryIsNullSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "NULL_");
	}

	/**
	 * 组装IS NOT NULL查询XSQL（默认MySQL）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryIsNotNullSql(Class<T> type, UserRequest<Map<String, Object>> userRequest) {
		return queryIsNotNullSql(type, userRequest, DatabaseType.MySQL);
	}

	/**
	 * 组装IS NOT NULL查询XSQL（支持多数据库）
	 * 
	 * @param type        实体类类型
	 * @param userRequest 用户请求对象
	 * @param dbType      数据库类型
	 * @return 生成的XSQL条件
	 */
	public static <T> String queryIsNotNullSql(Class<T> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		return buildPrefixedXsql(type, userRequest, dbType, "NOTNULL_");
	}

	/**
	 * 将驼峰命名法转换为下划线命名（严格规则）：
	 * - 小写开头标准驼峰：nickName → nick_name
	 * - PascalCase：NickName → nick_name（不产生前导下划线）
	 * - 连续大写缩写按词边界断词：visitorID → visitor_id、APIKey → api_key
	 * - 已是下划线/全小写：create_time / xm → 原样
	 *
	 * @param str 驼峰命名的字符串
	 * @return 下划线命名的字符串
	 */
	public static String humpToLine2(String str) {
		if (str == null || str.isEmpty()) {
			return str;
		}
		// 大写词后跟"大写+小写"时在词尾断词（APIKey → API_Key）
		String result = str.replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2")
				// 小写/数字后跟大写时断词（nickName → nick_Name）
				.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
				.toLowerCase(Locale.ROOT);
		return result;
	}

	/**
	 * 生成简单的插入SQL语句（默认MySQL）
	 * 
	 * @param tablename 表名称
	 * @param column    字段名称列表
	 * @param data      数据列表
	 * @return 生成的INSERT SQL
	 */
	public static String insertDataSql(String tablename, List<String> column, List<String> data) {
		return insertDataSql(tablename, column, data, DatabaseType.MySQL);
	}

	/**
	 * 生成简单的插入SQL语句（支持多数据库）
	 * 
	 * @param tablename 表名称
	 * @param column    字段名称列表
	 * @param data      数据列表
	 * @param dbType    数据库类型
	 * @return 生成的INSERT SQL
	 */
	public static String insertDataSql(String tablename, List<String> column, List<String> data, DatabaseType dbType) {
		StringJoiner columnJoiner = new StringJoiner(", ");
		for (String string : column) {
			columnJoiner.add(handleKeyword(string, dbType));
		}

		StringJoiner dataJoiner = new StringJoiner(", ", "'", "'");
		for (String string : data) {
			dataJoiner.add(string);
		}

		return "INSERT INTO " + handleKeyword(tablename, dbType) + "(" + columnJoiner.toString() + ") VALUES("
				+ dataJoiner.toString() + ")";
	}

	/**
	 * 生成CASE WHEN条件SQL
	 * 
	 * @param field      字段名
	 * @param conditions 条件映射（条件值 -> 结果值）
	 * @param elseValue  否则返回的值
	 * @param dbType     数据库类型
	 * @return CASE WHEN SQL片段
	 */
	public static String buildCaseWhen(String field, Map<Object, Object> conditions, Object elseValue,
			DatabaseType dbType) {
		StringBuilder sb = new StringBuilder("CASE ");
		String processedField = handleKeyword(field, dbType);

		for (Map.Entry<Object, Object> entry : conditions.entrySet()) {
			sb.append("WHEN ").append(processedField).append(" = :").append(field).append("_").append(entry.getKey())
					.append(" THEN ").append(entry.getValue()).append(" ");
		}

		sb.append("ELSE ").append(elseValue).append(" END");
		return sb.toString();
	}

	public static String sanitizeSortColumns(String sortColumns, Class<?> entityClass, String defaultSort) {
		Set<String> allowedColumns = collectSortableColumns(entityClass);
		String fallback = StringUtils.isNotBlank(defaultSort) ? defaultSort.trim() : resolveDefaultSort(allowedColumns);
		if (StringUtils.isBlank(sortColumns)) {
			return fallback;
		}

		String trimmed = sortColumns.trim();
		String[] parts = trimmed.split("\\s+");
		if (parts.length == 0) {
			return fallback;
		}

		String requestedColumn = normalizeSortColumnToken(parts[0]);
		if (requestedColumn == null || !SORT_COLUMN_PATTERN.matcher(requestedColumn).matches()) {
			return fallback;
		}

		String direction = parts.length >= 2 ? parts[1].trim().toLowerCase() : "desc";
		if (!"asc".equals(direction) && !"desc".equals(direction)) {
			return fallback;
		}

		String resolvedColumn = resolveSortColumn(requestedColumn, allowedColumns);
		if (resolvedColumn == null) {
			return fallback;
		}
		return resolvedColumn + " " + direction;
	}

	public static String sanitizeSortColumns(String sortColumns, Class<?> entityClass) {
		return sanitizeSortColumns(sortColumns, entityClass, null);
	}

	private static Set<String> collectSortableColumns(Class<?> entityClass) {
		Set<String> columns = new HashSet<>();
		if (entityClass == null) {
			return columns;
		}
		for (Field field : getAllDeclaredFields(entityClass)) {
			if (Modifier.isStatic(field.getModifiers()) || field.isAnnotationPresent(Transient.class)) {
				continue;
			}
			columns.add(humpToLine2(field.getName()).toLowerCase());
		}
		return columns;
	}

	private static String resolveDefaultSort(Set<String> allowedColumns) {
		if (allowedColumns.contains("create_time")) {
			return "create_time desc";
		}
		if (allowedColumns.contains("id")) {
			return "id desc";
		}
		if (allowedColumns.isEmpty()) {
			return "id desc";
		}
		return allowedColumns.iterator().next() + " desc";
	}

	private static String normalizeSortColumnToken(String column) {
		if (column == null) {
			return null;
		}
		String normalized = column.trim();
		int dotIndex = normalized.lastIndexOf('.');
		if (dotIndex >= 0) {
			normalized = normalized.substring(dotIndex + 1);
		}
		return normalized.toLowerCase();
	}

	private static String resolveSortColumn(String requestedColumn, Set<String> allowedColumns) {
		if (allowedColumns.contains(requestedColumn)) {
			return requestedColumn;
		}
		String alias = SORT_COLUMN_ALIASES.get(requestedColumn);
		if (alias != null && allowedColumns.contains(alias)) {
			return alias;
		}
		return null;
	}

	private static List<Field> getAllDeclaredFields(Class<?> type) {
		List<Field> fields = new ArrayList<>();
		Class<?> current = type;
		while (current != null && current != Object.class) {
			fields.addAll(Arrays.asList(current.getDeclaredFields()));
			current = current.getSuperclass();
		}
		return fields;
	}

	public static String buildQueryConditions(UserRequest<Map<String, Object>> query, Class<?> entityClass) {
		return buildPrefixedXsql(entityClass, query, DatabaseType.MySQL, null)
				+ buildUnprefixedEqualsXsql(entityClass, query, DatabaseType.MySQL);
	}

	/**
	 * 无前缀且能对应实体字段的键，按等于生成：sex → /~ and t.sex = {sex} ~/
	 * 跳过分页噪声和 *Begin/*End 范围键。
	 */
	private static String buildUnprefixedEqualsXsql(Class<?> type, UserRequest<Map<String, Object>> userRequest,
			DatabaseType dbType) {
		if (userRequest == null || userRequest.getFilterParams() == null || type == null) {
			return "";
		}
		Map<String, Object> filters = userRequest.getFilterParams();
		StringBuilder sql = new StringBuilder();
		for (String key : new ArrayList<>(filters.keySet())) {
			if (PageRequertHelper.matchQueryPrefix(key) != null || isUnprefixedNoise(key)) {
				continue;
			}
			Object value = filters.get(key);
			if (value == null || StringUtils.isBlank(String.valueOf(value))) {
				continue;
			}
			Field field = findEntityField(type, key);
			if (field == null) {
				continue;
			}
			String xsqlKey = field.getName();
			if (!xsqlKey.equals(key)) {
				filters.remove(key);
				if (!filters.containsKey(xsqlKey)) {
					filters.put(xsqlKey, value);
				}
			}
			String column = "t." + handleKeyword(humpToLine2(field.getName()), dbType);
			sql.append("/~ and ").append(column).append(" = {").append(xsqlKey).append("} ~/");
		}
		return sql.toString();
	}

	private static boolean isUnprefixedNoise(String key) {
		if (key == null) {
			return true;
		}
		String lower = key.toLowerCase(Locale.ROOT);
		if ("daterange".equals(lower) || "begindate".equals(lower) || "enddate".equals(lower)
				|| "sortcolumns".equals(lower)) {
			return true;
		}
		if (lower.endsWith("begin") || lower.endsWith("end")) {
			return true;
		}
		return false;
	}

}
