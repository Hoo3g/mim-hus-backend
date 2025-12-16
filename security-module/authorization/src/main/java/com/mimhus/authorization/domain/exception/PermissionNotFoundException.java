package com.mimhus.authorization.domain.exception;

import com.mimhus.authorization.domain.model.id.ActionId;
import com.mimhus.authorization.domain.model.id.PermissionId;
import com.mimhus.authorization.domain.model.id.ResourceId;
import com.mimhus.authorization.domain.model.id.RoleId;

public class PermissionNotFoundException extends RuntimeException {
    
    public PermissionNotFoundException(PermissionId permissionId) {
        super("Permission not found: " + permissionId);
    }
    
    public PermissionNotFoundException(RoleId roleId, ResourceId resourceId, ActionId actionId) {
        super(String.format("Permission not found: roleId=%s, resourceId=%s, actionId=%s",
                          roleId, resourceId, actionId));
    }
}