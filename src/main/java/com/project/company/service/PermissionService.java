package com.project.company.service;

import com.project.company.model.SysUser;
import org.springframework.stereotype.Service;

import java.util.Map;
import javax.servlet.http.HttpServletRequest;

/** Scaffold stub: no field-permission / login. */
@Service
public class PermissionService {
    public SysUser resolveCurrentUser(HttpServletRequest request) {
        return null;
    }

    public void assertUpdateFieldPermissions(HttpServletRequest request, Object command, Map<String, ?> params) {
        // no-op
    }

    public void assertCreateFieldPermissions(HttpServletRequest request, Object command, Map<String, ?> params) {
        // no-op
    }
}
