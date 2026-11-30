package com.project.common.base;

import cn.org.rapid_framework.jdbc.dialect.Dialect;
import cn.org.rapid_framework.jdbc.sqlgenerator.CacheSqlGenerator;
import cn.org.rapid_framework.jdbc.sqlgenerator.SpringNamedSqlGenerator;
import cn.org.rapid_framework.jdbc.sqlgenerator.SqlGenerator;
import cn.org.rapid_framework.jdbc.sqlgenerator.metadata.Column;
import cn.org.rapid_framework.jdbc.sqlgenerator.metadata.MetadataCreateUtils;
import cn.org.rapid_framework.jdbc.sqlgenerator.metadata.Table;
import cn.org.rapid_framework.jdbc.support.OffsetLimitResultSetExtractor;
import cn.org.rapid_framework.page.Page;
import cn.org.rapid_framework.page.PageRequest;
import cn.org.rapid_framework.util.CollectionHelper;
import cn.org.rapid_framework.util.ObjectUtils;
import cn.org.rapid_framework.util.SqlRemoveUtils;
import com.mool.xsqlbuilder.SafeSqlProcesserFactory;
import com.mool.xsqlbuilder.XsqlBuilder;
import com.mool.xsqlbuilder.XsqlBuilder.XsqlFilterResult;
import com.mool.xsqlbuilder.safesql.DirectReturnSafeSqlProcesser;
import com.project.common.config.SystemConfig;
import com.project.common.util.SqlBuildUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.PropertyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.support.DaoSupport;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.support.AbstractLobCreatingPreparedStatementCallback;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.jdbc.support.incrementer.AbstractSequenceMaxValueIncrementer;
import org.springframework.jdbc.support.incrementer.DB2SequenceMaxValueIncrementer;
import org.springframework.jdbc.support.incrementer.OracleSequenceMaxValueIncrementer;
import org.springframework.jdbc.support.lob.DefaultLobHandler;
import org.springframework.jdbc.support.lob.LobCreator;
import org.springframework.jdbc.support.lob.LobHandler;
import org.springframework.stereotype.Repository;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import javax.sql.DataSource;

/**
 * @see Spring的JDBC基类ForMysql,通过依赖注入spring.datasource.primary.dataSource
 *
 * @author Administrator
 *
 */
@Slf4j
@Repository
public abstract class BaseSpringJdbcDao<E, PK extends Serializable> extends DaoSupport implements EntityDao<E, PK> {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private DataSource dataSource;

	@Autowired
	private SystemConfig conf;

	public JdbcTemplate getJdbcTemplate() {
		return jdbcTemplate;
	}

	public DataSource getDataSource() {
		return dataSource;
	}

	private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	// 根据table对象可以创建生成增删改查的sql的工键在线参键
	// http://code.google.com/p/rapid-framework/wiki/rapid_sqlgenerator
	Table table = MetadataCreateUtils.createTable(getEntityClass());
	SqlGenerator sqlGenerator = new CacheSqlGenerator(new SpringNamedSqlGenerator(table));

	@SuppressWarnings("rawtypes")
	public abstract Class getEntityClass();

	// 用于分页的dialect,在线参键
	// http://code.google.com/p/rapid-framework/wiki/rapid_dialect
	@Autowired
	private Dialect dialect;

	public Dialect getDialect() {
		return dialect;
	}

	public void checkDaoConfig() {
		if (dialect != null) {
			log.info("use jdbc dialect:" + dialect);
		}
		namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(getJdbcTemplate());
	}

	public NamedParameterJdbcTemplate getNamedParameterJdbcTemplate() {
		return namedParameterJdbcTemplate;
	}

	public Object getIdentifierPropertyValue(Object entity) {
		try {
			return PropertyUtils.getProperty(entity, getIdentifierPropertyName());
		} catch (Exception e) {
			throw new IllegalStateException("cannot get property value on entityClass:" + entity.getClass()
					+ " by propertyName:" + getIdentifierPropertyName(), e);
		}
	}

	public void setIdentifierProperty(Object entity, Object id) {
		try {
			org.apache.commons.beanutils.BeanUtils.setProperty(entity, getIdentifierPropertyName(), id);
		} catch (Exception e) {
			throw new IllegalStateException("cannot set property value:" + id + " on entityClass:" + entity.getClass()
					+ " by propertyName:" + getIdentifierPropertyName(), e);
		}
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public Page<E> pageQuery(String query, PageRequest<Map<String, Object>> pageRequest) {
		return pageQuery(query, pageRequest, new BeanPropertyRowMapper(getEntityClass()), "select count(*) ");
	}

	public Page<E> pageQuery(String query, PageRequest<Map<String, Object>> pageRequest,
			RowMapper<Map<String, Object>> rowMapper, String countQuerySelectPrefix) {
		String countQuery = countQuerySelectPrefix + SqlRemoveUtils.removeSelect(query);

		return pageQuery(query, countQuery, pageRequest, rowMapper);
	}

	public Page<E> pageQuery(String query, PageRequest<Map<String, Object>> pageRequest, String countQueryPrefix,
			RowMapper<Map<String, Object>> rowMapper) {
		String countQuery = countQueryPrefix + SqlRemoveUtils.removeSelect(query);

		return pageQuery(query, countQuery, pageRequest, rowMapper);
	}

	@SuppressWarnings({ "deprecation", "unchecked" })
	public Page<E> pageQuery(String query, String countQuery, final PageRequest<Map<String, Object>> pageRequest,
			RowMapper<Map<String, Object>> rowMapper) {
		if (pageRequest.getFilters() != null) {
			final int totalCount = queryTotalCountByMap(countQuery, pageRequest.getFilters());
			Map<String, Object> otherFilters = new HashMap<String, Object>();
			otherFilters.put("sortColumns", sanitizePageSortColumns(pageRequest.getSortColumns()));
			XsqlFilterResult queryXsqlResult = getXsqlBuilder().generateHql(query, otherFilters,
					pageRequest.getFilters());
			String sql = queryXsqlResult.getXsql();
			int pageSize = pageRequest.getPageSize();
			int pageNumber = pageRequest.getPageNumber();
			return pageQuery(sql, (Map<String, Object>) pageRequest.getFilters(), totalCount, pageSize, pageNumber,
					rowMapper);
		} else {
			final int totalCount = queryTotalCount(countQuery, pageRequest);
			Map<String, Object> otherFilters = new HashMap<String, Object>();
			otherFilters.put("sortColumns", sanitizePageSortColumns(pageRequest.getSortColumns()));
			XsqlFilterResult queryXsqlResult = getXsqlBuilder().generateHql(query, otherFilters, pageRequest);
			String sql = queryXsqlResult.getXsql();
			int pageSize = pageRequest.getPageSize();
			int pageNumber = pageRequest.getPageNumber();
			return pageQuery(sql, cn.org.rapid_framework.beanutils.PropertyUtils.describe(pageRequest), totalCount,
					pageSize, pageNumber, rowMapper);
		}
	}

	public String sanitizePageSortColumns(String sortColumns) {
		String sanitized = SqlBuildUtils.sanitizeSortColumns(sortColumns, getEntityClass());
		if (sortColumns != null && !sortColumns.equals(sanitized)) {
			log.warn("sortColumns [{}] invalid for {}, use [{}]", sortColumns, getEntityClass().getSimpleName(),
					sanitized);
		}
		return sanitized;
	}

	public XsqlBuilder getXsqlBuilder() {
		XsqlBuilder builder = new XsqlBuilder(SafeSqlProcesserFactory.getMysql());
		if (builder.getSafeSqlProcesser().getClass() == DirectReturnSafeSqlProcesser.class) {
			log.error("BaseSpringJdbcDao.getXsqlBuilder(): 未开启Sql安全过滤，请使用 SafeSqlProcesserFactory 开启安全过滤");
		}
		return builder;
	}

	public int queryTotalCountByMap(String countQuery, Object filtersObject) {
		XsqlFilterResult countQueryXsqlResult = getXsqlBuilder().generateHql(countQuery, (Map) filtersObject);
		String removedOrderByQuery = SqlRemoveUtils.removeOrders(countQueryXsqlResult.getXsql());
		final int totalCount = (int) getNamedParameterJdbcTemplate().queryForObject(removedOrderByQuery,
				(Map) filtersObject, Integer.class);
		return totalCount;
	}

	public int queryTotalCount(String countQuery, Object filtersObject) {
		XsqlFilterResult countQueryXsqlResult = getXsqlBuilder().generateHql(countQuery, filtersObject);
		String removedOrderByQuery = SqlRemoveUtils.removeOrders(countQueryXsqlResult.getXsql());
		final int totalCount = getNamedParameterJdbcTemplate().queryForObject(removedOrderByQuery,
				new BeanPropertySqlParameterSource(filtersObject), Integer.class);
		return totalCount;
	}

	public Page<E> pageQuery(String sql, Map<String, Object> paramMap, final int totalCount, int pageSize,
			int pageNumber, RowMapper<Map<String, Object>> rowMapper) {
		if (totalCount <= 0) {
			return new Page<E>(pageNumber, pageSize, 0);
		}
		Page<E> page = new Page<E>(pageNumber, pageSize, totalCount);
		List<E> list = pageQuery(sql, paramMap, page.getFirstResult(), pageSize, rowMapper);
		page.setResult(list);
		return page;
	}

	static final String LIMIT_PLACEHOLDER = ":__limit";
	static final String OFFSET_PLACEHOLDER = ":__offset";

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public List<E> pageQuery(String sql, final Map<String, Object> paramMap, int startRow, int pageSize,
			final RowMapper<Map<String, Object>> rowMapper) {
		// 支持limit查询
		if (dialect.supportsLimit()) {
			paramMap.put(LIMIT_PLACEHOLDER.substring(1), pageSize);

			// 支持limit及offset.则完全使用数据库分页
			if (dialect.supportsLimitOffset()) {
				paramMap.put(OFFSET_PLACEHOLDER.substring(1), startRow);
				sql = dialect.getLimitString(sql, startRow, OFFSET_PLACEHOLDER, pageSize, LIMIT_PLACEHOLDER);
				startRow = 0;
			} else {
				// 不支持offset,则在后面查询中使用游标配合limit分页
				sql = dialect.getLimitString(sql, 0, null, pageSize, LIMIT_PLACEHOLDER);
			}

			pageSize = Integer.MAX_VALUE;
		}
		return (List) getNamedParameterJdbcTemplate().query(sql, paramMap,
				new OffsetLimitResultSetExtractor(startRow, pageSize, rowMapper));
	}

	///// insert with start
	/**
	 * 适用sqlserver,mysql 自动生成主键
	 */
	public void insertWithGeneratedKey(Object entity, String insertSql) {
		prepareInsertDefaults(entity);
		KeyHolder keyHolder = new GeneratedKeyHolder();
		getNamedParameterJdbcTemplate().update(insertSql, new BeanPropertySqlParameterSource(entity), keyHolder);
		Number key = keyHolder.getKey();
		if (key != null) {
			setIdentifierProperty(entity, key.longValue());
		}
	}

	public void insertWithIdentity(Object entity, String insertSql) {
		insertWithGeneratedKey(entity, insertSql);
	}

	public void insertWithAutoIncrement(Object entity, String insertSql) {
		insertWithIdentity(entity, insertSql);
	}

	public void insertWithSequence(Object entity, AbstractSequenceMaxValueIncrementer sequenceIncrementer,
			String insertSql) {
		prepareInsertDefaults(entity);
		Long id = sequenceIncrementer.nextLongValue();
		setIdentifierProperty(entity, id);
		getNamedParameterJdbcTemplate().update(insertSql, new BeanPropertySqlParameterSource(entity));
	}

	@SuppressWarnings({ "deprecation" })
	public void insertWithDB2Sequence(Object entity, String sequenceName, String insertSql) {
		insertWithSequence(entity, new DB2SequenceMaxValueIncrementer(getDataSource(), sequenceName), insertSql);
	}

	public void insertWithOracleSequence(Object entity, String sequenceName, String insertSql) {
		insertWithSequence(entity, new OracleSequenceMaxValueIncrementer(getDataSource(), sequenceName), insertSql);
	}

	public void insertWithUUID(Object entity, String insertSql) {
		prepareInsertDefaults(entity);
		if (getIdentifierPropertyValue(entity) == null) {
			setIdentifierProperty(entity, UUID.randomUUID().toString());
		}
		getNamedParameterJdbcTemplate().update(insertSql, new BeanPropertySqlParameterSource(entity));
	}

	/**
	 * 手工分配ID插入
	 *
	 * @param entity
	 * @param insertSql
	 */
	public void insertWithAssigned(Object entity, String insertSql) {
		prepareInsertDefaults(entity);
		getNamedParameterJdbcTemplate().update(insertSql, new BeanPropertySqlParameterSource(entity));
	}

	///// insert with end
	public void flush() {
		// ignore
	}

	public boolean isUnique(E entity, String uniquePropertyNames) {
		throw new UnsupportedOperationException();
	}

	@SuppressWarnings({ "rawtypes", "unchecked" })
	public E getById(PK id) {
		List list = null;
		if (getSqlGenerator().getTable().getPrimaryKeyCount() > 1) {
			list = getNamedParameterJdbcTemplate().query(getSqlGenerator().getSelectByPkSql(),
					new BeanPropertySqlParameterSource(id), new BeanPropertyRowMapper(getEntityClass()));
		} else if (getSqlGenerator().getTable().getPrimaryKeyCount() == 1) {
			list = getJdbcTemplate().query(getSqlGenerator().getSelectByPkSql(),
					BeanPropertyRowMapper.newInstance(getEntityClass()), id);
		} else {
			throw new IllegalStateException(
					"not found primary key on table:" + getSqlGenerator().getTable().getTableName());
		}
		return (E) CollectionHelper.findSingleObject(list);
	}

	public void deleteById(PK id) {
		if (getSqlGenerator().getTable().getPrimaryKeyCount() > 1) {
			getNamedParameterJdbcTemplate().update(getSqlGenerator().getDeleteByPkSql(),
					new BeanPropertySqlParameterSource(id));
		} else if (getSqlGenerator().getTable().getPrimaryKeyCount() == 1) {
			getJdbcTemplate().update(getSqlGenerator().getDeleteByPkSql(), id);
		} else {
			throw new IllegalStateException(
					"not found primary key on table:" + getSqlGenerator().getTable().getTableName());
		}
	}

	public void saveOrUpdate(E entity) {

		Object id = getIdentifierPropertyValue(entity);
		if (ObjectUtils.isNullOrEmptyString(id)) {
			save(entity);
		} else {
			if (this.getById((PK) id) == null) {
				save(entity);
			} else {
				update(entity);
			}
		}
	}

	public void update(E entity) {
		String sql = getSqlGenerator().getUpdateByPkSql();
		getNamedParameterJdbcTemplate().update(sql, new BeanPropertySqlParameterSource(entity));
	}

	public void save(E entity) {
		// prepareInsertDefaults 在 insertWithGeneratedKey 统一补齐六大公共字段
		String sql = getSqlGenerator().getInsertSql();
		insertWithAutoIncrement(entity, sql);
	}

	/**
	 * 插入前补齐六大公共字段中库表 NOT NULL 且无默认值时必需的字段。
	 * 所有 insertWith* 入口都会调用；子类 Dao.save 即使绕过 super.save 也不再漏 del_flag。
	 */
	protected void prepareInsertDefaults(Object entity) {
		if (!(entity instanceof BaseEntity)) {
			return;
		}
		BaseEntity base = (BaseEntity) entity;
		if (base.getDelFlag() == null) {
			base.setDelFlag(BaseEntity.DEL_FLAG_NORMAL);
		}
		Date now = new Date();
		if (base.getCreateTime() == null) {
			base.setCreateTime(now);
		}
		if (base.getUpdateTime() == null) {
			base.setUpdateTime(now);
		}
	}

	public List<E> findAll(Map<String, Object> parameter) {
		String sql = "SELECT " + getSqlGenerator().getColumnsSql("t") + " FROM "
				+ getSqlGenerator().getTable().getTableName() + " t WHERE t.del_flag='0' "
				+ SqlBuildUtils.NPJTQuerySql(parameter, SqlBuildUtils.DatabaseType.MySQL, getEntityClass());

		return namedParameterJdbcTemplate.query(sql, parameter, BeanPropertyRowMapper.newInstance(getEntityClass()));
	}

	/**
	 * @see 得到生成增删改查的sql生成工具
	 *
	 * @return SqlGenerator
	 */
	public SqlGenerator getSqlGenerator() {
		return sqlGenerator;
	}

	protected String tableName() {
		return getSqlGenerator().getTable().getTableName();
	}

	protected String selectColumns() {
		return selectColumns("t");
	}

	protected String selectColumns(String alias) {
		return getSqlGenerator().getColumnsSql(alias);
	}

	protected String baseActiveSelectSql() {
		return "select " + selectColumns() + " from " + tableName() + " t where t.del_flag='0' ";
	}

	protected String filterSql(String sql, Map<String, Object> params) {
		XsqlFilterResult result = getXsqlBuilder().generateHql(sql, params);
		return result.getXsql();
	}

	protected <T> T namedQueryForObject(String sql, Map<String, Object> params, Class<T> requiredType) {
		return getNamedParameterJdbcTemplate().queryForObject(sql, params, requiredType);
	}

	protected <T> T namedQueryForObject(String sql, Map<String, Object> params, Class<T> requiredType,
			boolean applyXsqlFilter) {
		String executableSql = applyXsqlFilter ? filterSql(sql, params) : sql;
		return getNamedParameterJdbcTemplate().queryForObject(executableSql, params, requiredType);
	}

	protected List<Map<String, Object>> namedQueryForList(String sql, Map<String, Object> params) {
		return getNamedParameterJdbcTemplate().queryForList(sql, params);
	}

	protected List<Map<String, Object>> namedQueryForList(String sql, Map<String, Object> params,
			boolean applyXsqlFilter) {
		String executableSql = applyXsqlFilter ? filterSql(sql, params) : sql;
		return getNamedParameterJdbcTemplate().queryForList(executableSql, params);
	}

	@SuppressWarnings("unchecked")
	protected List<E> queryEntities(String sql, Map<String, Object> params) {
		return getNamedParameterJdbcTemplate().query(sql, params,
				BeanPropertyRowMapper.newInstance(getEntityClass()));
	}

	protected long countActive() {
		return countWhere("del_flag='0'", new HashMap<>());
	}

	protected long countWhere(String whereClause, Map<String, Object> params) {
		String sql = "select count(*) from " + tableName() + " where " + whereClause;
		Long count = getNamedParameterJdbcTemplate().queryForObject(sql, params, Long.class);
		return count != null ? count : 0L;
	}

	protected Map<String, Object> dateRangeParams(Date begin, Date end) {
		Map<String, Object> params = new HashMap<>();
		if (begin != null) {
			params.put("begin", begin);
		}
		if (end != null) {
			params.put("end", end);
		}
		return params;
	}

	protected E findFirst(String sql, Map<String, Object> params) {
		List<E> list = queryEntities(sql, params);
		return list.isEmpty() ? null : list.get(0);
	}

	protected int namedUpdate(String sql, Map<String, Object> params) {
		return getNamedParameterJdbcTemplate().update(sql, params);
	}

	protected <T> List<T> namedQueryForList(String sql, Map<String, Object> params, Class<T> elementType) {
		return getNamedParameterJdbcTemplate().queryForList(sql, params, elementType);
	}

	protected <T> List<T> queryEntities(String sql, Map<String, Object> params, Class<T> clazz) {
		return getNamedParameterJdbcTemplate().query(sql, params, BeanPropertyRowMapper.newInstance(clazz));
	}

	protected <T> T findFirst(String sql, Map<String, Object> params, Class<T> clazz) {
		List<T> list = queryEntities(sql, params, clazz);
		return list.isEmpty() ? null : list.get(0);
	}

	public String getIdentifierPropertyName() {
		List<Column> primaryKeyColumns = getSqlGenerator().getTable().getPrimaryKeyColumns();
		if (primaryKeyColumns.isEmpty()) {
			throw new IllegalStateException(
					"not found primary key on table:" + getSqlGenerator().getTable().getTableName());
		}
		return primaryKeyColumns.get(0).getPropertyName();
	}

	/**
	 * 批量插入数据
	 *
	 * @param tablename   表名键
	 * @param batchValues 批量插入值map集合
	 * @return 插入成功数量
	 */
	public int[] batchInsert(String tablename, Map<String, Object>[] batchValues) {
		if (batchValues.length == 0 || batchValues[0] == null) {
			return new int[0];
		}

		StringJoiner keyJoiner = new StringJoiner(",");
		StringJoiner valJoiner = new StringJoiner(",");

		Set<String> keys = batchValues[0].keySet();
		keys.forEach(key -> {
			keyJoiner.add(key);
			valJoiner.add(":" + key);
		});

		String sql = String.format("insert into %s (%s) values (%s)", tablename, keyJoiner.toString(),
				valJoiner.toString());
		return namedParameterJdbcTemplate.batchUpdate(sql, batchValues);
	}

	/**
	 * 批量更新数据
	 *
	 * @param tablename   表名键
	 * @param batchValues 批量插入值map集合
	 * @return 更新成功数量
	 */
	public int[] batchUpdate(String tablename, Map<String, Object>[] batchValues) {
		if (batchValues.length == 0 || batchValues[0] == null) {
			return new int[0];
		}

		StringJoiner joiner = new StringJoiner(", ");

		Set<String> keys = batchValues[0].keySet();
		keys.forEach(key -> {
			joiner.add(key + "=:" + key);
		});

		String sql = String.format("update %s set %s", tablename, joiner.toString());
		return namedParameterJdbcTemplate.batchUpdate(sql, batchValues);
	}

	/**
	 * 根据表主键批量删除数据
	 *
	 * @param ids 主键集合
	 * @return success
	 */
	public int batchDelete(Set<PK> ids) {
		String sql = "DELETE FROM " + getSqlGenerator().getTable().getTableName() + " where 1=2 ";

		if (ids != null && ids.size() > 0) {
			sql += " or " + SqlBuildUtils.humpToLine2(getIdentifierPropertyName()) + " in (:primaryKey)";
		}
		Map<String, Object> parameters = new HashMap<String, Object>();
		parameters.put("primaryKey", ids);
		return namedParameterJdbcTemplate.update(sql, parameters);
	}

	/**
	 * 原生SQL分页查询
	 *
	 * @param tablename
	 * @param pageparmas
	 * @return List
	 */
	public List<Map<String, Object>> queryForPage(String tablename, Map<String, Object> pageparmas) {
		return namedParameterJdbcTemplate.queryForList(
				SqlBuildUtils.NPJTPageQuerySql(pageparmas, tablename, SqlBuildUtils.DatabaseType.MySQL,
						getEntityClass()), pageparmas);
	}

	/**
	 * 原生SQL分页查询总数
	 *
	 * @param tablename
	 * @param pageparmas
	 * @return int
	 */
	public int allCount(String tablename, Map<String, Object> pageparmas) {
		return namedParameterJdbcTemplate.queryForObject(
				SqlBuildUtils.pageAllCountQuerySql(pageparmas, tablename, SqlBuildUtils.DatabaseType.MySQL,
						getEntityClass()), pageparmas, Integer.class);
	}

	/**
	 * 根据主键集合查询
	 *
	 * @param ids
	 * @return List
	 */
	@SuppressWarnings("unchecked")
	public List<E> getByIds(Set<PK> ids) {
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("primaryKey", ids);
		String sql = "SELECT " + getSqlGenerator().getColumnsSql() + " FROM "
				+ getSqlGenerator().getTable().getTableName() + " where 1=2 or "
				+ SqlBuildUtils.humpToLine2(getIdentifierPropertyName()) + " in (:primaryKey)";

		return namedParameterJdbcTemplate.query(sql, paramMap, BeanPropertyRowMapper.newInstance(getEntityClass()));
	}

	public List<Map<String, Object>> getByPrimaryVaules(Set<PK> vaules) {
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("primaryKey", vaules);
		String sql = String.format("SELECT %s FROM %s WHERE 1=2 or %s in (:primaryKey)",
				getSqlGenerator().getColumnsSql(), getSqlGenerator().getTable().getTableName(),
				SqlBuildUtils.humpToLine2(getIdentifierPropertyName()));
		return namedParameterJdbcTemplate.queryForList(sql, paramMap);
	}

	/**
	 * 更新blob字段
	 *
	 * @param tablename     表名键
	 * @param key           表名称字段名键
	 * @param id            主键
	 * @param contentStream 文件键
	 */
	public void updateBlog(String key, final PK id, final InputStream contentStream) {
		final LobHandler lobHandler = new DefaultLobHandler();
		String sql = "update " + getSqlGenerator().getTable().getTableName() + " set " + key + " =? where "
				+ getIdentifierPropertyName() + " = ?";

		getJdbcTemplate().execute(sql, new AbstractLobCreatingPreparedStatementCallback(lobHandler) {
			@Override
			protected void setValues(PreparedStatement ps, LobCreator lobCreator)
					throws SQLException, DataAccessException {
				try {
					lobCreator.setBlobAsBinaryStream(ps, 1, contentStream, contentStream.available());
				} catch (IOException e) {
					e.printStackTrace();
				}
				ps.setObject(2, id);
			}
		});
	}

	/**
	 * @author Administrator
	 * @see for mysql中从链接键获取级联表主键集键
	 */
	@Override
	public Map<String, List<?>> getLinkIds(PK id) {
		String sql = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = :DBNAME AND TABLE_NAME LIKE :LINKPREFIX";
		Map<String, List<?>> returnMap = new HashMap<>();
		Map<String, Object> params = new HashMap<>();
		try (Connection conn = dataSource.getConnection()) {
			params.put("DBNAME", conn.getCatalog());
			params.put("LINKPREFIX", conf.getLinkTablePrefix() + getSqlGenerator().getTable().getTableName() + "%");
			List<String> tablenames = namedParameterJdbcTemplate.queryForList(sql, params, String.class);
			params.clear();
			for (String table : tablenames) {
				MapSqlParameterSource parameters = new MapSqlParameterSource();
				String linkTableKey = org.apache.commons.lang.StringUtils.substringAfter(table.toUpperCase(),
						(conf.getLinkTablePrefix() + getSqlGenerator().getTable().getTableName() + "_").toUpperCase());

				String linkColumn = linkTableKey.toLowerCase();
				String mainColumn = getSqlGenerator().getTable().getTableName();
				String linkSql = String.format("SELECT %s FROM %s WHERE %s=:primaryKey", linkColumn, table, mainColumn);
				parameters.addValue("primaryKey", id);

				List<Object> link = namedParameterJdbcTemplate.query(linkSql, parameters, (rs) -> {
					List<Object> result = new ArrayList<>();
					while (rs.next()) {
						result.add(rs.getObject(1));
					}
					return result;
				});
				returnMap.put(linkTableKey, link);
			}
		} catch (SQLException e) {
			log.error("getLinkIds 获取数据库catalog异常", e);
		}
		return returnMap;
	}

	/**
	 * @see 由当前实体主键获得关联实体集键
	 * @return List < linkObject >
	 */
	@Override
	public List<?> getLinkEntity(PK id, Class<?> linkObject) {
		List<?> returnList = new ArrayList<>();
		Table linkTable = MetadataCreateUtils.createTable(linkObject);
		SqlGenerator linkGenerator = new CacheSqlGenerator(new SpringNamedSqlGenerator(linkTable));
		String linkTableName = linkTable.getTableName().toUpperCase();
		String physicalTableName = linkTable.getTableName();
		String pkcolumn = linkGenerator.getTable().getPrimaryKeyColumns().get(0).getPropertyName();
		Map<String, List<?>> map = getLinkIds(id);
		for (Map.Entry<String, List<?>> entry : map.entrySet()) {
			String key = entry.getKey();
			List<?> value = entry.getValue();
			if (key.equals(linkTableName) && !value.isEmpty()) {
				Map<String, Object> paramMap = new HashMap<String, Object>();
				paramMap.put("primaryKey", value);
				String sql = "SELECT " + linkGenerator.getColumnsSql() + " FROM " + physicalTableName + " where 1=2 or "
						+ SqlBuildUtils.humpToLine2(pkcolumn) + " in (:primaryKey)";

				returnList = namedParameterJdbcTemplate.query(sql, paramMap,
						BeanPropertyRowMapper.newInstance(linkObject));
			}
		}
		;
		return returnList;
	}

	public Map<PK, List<?>> batchGetLinkEntity(Set<PK> ids, Class<?> linkObject) {
		Map<PK, List<?>> returnMap = new HashMap<>();
		if (ids == null || ids.isEmpty()) {
			return returnMap;
		}
		Table linkTable = MetadataCreateUtils.createTable(linkObject);
		CacheSqlGenerator linkGenerator = new CacheSqlGenerator(new SpringNamedSqlGenerator(linkTable));
		String linkTableName = linkTable.getTableName().toUpperCase();
		String linkPhysicalName = linkTable.getTableName();
		String pkcolumn = linkGenerator.getTable().getPrimaryKeyColumns().get(0).getPropertyName();
		String mainTableName = getSqlGenerator().getTable().getTableName();
		String relTableName = conf.getLinkTablePrefix() + mainTableName + "_" + linkPhysicalName;

		String relSql = "SELECT " + mainTableName + " AS mainId, " + linkPhysicalName + " AS linkId FROM " + relTableName + " WHERE " + mainTableName + " IN (:primaryKeys)";

		Map<String, Object> relParams = new HashMap<>();
		relParams.put("primaryKeys", ids);
		List<Map<String, Object>> relRows = namedParameterJdbcTemplate.queryForList(relSql, relParams);
		if (relRows == null || relRows.isEmpty()) {
			return returnMap;
		}
		Map<Serializable, List<Long>> mainLinkMap = new HashMap<>();
		List<Long> linkIds = new ArrayList<>();
		for (Map<String, Object> row : relRows) {
			Serializable mainId = (Serializable) row.get("mainId");
			Long linkId = ((Number) row.get("linkId")).longValue();
			mainLinkMap.computeIfAbsent(mainId, k -> new ArrayList<>()).add(linkId);
			linkIds.add(linkId);
		}
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("primaryKey", linkIds);
		String sql = "SELECT " + linkGenerator.getColumnsSql() + " FROM " + linkPhysicalName + " WHERE "
				+ SqlBuildUtils.humpToLine2(pkcolumn) + " IN (:primaryKey)";

		List<?> linkEntities = namedParameterJdbcTemplate.query(sql, paramMap,
				BeanPropertyRowMapper.newInstance(linkObject));
		Map<Long, Object> linkEntityMap = new HashMap<>();
		for (Object entity : linkEntities) {
			try {
				Long id = (Long) PropertyUtils.getProperty(entity, pkcolumn);
				linkEntityMap.put(id, entity);
			} catch (Exception e) {
				log.error("Failed to get property from entity", e);
			}
		}
		for (PK mainId : ids) {
			List<Long> currentLinkIds = mainLinkMap.get(mainId);
			if (currentLinkIds == null) {
				continue;
			}
			List<Object> entities = new ArrayList<>();
			for (Long linkId : currentLinkIds) {
				Object entity = linkEntityMap.get(linkId);
				if (entity != null) {
					entities.add(entity);
				}
			}
			returnMap.put(mainId, entities);
		}
		return returnMap;
	}

	@Override
	public int deleteLink(PK id, Class<?> linkObject, PK linkId) {
		Table linkTable = MetadataCreateUtils.createTable(linkObject);
		String linkColumn = linkTable.getTableName();
		String linkTableName = conf.getLinkTablePrefix() + getSqlGenerator().getTable().getTableName() + "_" + linkColumn;

		String sql = String.format("DELETE FROM %s where 1=2 or (%s=:primaryKey and %s=:linkPrimaryKey)", linkTableName, getSqlGenerator().getTable().getTableName(), linkColumn);
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("primaryKey", id);
		paramMap.put("linkPrimaryKey", linkId);
		return namedParameterJdbcTemplate.update(sql, paramMap);
	}

	@Override
	public int batchDeleteLink(PK id, Class<?> linkObject, PK[] linkIds) {
		Table linkTable = MetadataCreateUtils.createTable(linkObject);
		String linkColumn = linkTable.getTableName();
		String linkTableName = conf.getLinkTablePrefix() + getSqlGenerator().getTable().getTableName() + "_" + linkColumn;
		String sql = String.format("DELETE FROM %s where 1=1 and %s=:primaryKey and %s in (:linkPrimaryKeys)", linkTableName, getSqlGenerator().getTable().getTableName(), linkColumn);
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("primaryKey", id);
		paramMap.put("linkPrimaryKeys", Arrays.asList(linkIds));
		return namedParameterJdbcTemplate.update(sql, paramMap);
	}

	@Override
	public int[] batchAddLink(PK id, Class<?> linkObject, PK[] linkIds) {
		Table linkTable = MetadataCreateUtils.createTable(linkObject);
		String linkColumn = linkTable.getTableName();
		String linkTableName = conf.getLinkTablePrefix() + getSqlGenerator().getTable().getTableName() + "_"
				+ linkColumn;

		Map<String, Object>[] paramMap = new HashMap[linkIds.length];
		int index = 0;
		for (PK linkId : linkIds) {
			Map<String, Object> map = new HashMap<>();
			map.put(getSqlGenerator().getTable().getTableName(), id);
			map.put(linkColumn, linkId);
			paramMap[index] = map;
			index++;
		}
		return this.batchInsert(linkTableName, paramMap);
	}

	@Override
	public int addLink(PK id, Class<?> linkObject, PK linkId) {
		Table linkTable = MetadataCreateUtils.createTable(linkObject);
		String linkColumn = linkTable.getTableName();
		String linkTableName = conf.getLinkTablePrefix() + getSqlGenerator().getTable().getTableName() + "_"
				+ linkColumn;

		String sql = String.format("INSERT INTO %s(%s,%s) values(:primaryKey,:linkPrimaryKey)", linkTableName, getSqlGenerator().getTable().getTableName(), linkColumn);
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("primaryKey", id);
		paramMap.put("linkPrimaryKey", linkId);
		return namedParameterJdbcTemplate.update(sql, paramMap);
	}

	@Override
	public int clearLink(PK id, Class<?> linkObject) {
		Table linkTable = MetadataCreateUtils.createTable(linkObject);
		String linkColumn = linkTable.getTableName();
		String linkTableName = conf.getLinkTablePrefix() + getSqlGenerator().getTable().getTableName() + "_" + linkColumn;

		String clearSql = String.format("DELETE FROM %s WHERE 1=2 or %s=:primaryKey", linkTableName, getSqlGenerator().getTable().getTableName());
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("primaryKey", id);
		return namedParameterJdbcTemplate.update(clearSql, paramMap);
	}

	@Override
	public int clearAllLink(PK id) {
		int ret = 0;
		try (Connection conn = dataSource.getConnection()) {
			String sql = "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA =:DBNAME and TABLE_NAME like :LINKPREFIX";
			Map<String, Object> params = new HashMap<>();
			params.put("DBNAME", conn.getCatalog().toUpperCase());
			params.put("LINKPREFIX", conf.getLinkTablePrefix() + getSqlGenerator().getTable().getTableName() + "%");
			List<String> tablenames = namedParameterJdbcTemplate.queryForList(sql, params, String.class);
			for (String table : tablenames) {
				Map<String, Object> paramMap = new HashMap<String, Object>();
				String clearSql = String.format("DELETE FROM %s WHERE 1=2 or %s=:primaryKey", table, getSqlGenerator().getTable().getTableName());
				paramMap.put("primaryKey", id);
				ret += namedParameterJdbcTemplate.update(clearSql, paramMap);
			}
		} catch (SQLException e) {
			log.error("clearAllLink 清理关联表异常", e);
		}
		return ret;
	}
}
