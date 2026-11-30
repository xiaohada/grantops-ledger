package com.project.common.base;

import org.springframework.dao.DataAccessException;

import java.io.InputStream;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * EntityDao
 */
public interface EntityDao<E, PK extends Serializable> {
	public Object getById(PK id) throws DataAccessException;
	public List<E> getByIds(Set<PK> ids);
	public void deleteById(PK id) throws DataAccessException;

	/** 插入数据 */
	public void save(E entity) throws DataAccessException;

	/** 更新数据 */
	public void update(E entity) throws DataAccessException;

	/** 根据主键是否为空检查是否插入或是更新数据 */
	public void saveOrUpdate(E entity) throws DataAccessException;
	public boolean isUnique(E entity, String uniquePropertyNames) throws DataAccessException;
	public void flush() throws DataAccessException;
	public List<E> findAll(Map<String, Object> parameter) throws DataAccessException;
	public List<Map<String, Object>> getByPrimaryVaules(Set<PK> vaules);

	/** 获得级联表主键集合 */
	public Map<String, List<?>> getLinkIds(PK id);

	/** 获得级联对象集合 */
	public List<?> getLinkEntity(PK id, Class<?> linkObject);

	/** 删除级联关联 */
	public int deleteLink(PK id, Class<?> linkObject, PK linkId);

	/** 添加级联关联 */
	public int addLink(PK id, Class<?> linkObject, PK linkId);

	/** 清空所有级联关联 */
	public int clearAllLink(PK id);

	/** 清空级联关联 */
	public int clearLink(PK id, Class<?> linkObject);
	public int allCount(String tablename, Map<String, Object> pageparmas);
	public List<Map<String, Object>> queryForPage(String tablename, Map<String, Object> pageparmas);
	public int[] batchUpdate(String tablename, Map<String, Object>[] batchValues);
	public int[] batchInsert(String tablename, Map<String, Object>[] batchValues);
	public void updateBlog(String key, final PK id, final InputStream contentStream);
	public int batchDelete(Set<PK> ids);
	public int batchDeleteLink(PK id, Class<?> linkObject, PK[] linkIds);
	public int[] batchAddLink(PK id, Class<?> linkObject, PK[] linkIds);

}
