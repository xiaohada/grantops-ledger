package com.project.common.manager;

import org.springframework.dao.DataAccessException;

import java.io.InputStream;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface EntityService<E, PK extends Serializable> {

	public List<E> findAll(Map<String, Object> parameter) throws DataAccessException;

	public E getById(PK id) throws DataAccessException;

	public void saveOrUpdate(E entity) throws DataAccessException;

	public void save(E entity) throws DataAccessException;

	public void removeById(PK id) throws DataAccessException;

	public void update(E entity) throws DataAccessException;

	public boolean isUnique(E entity, String uniquePropertyNames) throws DataAccessException;

	public List<Map<String, Object>> getByIds(Set<PK> ids);

	public int[] batchInsert(String tablename, Map<String, Object>[] batchValues);

	public int[] batchUpdate(String tablename, Map<String, Object>[] batchValues);

	public int batchDelete(Set<PK> ids);

	public void updateBlog(String key, final PK id, final InputStream contentStream);

	public int deleteLink(PK id, Class<?> linkObject, PK linkId);

	public int addLink(PK id, Class<?> linkObject, PK linkId);

	public List<?> getLink(PK id, Class<?> linkObject);

	public int clearAllLink(PK id);

	public int clearLink(PK id, Class<?> linkObject);

}
