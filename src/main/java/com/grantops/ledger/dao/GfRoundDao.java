package com.grantops.ledger.dao;

import cn.org.rapid_framework.page.Page;
import com.grantops.ledger.model.GfRound;
import com.project.common.base.BaseSpringJdbcDao;
import com.project.common.base.UserRequest;
import com.project.common.util.SqlBuildUtils;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class GfRoundDao extends BaseSpringJdbcDao<GfRound, Long> {
    @Override
    public Class<GfRound> getEntityClass() {
        return GfRound.class;
    }

    public Page<GfRound> findPage(UserRequest<Map<String, Object>> query) {
        String sql = baseActiveSelectSql()
                + "/~ and t.create_time >= {createTimeBegin} ~/"
                + "/~ and t.create_time <= {createTimeEnd} ~/"
                + SqlBuildUtils.buildQueryConditions(query, this.getEntityClass())
                + "/~ order by [sortColumns] ~/";
        return this.pageQuery(sql, query);
    }
}
