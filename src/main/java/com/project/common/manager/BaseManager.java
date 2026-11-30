package com.project.common.manager;

import com.project.common.base.EntityDao;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public abstract class BaseManager<E, PK extends Serializable> implements EntityService<E, PK> {

	public abstract EntityDao<E, PK> getEntityDao();

	@SuppressWarnings("unchecked")
	@Transactional(readOnly = true)
	@Override
	public E getById(PK id) throws DataAccessException {
		return (E) getEntityDao().getById(id);
	}

	@Transactional(readOnly = true)
	public List<E> findAll(Map<String, Object> parameter) throws DataAccessException {
		return getEntityDao().findAll(parameter);
	}

	/** 根据id检查是否插入或是更新数据 */
	@Transactional(rollbackFor = Exception.class)
	public void saveOrUpdate(E entity) throws DataAccessException {
		getEntityDao().saveOrUpdate(entity);
	}

	/** 插入数据 */
	@Transactional(rollbackFor = Exception.class)
	public void save(E entity) throws DataAccessException {
		getEntityDao().save(entity);
	}

	/** 物理删除数据 */
	@Transactional(rollbackFor = Exception.class)
	public void removeById(PK id) throws DataAccessException {
		getEntityDao().deleteById(id);
	}

	@Transactional(rollbackFor = Exception.class)
	public void update(E entity) throws DataAccessException {
		getEntityDao().update(entity);
	}

	@Transactional(readOnly = true)
	public boolean isUnique(E entity, String uniquePropertyNames) throws DataAccessException {
		return getEntityDao().isUnique(entity, uniquePropertyNames);
	}

	@Transactional(readOnly = true)
	public List<Map<String, Object>> getByIds(Set<PK> ids) {
		return getEntityDao().getByPrimaryVaules(ids);
	}

	/** 批量插入 */
	@Transactional(rollbackFor = Exception.class)
	public int[] batchInsert(String tablename, Map<String, Object>[] batchValues) {
		return getEntityDao().batchInsert(tablename, batchValues);
	}

	/** 批量更新 */
	@Transactional(rollbackFor = Exception.class)
	public int[] batchUpdate(String tablename, Map<String, Object>[] batchValues) {
		return getEntityDao().batchUpdate(tablename, batchValues);
	}

	@Transactional(rollbackFor = Exception.class)
	public int batchDelete(Set<PK> ids) {
		return getEntityDao().batchDelete(ids);
	}

	@Transactional(rollbackFor = Exception.class)
	public void updateBlog(String key, final PK id, final InputStream contentStream) {
		getEntityDao().updateBlog(key, id, contentStream);
	}

	/** 删除级联关联 */
	@Transactional(rollbackFor = Exception.class)
	public int deleteLink(PK id, Class<?> linkObject, PK linkId) {
		return getEntityDao().deleteLink(id, linkObject, linkId);
	}

	/** 添加级联关联 */
	@Transactional(rollbackFor = Exception.class)
	public int addLink(PK id, Class<?> linkObject, PK linkId) {
		return getEntityDao().addLink(id, linkObject, linkId);
	}

	/** 清空所有级联表关联 */
	@Transactional(rollbackFor = Exception.class)
	public int clearAllLink(PK id) {
		return getEntityDao().clearAllLink(id);
	}

	@Transactional(readOnly = true)
	public List<?> getLink(PK id, Class<?> linkObject) {
		return getEntityDao().getLinkEntity(id, linkObject);
	}

	/** 清空级联关联 */
	@Transactional(rollbackFor = Exception.class)
	public int clearLink(PK id, Class<?> linkObject) {
		return getEntityDao().clearLink(id, linkObject);
	}
}
