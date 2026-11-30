package com.grantops.ledger.service;

import cn.org.rapid_framework.page.Page;
import com.grantops.ledger.dao.GfRoundDao;
import com.grantops.ledger.model.GfRound;
import com.project.common.base.EntityDao;
import com.project.common.base.UserRequest;
import com.project.common.manager.BaseManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@Transactional
public class GfRoundManager extends BaseManager<GfRound, Long> {

    @Autowired
    private GfRoundDao gfRoundDao;

    @Override
    public EntityDao<GfRound, Long> getEntityDao() {
        return gfRoundDao;
    }

    @Transactional(readOnly = true)
    public Page<GfRound> findPage(UserRequest<Map<String, Object>> query) {
        return gfRoundDao.findPage(query);
    }
}
