package com.discover.schoolfee.identity.application;

import com.discover.schoolfee.identity.domain.RoleName;

public class RoleNotFoundException
        extends RuntimeException {

    public RoleNotFoundException(RoleName role) {
        super("Role not found: " + role);
    }
}