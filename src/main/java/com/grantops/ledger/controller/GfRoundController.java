package com.grantops.ledger.controller;

import cn.org.rapid_framework.page.Page;
import com.grantops.ledger.model.GfRound;
import com.grantops.ledger.service.GfRoundManager;
import com.project.common.base.BaseSpringController;
import com.project.common.base.ListRange;
import com.project.common.base.Result;
import com.project.common.base.UserRequest;
import com.project.common.util.PageRequertHelper;
import com.project.common.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import javax.servlet.http.HttpServletRequest;

@Tag(name = "Funding rounds")
@RestController
@RequestMapping("/API/GfRound")
public class GfRoundController extends BaseSpringController {

    @Autowired
    private GfRoundManager gfRoundManager;

    @Operation(summary = "Paged list")
    @RequestMapping(value = "/list", method = {RequestMethod.GET, RequestMethod.POST})
    @SuppressWarnings("unchecked")
    public Result<ListRange<GfRound>> list(HttpServletRequest request) {
        UserRequest<Map<String, Object>> query = PageRequertHelper.createPageRequest(request, DEFAULT_SORT);
        Page<GfRound> page = gfRoundManager.findPage(query);
        return Result.page(page);
    }

    @Operation(summary = "Get by id")
    @RequestMapping(value = "/get", method = {RequestMethod.GET, RequestMethod.POST})
    public Result<?> get(HttpServletRequest request) {
        Map<String, Object> merged = PageRequertHelper.getBodyObjectMap(request);
        String id = resolveSaveId(request, merged);
        if (StringUtils.isBlank(id)) {
            return Result.failure("id required");
        }
        return Result.success(gfRoundManager.getById(Long.valueOf(id)));
    }

    @Operation(summary = "Create or update (bind + getById on update)")
    @RequestMapping(value = "/save", method = {RequestMethod.GET, RequestMethod.POST})
    public Result<?> save(HttpServletRequest request) {
        Map<String, Object> merged = PageRequertHelper.getBodyObjectMap(request);
        String id = resolveSaveId(request, merged);
        if (StringUtils.isBlank(id)) {
            GfRound entity = new GfRound();
            bind(request, entity, merged);
            initNewEntity(entity);
            gfRoundManager.save(entity);
            return Result.success(CREATED_SUCCESS);
        }
        GfRound entity = gfRoundManager.getById(Long.valueOf(id));
        if (entity == null) {
            return Result.failure("record not found");
        }
        bind(request, entity, merged);
        gfRoundManager.update(entity);
        return Result.success(UPDATE_SUCCESS);
    }

    @Operation(summary = "Delete by id")
    @RequestMapping(value = "/remove", method = {RequestMethod.GET, RequestMethod.POST})
    public Result<?> remove(HttpServletRequest request) {
        Map<String, Object> merged = PageRequertHelper.getBodyObjectMap(request);
        String id = resolveSaveId(request, merged);
        if (StringUtils.isBlank(id)) {
            return Result.failure("id required");
        }
        gfRoundManager.removeById(Long.valueOf(id));
        return Result.success(DELETE_SUCCESS);
    }
}
