package com.project.company.model;

import java.io.Serializable;

/** Minimal stub for BaseSpringController / PermissionService. */
public class SysUser implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private String username;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
